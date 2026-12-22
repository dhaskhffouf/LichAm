package app.licham.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.licham.R
import app.licham.UpdateOffer

private class TabItem(val label: String, val icon: Int)

private val Tabs = listOf(
    TabItem("Hôm nay", R.drawable.ic_tab_today),
    TabItem("Lịch", R.drawable.ic_tab_calendar),
    TabItem("Thời tiết", R.drawable.ic_tab_weather),
    TabItem("Cài đặt", R.drawable.ic_tab_settings),
)

/** Khung app: 4 tab dưới đáy. Ba tab đầu là chỗ giữ chỗ, sẽ làm ở các bước sau. */
@Composable
fun AppRoot(
    versionName: String,
    offer: UpdateOffer?,
    checking: Boolean,
    autoCheck: Boolean,
    onAutoCheckChange: (Boolean) -> Unit,
    onCheckNow: () -> Unit,
    onInstall: (UpdateOffer) -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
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
                0 -> Placeholder("Hôm nay", "Ngày âm, giờ hoàng đạo, thời tiết")
                1 -> Placeholder("Lịch", "Lịch tháng và sự kiện")
                2 -> Placeholder("Thời tiết", "Dự báo tự động cập nhật")
                else -> SettingsScreen(versionName, offer, checking, autoCheck, onAutoCheckChange, onCheckNow, onInstall)
            }
        }
    }
}

@Composable
private fun ScreenHeader(kicker: String, title: String) {
    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 14.dp)) {
        Text(kicker, color = Palette.Muted, fontSize = 14.sp)
        Text(title, color = Palette.Navy, fontSize = 32.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Placeholder(title: String, hint: String) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(hint, title)
        WhiteCard {
            Text("Màn hình này sẽ được làm ở các bước tiếp theo.", color = Palette.Muted, fontSize = 15.sp)
        }
    }
}

@Composable
private fun WhiteCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) { content() }
    }
}

@Composable
private fun SettingsScreen(
    versionName: String,
    offer: UpdateOffer?,
    checking: Boolean,
    autoCheck: Boolean,
    onAutoCheckChange: (Boolean) -> Unit,
    onCheckNow: () -> Unit,
    onInstall: (UpdateOffer) -> Unit,
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ScreenHeader("Phiên bản $versionName", "Cài đặt")

        if (offer != null) {
            UpdateCard(offer, onInstall)
        } else {
            WhiteCard {
                Text("Đang dùng bản mới nhất", color = Palette.Navy, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Phiên bản $versionName", color = Palette.Muted, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onCheckNow,
                    enabled = !checking,
                    colors = ButtonDefaults.buttonColors(containerColor = Palette.Blue, contentColor = Color.White),
                ) {
                    Text(if (checking) "Đang kiểm tra…" else "Kiểm tra cập nhật")
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        WhiteCard {
            Text("CẬP NHẬT ỨNG DỤNG", color = Palette.Muted, fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Tự kiểm tra bản mới", color = Palette.Navy, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("Khi mở app và sau 3 giờ quay lại", color = Palette.Muted, fontSize = 13.sp)
                }
                Switch(
                    checked = autoCheck,
                    onCheckedChange = onAutoCheckChange,
                    colors = SwitchDefaults.colors(checkedTrackColor = Palette.Blue, checkedThumbColor = Color.White),
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** Thẻ "Có bản mới" màu xanh, có nút Cập nhật ngay. */
@Composable
private fun UpdateCard(offer: UpdateOffer, onInstall: (UpdateOffer) -> Unit) {
    val size = offer.sizeText()
    val title = if (size.isEmpty()) "Phiên bản ${offer.versionName()}" else "Phiên bản ${offer.versionName()} · $size"
    Box(
        Modifier
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(Palette.Blue, Palette.Violet))),
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            Text("CÓ BẢN MỚI", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
            Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            if (offer.notes.isNotEmpty()) {
                Text(offer.notes, color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp, maxLines = 3)
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { onInstall(offer) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Palette.Blue),
            ) {
                Text("Cập nhật ngay", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
