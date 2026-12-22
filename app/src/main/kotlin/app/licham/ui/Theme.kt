package app.licham.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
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
