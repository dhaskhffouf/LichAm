package app.licham.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.util.TypedValue
import android.widget.RemoteViews
import app.licham.MainActivity
import app.licham.R
import app.licham.data.Kho
import app.licham.lich.AmLich
import app.licham.lich.GioLogic
import app.licham.lich.LuoiThang
import app.licham.lich.MaThoiTiet
import app.licham.lich.SapToi
import app.licham.work.Nen
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Gom dữ liệu rồi nhờ [VeWidget] vẽ. Dùng cho cả widget thật lẫn ảnh xem trước trong app. */
object WidgetAnh {
    fun duLieu(c: Context, veGio: Boolean): WidgetDuLieu {
        val d = WidgetDuLieu()
        val bayGio = LocalDateTime.now()
        val hom = bayGio.toLocalDate()
        val cd = Kho.docCaiDat(c)
        d.bayGio = bayGio
        d.hom = AmLich.thongTin(hom)
        d.tuan = LuoiThang.tuan(hom)
        d.ketTiep = GioLogic.ketTiep(d.hom.gioHoangDao, bayGio.toLocalTime())
        d.hienThoiTiet = cd.widgetThoiTiet
        d.hienGioHD = cd.widgetGioHD
        d.veGio = veGio
        val tt = Kho.docThoiTiet(c)
        if (tt != null) {
            val homNay = tt.theoNgay.firstOrNull()
            d.coThoiTiet = true
            d.nhiet = tt.nhiet.roundToInt()
            d.thap = homNay?.thap?.roundToInt() ?: d.nhiet
            d.cao = homNay?.cao?.roundToInt() ?: d.nhiet
            d.mua = tt.mua
            d.ma = tt.ma
            d.banNgay = tt.banNgay
            d.moTa = MaThoiTiet.moTa(tt.ma)
            d.viTri = tt.ten
            val luc = LocalDateTime.ofInstant(Instant.ofEpochMilli(tt.capNhat), ZoneId.systemDefault())
            d.luc = String.format("%02d:%02d", luc.hour, luc.minute)
        }
        val mucs = SapToi.tao(Kho.docSuKien(c), true, hom, 7)
        for (m in mucs.take(2)) {
            var ten = m.ten
            if (ten.length > 30) ten = ten.substring(0, 29) + "…"
            d.chipNgay.add("${m.ngay.dayOfMonth}/${m.ngay.monthValue} · $ten")
        }
        return d
    }

    /** Vẽ widget ra ảnh kích thước wDp × hDp (có hạ độ phân giải nếu quá lớn để khỏi tràn bộ nhớ). */
    fun bitmap(c: Context, loai: Int, wDp: Float, hDp: Float, d: WidgetDuLieu, kieu: Int): Bitmap {
        var den = c.resources.displayMetrics.density
        val diemAnh = wDp * den * hDp * den
        if (diemAnh > 1_100_000f) den *= sqrt(1_100_000f / diemAnh)
        val bm = Bitmap.createBitmap(max(1, (wDp * den).roundToInt()), max(1, (hDp * den).roundToInt()), Bitmap.Config.ARGB_8888)
        val cv = Canvas(bm)
        cv.scale(den, den)
        VeWidget.ve(cv, loai, wDp, hDp, d, WidgetMau.cho(kieu))
        return bm
    }
}

object WidgetCapNhat {
    /** Thứ tự khớp với các hằng số của [VeWidget]. */
    val LOP: Array<Class<*>> = arrayOf(
        WidgetNgay::class.java, WidgetThoiTiet::class.java, WidgetGio::class.java, WidgetDai::class.java,
        WidgetDongHo::class.java, WidgetToLich::class.java, WidgetThang::class.java,
    )

    fun mot(c: Context, m: AppWidgetManager, id: Int, loai: Int) {
        val o = m.getAppWidgetOptions(id)
        val mac = VeWidget.kichThuocMacDinh(loai)
        var w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0).toFloat()
        var h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0).toFloat()
        if (w < 40f) w = mac[0]
        if (h < 40f) h = mac[1]
        val cd = Kho.docCaiDat(c)
        val d = duLieu(c)
        val anh = WidgetAnh.bitmap(c, loai, w, h, d, cd.widgetKieu)
        val laDongHo = loai == VeWidget.DONG_HO
        val rv = RemoteViews(c.packageName, if (laDongHo) R.layout.widget_dong_ho else R.layout.widget_anh)
        rv.setImageViewBitmap(R.id.anh, anh)
        if (laDongHo) {
            rv.setTextColor(R.id.dongho, WidgetMau.cho(cd.widgetKieu).chu)
            rv.setTextViewTextSize(R.id.dongho, TypedValue.COMPLEX_UNIT_DIP, 50f)
        }
        val mo = PendingIntent.getActivity(
            c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        rv.setOnClickPendingIntent(R.id.goc, mo)
        m.updateAppWidget(id, rv)
    }

    private fun duLieu(c: Context): WidgetDuLieu = WidgetAnh.duLieu(c, false)

    /** Vẽ lại mọi widget đang có trên màn hình chính. */
    fun tatCa(c: Context) {
        try {
            val m = AppWidgetManager.getInstance(c)
            for (i in LOP.indices) {
                for (id in m.getAppWidgetIds(ComponentName(c, LOP[i]))) mot(c, m, id, i)
            }
        } catch (e: Exception) {
            // Widget không vẽ được thì bỏ qua, không làm hỏng việc khác
        }
    }

    /** Hỏi hệ thống ghim widget ra màn hình chính. false nếu launcher không hỗ trợ. */
    fun ghim(c: Context, loai: Int): Boolean {
        val m = AppWidgetManager.getInstance(c)
        if (!m.isRequestPinAppWidgetSupported) return false
        return m.requestPinAppWidget(ComponentName(c, LOP[loai]), null, null)
    }
}

abstract class LichWidget(private val loai: Int) : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) WidgetCapNhat.mot(context, appWidgetManager, id, loai)
    }

    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        WidgetCapNhat.mot(context, appWidgetManager, appWidgetId, loai)
    }

    override fun onEnabled(context: Context) {
        Nen.len(context, false)
        Nen.chayNgay(context)
    }
}

class WidgetNgay : LichWidget(VeWidget.NGAY)
class WidgetThoiTiet : LichWidget(VeWidget.THOI_TIET)
class WidgetGio : LichWidget(VeWidget.GIO)
class WidgetDai : LichWidget(VeWidget.DAI)
class WidgetDongHo : LichWidget(VeWidget.DONG_HO)
class WidgetToLich : LichWidget(VeWidget.TO_LICH)
class WidgetThang : LichWidget(VeWidget.THANG)

/** Sang ngày mới, đổi giờ, đổi múi giờ, vừa cập nhật app: vẽ lại widget và đặt lại lịch chạy nền. */
class HeThongReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        WidgetCapNhat.tatCa(context)
        Nen.len(context, true)
    }
}
