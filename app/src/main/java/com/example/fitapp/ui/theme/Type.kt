package com.example.fitapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val DisplayFamily = FontFamily.Default
val BodyFamily = FontFamily.Default

val IronFitTypography = Typography(
    displayLarge = TextStyle(fontFamily = DisplayFamily, fontWeight = FontWeight.Bold, fontSize = 48.sp, lineHeight = 52.sp, letterSpacing = 2.sp),
    displayMedium = TextStyle(fontFamily = DisplayFamily, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = 1.5.sp),
    displaySmall = TextStyle(fontFamily = DisplayFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 36.sp, letterSpacing = 1.sp),
    headlineLarge = TextStyle(fontFamily = DisplayFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = DisplayFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 30.sp),
    headlineSmall = TextStyle(fontFamily = DisplayFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 26.sp),
    titleLarge = TextStyle(fontFamily = BodyFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontFamily = BodyFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp),
    titleSmall = TextStyle(fontFamily = BodyFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 18.sp),
    bodyLarge = TextStyle(fontFamily = BodyFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = BodyFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = BodyFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = BodyFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = BodyFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = BodyFamily, fontWeight = FontWeight.Medium, fontSize = 10.sp, lineHeight = 14.sp)
)

val GymModeTypography = Typography(
    displayLarge = IronFitTypography.displayLarge,
    displayMedium = IronFitTypography.displayMedium,
    displaySmall = IronFitTypography.displaySmall,
    headlineLarge = IronFitTypography.headlineLarge,
    headlineMedium = IronFitTypography.headlineMedium,
    headlineSmall = IronFitTypography.headlineSmall,
    titleLarge = IronFitTypography.titleLarge.copy(fontSize = 22.sp),
    titleMedium = IronFitTypography.titleMedium.copy(fontSize = 18.sp),
    titleSmall = IronFitTypography.titleSmall.copy(fontSize = 16.sp),
    bodyLarge = IronFitTypography.bodyLarge.copy(fontSize = 18.sp),
    bodyMedium = IronFitTypography.bodyMedium.copy(fontSize = 16.sp),
    bodySmall = IronFitTypography.bodySmall.copy(fontSize = 14.sp),
    labelLarge = IronFitTypography.labelLarge.copy(fontSize = 16.sp),
    labelMedium = IronFitTypography.labelMedium.copy(fontSize = 14.sp),
    labelSmall = IronFitTypography.labelSmall.copy(fontSize = 12.sp)
)
