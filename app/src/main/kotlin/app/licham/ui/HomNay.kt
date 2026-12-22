package app.licham.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.licham.data.ThoiTiet
import app.licham.lich.AmLich
import app.licham.lich.GioLogic
import app.licham.lich.MaThoiTiet
import app.licham.lich.SapToi
import app.licham.lich.TiengViet
import kotlin.math.roundToInt

private val Vang = Color(0xFFFFB627)
private val VangNen = Color(0xFFFFF1D1)
private val VangChu = Color(0xFF8A5A00)
private val SanHoNen = Color(0xFFFDE4E0)
private val SanHoChu = Color(0xFFC0392B)
private val XamNen = Color(0xFFEAF0F8)

@Composable
fun ManHomNay(m: AppModel, moViTri: () -> Unit) {
    val hom = m.homNay
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TieuDe("${TiengViet.thu(hom)} · ${TiengViet.ngayDayDu(hom)}", "Hôm nay") {
            Vien("📍 " + m.viTri.ten, Color.White, Palette.Navy, moViTri)
        }
        TheAmLich(m)
        TheGioHoangDao(m)
        TheThoiTietNho(m.thoiTiet)
        TheSapToi(m)
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun TheAmLich(m: AppModel) {
    val tt = AmLich.thongTin(m.homNay)
    val tiet = AmLich.tietKhiHomNay(m.homNay)
    Box(
        Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(Palette.Blue, Palette.Sky))),
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(116.dp), contentAlignment = Alignment.Center) {
                val tuoi = tt.am.ngay / 30f
                Canvas(Modifier.fillMaxSize()) {
                    val day = 9.dp.toPx()
                    val canh = size.minDimension - day
                    val goc = Offset(day / 2, day / 2)
                    drawArc(Color.White.copy(alpha = 0.3f), 0f, 360f, false, goc, Size(canh, canh), style = Stroke(day))
                    drawArc(Color.White, -90f, 360f * tuoi, false, goc, Size(canh, canh), style = Stroke(day, cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tt.am.ngay.toString(), color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                    Text("tháng ${tt.am.thang}${if (tt.am.nhuan) "N" else ""} ÂL", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text("ÂM LỊCH", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
                Text("Ngày ${tt.canChiNgay()}", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Tháng ${tt.canChiThang()}", color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp)
                Text("Năm ${tt.canChiNam()}", color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                if (tt.hoangDao) {
                    Vien("Hoàng đạo · ${tt.sao}", Vang, Palette.Navy)
                } else {
                    Vien("Hắc đạo · ${tt.sao}", Color.White.copy(alpha = 0.3f), Color.White)
                }
                if (tiet != null) {
                    Spacer(Modifier.height(6.dp))
                    Vien("Tiết $tiet", Color.White.copy(alpha = 0.3f), Color.White)
                }
            }
        }
    }
}

@Composable
private fun TheGioHoangDao(m: AppModel) {
    val tt = AmLich.thongTin(m.homNay)
    val gio = m.gioNay.toLocalTime()
    val tot = BooleanArray(12)
    for (g in tt.gioHoangDao) tot[g.chi] = true
    val kim = GioLogic.viTriTrenDai(gio).toFloat() / 12f
    val kq = GioLogic.ketTiep(tt.gioHoangDao, gio)
    The {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Giờ hoàng đạo", color = Palette.Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("Bây giờ %02d:%02d".format(gio.hour, gio.minute), color = Palette.Muted, fontSize = 13.sp)
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth()) {
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 0 until 12) {
                        Box(
                            Modifier.weight(1f).height(22.dp).clip(RoundedCornerShape(7.dp))
                                .background(if (tot[i]) Vang else XamNen),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 0 until 12) {
                        Text(AmLich.CHI[i], modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = Palette.Muted, fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
            // Kim chỉ giờ hiện tại
            Canvas(Modifier.fillMaxWidth().height(26.dp)) {
                val x = size.width * kim
                drawLine(Palette.Navy, Offset(x, -2.dp.toPx()), Offset(x, 26.dp.toPx()), strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
            }
        }
        Spacer(Modifier.height(10.dp))
        val chu = if (kq == null) {
            "Hôm nay không còn giờ hoàng đạo nào nữa"
        } else if (kq.dangTrong) {
            "Đang giờ ${kq.gio.tenChi()} (${kq.gio.tuGio}–${kq.gio.denGio}h) · còn ${GioLogic.chuPhut(kq.phut)}"
        } else {
            "Kế tiếp: giờ ${kq.gio.tenChi()} (${kq.gio.tuGio}–${kq.gio.denGio}h) · sau ${GioLogic.chuPhut(kq.phut)}"
        }
        Text(chu, color = Palette.Navy, fontSize = 15.sp)
    }
}

@Composable
private fun TheThoiTietNho(tt: ThoiTiet?) {
    The {
        if (tt == null) {
            Text("Đang chờ dữ liệu thời tiết…", color = Palette.Muted, fontSize = 15.sp)
            return@The
        }
        val hom = tt.theoNgay.firstOrNull()
        Row(verticalAlignment = Alignment.CenterVertically) {
            BieuTuongThoiTiet(tt.ma, tt.banNgay, 72.dp)
            Spacer(Modifier.width(10.dp))
            Text("${tt.nhiet.roundToInt()}°", color = Palette.Navy, fontSize = 52.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(MaThoiTiet.moTa(tt.ma), color = Palette.Navy, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                val khoang = if (hom != null) "${hom.thap.roundToInt()}°–${hom.cao.roundToInt()}° · " else ""
                Text("${khoang}Mưa ${tt.mua}%", color = Palette.Muted, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun TheSapToi(m: AppModel) {
    val ds = SapToi.tao(m.suKien, true, m.homNay, 14).take(4)
    The {
        Text("Sắp tới", color = Palette.Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (ds.isEmpty()) {
            Text("Chưa có mốc nào trong 2 tuần tới", color = Palette.Muted, fontSize = 15.sp)
        }
        for (d in ds) {
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                val homNay = d.conNgay == 0
                val nen = if (homNay) VangNen else if (d.suKienRieng) SanHoNen else XamNen
                val mau = if (homNay) VangChu else if (d.suKienRieng) SanHoChu else Palette.Navy
                Box(Modifier.width(86.dp)) {
                    Vien(if (homNay) "Hôm nay" else "${d.ngay.dayOfMonth}/${d.ngay.monthValue}", nen, mau)
                }
                Text(d.ten, color = Palette.Navy, fontSize = 16.sp, modifier = Modifier.weight(1f))
            }
        }
    }
}
