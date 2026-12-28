package app.licham.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object CapNhat {
    /**
     * Tải lại thời tiết theo vị trí đã chọn (hoặc GPS nếu bật và có quyền), lưu vào máy.
     * Trả về null nếu lỗi mạng hay không lấy được vị trí.
     */
    suspend fun thoiTiet(c: Context): ThoiTiet? = withContext(Dispatchers.IO) {
        try {
            var vt = Kho.docViTri(c)
            if (vt.theoGps && ViTri.coQuyen(c)) {
                val l = ViTri.hienTai(c)
                if (l != null) {
                    val ten = ViTri.tenNoi(c, l.latitude, l.longitude) ?: "Vị trí của bạn"
                    vt = vt.copy(ten = ten, lat = l.latitude, lon = l.longitude)
                    Kho.luuViTri(c, vt)
                }
            }
            val kq = ThoiTietApi.tai(vt.lat, vt.lon, vt.ten)
            Kho.luuThoiTiet(c, kq.json, vt.ten, System.currentTimeMillis())
            kq.thoiTiet
        } catch (e: Exception) {
            null
        }
    }
}
