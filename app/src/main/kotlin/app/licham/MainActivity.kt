package app.licham

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.licham.ui.AppModel
import app.licham.ui.AppRoot
import app.licham.ui.LichAmTheme
import app.licham.widget.WidgetCapNhat
import app.licham.work.Nen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class MainActivity : ComponentActivity() {

    private val prefs by lazy { getSharedPreferences("licham", MODE_PRIVATE) }

    private val phamVi = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var model: AppModel

    private var offer by mutableStateOf<UpdateOffer?>(null)
    private var checking by mutableStateOf(false)
    private var autoCheck by mutableStateOf(true)

    /** Lần mở app đầu tiên của tiến trình: luôn kiểm tra và bật hộp thoại nếu có bản mới. */
    private var coldStart = true

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val locationPermission =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { kq ->
            prefs.edit().putBoolean(KEY_ASKED_LOCATION, true).apply()
            if (kq.values.any { it }) model.daCapQuyenViTri()
            xinQuyenThongBao()
        }

    private fun xinQuyenThongBao() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        autoCheck = prefs.getBoolean(KEY_AUTO_CHECK, true)
        model = AppModel(this, phamVi)
        docTab(intent)
        Nen.len(this, false)

        // Lần đầu: xin quyền vị trí (để thời tiết theo nơi đang đứng), xong mới xin quyền thông báo
        if (!app.licham.data.ViTri.coQuyen(this) && !prefs.getBoolean(KEY_ASKED_LOCATION, false)) {
            locationPermission.launch(
                arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION),
            )
        } else {
            // Đã có quyền từ bản trước mà chưa bật "theo vị trí hiện tại": bật một lần rồi tải lại
            if (app.licham.data.ViTri.coQuyen(this) && !prefs.getBoolean(KEY_GPS_MIGRATED, false)) {
                prefs.edit().putBoolean(KEY_GPS_MIGRATED, true).apply()
                model.daCapQuyenViTri()
            }
            xinQuyenThongBao()
        }

        setContent {
            LichAmTheme {
                AppRoot(
                    model = model,
                    versionName = Updater.currentVersionName(this@MainActivity),
                    offer = offer,
                    checking = checking,
                    autoCheck = autoCheck,
                    onAutoCheckChange = { on ->
                        autoCheck = on
                        prefs.edit().putBoolean(KEY_AUTO_CHECK, on).apply()
                    },
                    onCheckNow = { checkUpdate(manual = true, showDialog = true) },
                    onInstall = { Updater.downloadAndInstall(this@MainActivity, it) },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        docTab(intent)
    }

    /** Widget gửi kèm số tab cần mở (1 = Lịch). */
    private fun docTab(i: Intent?) {
        val t = i?.getIntExtra(EXTRA_TAB, -1) ?: -1
        if (t in 0..3) model.yeuCauTab = t
    }

    override fun onResume() {
        super.onResume()
        model.luotMo = model.luotMo + 1
        model.capNhatGio()
    }

    override fun onDestroy() {
        phamVi.cancel()
        super.onDestroy()
    }

    override fun onStart() {
        super.onStart()
        WidgetCapNhat.tatCa(this)
        val first = coldStart
        coldStart = false
        if (!autoCheck) return
        val due = UpdatePolicy.shouldRecheck(
            System.currentTimeMillis(),
            prefs.getLong(KEY_LAST_CHECK, 0L),
            UpdatePolicy.RECHECK_INTERVAL_MS,
        )
        // Mở app: kiểm tra và hỏi ngay. Quay lại sau 3 giờ: kiểm tra êm, báo bằng thẻ và thông báo.
        if (first || due) checkUpdate(manual = false, showDialog = first)
    }

    private fun checkUpdate(manual: Boolean, showDialog: Boolean) {
        if (checking) return
        checking = true
        prefs.edit().putLong(KEY_LAST_CHECK, System.currentTimeMillis()).apply()
        Updater.check(this, manual, showDialog, object : Updater.Listener {
            override fun onChecked(result: UpdateOffer?) {
                checking = false
                offer = result
                if (result != null && !showDialog) notifyOnce(result)
            }

            override fun onFailed() {
                checking = false
            }
        })
    }

    private fun notifyOnce(found: UpdateOffer) {
        if (!UpdatePolicy.shouldNotify(found.tag, prefs.getString(KEY_NOTIFIED_TAG, null))) return
        if (UpdateNotifier.show(this, found)) {
            prefs.edit().putString(KEY_NOTIFIED_TAG, found.tag).apply()
        }
    }

    companion object {
        const val EXTRA_TAB = "tab"
        private const val KEY_AUTO_CHECK = "auto_check"
        private const val KEY_LAST_CHECK = "update_last_check"
        private const val KEY_ASKED_LOCATION = "asked_location"
        private const val KEY_GPS_MIGRATED = "gps_migrated"
        private const val KEY_NOTIFIED_TAG = "update_notified_tag"
    }
}
