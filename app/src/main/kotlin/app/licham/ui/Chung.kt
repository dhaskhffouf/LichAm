package app.licham.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.licham.lich.MaThoiTiet
import app.licham.widget.VeThoiTiet

/** Tiêu đề màn hình: dòng nhỏ phía trên, tên lớn, và một ô tùy chọn bên phải (ví dụ tên địa điểm). */
@Composable
fun TieuDe(dongNho: String, ten: String, phai: (@Composable () -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(start = 24.dp, end = 20.dp, top = 20.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f)) {
            Text(dongNho, color = Palette.Muted, fontSize = 14.sp, maxLines = 1)
            Text(ten, color = Palette.Navy, fontSize = if (ten.length > 11) 27.sp else 32.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
        }
        if (phai != null) phai()
    }
}

@Composable
fun The(modifier: Modifier = Modifier, noiDung: @Composable () -> Unit) {
    Card(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) { noiDung() }
    }
}

/** Nền gradient hồng-xanh dương-xanh lá nhạt của Mẫu F, phủ kín màn hình. Dùng cho "Hôm nay" và "Lịch". */
@Composable
fun NenKinhF(noiDung: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Palette.NenF), content = noiDung)
}

/** Thẻ kính mờ (Liquid Glass) của Mẫu F: nền trắng trong suốt trên nền gradient, không phải thẻ trắng đục như [The]. */
@Composable
fun TheKinh(modifier: Modifier = Modifier, bo: Dp = 26.dp, nen: Color = Palette.Kinh, noiDung: @Composable () -> Unit) {
    Box(
        modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth()
            .clip(RoundedCornerShape(bo)).background(nen),
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) { noiDung() }
    }
}

@Composable
fun NhanNho(chu: String) {
    Text(chu, color = Palette.Muted, fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
}

/** Viên thuốc nhỏ: nền màu, chữ màu. Bấm được nếu truyền onClick. */
@Composable
fun Vien(chu: String, nen: Color, mau: Color, onClick: (() -> Unit)? = null) {
    var m = Modifier.widthIn(max = 230.dp).clip(RoundedCornerShape(50)).background(nen)
    if (onClick != null) m = m.clickable { onClick() }
    Box(m.padding(horizontal = 14.dp, vertical = 7.dp)) {
        Text(chu, color = mau, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Hai hay ba lựa chọn nằm ngang, ô được chọn nổi lên màu trắng. */
@Composable
fun ChonNgang(cac: List<String>, chon: Int, doi: (Int) -> Unit) {
    Row(
        Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)).background(Color(0xFFEFEBE0)).padding(5.dp),
    ) {
        cac.forEachIndexed { i, ten ->
            val duoc = i == chon
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                    .background(if (duoc) Color.White else Color.Transparent)
                    .clickable { doi(i) }.padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(ten, color = if (duoc) Palette.Navy else Palette.Muted, fontSize = 16.sp, fontWeight = if (duoc) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    }
}

@Composable
fun CongTac(bat: Boolean, doi: (Boolean) -> Unit) {
    Switch(
        checked = bat,
        onCheckedChange = doi,
        colors = SwitchDefaults.colors(checkedTrackColor = Palette.Blue, checkedThumbColor = Color.White),
    )
}

/** Một dòng cài đặt: tên, mô tả nhỏ và công tắc. */
@Composable
fun DongCongTac(ten: String, moTa: String?, bat: Boolean, doi: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(ten, color = Palette.Navy, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            if (moTa != null) Text(moTa, color = Palette.Muted, fontSize = 13.sp)
        }
        CongTac(bat, doi)
    }
}

@Composable
fun KeNgang() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.Line))
}

/** Thanh trượt liên tục 0f..1f, có nhãn hai đầu (ví dụ "Mờ đục" … "Trong suốt"). */
@Composable
fun ThanhTruot(gia: Float, nhanTrai: String, nhanPhai: String, doi: (Float) -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth()) {
        Slider(
            value = gia,
            onValueChange = doi,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(thumbColor = Palette.Blue, activeTrackColor = Palette.Blue),
        )
        Row(Modifier.fillMaxWidth().padding(horizontal = 2.dp)) {
            Text(nhanTrai, color = Palette.Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text(nhanPhai, color = Palette.Muted, fontSize = 12.sp)
        }
    }
}

@Composable
fun NutLon(chu: String, onClick: () -> Unit) {
    Box(
        Modifier.padding(horizontal = 16.dp, vertical = 10.dp).fillMaxWidth()
            .clip(RoundedCornerShape(50)).background(Palette.Blue).clickable { onClick() }.padding(vertical = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(chu, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Biểu tượng thời tiết dùng chung với widget. */
@Composable
fun BieuTuongThoiTiet(ma: Int, banNgay: Boolean, kichThuoc: Dp) {
    Canvas(Modifier.size(kichThuoc)) {
        val canh = this.size.width
        drawIntoCanvas { cv ->
            VeThoiTiet.ve(cv.nativeCanvas, MaThoiTiet.loai(ma), banNgay, canh / 2f, canh / 2f, canh)
        }
    }
}
