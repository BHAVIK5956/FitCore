package com.aurix.fitcore.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val InterFontFamily = FontFamily.Default

val DisplayMetrics = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.W700,
    fontSize = 48.sp,
    lineHeight = 56.sp,
    letterSpacing = (-0.02).sp
)

val HeadlineLg = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.W600,
    fontSize = 32.sp,
    lineHeight = 40.sp
)

val HeadlineLgMobile = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.W600,
    fontSize = 28.sp,
    lineHeight = 36.sp
)

val TitleMd = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.W500,
    fontSize = 18.sp,
    lineHeight = 24.sp
)

val BodyMd = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.W400,
    fontSize = 16.sp,
    lineHeight = 24.sp
)

val LabelSm = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.W600,
    fontSize = 12.sp,
    lineHeight = 16.sp
)

val FitCoreTypography = Typography(
    displayLarge = DisplayMetrics,
    headlineLarge = HeadlineLg,
    headlineMedium = HeadlineLgMobile,
    titleLarge = TitleMd,
    bodyLarge = BodyMd,
    bodyMedium = BodyMd,
    labelSmall = LabelSm
)
