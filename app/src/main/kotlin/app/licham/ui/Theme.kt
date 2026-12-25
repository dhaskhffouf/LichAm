package app.licham.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Bảng màu "Nắng và Trăng": nền kem, chữ xanh navy, xanh trời, vàng nắng, san hô. */
object Palette {
    val Cream = Color(0xFFFAF7F0)
    val Navy = Color(0xFF14213D)
    val Blue = Color(0xFF3E9BFF)
    val Sky = Color(0xFF8FD6FF)
    val Violet = Color(0xFF7B6CF0)
    val Gold = Color(0xFFFFB627)
    val Coral = Color(0xFFF26B5B)
    val Muted = Color(0xFF6B7690)
    val Line = Color(0xFFE6EAF3)
    val Indicator = Color(0xFFE3F0FF)

    // Mẫu F "Liquid Glass + Tờ lịch bóc": nền gradient hồng-xanh-lá nhạt, thẻ kính mờ (trắng trong suốt).
    val GradHong = Color(0xFFFDE2E4)
    val GradXanhDuong = Color(0xFFCDEEFD)
    val GradXanhLa = Color(0xFFD7F3E3)
    val NenF = Brush.linearGradient(listOf(GradHong, GradXanhDuong, GradXanhLa))
    val Kinh = Color(0x8CFFFFFF)       // thẻ kính mờ chính (~55% trắng)
    val KinhNhat = Color(0x66FFFFFF)   // thẻ kính mờ nhẹ hơn (~40% trắng), dùng lồng trong thẻ kính chính
    val KinhHong = Color(0xFFD6336C)   // hồng nhấn (tab đang chọn, điểm nhấn)
    val HoangDaoNen = Color(0x3826A96E) // nhãn "Hoàng đạo" (xanh lá nhạt trong suốt)
    val HoangDaoChu = Color(0xFF1F7A4D)
    val HomNayNen = Color(0x33FF6A88)  // tô nhẹ ô "hôm nay" trong lưới tháng (hồng san hô trong suốt)
}

private val Scheme = lightColorScheme(
    primary = Palette.Blue,
    onPrimary = Color.White,
    background = Palette.Cream,
    onBackground = Palette.Navy,
    surface = Color.White,
    onSurface = Palette.Navy,
    outline = Palette.Line,
)

@Composable
fun LichAmTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
