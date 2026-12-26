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
import android.os.Build
import android.os.Bundle
import android.provider.AlarmClock
import android.view.View
import android.widget.Toast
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
        d.dongHoDam = cd.dongHoDam
        d.dongHoCo = cd.dongHoCo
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
    fun bitmap(c: Context, loai: Int, wDp: Float, hDp: Float, d: WidgetDuLieu, kieu: Int, trongSuot: Float = 0.5f): Bitmap {
        var den = c.resources.displayMetrics.density
        val diemAnh = wDp * den * hDp * den
        if (diemAnh > 1_100_000f) den *= sqrt(1_100_000f / diemAnh)
        val bm = Bitmap.createBitmap(max(1, (wDp * den).roundToInt()), max(1, (hDp * den).roundToInt()), Bitmap.Config.ARGB_8888)
        val cv = Canvas(bm)
        cv.scale(den, den)
        VeWidget.ve(cv, loai, wDp, hDp, d, WidgetMau.cho(kieu, trongSuot))
        return bm
    }
}

object WidgetCapNhat {
    /** Thứ tự khớp với các hằng số của [VeWidget]. */
    val LOP: Array<Class<*>> = arrayOf(
        WidgetNgay::class.java, WidgetThoiTiet::class.java, WidgetGio::class.java, WidgetDai::class.java,
        WidgetDongHo::class.java, WidgetToLich::class.java, WidgetThang::class.java,
    )

    private val DONG_HO_IDS = intArrayOf(R.id.dongho_nhat, R.id.dongho, R.id.dongho_dam)

    /** Vẽ một widget. Lỗi ở đâu thì tự lùi về bản đơn giản (chỉ ảnh), không để launcher báo "Can't load widget". */
    fun mot(c: Context, m: AppWidgetManager, id: Int, loai: Int) {
        try {
            motDayDu(c, m, id, loai)
        } catch (e: Exception) {
            try {
                motDonGian(c, m, id, loai)
            } catch (e2: Exception) {
                // Không còn cách nào, giữ nguyên widget hiện tại
            }
        }
    }

    private fun kichThuoc(m: AppWidgetManager, id: Int, loai: Int): FloatArray {
        val o = m.getAppWidgetOptions(id)
        val mac = VeWidget.kichThuocMacDinh(loai)
        var w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0).toFloat()
        var h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0).toFloat()
        if (w < 40f) w = mac[0]
        if (h < 40f) h = mac[1]
        return floatArrayOf(w, h)
    }

    /** Bản dự phòng: chỉ một tấm ảnh (có vẽ giờ), bấm vào mở app. */
    private fun motDonGian(c: Context, m: AppWidgetManager, id: Int, loai: Int) {
        val kt = kichThuoc(m, id, loai)
        val cd = Kho.docCaiDat(c)
        val d = WidgetAnh.duLieu(c, true)
        val rv = RemoteViews(c.packageName, R.layout.widget_anh)
        rv.setImageViewBitmap(R.id.anh, WidgetAnh.bitmap(c, loai, kt[0], kt[1], d, cd.widgetKieu, cd.kinhTrongSuot))
        val mo = PendingIntent.getActivity(
            c, 0,
            Intent(c, MainActivity::class.java).putExtra(MainActivity.EXTRA_TAB, 1)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        rv.setOnClickPendingIntent(R.id.goc, mo)
        rv.setOnClickPendingIntent(R.id.anh, mo)
        m.updateAppWidget(id, rv)
    }

    private fun motDayDu(c: Context, m: AppWidgetManager, id: Int, loai: Int) {
        val o = m.getAppWidgetOptions(id)
        val mac = VeWidget.kichThuocMacDinh(loai)
        var w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0).toFloat()
        var h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0).toFloat()
        if (w < 40f) w = mac[0]
        if (h < 40f) h = mac[1]
        val cd = Kho.docCaiDat(c)
        val d = duLieu(c)
        val anh = WidgetAnh.bitmap(c, loai, w, h, d, cd.widgetKieu, cd.kinhTrongSuot)
        val laDongHo = loai == VeWidget.DONG_HO
        val cao = laDongHo && VeWidget.laCao(VeWidget.chieuCaoAo(w, h))
        val rv = RemoteViews(
            c.packageName,
            if (!laDongHo) R.layout.widget_anh else layoutDongHo(cd.dongHoCo, cao),
        )
        rv.setImageViewBitmap(R.id.anh, anh)
        val mau = WidgetMau.cho(cd.widgetKieu, cd.kinhTrongSuot)
        if (laDongHo) {
            // Độ đậm: RemoteViews không đổi được kiểu chữ trực tiếp (setTextAppearance làm launcher báo
            // "Can't load widget"), nên layout có sẵn 3 đồng hồ nhạt/vừa/đậm, chỉ cho hiện một cái.
            val dp = c.resources.displayMetrics.density
            val he = VeWidget.heSo(w, h)
            val chon = when (cd.dongHoDam) { 0 -> 0; 2 -> 2; else -> 1 }
            for (i in DONG_HO_IDS.indices) {
                val v = DONG_HO_IDS[i]
                rv.setViewVisibility(v, if (i == chon) View.VISIBLE else View.GONE)
                rv.setTextColor(v, mau.chu)
                // Lề của giờ đi theo hệ số phóng của bản vẽ (14dp trái, 2dp trên ở cỡ gốc)
                rv.setViewPadding(v, (14f * he * dp).roundToInt(), (2f * he * dp).roundToInt(), 0, 0)
            }
        }
        // Nút làm mới chỉ có ở các kiểu có thời tiết và còn chỗ trống phía trên bên phải
        val coNut = loai == VeWidget.THOI_TIET || loai == VeWidget.DONG_HO || loai == VeWidget.TO_LICH || loai == VeWidget.THANG
        rv.setViewVisibility(R.id.lammoi, if (coNut) View.VISIBLE else View.GONE)
        if (laDongHo) {
            // Nút làm mới của đồng hồ nằm ở góc dưới phải ô thời tiết: đặt bằng lề của vùng phủ
            val dpx = c.resources.displayMetrics.density
            val nut = VeWidget.nutDongHo(w, h)
            rv.setViewPadding(R.id.lammoi_vung, (nut[0] * dpx).roundToInt(), (nut[1] * dpx).roundToInt(), 0, 0)
        }
        if (coNut) {
            rv.setInt(R.id.lammoi, "setColorFilter", mau.chu)
            rv.setOnClickPendingIntent(
                R.id.lammoi,
                PendingIntent.getBroadcast(
                    c, 1, Intent(c, LamMoiReceiver::class.java).setAction(LamMoiReceiver.HANH_DONG),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                ),
            )
        }
        // Bấm vào widget: mở app ngay tab Lịch
        val mo = PendingIntent.getActivity(
            c, 0,
            Intent(c, MainActivity::class.java).putExtra(MainActivity.EXTRA_TAB, 1)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        rv.setOnClickPendingIntent(R.id.goc, mo)
        rv.setOnClickPendingIntent(R.id.anh, mo)
        if (laDongHo) {
            // Bấm vào giờ: mở app Đồng hồ của máy (tab Báo thức; từ đó vào Bấm giờ/Hẹn giờ/đặt giờ)
            val dh = PendingIntent.getActivity(
                c, 2,
                Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            for (v in DONG_HO_IDS) rv.setOnClickPendingIntent(v, dh)
        }
        m.updateAppWidget(id, rv)
    }

    private fun duLieu(c: Context): WidgetDuLieu = WidgetAnh.duLieu(c, false)

    /** Chọn file layout đồng hồ theo cỡ chữ đã đặt (0 Nhỏ/1 Vừa/2 Lớn) và theo widget có đang ở bố cục "cao" không. */
    private fun layoutDongHo(dongHoCo: Int, cao: Boolean): Int = when (dongHoCo) {
        0 -> if (cao) R.layout.widget_dong_ho_nho_cao else R.layout.widget_dong_ho_nho
        2 -> if (cao) R.layout.widget_dong_ho_lon_cao else R.layout.widget_dong_ho_lon
        else -> if (cao) R.layout.widget_dong_ho_cao else R.layout.widget_dong_ho
    }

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
        val xong = PendingIntent.getBroadcast(
            c, 2, Intent(c, GhimXongReceiver::class.java).setAction(GhimXongReceiver.HANH_DONG),
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0),
        )
        return try {
            m.requestPinAppWidget(ComponentName(c, LOP[loai]), null, xong)
        } catch (e: Exception) {
            false
        }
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

/** Bấm nút làm mới trên widget: tải lại thời tiết rồi vẽ lại mọi widget. */
class LamMoiReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Toast.makeText(context, "Đang làm mới…", Toast.LENGTH_SHORT).show()
        Nen.chayNgay(context)
    }

    companion object {
        const val HANH_DONG = "app.licham.LAM_MOI"
    }
}

/** Hệ thống báo người dùng đã xác nhận thêm widget ra màn hình chính. */
class GhimXongReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Kho.ghiGhimXong(context)
        Nen.len(context, false)
        Nen.chayNgay(context)
    }

    companion object {
        const val HANH_DONG = "app.licham.GHIM_XONG"
    }
}
