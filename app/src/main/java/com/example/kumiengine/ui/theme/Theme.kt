package com.example.kumiengine.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val NavyVoid = Color(0xFF020617)
val SlateSurface = Color(0xFF0F172A)
val SlateSurfaceHigh = Color(0xFF1E293B)
val SlateBorder = Color(0xFF334155)
val ElectricBlue = Color(0xFF3B82F6)
val SoftBlue = Color(0xFF93C5FD)
val DeepBlueContainer = Color(0xFF172554)
val CyanAccent = Color(0xFF22D3EE)
val EmeraldAccent = Color(0xFF34D399)
val AmberAccent = Color(0xFFFBBF24)
val RoseError = Color(0xFFFB7185)
val RoseContainer = Color(0xFF4C0519)
val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)

private val KumiDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = DeepBlueContainer,
    onPrimaryContainer = SoftBlue,
    secondary = CyanAccent,
    onSecondary = NavyVoid,
    secondaryContainer = Color(0xFF083344),
    onSecondaryContainer = CyanAccent,
    tertiary = EmeraldAccent,
    onTertiary = NavyVoid,
    tertiaryContainer = Color(0xFF022C22),
    onTertiaryContainer = EmeraldAccent,
    background = NavyVoid,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder,
    outlineVariant = Color(0xFF1E293B),
    error = RoseError,
    errorContainer = RoseContainer,
    onErrorContainer = Color(0xFFFECDD3)
)

private val KumiTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.6.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp
    )
)

private val KumiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun KumiEngineTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KumiDarkColorScheme,
        typography = KumiTypography,
        shapes = KumiShapes,
        content = content
    )
}
