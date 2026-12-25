package app.licham.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.licham.UpdateOffer
import app.licham.data.Kho
import app.licham.data.ViTri
import kotlinx.coroutines.delay
import app.licham.widget.VeWidget
import app.licham.widget.WidgetAnh

private val XanhLaNen = Color(0xFFDFF6E8)
private val XanhLaChu = Color(0xFF1E8E4E)
private val VangNen = Color(0xFFFFF1D1)
private val VangChu = Color(0xFF8A5A00)
private val XamNen = Color(0xFFEAF0F8)
private val PHUT = listOf(15, 30, 60, 120)

private fun boQuaPin(c: Context): Boolean {
    val pm = c.getSystemService(Context.POWER_SERVICE) as PowerManager
    return pm.isIgnoringBatteryOptimizations(c.packageName)
}

@Composable
fun ManCaiDat(
    m: AppModel,
    versionName: String,
    offer: UpdateOffer?,
    checking: Boolean,
    autoCheck: Boolean,
    onAutoCheckChange: (Boolean) -> Unit,
    onCheckNow: () -> Unit,
    onInstall: (UpdateOffer) -> Unit,
) {
    var trongWidget by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = trongWidget) { trongWidget = false }
    if (trongWidget) {
        ManWidget(m)
        return
    }
    val ctx = LocalContext.current
    val cd = m.caiDat
    val luot = m.luotMo
    val coViTri = remember(luot) { ViTri.coQuyen(ctx) }
    val coBoQuaPin = remember(luot) { boQuaPin(ctx) }
    val xinViTri = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { kq ->
        if (kq.values.any { it }) m.luotMo = m.luotMo + 1
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TieuDe("Phiên bản $versionName", "Cài đặt")

        if (offer != null) {
            TheBanMoi(offer, onInstall)
        } else {
            The {
                Text("Đang dùng bản mới nhất", color = Palette.Navy, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Phiên bản $versionName", color = Palette.Muted, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onCheckNow,
                    enabled = !checking,
                    colors = ButtonDefaults.buttonColors(containerColor = Palette.Blue, contentColor = Color.White),
                ) { Text(if (checking) "Đang kiểm tra…" else "Kiểm tra cập nhật") }
            }
        }

        The {
            NhanNho("THÔNG BÁO")
            Spacer(Modifier.height(6.dp))
            DongCongTac("Mùng 1 và Rằm", "Nhắc 7:30 sáng theo âm lịch", cd.nhacMungMotRam) { m.datCaiDat(cd.copy(nhacMungMotRam = it)) }
            KeNgang()
            DongCongTac("Sự kiện đếm ngược", "Nhắc theo sự kiện bạn thêm", cd.nhacSuKien) { m.datCaiDat(cd.copy(nhacSuKien = it)) }
            KeNgang()
            DongCongTac("Ngày lễ và Tết", null, cd.nhacLe) { m.datCaiDat(cd.copy(nhacLe = it)) }
        }

        The {
            NhanNho("QUYỀN")
            Spacer(Modifier.height(6.dp))
            DongQuyen("Vị trí", "Thời tiết tự động theo xã/phường", coViTri) {
                xinViTri.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
            }
            KeNgang()
            DongQuyen("Chạy nền", "Để widget và nhắc tự cập nhật", coBoQuaPin) {
                try {
                    ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (e: Exception) {
                    ctx.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + ctx.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            }
        }

        The(Modifier.clickable { trongWidget = true }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Widget màn hình chính", color = Palette.Navy, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text("Chọn kiểu, giao diện và thêm ra màn hình", color = Palette.Muted, fontSize = 13.sp)
                }
                Text("›", color = Palette.Muted, fontSize = 28.sp)
            }
        }

        The {
            NhanNho("CẬP NHẬT ỨNG DỤNG")
            Spacer(Modifier.height(6.dp))
            DongCongTac("Tự kiểm tra bản mới", "Khi mở app và sau 3 giờ quay lại", autoCheck, onAutoCheckChange)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DongQuyen(ten: String, moTa: String, da: Boolean, bam: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { if (!da) bam() }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(ten, color = Palette.Navy, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(moTa, color = Palette.Muted, fontSize = 13.sp)
        }
        if (da) Vien("Đã cấp", XanhLaNen, XanhLaChu) else Vien("Cần cấp", VangNen, VangChu, bam)
    }
}

/** Thẻ "Có bản mới" màu xanh, có nút Cập nhật ngay. */
@Composable
private fun TheBanMoi(offer: UpdateOffer, onInstall: (UpdateOffer) -> Unit) {
    val size = offer.sizeText()
    val title = if (size.isEmpty()) "Phiên bản ${offer.versionName()}" else "Phiên bản ${offer.versionName()} · $size"
    Box(
        Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth().clip(RoundedCornerShape(26.dp))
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
            ) { Text("Cập nhật ngay", fontWeight = FontWeight.SemiBold) }
        }
    }
}

// ------------------------------------------------------------------ widget

@Composable
private fun ManWidget(m: AppModel) {
    val ctx = LocalContext.current
    val cd = m.caiDat
    var loai by rememberSaveable { mutableIntStateOf(VeWidget.TO_LICH) }
    var thongBao by remember { mutableStateOf("") }
    val mac = VeWidget.kichThuocMacDinh(loai)
    val coNut = loai == VeWidget.THOI_TIET || loai == VeWidget.DONG_HO || loai == VeWidget.TO_LICH || loai == VeWidget.THANG
    val laDongHo = loai == VeWidget.DONG_HO
    var luotBam by remember { mutableStateOf(0L) }
    var huongDan by remember { mutableStateOf(false) }

    // Ảnh xem trước vẽ bằng đúng bộ vẽ của widget thật
    val anh = remember(
        loai, cd.widgetKieu, cd.widgetThoiTiet, cd.widgetGioHD, cd.dongHoDam, cd.dongHoCo, cd.kinhTrongSuot,
        m.gioNay.minute, m.gioNay.hour, m.thoiTiet, m.suKien,
    ) {
        val d = WidgetAnh.duLieu(ctx, true)
        WidgetAnh.bitmap(ctx, loai, mac[0], mac[1], d, cd.widgetKieu, cd.kinhTrongSuot).asImageBitmap()
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TieuDe("Cài đặt › Widget", "Widget")
        The {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFFF2C6C6), Color(0xFFC9B8E8), Color(0xFF9FC4F2))))
                    .padding(14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.fillMaxWidth(if (mac[0] < 200f) 0.5f else 1f).aspectRatio(mac[0] / mac[1])) {
                    Image(
                        bitmap = anh, contentDescription = "Xem trước widget",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds,
                    )
                    if (coNut) {
                        // Giống nút ↻ thật trên widget: góc trên bên phải
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(top = 7.dp, end = 9.dp).size(30.dp)
                                .clip(CircleShape).background(Color(0x26808080)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("↻", color = if (cd.widgetKieu == 1 || cd.widgetKieu == 2) Color.White else Palette.Navy, fontSize = 17.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 0..6) {
                    Vien(VeWidget.ten(i), if (i == loai) Palette.Blue else XamNen, if (i == loai) Color.White else Palette.Navy) { loai = i }
                }
            }
        }
        Text(
            "Giao diện", color = Palette.Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 24.dp, top = 8.dp, bottom = 2.dp),
        )
        ChonNgang(listOf("Sáng", "Tối", "Theo nền"), cd.widgetKieu) { m.datCaiDat(cd.copy(widgetKieu = it)) }
        Text(
            "Độ trong kính (Liquid Glass)", color = Palette.Navy, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 24.dp, top = 10.dp, bottom = 2.dp),
        )
        ThanhTruot(cd.kinhTrongSuot, "Mờ đục", "Trong suốt") { m.datCaiDat(cd.copy(kinhTrongSuot = it)) }
        if (laDongHo) {
            Text(
                "Độ đậm số đồng hồ", color = Palette.Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 24.dp, top = 12.dp, bottom = 2.dp),
            )
            ChonNgang(listOf("Nhạt", "Vừa", "Đậm"), cd.dongHoDam) { m.datCaiDat(cd.copy(dongHoDam = it)) }
            Text(
                "Kích thước số đồng hồ", color = Palette.Navy, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 24.dp, top = 8.dp, bottom = 2.dp),
            )
            ChonNgang(listOf("Nhỏ", "Vừa", "Lớn"), cd.dongHoCo) { m.datCaiDat(cd.copy(dongHoCo = it)) }
        }
        The {
            DongCongTac("Hiện thời tiết", null, cd.widgetThoiTiet) { m.datCaiDat(cd.copy(widgetThoiTiet = it)) }
            KeNgang()
            DongCongTac("Hiện giờ hoàng đạo", null, cd.widgetGioHD) { m.datCaiDat(cd.copy(widgetGioHD = it)) }
            KeNgang()
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Cập nhật mỗi", color = Palette.Navy, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                val idx = PHUT.indexOf(cd.phutCapNhat).let { if (it < 0) 1 else it }
                Row(
                    Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFF3EFE4)).padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("−", color = Palette.Blue, fontSize = 26.sp, modifier = Modifier.clickable { if (idx > 0) m.datCaiDat(cd.copy(phutCapNhat = PHUT[idx - 1])) }.padding(horizontal = 12.dp, vertical = 4.dp))
                    Text("${PHUT[idx]} phút", color = Palette.Navy, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("+", color = Palette.Blue, fontSize = 26.sp, modifier = Modifier.clickable { if (idx < PHUT.size - 1) m.datCaiDat(cd.copy(phutCapNhat = PHUT[idx + 1])) }.padding(horizontal = 12.dp, vertical = 4.dp))
                }
            }
        }
        NutLon("Thêm widget ra màn hình chính") {
            val bam = System.currentTimeMillis()
            luotBam = bam
            huongDan = false
            thongBao = if (m.ghimWidget(loai)) "Hãy xác nhận trên hộp thoại của hệ thống" else ""
            if (thongBao.isEmpty()) huongDan = true
        }
        // Hệ thống chỉ báo lại khi người dùng đã xác nhận. Sau 3 giây chưa thấy thì hiện hướng dẫn làm tay
        LaunchedEffect(luotBam) {
            if (luotBam > 0L) {
                delay(3000)
                if (Kho.docGhimLuc(ctx) < luotBam) huongDan = true
            }
        }
        if (thongBao.isNotEmpty() && !huongDan) {
            Text(thongBao, color = Palette.Muted, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp))
        }
        if (huongDan) {
            The {
                Text("Chưa thấy hộp thoại thêm widget?", color = Palette.Navy, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Cách 1: nhấn giữ chỗ trống trên màn hình chính, chọn Widget, tìm Lịch Âm rồi kéo ra.",
                    color = Palette.Muted, fontSize = 14.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Cách 2: một số máy chặn thêm nhanh. Mở Quyền của ứng dụng, bật \"Lối tắt trên màn hình chính\" (hoặc \"Hiển thị trên màn hình chính\"), rồi bấm lại nút trên.",
                    color = Palette.Muted, fontSize = 14.sp,
                )
                Spacer(Modifier.height(10.dp))
                Vien("Mở quyền của ứng dụng", Palette.Indicator, Palette.Blue) {
                    ctx.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + ctx.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            }
        }
        Text(
            "Android có thể giãn chu kỳ cập nhật khi máy tiết kiệm pin.",
            color = Palette.Muted, fontSize = 12.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 10.dp),
        )
        Spacer(Modifier.height(16.dp))
    }
}
