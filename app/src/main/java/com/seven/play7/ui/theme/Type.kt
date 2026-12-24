package com.seven.play7.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.seven.play7.R

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

fun auroraTypography(fontScale: Float = 1f): Typography {
    fun sp(v: Float) = (v * fontScale).sp
    return Typography(
        displayLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = sp(34f), letterSpacing = (-0.5).sp),
        displayMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = sp(28f), letterSpacing = (-0.4).sp),
        headlineLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = sp(24f), letterSpacing = (-0.3).sp),
        headlineMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = sp(22f), letterSpacing = (-0.2).sp),
        headlineSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = sp(18f)),
        titleLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = sp(18f)),
        titleMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = sp(17f)),
        titleSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = sp(15f)),
        bodyLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = sp(16f)),
        bodyMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = sp(14f)),
        bodySmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = sp(13f)),
        labelLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = sp(14f)),
        labelMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = sp(12f)),
        labelSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = sp(11f)),
    )
}
