package app.licham

import android.Manifest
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
import app.licham.ui.AppRoot
import app.licham.ui.LichAmTheme

class MainActivity : ComponentActivity() {

    private val prefs by lazy { getSharedPreferences("licham", MODE_PRIVATE) }

    private var offer by mutableStateOf<UpdateOffer?>(null)
    private var checking by mutableStateOf(false)
    private var autoCheck by mutableStateOf(true)

    /** Lần mở app đầu tiên của tiến trình: luôn kiểm tra và bật hộp thoại nếu có bản mới. */
    private var coldStart = true

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        autoCheck = prefs.getBoolean(KEY_AUTO_CHECK, true)

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            LichAmTheme {
                AppRoot(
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

    override fun onStart() {
        super.onStart()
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

    private companion object {
        const val KEY_AUTO_CHECK = "auto_check"
        const val KEY_LAST_CHECK = "update_last_check"
        const val KEY_NOTIFIED_TAG = "update_notified_tag"
    }
}
