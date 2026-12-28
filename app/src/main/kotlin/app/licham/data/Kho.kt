package app.licham.data

import android.content.Context
import android.content.SharedPreferences
import app.licham.lich.SuKien
import org.json.JSONArray
import org.json.JSONObject

/** Vị trí dùng cho thời tiết: chọn tay một thành phố, hoặc tự theo GPS. */
data class ViTriDaChon(val ten: String, val lat: Double, val lon: Double, val theoGps: Boolean)

/** Các tùy chọn người dùng đặt trong Cài đặt. */
data class CaiDat(
    val nhacMungMotRam: Boolean = true,
    val nhacSuKien: Boolean = true,
    val nhacLe: Boolean = false,
    /** 0 = Sáng, 1 = Tối, 2 = Theo nền (kính trong). */
    val widgetKieu: Int = 2,
    val widgetThoiTiet: Boolean = true,
    val widgetGioHD: Boolean = true,
    val phutCapNhat: Int = 30,
    /** Độ đậm chữ số đồng hồ trên widget: 0 = Nhạt, 1 = Vừa, 2 = Đậm. */
    val dongHoDam: Int = 1,
    /** Cỡ chữ số đồng hồ trên widget: 0 = Nhỏ, 1 = Vừa, 2 = Lớn. */
    val dongHoCo: Int = 1,
    /** Độ trong của nền kính mờ mọi widget: 0 = Mờ đục, 1 = Trong suốt. 0.5 ≈ như trước đây. */
    val kinhTrongSuot: Float = 0.5f,
)

/** Mọi thứ lưu trên máy (SharedPreferences "licham"). */
object Kho {
    private const val TEN_FILE = "licham"
    private const val MAC_DINH_TEN = "Hà Nội"
    private const val MAC_DINH_LAT = 21.0285
    private const val MAC_DINH_LON = 105.8542
    private const val TOI_DA_KHOA = 300

    private fun sp(c: Context): SharedPreferences =
        c.applicationContext.getSharedPreferences(TEN_FILE, Context.MODE_PRIVATE)

    // ---------------------------------------------------------------- vị trí

    fun docViTri(c: Context): ViTriDaChon {
        val s = sp(c)
        return ViTriDaChon(
            ten = s.getString("vt_ten", MAC_DINH_TEN) ?: MAC_DINH_TEN,
            lat = (s.getString("vt_lat", null) ?: MAC_DINH_LAT.toString()).toDoubleOrNull() ?: MAC_DINH_LAT,
            lon = (s.getString("vt_lon", null) ?: MAC_DINH_LON.toString()).toDoubleOrNull() ?: MAC_DINH_LON,
            theoGps = s.getBoolean("vt_gps", true),   // mặc định theo vị trí hiện tại; chọn thành phố tay thì tắt
        )
    }

    fun luuViTri(c: Context, v: ViTriDaChon) {
        sp(c).edit()
            .putString("vt_ten", v.ten)
            .putString("vt_lat", v.lat.toString())
            .putString("vt_lon", v.lon.toString())
            .putBoolean("vt_gps", v.theoGps)
            .apply()
    }

    // --------------------------------------------------------------- cài đặt

    fun docCaiDat(c: Context): CaiDat {
        val s = sp(c)
        val mac = CaiDat()
        return CaiDat(
            nhacMungMotRam = s.getBoolean("cd_mung1ram", mac.nhacMungMotRam),
            nhacSuKien = s.getBoolean("cd_sukien", mac.nhacSuKien),
            nhacLe = s.getBoolean("cd_le", mac.nhacLe),
            widgetKieu = s.getInt("cd_w_kieu", mac.widgetKieu).coerceIn(0, 2),
            widgetThoiTiet = s.getBoolean("cd_w_tt", mac.widgetThoiTiet),
            widgetGioHD = s.getBoolean("cd_w_gio", mac.widgetGioHD),
            phutCapNhat = s.getInt("cd_phut", mac.phutCapNhat).coerceIn(15, 240),
            dongHoDam = s.getInt("cd_dh_dam", mac.dongHoDam).coerceIn(0, 2),
            dongHoCo = s.getInt("cd_dh_co", mac.dongHoCo).coerceIn(0, 2),
            kinhTrongSuot = s.getFloat("cd_kinh", mac.kinhTrongSuot).coerceIn(0f, 1f),
        )
    }

    fun luuCaiDat(c: Context, cd: CaiDat) {
        sp(c).edit()
            .putBoolean("cd_mung1ram", cd.nhacMungMotRam)
            .putBoolean("cd_sukien", cd.nhacSuKien)
            .putBoolean("cd_le", cd.nhacLe)
            .putInt("cd_w_kieu", cd.widgetKieu)
            .putBoolean("cd_w_tt", cd.widgetThoiTiet)
            .putBoolean("cd_w_gio", cd.widgetGioHD)
            .putInt("cd_phut", cd.phutCapNhat)
            .putInt("cd_dh_dam", cd.dongHoDam)
            .putInt("cd_dh_co", cd.dongHoCo)
            .putFloat("cd_kinh", cd.kinhTrongSuot)
            .apply()
    }

    // ------------------------------------------------------------- sự kiện

    fun docSuKien(c: Context): List<SuKien> {
        val raw = sp(c).getString("su_kien", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val kq = ArrayList<SuKien>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                kq.add(
                    SuKien(
                        o.getString("id"), o.getString("ten"), o.optString("ghiChu", ""),
                        o.optBoolean("am", false), o.getInt("ngay"), o.getInt("thang"), o.optInt("nam", 0),
                        o.optBoolean("nhuan", false), o.optInt("nhacTruoc", 1), o.optInt("gioNhac", 450),
                    ),
                )
            }
            kq
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun luuSuKien(c: Context, ds: List<SuKien>) {
        val arr = JSONArray()
        for (s in ds) {
            arr.put(
                JSONObject()
                    .put("id", s.id).put("ten", s.ten).put("ghiChu", s.ghiChu).put("am", s.am)
                    .put("ngay", s.ngay).put("thang", s.thang).put("nam", s.nam).put("nhuan", s.nhuan)
                    .put("nhacTruoc", s.nhacTruoc).put("gioNhac", s.gioNhac),
            )
        }
        sp(c).edit().putString("su_kien", arr.toString()).apply()
    }

    // ------------------------------------------------------------ thời tiết

    /** Thời tiết đã lưu từ lần tải gần nhất, null nếu chưa có hoặc hỏng. */
    fun docThoiTiet(c: Context): ThoiTiet? {
        val s = sp(c)
        val json = s.getString("tt_json", null) ?: return null
        return try {
            ThoiTietApi.phanTich(json, s.getString("tt_ten", "") ?: "", s.getLong("tt_luc", 0L))
        } catch (e: Exception) {
            null
        }
    }

    fun luuThoiTiet(c: Context, json: String, ten: String, luc: Long) {
        sp(c).edit().putString("tt_json", json).putString("tt_ten", ten).putLong("tt_luc", luc).apply()
    }

    // ------------------------------------------------- ghim widget

    fun ghiGhimXong(c: Context) {
        sp(c).edit().putLong("ghim_luc", System.currentTimeMillis()).apply()
    }

    fun docGhimLuc(c: Context): Long = sp(c).getLong("ghim_luc", 0L)

    // ------------------------------------------------------- nhắc đã bắn

    fun daBan(c: Context, khoa: String): Boolean = docKhoaDaBan(c).contains(khoa)

    fun ghiDaBan(c: Context, khoa: String) {
        val ds = docKhoaDaBan(c).toMutableList()
        ds.add(khoa)
        val gon = if (ds.size > TOI_DA_KHOA) ds.subList(ds.size - TOI_DA_KHOA, ds.size) else ds
        sp(c).edit().putString("da_ban", JSONArray(gon).toString()).apply()
    }

    private fun docKhoaDaBan(c: Context): List<String> {
        val raw = sp(c).getString("da_ban", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.getString(it) }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
