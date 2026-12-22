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

    /** Tên xã/phường/quận nơi đang đứng, null nếu máy không tra được. */
    @Suppress("DEPRECATION")
    fun tenNoi(c: Context, lat: Double, lon: Double): String? {
        try {
            if (!Geocoder.isPresent()) return null
            val ds = Geocoder(c, Locale("vi", "VN")).getFromLocation(lat, lon, 1)
            val a = if (ds.isNullOrEmpty()) null else ds[0]
            if (a == null) return null
            return a.subLocality ?: a.locality ?: a.subAdminArea ?: a.adminArea
        } catch (e: Exception) {
            return null
        }
    }
}
