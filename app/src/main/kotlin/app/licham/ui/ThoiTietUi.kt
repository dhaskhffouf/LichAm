package app.licham.ui

import android.Manifest
import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.licham.data.DiaDiem
import app.licham.data.ThoiTiet
import app.licham.data.ThoiTietApi
import app.licham.lich.MaThoiTiet
import app.licham.lich.TiengViet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.Instant
import kotlin.math.roundToInt

private val Vang = Color(0xFFFFB627)

@Composable
fun ManThoiTiet(m: AppModel, moViTri: () -> Unit) {
    val tt = m.thoiTiet
    // Mở tab mà dữ liệu cũ hơn 15 phút thì tải lại
    LaunchedEffect(Unit) {
        val cu = tt == null || System.currentTimeMillis() - tt.capNhat > 15 * 60 * 1000L
        if (cu) m.taiThoiTiet()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        val luc = if (tt != null) {
            val g = LocalDateTime.ofInstant(Instant.ofEpochMilli(tt.capNhat), ZoneId.systemDefault())
            "Cập nhật %02d:%02d · tự động mỗi %d phút".format(g.hour, g.minute, m.caiDat.phutCapNhat)
        } else {
            "Chưa có dữ liệu"
        }
        TieuDe(luc, "Thời tiết") { Vien("📍 " + m.viTri.ten, Color.White, Palette.Navy, moViTri) }
        if (tt == null) {
            The {
                Text(if (m.loiMang) "Chưa tải được thời tiết" else "Đang tải thời tiết…", color = Palette.Navy, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                if (m.loiMang) Text("Kiểm tra mạng rồi bấm Làm mới.", color = Palette.Muted, fontSize = 14.sp)
            }
        } else {
            TheChinh(tt)
            TheNhietDo(tt)
            OChiSo(tt)
            TheBaNgay(m, tt)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.Center) {
            Vien(if (m.dangTai) "Đang tải…" else "↻ Làm mới", Color.White, Palette.Blue) { m.taiThoiTiet() }
        }
        if (m.loiMang && tt != null) {
            Text("Không tải được bản mới, đang hiện dữ liệu lần trước", color = Palette.Coral, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun TheChinh(tt: ThoiTiet) {
    val hom = tt.theoNgay.firstOrNull()
    Box(
        Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth()
            .clip(RoundedCornerShape(30.dp)).background(Brush.linearGradient(listOf(Palette.Blue, Palette.Sky))),
    ) {
        Row(Modifier.fillMaxWidth().padding(22.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${tt.nhiet.roundToInt()}°", color = Color.White, fontSize = 76.sp, fontWeight = FontWeight.Bold)
                Text(MaThoiTiet.moTa(tt.ma), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                if (hom != null) Text("Thấp ${hom.thap.roundToInt()}° · Cao ${hom.cao.roundToInt()}°", color = Color.White.copy(alpha = 0.9f), fontSize = 16.sp)
            }
            BieuTuongThoiTiet(tt.ma, tt.banNgay, 120.dp)
        }
    }
}

@Composable
private fun TheNhietDo(tt: ThoiTiet) {
    // Mỗi 2 giờ một điểm, 6 điểm
    val diem = tt.theoGio.filterIndexed { i, _ -> i % 2 == 0 }.take(6)
    if (diem.size < 2) return
    The {
        Text("Nhiệt độ trong ngày", color = Palette.Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        val nhiet = diem.mapIndexed { i, g -> if (i == 0) tt.nhiet.toFloat() else g.nhiet.toFloat() }
        val thap = nhiet.min()
        val cao = nhiet.max()
        val nhan = diem.mapIndexed { i, g -> if (i == 0) "Bây giờ" else "${g.gio.hour}h" }
        Canvas(Modifier.fillMaxWidth().height(170.dp)) {
            val le = 26.dp.toPx()
            val tren = 34.dp.toPx()
            val duoi = size.height - 30.dp.toPx()
            val rong = size.width - 2 * le
            val khoang = if (cao - thap < 1f) 1f else cao - thap
            val xs = diem.indices.map { le + rong * it / (diem.size - 1) }
            val ys = nhiet.map { duoi - (duoi - tren) * (it - thap) / khoang }
            val duong = Path()
            duong.moveTo(xs[0], ys[0])
            for (i in 1 until xs.size) {
                val mx = (xs[i - 1] + xs[i]) / 2f
                duong.cubicTo(mx, ys[i - 1], mx, ys[i], xs[i], ys[i])
            }
            val vung = Path()
            vung.addPath(duong)
            vung.lineTo(xs.last(), size.height - 30.dp.toPx())
            vung.lineTo(xs[0], size.height - 30.dp.toPx())
            vung.close()
            drawPath(vung, Brush.verticalGradient(listOf(Palette.Blue.copy(alpha = 0.25f), Palette.Blue.copy(alpha = 0f))))
            drawPath(duong, Palette.Blue, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            val chuSo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF14213D.toInt(); textSize = 13.sp.toPx(); typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
            }
            val chuNhan = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF6B7690.toInt(); textSize = 12.sp.toPx(); textAlign = Paint.Align.CENTER
            }
            for (i in xs.indices) {
                drawCircle(Color.White, 6.dp.toPx(), Offset(xs[i], ys[i]))
                drawCircle(Palette.Blue, 6.dp.toPx(), Offset(xs[i], ys[i]), style = Stroke(2.5.dp.toPx()))
                drawIntoCanvas { cv ->
                    cv.nativeCanvas.drawText("${nhiet[i].roundToInt()}°", xs[i], ys[i] - 12.dp.toPx(), chuSo)
                    cv.nativeCanvas.drawText(nhan[i], xs[i], size.height - 6.dp.toPx(), chuNhan)
                }
            }
        }
    }
}

@Composable
private fun OChiSo(tt: ThoiTiet) {
    Row(Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Chi("Cảm giác", "${tt.camGiac.roundToInt()}°", Modifier.weight(1f))
        Chi("Độ ẩm", "${tt.doAm}%", Modifier.weight(1f))
        Chi("Gió", "${tt.gio.roundToInt()} km/h", Modifier.weight(1f))
        Chi("Mưa", "${tt.mua}%", Modifier.weight(1f))
    }
}

@Composable
private fun Chi(ten: String, giaTri: String, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(Color.White).padding(vertical = 14.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(ten, color = Palette.Muted, fontSize = 12.sp, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Text(giaTri, color = Palette.Navy, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun TheBaNgay(m: AppModel, tt: ThoiTiet) {
    val ngay = tt.theoNgay.take(3)
    if (ngay.isEmpty()) return
    val thap = ngay.minOf { it.thap }.toFloat()
    val cao = ngay.maxOf { it.cao }.toFloat()
    val khoang = if (cao - thap < 1f) 1f else cao - thap
    The {
        Text("Dự báo 3 ngày", color = Palette.Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        for (d in ngay) {
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (d.ngay == m.homNay) "Hôm nay" else TiengViet.thu(d.ngay), color = Palette.Navy, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(84.dp))
                BieuTuongThoiTiet(d.ma, true, 34.dp)
                Text("${d.thap.roundToInt()}°", color = Palette.Muted, fontSize = 15.sp, modifier = Modifier.width(46.dp), textAlign = TextAlign.End)
                Canvas(Modifier.weight(1f).height(8.dp).padding(horizontal = 8.dp)) {
                    drawRoundRect(Color(0xFFE6EAF3), cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2))
                    val x0 = size.width * ((d.thap.toFloat() - thap) / khoang)
                    val x1 = size.width * ((d.cao.toFloat() - thap) / khoang)
                    val rong = if (x1 - x0 < size.height) size.height else x1 - x0
                    drawRoundRect(
                        Brush.horizontalGradient(listOf(Palette.Blue, Vang), startX = x0, endX = x0 + rong),
                        topLeft = Offset(x0, 0f),
                        size = androidx.compose.ui.geometry.Size(rong, size.height),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2),
                    )
                }
                Text("${d.cao.roundToInt()}°", color = Palette.Navy, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(40.dp), textAlign = TextAlign.End)
            }
        }
    }
}

/** Chọn nơi xem thời tiết: tìm tên thành phố, hoặc tự theo GPS. */
@Composable
fun HopViTri(m: AppModel, onDong: () -> Unit) {
    var tuKhoa by remember { mutableStateOf("") }
    var ketQua by remember { mutableStateOf<List<DiaDiem>>(emptyList()) }
    var trangThai by remember { mutableStateOf("") }
    var dangTim by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val xinQuyen = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { kq ->
        if (kq.values.any { it }) {
            m.datTheoGps(true)
            onDong()
        } else {
            trangThai = "Chưa được cấp quyền vị trí"
        }
    }

    fun tim() {
        if (tuKhoa.isBlank() || dangTim) return
        dangTim = true
        trangThai = ""
        scope.launch {
            try {
                val ds = withContext(Dispatchers.IO) { ThoiTietApi.timDiaDiem(tuKhoa) }
                ketQua = ds
                if (ds.isEmpty()) trangThai = "Không tìm thấy"
            } catch (e: Exception) {
                trangThai = "Không tìm được, kiểm tra mạng"
            }
            dangTim = false
        }
    }

    AlertDialog(
        onDismissRequest = onDong,
        title = { Text("Chọn vị trí", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Vien("📍 Dùng vị trí hiện tại (xã/phường)", Palette.Indicator, Palette.Blue) {
                    xinQuyen.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(tuKhoa, { tuKhoa = it }, label = { Text("Hoặc gõ tên thành phố") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Vien(if (dangTim) "Đang tìm…" else "Tìm", Palette.Blue, Color.White) { tim() }
                if (trangThai.isNotEmpty()) Text(trangThai, color = Palette.Coral, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
                for (d in ketQua) {
                    Column(
                        Modifier.fillMaxWidth().clickable {
                            m.chonDiaDiem(d)
                            onDong()
                        }.padding(vertical = 8.dp),
                    ) {
                        Text(d.ten, color = Palette.Navy, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        if (d.chiTiet.isNotEmpty()) Text(d.chiTiet, color = Palette.Muted, fontSize = 13.sp)
                    }
                }
                if (m.viTri.theoGps) {
                    Spacer(Modifier.height(10.dp))
                    Text("Đang theo vị trí máy. Chọn một thành phố để dừng theo dõi.", color = Palette.Muted, fontSize = 12.sp)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDong) { Text("Đóng", color = Palette.Muted) } },
    )
}
