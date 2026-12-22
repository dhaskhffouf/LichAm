package app.licham.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.licham.MainActivity
import app.licham.R
import app.licham.data.CapNhat
import app.licham.data.Kho
import app.licham.lich.NgayLe
import app.licham.lich.SuKienLogic
import app.licham.widget.WidgetCapNhat
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/** Việc chạy nền định kỳ: tải thời tiết, bắn nhắc sự kiện, vẽ lại widget. */
class LichWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val c = applicationContext
        try {
            CapNhat.thoiTiet(c)
        } catch (e: Exception) {
            // Mất mạng thì thôi, lần sau thử lại
        }
        try {
            ThongBaoNhac.kiemTra(c)
        } catch (e: Exception) {
            // Thiếu quyền thông báo cũng không làm hỏng việc vẽ widget
        }
        WidgetCapNhat.tatCa(c)
        return Result.success()
    }
}

object Nen {
    private const val TEN_VIEC = "licham_nen"

    /** Đặt lịch chạy nền. doi = true khi đổi khoảng thời gian (áp dụng ngay), false khi chỉ đảm bảo đã đặt. */
    fun len(c: Context, doi: Boolean) {
        val phut = Kho.docCaiDat(c).phutCapNhat.coerceAtLeast(15).toLong()
        val yeuCau = PeriodicWorkRequestBuilder<LichWorker>(phut, TimeUnit.MINUTES).build()
        WorkManager.getInstance(c).enqueueUniquePeriodicWork(
            TEN_VIEC,
            if (doi) ExistingPeriodicWorkPolicy.UPDATE else ExistingPeriodicWorkPolicy.KEEP,
            yeuCau,
        )
    }

    /** Chạy một lượt ngay (khi vừa thêm widget đầu tiên). */
    fun chayNgay(c: Context) {
        WorkManager.getInstance(c).enqueue(OneTimeWorkRequestBuilder<LichWorker>().build())
    }
}

object ThongBaoNhac {
    private const val KENH = "nhac"
    private const val GIO_MAC_DINH = 450 // 7h30

    fun kiemTra(c: Context) {
        val cd = Kho.docCaiDat(c)
        val bayGio = LocalDateTime.now()
        val hom = bayGio.toLocalDate()
        val phut = bayGio.hour * 60 + bayGio.minute
        val cacLan = ArrayList<SuKienLogic.Nhac>()
        if (cd.nhacMungMotRam) {
            val n = SuKienLogic.nhacMungMotRam(hom, phut, GIO_MAC_DINH)
            if (n != null) cacLan.add(n)
        }
        if (cd.nhacSuKien) cacLan.addAll(SuKienLogic.nhacDenHan(Kho.docSuKien(c), hom, phut))
        if (cd.nhacLe) cacLan.addAll(SuKienLogic.nhacDenHan(NgayLe.tatCa(), hom, phut))
        for (n in cacLan) {
            if (Kho.daBan(c, n.khoa)) continue
            if (gui(c, n)) Kho.ghiDaBan(c, n.khoa)
        }
    }

    private fun gui(c: Context, n: SuKienLogic.Nhac): Boolean {
        val nm = NotificationManagerCompat.from(c)
        if (!nm.areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= 26) {
            val kenh = NotificationChannel(KENH, "Nhắc sự kiện", NotificationManager.IMPORTANCE_DEFAULT)
            kenh.description = "Mùng 1, Rằm, ngày lễ và sự kiện của bạn"
            nm.createNotificationChannel(kenh)
        }
        val mo = PendingIntent.getActivity(
            c, 0, Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val tb = NotificationCompat.Builder(c, KENH)
            .setSmallIcon(R.drawable.ic_stat_nhac)
            .setContentTitle(n.tieuDe)
            .setContentText(n.noiDung)
            .setContentIntent(mo)
            .setAutoCancel(true)
            .build()
        return try {
            if (Build.VERSION.SDK_INT >= 33 &&
                c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                false
            } else {
                nm.notify(n.khoa.hashCode(), tb)
                true
            }
        } catch (e: SecurityException) {
            false
        }
    }
}
