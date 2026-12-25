package app.licham.ui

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.licham.lich.AmLich
import app.licham.lich.LuoiThang
import app.licham.lich.SapToi
import app.licham.lich.SuKien
import app.licham.lich.SuKienLogic
import app.licham.lich.TiengViet
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

private val Vang = Color(0xFFFFB627)
private val SanHoNen = Color(0xFFFDE4E0)
private val SanHoChu = Color(0xFFC0392B)
private val XamNen = Color(0xFFEAF0F8)
private val VangNen = Color(0xFFFFF1D1)
private val VangChu = Color(0xFF8A5A00)

@Composable
fun ManLich(m: AppModel) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var thang by remember { mutableStateOf(YearMonth.from(m.homNay)) }
    var chon by remember { mutableStateOf(m.homNay) }
    var doiNgay by remember { mutableStateOf(false) }
    var them by remember { mutableStateOf(false) }

    NenKinhF {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            if (tab == 0) {
                val a1 = AmLich.sangAm(thang.atDay(1))
                val a2 = AmLich.sangAm(thang.atEndOfMonth())
                val thangAm = if (a1.thang == a2.thang) "Tháng ${a1.thang}" else "Tháng ${a1.thang}–${a2.thang}"
                val nam = AmLich.thongTin(thang.atDay(15)).canChiNam()
                TieuDe("$thangAm ÂL · năm $nam", "Tháng ${thang.monthValue} · ${thang.year}") {
                    Vien("⇄ Đổi ngày", Palette.Kinh, Palette.Navy) { doiNgay = true }
                }
            } else {
                TieuDe("Tự nhắc theo ngày âm mỗi năm", "Sự kiện")
            }
            ChonNgang(listOf("Tháng", "Sự kiện"), tab) { tab = it }
            if (tab == 0) {
                LichThang(m, thang, chon, { thang = it }, { chon = it })
            } else {
                DanhSachSuKien(m) { them = true }
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    if (doiNgay) {
        HopDoiNgay(onDong = { doiNgay = false }, onDen = { d ->
            chon = d
            thang = YearMonth.from(d)
            doiNgay = false
        })
    }
    if (them) {
        HopThemSuKien(onDong = { them = false }, onLuu = { s ->
            m.themSuKien(s)
            them = false
        })
    }
}

@Composable
private fun LichThang(m: AppModel, thang: YearMonth, chon: LocalDate, doiThang: (YearMonth) -> Unit, doiChon: (LocalDate) -> Unit) {
    val luoi = remember(thang) { LuoiThang.tao(thang) }
    val suKien = m.suKien
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Vien("‹ Trước", Palette.Kinh, Palette.Navy) { doiThang(thang.minusMonths(1)) }
        Vien("Hôm nay", Palette.HoangDaoNen, Palette.KinhHong) {
            doiThang(YearMonth.from(m.homNay))
            doiChon(m.homNay)
        }
        Vien("Sau ›", Palette.Kinh, Palette.Navy) { doiThang(thang.plusMonths(1)) }
    }
    TheKinh {
        Row(Modifier.fillMaxWidth()) {
            for (w in DayOfWeek.values()) {
                Text(
                    TiengViet.thuNgan(w), modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold, color = if (w == DayOfWeek.SUNDAY) Palette.Coral else Palette.Muted,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        for (hang in 0 until luoi.size / 7) {
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                for (cot in 0 until 7) {
                    val o = luoi[hang * 7 + cot]
                    val riengDot = suKien.any { SuKienLogic.xayRaVao(it, o.ngay) }
                    val leDot = SapToi.leTrongNgay(o.ngay).isNotEmpty()
                    OLich(Modifier.weight(1f), o, o.ngay == chon, o.ngay == m.homNay, riengDot, leDot) {
                        doiChon(o.ngay)
                        if (!o.trongThang) doiThang(YearMonth.from(o.ngay))
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("○ Mùng 1", color = Palette.Muted, fontSize = 12.sp)
            Text("● Rằm", color = Vang, fontSize = 12.sp)
            Text("● Lễ", color = Vang, fontSize = 12.sp)
            Text("● Sự kiện của bạn", color = Palette.Coral, fontSize = 12.sp)
        }
    }
    ChiTietNgay(m, chon, doiChon, doiThang)
}

@Composable
private fun OLich(modifier: Modifier, o: LuoiThang.O, chon: Boolean, homNay: Boolean, rieng: Boolean, le: Boolean, bam: () -> Unit) {
    val cn = o.ngay.dayOfWeek == DayOfWeek.SUNDAY
    val mo = if (o.trongThang) 1f else 0.4f
    val chuDuong = if (chon) Color.White else if (cn) Palette.Coral.copy(alpha = mo) else Palette.Navy.copy(alpha = mo)
    val chuAm = if (chon) Color.White.copy(alpha = 0.9f) else if (o.ram) SanHoChu else Palette.Muted.copy(alpha = mo)
    val nenGradChon = Brush.linearGradient(listOf(Color(0xFFFF9A8B), Color(0xFFA391E8)))
    Box(
        modifier.height(56.dp).padding(horizontal = 2.dp).clip(RoundedCornerShape(16.dp))
            .then(
                if (chon) Modifier.background(nenGradChon)
                else if (homNay) Modifier.background(Palette.HomNayNen)
                else Modifier.background(Color.Transparent),
            )
            .clickable { bam() },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(o.ngay.dayOfMonth.toString(), color = chuDuong, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(
                (if (o.mung1) "○ " else if (o.ram) "● " else "") + o.nhanAm,
                color = chuAm, fontSize = 11.sp, maxLines = 1,
                fontWeight = if (o.ram || o.mung1) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
        if (rieng || le) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 8.dp).size(6.dp)
                    .clip(CircleShape).background(if (rieng) Palette.Coral else Vang),
            )
        }
    }
}

@Composable
private fun ChiTietNgay(m: AppModel, ngay: LocalDate, doiChon: (LocalDate) -> Unit, doiThang: (YearMonth) -> Unit) {
    val tt = AmLich.thongTin(ngay)
    val le = SapToi.leTrongNgay(ngay)
    val riengHomNay = m.suKien.filter { SuKienLogic.xayRaVao(it, ngay) }
    TheKinh {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("${TiengViet.thu(ngay)}, ${TiengViet.ngayDayDu(ngay)}", color = Palette.Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (ngay != m.homNay) {
                Text(
                    "Hôm nay", color = Palette.Blue, fontSize = 14.sp,
                    modifier = Modifier.clickable { doiChon(m.homNay); doiThang(YearMonth.from(m.homNay)) },
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "${tt.am.ngay} ${TiengViet.thangAm(tt.am)} âm lịch · ngày ${tt.canChiNgay()}",
            color = Palette.Muted, fontSize = 15.sp,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (tt.hoangDao) Vien("Hoàng đạo · ${tt.sao}", Palette.HoangDaoNen, Palette.HoangDaoChu) else Vien("Hắc đạo · ${tt.sao}", Palette.KinhNhat, Palette.Navy)
            val tiet = AmLich.tietKhiHomNay(ngay)
            if (tiet != null) Vien("Tiết $tiet", Palette.KinhNhat, Palette.Navy)
        }
        for (ten in le) {
            Spacer(Modifier.height(6.dp))
            Vien(ten, VangNen, VangChu)
        }
        for (s in riengHomNay) {
            Spacer(Modifier.height(6.dp))
            Vien(s.ten, SanHoNen, SanHoChu)
        }
        Spacer(Modifier.height(10.dp))
        val gio = tt.gioHoangDao.joinToString(", ") { "${it.tenChi()} (${it.tuGio}–${it.denGio}h)" }
        Text("Giờ hoàng đạo: $gio", color = Palette.Muted, fontSize = 13.sp)
    }
}

// --------------------------------------------------------------- sự kiện

private val NhacTruocChon = listOf(0, 1, 3, 7)

@Composable
private fun DanhSachSuKien(m: AppModel, them: () -> Unit) {
    val hom = m.homNay
    val dong = m.suKien.mapNotNull { s ->
        val d = SuKienLogic.lanXuatHien(s, hom)
        if (d == null) null else Pair(s, d)
    }.sortedBy { it.second }
    TheKinh {
        if (dong.isEmpty()) {
            Text("Chưa có sự kiện nào", color = Palette.Navy, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text("Thêm giỗ, sinh nhật, ngày kỷ niệm. App sẽ tự nhắc theo ngày âm hoặc dương mỗi năm.", color = Palette.Muted, fontSize = 14.sp)
        }
        dong.forEachIndexed { i, (s, d) ->
            if (i > 0) {
                Spacer(Modifier.height(10.dp))
                KeNgang()
                Spacer(Modifier.height(10.dp))
            }
            val con = java.time.temporal.ChronoUnit.DAYS.between(hom, d).toInt()
            Row(verticalAlignment = Alignment.Top) {
                Column(
                    Modifier.width(60.dp).clip(RoundedCornerShape(16.dp)).background(SanHoNen).padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(d.dayOfMonth.toString(), color = SanHoChu, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Th${d.monthValue}", color = SanHoChu, fontSize = 13.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.ten, color = Palette.Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    val goc = if (s.am) "Âm lịch ${s.ngay}/${s.thang} · ${d.dayOfMonth}/${d.monthValue}/${d.year}" else TiengViet.ngayDayDu(d)
                    Text(goc, color = Palette.Muted, fontSize = 14.sp)
                    if (s.ghiChu.isNotEmpty()) Text(s.ghiChu, color = Palette.Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (s.nhacTruoc > 0) Vien("Nhắc trước ${s.nhacTruoc} ngày", XamNen, Palette.Navy)
                        Vien(if (con == 0) "Hôm nay" else "Còn $con ngày", if (con <= 3) SanHoNen else XamNen, if (con <= 3) SanHoChu else Palette.Navy)
                    }
                    Text(
                        "Xóa", color = Palette.Muted, fontSize = 13.sp,
                        modifier = Modifier.padding(top = 6.dp).clickable { m.xoaSuKien(s.id) },
                    )
                }
            }
        }
    }
    TheKinh {
        Text("Lễ Tết sắp tới", color = Palette.Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        for (le in SapToi.leLonSapToi(hom, 4)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(76.dp)) { Vien("${le.ngay.dayOfMonth}/${le.ngay.monthValue}", XamNen, Palette.Navy) }
                Text(le.ten, color = Palette.Navy, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Text(if (le.conNgay == 0) "Hôm nay" else "${le.conNgay} ngày", color = Palette.Muted, fontSize = 14.sp)
            }
        }
    }
    NutLon("＋ Thêm sự kiện", them)
}

@Composable
private fun HopThemSuKien(onDong: () -> Unit, onLuu: (SuKien) -> Unit) {
    var ten by remember { mutableStateOf("") }
    var ghiChu by remember { mutableStateOf("") }
    var am by remember { mutableStateOf(true) }
    var ngay by remember { mutableStateOf("") }
    var thang by remember { mutableStateOf("") }
    var moiNam by remember { mutableStateOf(true) }
    var nam by remember { mutableStateOf("") }
    var truoc by remember { mutableIntStateOf(1) }
    var loi by remember { mutableStateOf<String?>(null) }

    fun luu() {
        val n = ngay.toIntOrNull()
        val t = thang.toIntOrNull()
        val y = if (moiNam) 0 else (nam.toIntOrNull() ?: -1)
        if (ten.isBlank()) { loi = "Nhập tên sự kiện"; return }
        if (n == null || t == null || t !in 1..12 || n !in 1..(if (am) 30 else 31)) { loi = "Ngày hoặc tháng chưa đúng"; return }
        if (!am) {
            try { LocalDate.of(2024, t, n) } catch (e: Exception) { loi = "Ngày dương này không có"; return }
        }
        if (!moiNam && y !in 1900..2100) { loi = "Năm chưa đúng (1900–2100)"; return }
        onLuu(SuKien(System.currentTimeMillis().toString(), ten.trim(), ghiChu.trim(), am, n, t, y, false, truoc, 450))
    }

    AlertDialog(
        onDismissRequest = onDong,
        title = { Text("Thêm sự kiện", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(ten, { ten = it }, label = { Text("Tên (ví dụ: Giỗ ông nội)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(ghiChu, { ghiChu = it }, label = { Text("Ghi chú (không bắt buộc)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                ChonNgangNho(listOf("Âm lịch", "Dương lịch"), if (am) 0 else 1) { am = it == 0 }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(ngay, { ngay = it.filter(Char::isDigit).take(2) }, label = { Text("Ngày") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(thang, { thang = it.filter(Char::isDigit).take(2) }, label = { Text("Tháng") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(4.dp))
                DongCongTac("Lặp lại mỗi năm", null, moiNam) { moiNam = it }
                if (!moiNam) {
                    OutlinedTextField(nam, { nam = it.filter(Char::isDigit).take(4) }, label = { Text("Năm") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(8.dp))
                Text("Nhắc trước", color = Palette.Muted, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (k in NhacTruocChon) {
                        Vien(if (k == 0) "Đúng ngày" else "$k ngày", if (truoc == k) Palette.Blue else XamNen, if (truoc == k) Color.White else Palette.Navy) { truoc = k }
                    }
                }
                Text("Nhắc lúc 7:30 sáng", color = Palette.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                if (loi != null) Text(loi ?: "", color = Palette.Coral, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
            }
        },
        confirmButton = { TextButton(onClick = { luu() }) { Text("Lưu", color = Palette.Blue, fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onClick = onDong) { Text("Hủy", color = Palette.Muted) } },
    )
}

@Composable
private fun ChonNgangNho(cac: List<String>, chon: Int, doi: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFFEFEBE0)).padding(4.dp)) {
        cac.forEachIndexed { i, ten ->
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(11.dp)).background(if (i == chon) Color.White else Color.Transparent)
                    .clickable { doi(i) }.padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) { Text(ten, color = if (i == chon) Palette.Navy else Palette.Muted, fontWeight = if (i == chon) FontWeight.SemiBold else FontWeight.Normal) }
        }
    }
}

// ------------------------------------------------------------ đổi ngày

@Composable
private fun HopDoiNgay(onDong: () -> Unit, onDen: (LocalDate) -> Unit) {
    val hom = LocalDate.now()
    var cheDo by remember { mutableIntStateOf(0) } // 0 dương → âm, 1 âm → dương
    var ngay by remember { mutableStateOf(hom.dayOfMonth.toString()) }
    var thang by remember { mutableStateOf(hom.monthValue.toString()) }
    var nam by remember { mutableStateOf(hom.year.toString()) }
    var nhuan by remember { mutableStateOf(false) }

    val n = ngay.toIntOrNull()
    val t = thang.toIntOrNull()
    val y = nam.toIntOrNull()
    var ketQua = "Nhập ngày tháng năm"
    var duongKq: LocalDate? = null
    if (n != null && t != null && y != null && y in 1900..2100) {
        if (cheDo == 0) {
            val d = try { LocalDate.of(y, t, n) } catch (e: Exception) { null }
            if (d == null) {
                ketQua = "Ngày dương không có"
            } else {
                val a = AmLich.sangAm(d)
                ketQua = "Âm lịch: ${a.ngay} ${TiengViet.thangAm(a)} năm ${AmLich.thongTin(d).canChiNam()}"
                duongKq = d
            }
        } else {
            val d = try { AmLich.sangDuong(n, t, y, nhuan) } catch (e: Exception) { null }
            if (d == null) {
                ketQua = "Ngày âm này không có"
            } else {
                ketQua = "Dương lịch: ${TiengViet.thu(d)}, ${TiengViet.ngayDayDu(d)}"
                duongKq = d
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDong,
        title = { Text("Đổi ngày", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                ChonNgangNho(listOf("Dương → Âm", "Âm → Dương"), cheDo) { cheDo = it }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(ngay, { ngay = it.filter(Char::isDigit).take(2) }, label = { Text("Ngày") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(thang, { thang = it.filter(Char::isDigit).take(2) }, label = { Text("Tháng") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(nam, { nam = it.filter(Char::isDigit).take(4) }, label = { Text("Năm") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1.3f))
                }
                if (cheDo == 1) DongCongTac("Tháng nhuận", null, nhuan) { nhuan = it }
                Spacer(Modifier.height(10.dp))
                Text(ketQua, color = Palette.Navy, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
        },
        confirmButton = {
            TextButton(onClick = { val d = duongKq; if (d != null) onDen(d) }, enabled = duongKq != null) {
                Text("Xem trên lịch", color = Palette.Blue, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDong) { Text("Đóng", color = Palette.Muted) } },
    )
}
