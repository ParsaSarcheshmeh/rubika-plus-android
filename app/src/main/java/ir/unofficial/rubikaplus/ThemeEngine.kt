package ir.unofficial.rubikaplus

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class PlusPalette(
    val id: String,
    val labelFa: String,
    val isLight: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceGlass: Color,
    val border: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentGlow: Color,
    val bubbleOutTop: Color,
    val bubbleOutBottom: Color,
    val bubbleIn: Color,
    val bubbleOutText: Color,
    val danger: Color,
    val success: Color,
    val warning: Color,
)

val ACCENT_SWATCHES = listOf(
    "#4F6EF7" to "کبالت روبیکا",
    "#6366F1" to "نیلی",
    "#0EA5E9" to "آسمانی",
    "#8B5CF6" to "بنفش استودیو",
    "#EC4899" to "سرخابی",
    "#00A884" to "زمرد",
    "#EA6A2A" to "نارنجی",
    "#10B981" to "نعنایی",
)

object ThemeEngine {
    val skins: List<PlusPalette> = listOf(
        PlusPalette(
            id = "rubika_cobalt_dark",
            labelFa = "کبالت شبانه روبیکا",
            isLight = false,
            bg = Color(0xFF0C1018),
            surface = Color(0xFF131926),
            surfaceElevated = Color(0xFF1B2336),
            surfaceGlass = Color(0xF2131926),
            border = Color(0xFF242F47),
            textPrimary = Color(0xFFF3F6FC),
            textMuted = Color(0xFF93A1BF),
            accent = Color(0xFF4F6EF7),
            accentSoft = Color(0xFF1B2752),
            accentGlow = Color(0xFF7B95FF),
            bubbleOutTop = Color(0xFF3E59D8),
            bubbleOutBottom = Color(0xFF2F45B5),
            bubbleIn = Color(0xFF182032),
            bubbleOutText = Color(0xFFFFFFFF),
            danger = Color(0xFFF43F5E),
            success = Color(0xFF10B981),
            warning = Color(0xFFF59E0B),
        ),
        PlusPalette(
            id = "rubika_snow_light",
            labelFa = "برفی روشن",
            isLight = true,
            bg = Color(0xFFF4F6FA),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFEBEEF6),
            surfaceGlass = Color(0xFAFFFFFF),
            border = Color(0xFFDDE3EE),
            textPrimary = Color(0xFF111827),
            textMuted = Color(0xFF5D6A82),
            accent = Color(0xFF3B5BDB),
            accentSoft = Color(0xFFE7ECFD),
            accentGlow = Color(0xFF4F6EF7),
            bubbleOutTop = Color(0xFF4F6EF7),
            bubbleOutBottom = Color(0xFF3B5BDB),
            bubbleIn = Color(0xFFFFFFFF),
            bubbleOutText = Color(0xFFFFFFFF),
            danger = Color(0xFFDC2626),
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
        ),
        PlusPalette(
            id = "oled_pure",
            labelFa = "مشکی مطلق OLED",
            isLight = false,
            bg = Color(0xFF000000),
            surface = Color(0xFF0A0B0F),
            surfaceElevated = Color(0xFF14161F),
            surfaceGlass = Color(0xF50A0B0F),
            border = Color(0xFF1F222E),
            textPrimary = Color(0xFFF8FAFC),
            textMuted = Color(0xFF8C92A4),
            accent = Color(0xFF4F6EF7),
            accentSoft = Color(0xFF192247),
            accentGlow = Color(0xFF7B95FF),
            bubbleOutTop = Color(0xFF3A52C4),
            bubbleOutBottom = Color(0xFF2C3FA0),
            bubbleIn = Color(0xFF13151C),
            bubbleOutText = Color(0xFFFFFFFF),
            danger = Color(0xFFFB7185),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
        ),
        PlusPalette(
            id = "plum_studio",
            labelFa = "آلویی استودیو",
            isLight = false,
            bg = Color(0xFF120E19),
            surface = Color(0xFF1B1526),
            surfaceElevated = Color(0xFF261E36),
            surfaceGlass = Color(0xF21B1526),
            border = Color(0xFF362B4D),
            textPrimary = Color(0xFFF8F5FF),
            textMuted = Color(0xFFA99BC2),
            accent = Color(0xFF8B5CF6),
            accentSoft = Color(0xFF2E2052),
            accentGlow = Color(0xFFA78BFA),
            bubbleOutTop = Color(0xFF6D28D9),
            bubbleOutBottom = Color(0xFF5B21B6),
            bubbleIn = Color(0xFF221A30),
            bubbleOutText = Color(0xFFFFFFFF),
            danger = Color(0xFFFB7185),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
        ),
        PlusPalette(
            id = "warm_paper",
            labelFa = "کاغذ گرم",
            isLight = true,
            bg = Color(0xFFF6F2EA),
            surface = Color(0xFFFFFCF7),
            surfaceElevated = Color(0xFFEDE5D7),
            surfaceGlass = Color(0xFAFFFCF7),
            border = Color(0xFFDED4C3),
            textPrimary = Color(0xFF1E1A16),
            textMuted = Color(0xFF6A6054),
            accent = Color(0xFF4F6EF7),
            accentSoft = Color(0xFFE7ECFD),
            accentGlow = Color(0xFF4F6EF7),
            bubbleOutTop = Color(0xFF3B5BDB),
            bubbleOutBottom = Color(0xFF304AC0),
            bubbleIn = Color(0xFFFFFFFF),
            bubbleOutText = Color(0xFFFFFFFF),
            danger = Color(0xFFDC2626),
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
        ),
    )

    fun paletteFor(id: String, accentHex: String = ""): PlusPalette {
        val mapped = when (id) {
            "liquid_glass", "atelier" -> "rubika_cobalt_dark"
            "noir_oled" -> "oled_pure"
            "editorial_paper" -> "warm_paper"
            "nordic_frost" -> "rubika_snow_light"
            "cyber_prism" -> "plum_studio"
            else -> id
        }
        val base = skins.find { it.id == mapped } ?: skins.first()
        if (accentHex.isBlank()) return base
        val acc = parseHexColor(accentHex, base.accent)
        val soft = if (base.isLight) acc.copy(alpha = 0.13f) else acc.copy(alpha = 0.20f)
        val outTop = if (base.isLight) acc else Color(
            red = (acc.red * 0.68f).coerceIn(0.05f, 0.9f),
            green = (acc.green * 0.68f).coerceIn(0.05f, 0.9f),
            blue = (acc.blue * 0.68f).coerceIn(0.05f, 0.9f),
        )
        val outBottom = if (base.isLight) Color(
            red = (acc.red * 0.85f).coerceIn(0.05f, 0.9f),
            green = (acc.green * 0.85f).coerceIn(0.05f, 0.9f),
            blue = (acc.blue * 0.85f).coerceIn(0.05f, 0.9f),
        ) else Color(
            red = (acc.red * 0.52f).coerceIn(0.04f, 0.85f),
            green = (acc.green * 0.52f).coerceIn(0.04f, 0.85f),
            blue = (acc.blue * 0.52f).coerceIn(0.04f, 0.85f),
        )
        return base.copy(
            accent = acc,
            accentSoft = soft,
            accentGlow = acc,
            bubbleOutTop = outTop,
            bubbleOutBottom = outBottom,
        )
    }

    fun <T> fastSpring(fastMotion: Boolean) = spring<T>(
        dampingRatio = if (fastMotion) 0.84f else Spring.DampingRatioNoBouncy,
        stiffness = if (fastMotion) 620f else 380f,
    )

    fun parseHexColor(hex: String, fallback: Color = Color(0xFF4F6EF7)): Color {
        return try {
            val cleaned = hex.removePrefix("#")
            val value = cleaned.toLong(16)
            if (cleaned.length == 6) Color(0xFF000000 or value) else Color(value)
        } catch (_: Throwable) {
            fallback
        }
    }
}

val APP_ICON_OPTIONS = listOf(
    "jewel" to "کبالت اصلی",
    "obsidian" to "مشکی مات",
    "gold" to "طلایی",
    "glass" to "آبی روشن",
    "aurora" to "شفق",
    "mono" to "تک‌رنگ",
)

val WALLPAPER_OPTIONS = listOf(
    "soft_gradient" to "گرادیانت نرم",
    "clean_solid" to "ساده و تمیز",
    "dot_grid" to "نقطه‌چین مینیمال",
    "persian_girih" to "گره‌چینی ظریف",
)

@Composable
fun BrandEmblem(
    iconStyle: String,
    palette: PlusPalette,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
) {
    val (bgStart, bgEnd, strokeColor) = when (iconStyle) {
        "obsidian" -> Triple(Color(0xFF141720), Color(0xFF0A0C12), Color(0xFF7B95FF))
        "gold" -> Triple(Color(0xFFD97706), Color(0xFFB45309), Color(0xFFFFFBEB))
        "glass" -> Triple(Color(0xFF0284C7), Color(0xFF4F6EF7), Color(0xFFFFFFFF))
        "aurora" -> Triple(Color(0xFF4F6EF7), Color(0xFF8B5CF6), Color(0xFFECFDF5))
        "mono" -> Triple(Color(0xFF334155), Color(0xFF1E293B), Color(0xFFE2E8F0))
        else -> Triple(palette.accent, palette.bubbleOutTop, Color(0xFFFFFFFF))
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val radius = w * 0.28f

        drawRoundRect(
            brush = Brush.linearGradient(listOf(bgStart, bgEnd), Offset.Zero, Offset(w, h)),
            cornerRadius = CornerRadius(radius, radius),
            size = Size(w, h),
        )

        // Rubika R-Prism geometric emblem
        val path = Path().apply {
            moveTo(w * 0.50f, h * 0.20f)
            lineTo(w * 0.78f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.80f)
            lineTo(w * 0.22f, h * 0.50f)
            close()
        }
        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(width = w * 0.068f, cap = StrokeCap.Round),
        )
        drawCircle(color = strokeColor, radius = w * 0.11f, center = Offset(w * 0.50f, h * 0.50f))
    }
}
