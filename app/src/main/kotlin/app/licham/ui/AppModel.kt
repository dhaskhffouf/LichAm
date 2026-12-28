package app.licham.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.licham.data.CaiDat
import app.licham.data.CapNhat
import app.licham.data.DiaDiem
import app.licham.data.Kho
import app.licham.data.ThoiTiet
import app.licham.data.ViTriDaChon
import app.licham.lich.SuKien
import app.licham.widget.WidgetCapNhat
import app.licham.work.Nen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

/** Trạng thái dùng chung cho các màn hình. Mọi thay đổi đều lưu lại và vẽ lại widget. */
class AppModel(context: Context, private val scope: CoroutineScope) {
    private val app: Context = context.applicationContext

    var gioNay by mutableStateOf(LocalDateTime.now())
        private set
    var thoiTiet by mutableStateOf<ThoiTiet?>(Kho.docThoiTiet(app))
        private set
    var dangTai by mutableStateOf(false)
        private set
    var loiMang by mutableStateOf(false)
        private set
    var viTri by mutableStateOf(Kho.docViTri(app))
        private set
    var caiDat by mutableStateOf(Kho.docCaiDat(app))
        private set
    var suKien by mutableStateOf(Kho.docSuKien(app))
        private set

    /** Tăng mỗi lần quay lại app, để các dòng Quyền đọc lại trạng thái. */
    var luotMo by mutableIntStateOf(0)

    /** Tab cần mở do widget yêu cầu (-1 = không có). */
    var yeuCauTab by mutableIntStateOf(-1)

    val homNay: LocalDate get() = gioNay.toLocalDate()

    fun capNhatGio() {
        val bay = LocalDateTime.now()
        if (bay.minute != gioNay.minute || bay.hour != gioNay.hour || bay.toLocalDate() != gioNay.toLocalDate()) gioNay = bay
    }

    /** Tải lại thời tiết (có thể gọi nhiều lần, lần đang chạy thì bỏ qua). */
    fun taiThoiTiet() {
        if (dangTai) return
        dangTai = true
        scope.launch {
            val kq = CapNhat.thoiTiet(app)
            dangTai = false
            if (kq != null) {
                thoiTiet = kq
                loiMang = false
                viTri = Kho.docViTri(app)
                WidgetCapNhat.tatCa(app)
            } else {
                loiMang = true
            }
        }
    }

    /** Vừa được cấp quyền vị trí: chuyển sang theo vị trí hiện tại và tải lại (đợi lượt tải đang chạy xong nếu có). */
    fun daCapQuyenViTri() {
        luotMo = luotMo + 1
        val v = viTri.copy(theoGps = true)
        viTri = v
        Kho.luuViTri(app, v)
        scope.launch {
            var cho = 0
            while (dangTai && cho < 100) {
                delay(200)
                cho++
            }
            taiThoiTiet()
        }
    }

    fun datCaiDat(moi: CaiDat) {
        val doiPhut = moi.phutCapNhat != caiDat.phutCapNhat
        caiDat = moi
        Kho.luuCaiDat(app, moi)
        if (doiPhut) Nen.len(app, true)
        WidgetCapNhat.tatCa(app)
    }

    fun chonDiaDiem(d: DiaDiem) {
        val v = ViTriDaChon(d.ten, d.lat, d.lon, false)
        viTri = v
        Kho.luuViTri(app, v)
        taiThoiTiet()
    }

    fun datTheoGps(bat: Boolean) {
        val v = viTri.copy(theoGps = bat)
        viTri = v
        Kho.luuViTri(app, v)
        if (bat) taiThoiTiet()
    }

    fun themSuKien(s: SuKien) {
        suKien = suKien + s
        Kho.luuSuKien(app, suKien)
        WidgetCapNhat.tatCa(app)
    }

    fun xoaSuKien(id: String) {
        suKien = suKien.filter { it.id != id }
        Kho.luuSuKien(app, suKien)
        WidgetCapNhat.tatCa(app)
    }

    fun ghimWidget(loai: Int): Boolean = WidgetCapNhat.ghim(app, loai)
}
