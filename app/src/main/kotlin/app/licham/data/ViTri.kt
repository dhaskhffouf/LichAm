package app.licham.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/** Lấy vị trí GPS/mạng (không cần Google Play Services) và đổi ra tên xã/phường. */
object ViTri {
    fun coQuyen(c: Context): Boolean =
        c.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            c.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    suspend fun hienTai(c: Context): Location? {
        if (!coQuyen(c)) return null
        val lm = c.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        var tot: Location? = null
        for (nv in listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.PASSIVE_PROVIDER)) {
            val l = try {
                lm.getLastKnownLocation(nv)
            } catch (e: Exception) {
                null
            }
            val cu = tot
            if (l != null && (cu == null || l.time > cu.time)) tot = l
        }
        val goc = tot
        if (goc != null && System.currentTimeMillis() - goc.time < 30 * 60 * 1000L) return goc
        if (Build.VERSION.SDK_INT >= 30) {
            val nhaCungCap = if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                LocationManager.NETWORK_PROVIDER
            } else {
                LocationManager.GPS_PROVIDER
            }
            val moi = withTimeoutOrNull(12_000L) {
                suspendCancellableCoroutine<Location?> { cont ->
                    try {
                        lm.getCurrentLocation(nhaCungCap, null, ContextCompat.getMainExecutor(c)) { l ->
                            if (cont.isActive) cont.resume(l)
                        }
                    } catch (e: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
            if (moi != null) return moi
        }
        return goc
    }

    /**
     * Tên nơi đang đứng theo đơn vị hành chính hiện hành: "Phường Gia Cẩm, Phú Thọ".
     * Ưu tiên dữ liệu bản đồ mở (OpenStreetMap, cập nhật theo bản đồ hành chính mới),
     * không được thì hỏi bộ tra địa chỉ của máy.
     */
    fun tenNoi(c: Context, lat: Double, lon: Double): String? {
        val ten = tenTuBanDo(lat, lon) ?: tenTuMay(c, lat, lon) ?: return null
        if (ten.contains(", ")) return ten
        // Bản đồ có khi chỉ trả xã/phường mà thiếu tỉnh: hỏi riêng tên tỉnh (bản đồ mở cấp tỉnh, rồi bộ tra của máy)
        val tinh = tinhTuBanDo(lat, lon) ?: tinhTuMay(c, lat, lon)
        return ghepTen(ten, tinh) ?: ten
    }

    private fun tinhTuBanDo(lat: Double, lon: Double): String? {
        try {
            val url = "https://nominatim.openstreetmap.org/reverse?format=jsonv2&addressdetails=1&zoom=5" +
                "&accept-language=vi&lat=$lat&lon=$lon"
            val kn = URL(url).openConnection() as HttpURLConnection
            kn.connectTimeout = 10_000
            kn.readTimeout = 12_000
            kn.setRequestProperty("User-Agent", "LichAm-Android/1.0 (app.licham)")
            try {
                if (kn.responseCode != 200) return null
                val j = JSONObject(kn.inputStream.bufferedReader().use { it.readText() })
                val dc = j.optJSONObject("address")
                val t = dc?.docDau("state", "province", "city", "region") ?: j.optString("name", "").trim().ifEmpty { null }
                return t?.removePrefix("Tỉnh ")?.removePrefix("Thành phố ")?.trim()?.ifEmpty { null }
            } finally {
                kn.disconnect()
            }
        } catch (e: Exception) {
            return null
        }
    }

    @Suppress("DEPRECATION")
    private fun tinhTuMay(c: Context, lat: Double, lon: Double): String? {
        try {
            if (!Geocoder.isPresent()) return null
            val ds = Geocoder(c, Locale("vi", "VN")).getFromLocation(lat, lon, 1)
            val t = if (ds.isNullOrEmpty()) null else ds[0].adminArea
            return t?.removePrefix("Tỉnh ")?.removePrefix("Thành phố ")?.trim()?.ifEmpty { null }
        } catch (e: Exception) {
            return null
        }
    }

    private fun tenTuBanDo(lat: Double, lon: Double): String? {
        try {
            val url = "https://nominatim.openstreetmap.org/reverse?format=jsonv2&addressdetails=1&zoom=16" +
                "&accept-language=vi&lat=$lat&lon=$lon"
            val kn = URL(url).openConnection() as HttpURLConnection
            kn.connectTimeout = 10_000
            kn.readTimeout = 12_000
            kn.setRequestProperty("User-Agent", "LichAm-Android/1.0 (app.licham)")
            try {
                if (kn.responseCode != 200) return null
                val dc = JSONObject(kn.inputStream.bufferedReader().use { it.readText() }).optJSONObject("address") ?: return null
                return ghepTen(
                    xaPhuong = dc.docDau("suburb", "quarter", "village", "town", "hamlet", "neighbourhood", "city_district", "municipality"),
                    tinh = dc.docDau("state", "province", "city", "region"),
                )
            } finally {
                kn.disconnect()
            }
        } catch (e: Exception) {
            return null
        }
    }

    private fun JSONObject.docDau(vararg khoa: String): String? {
        for (k in khoa) {
            val v = optString(k, "").trim()
            if (v.isNotEmpty()) return v
        }
        return null
    }

    /** Bỏ chữ "Tỉnh", "Thành phố" ở đầu tên tỉnh cho gọn; giữ nguyên "Phường", "Xã" của xã/phường. */
    internal fun ghepTen(xaPhuong: String?, tinh: String?): String? {
        var t = tinh
        if (t != null) {
            t = t.removePrefix("Tỉnh ").removePrefix("Thành phố ").trim()
        }
        if (xaPhuong.isNullOrEmpty()) return if (t.isNullOrEmpty()) null else t
        if (t.isNullOrEmpty() || xaPhuong == t) return xaPhuong
        return "$xaPhuong, $t"
    }

    @Suppress("DEPRECATION")
    private fun tenTuMay(c: Context, lat: Double, lon: Double): String? {
        try {
            if (!Geocoder.isPresent()) return null
            val ds = Geocoder(c, Locale("vi", "VN")).getFromLocation(lat, lon, 1)
            val a = if (ds.isNullOrEmpty()) null else ds[0]
            if (a == null) return null
            return ghepTen(a.subLocality ?: a.locality ?: a.subAdminArea, a.adminArea)
        } catch (e: Exception) {
            return null
        }
    }
}
