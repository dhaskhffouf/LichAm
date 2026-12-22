package app.licham.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import app.licham.R
import app.licham.UpdateOffer
import kotlinx.coroutines.delay

private class TabItem(val label: String, val icon: Int)

private val Tabs = listOf(
    TabItem("Hôm nay", R.drawable.ic_tab_today),
    TabItem("Lịch", R.drawable.ic_tab_calendar),
    TabItem("Thời tiết", R.drawable.ic_tab_weather),
    TabItem("Cài đặt", R.drawable.ic_tab_settings),
)

/** Khung app: 4 tab dưới đáy. */
@Composable
fun AppRoot(
    model: AppModel,
    versionName: String,
    offer: UpdateOffer?,
    checking: Boolean,
    autoCheck: Boolean,
    onAutoCheckChange: (Boolean) -> Unit,
    onCheckNow: () -> Unit,
    onInstall: (UpdateOffer) -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var hopViTri by remember { mutableStateOf(false) }

    // Bấm widget thì mở thẳng tab được yêu cầu (Lịch)
    LaunchedEffect(model.yeuCauTab) {
        if (model.yeuCauTab >= 0) {
            tab = model.yeuCauTab
            model.yeuCauTab = -1
        }
    }

    // Giữ đồng hồ trong app chạy theo phút
    LaunchedEffect(Unit) {
        while (true) {
            model.capNhatGio()
            delay(20_000)
        }
    }
    // Mở app lần đầu: có thời tiết cũ quá 15 phút (hoặc chưa có) thì tải lại
    LaunchedEffect(Unit) {
        val tt = model.thoiTiet
        if (tt == null || System.currentTimeMillis() - tt.capNhat > 15 * 60 * 1000L) model.taiThoiTiet()
    }

    Scaffold(
        containerColor = Palette.Cream,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                Tabs.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(painterResource(item.icon), contentDescription = item.label) },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Palette.Blue,
                            selectedTextColor = Palette.Blue,
                            indicatorColor = Palette.Indicator,
                            unselectedIconColor = Palette.Muted,
                            unselectedTextColor = Palette.Muted,
                        ),
                    )
                }
            }
        },
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(inner)) {
            when (tab) {
                0 -> ManHomNay(model) { hopViTri = true }
                1 -> ManLich(model)
                2 -> ManThoiTiet(model) { hopViTri = true }
                else -> ManCaiDat(model, versionName, offer, checking, autoCheck, onAutoCheckChange, onCheckNow, onInstall)
            }
        }
    }
    if (hopViTri) HopViTri(model) { hopViTri = false }
}
