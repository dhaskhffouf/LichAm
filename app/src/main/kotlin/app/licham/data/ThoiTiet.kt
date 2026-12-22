package app.licham.data

import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

data class GioDuBao(val gio: LocalDateTime, val nhiet: Double, val ma: Int, val mua: Int)

data class NgayDuBao(val ngay: LocalDate, val ma: Int, val thap: Double, val cao: Double, val mua: Int)

data class ThoiTiet(
    val capNhat: Long,
    val ten: String,
    val nhiet: Double,
    val camGiac: Double,
    val doAm: Int,
    val gio: Double,
    val ma: Int,
    val banNgay: Boolean,
    /** Khả năng mưa hôm nay (%). */
    val mua: Int,
    val theoGio: List<GioDuBao>,
    val theoNgay: List<NgayDuBao>,
)

data class DiaDiem(val ten: String, val chiTiet: String, val lat: Double, val lon: Double)

class KetQuaTai(val json: String, val thoiTiet: ThoiTiet)

/** Gọi Open-Meteo (miễn phí, không cần khóa). */
object ThoiTietApi {
    private const val DUONG_DAN = "https://api.open-meteo.com/v1/forecast"
    private const val TIM_DIA_DIEM = "https://geocoding-api.open-meteo.com/v1/search"

    private fun taiChu(url: String): String {
        val kn = URL(url).openConnection() as HttpURLConnection
        kn.connectTimeout = 15_000
        kn.readTimeout = 20_000
        kn.setRequestProperty("User-Agent", "LichAm-Android")
        try {
            if (kn.responseCode != 200) throw IOException("HTTP ${kn.responseCode}")
            return kn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            kn.disconnect()
        }
    }

    fun tai(lat: Double, lon: Double, ten: String): KetQuaTai {
        val url = DUONG_DAN + "?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m" +
            "&hourly=temperature_2m,weather_code,precipitation_probability" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max" +
            "&timezone=auto&forecast_days=7"
        val json = taiChu(url)
        return KetQuaTai(json, phanTich(json, ten, System.currentTimeMillis()))
    }

    fun phanTich(json: String, ten: String, capNhat: Long): ThoiTiet {
        val goc = JSONObject(json)
        val cur = goc.getJSONObject("current")
        val gio = goc.getJSONObject("hourly")
        val ngay = goc.getJSONObject("daily")

        val bayGio = LocalDateTime.parse(cur.getString("time")).truncatedTo(ChronoUnit.HOURS)
        val gT = gio.getJSONArray("time")
        val gNhiet = gio.getJSONArray("temperature_2m")
        val gMa = gio.getJSONArray("weather_code")
        val gMua = gio.getJSONArray("precipitation_probability")
        val theoGio = ArrayList<GioDuBao>()
        for (i in 0 until gT.length()) {
            val t = LocalDateTime.parse(gT.getString(i))
            if (t.isBefore(bayGio)) continue
            theoGio.add(GioDuBao(t, gNhiet.optDouble(i, 0.0), gMa.optInt(i, 0), gMua.optInt(i, 0)))
            if (theoGio.size >= 24) break
        }

        val dT = ngay.getJSONArray("time")
        val dMa = ngay.getJSONArray("weather_code")
        val dCao = ngay.getJSONArray("temperature_2m_max")
        val dThap = ngay.getJSONArray("temperature_2m_min")
        val dMua = ngay.getJSONArray("precipitation_probability_max")
        val theoNgay = ArrayList<NgayDuBao>()
        for (i in 0 until dT.length()) {
            theoNgay.add(
                NgayDuBao(
                    LocalDate.parse(dT.getString(i)), dMa.optInt(i, 0),
                    dThap.optDouble(i, 0.0), dCao.optDouble(i, 0.0), dMua.optInt(i, 0),
                ),
            )
        }
        return ThoiTiet(
            capNhat = capNhat,
            ten = ten,
            nhiet = cur.optDouble("temperature_2m", 0.0),
            camGiac = cur.optDouble("apparent_temperature", 0.0),
            doAm = cur.optInt("relative_humidity_2m", 0),
            gio = cur.optDouble("wind_speed_10m", 0.0),
            ma = cur.optInt("weather_code", 0),
            banNgay = cur.optInt("is_day", 1) == 1,
            mua = theoNgay.firstOrNull()?.mua ?: 0,
            theoGio = theoGio,
            theoNgay = theoNgay,
        )
    }

    /** Tìm thành phố theo tên (tiếng Việt hoặc tiếng Anh). */
    fun timDiaDiem(tuKhoa: String): List<DiaDiem> {
        val q = URLEncoder.encode(tuKhoa.trim(), "UTF-8")
        val json = taiChu("$TIM_DIA_DIEM?name=$q&count=6&language=vi&format=json")
        val goc = JSONObject(json)
        val ds = goc.optJSONArray("results") ?: return emptyList()
        val kq = ArrayList<DiaDiem>()
        for (i in 0 until ds.length()) {
            val o = ds.getJSONObject(i)
            val chiTiet = listOf(o.optString("admin1", ""), o.optString("country", ""))
                .filter { it.isNotEmpty() }.joinToString(", ")
            kq.add(DiaDiem(o.optString("name", "?"), chiTiet, o.getDouble("latitude"), o.getDouble("longitude")))
        }
        return kq
    }
}
