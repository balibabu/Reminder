package com.reminders.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.reminders.app.R

@OptIn(ExperimentalTextApi::class)
object AppFonts {
    val inter = FontFamily(
        Font(R.font.inter, FontWeight.Normal),
        Font(R.font.inter, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
        Font(R.font.inter, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
        Font(R.font.inter, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    )
}

object AppType {
    val largeTitle = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 41.sp,
        letterSpacing = 0.37.sp,
    )
    val title2 = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    )
    val title3 = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
    )
    val headline = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
    )
    val body = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 22.sp,
    )
    val callout = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 21.sp,
    )
    val subheadline = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    )
    val label = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.8.sp,
    )
    val footnote = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
    // The reminder form. Inter runs wider than the iPhone's font, so these sit a point under iOS sizes.
    val formRow = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    )
    val formDetail = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
    )
    val formHeader = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    )
    val reminderTitle = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 34.sp,
    )
    val fieldName = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    )
    val wheel = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.Normal,
        fontSize = 23.sp,
        lineHeight = 30.sp,
        // Equal-width digits, so numbers line up down the wheel.
        fontFeatureSettings = "tnum",
    )
    val timeValue = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.Medium,
        fontSize = 28.sp,
        lineHeight = 34.sp,
    )
    val calendarDay = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 24.sp,
    )
    val weekday = TextStyle(
        fontFamily = AppFonts.inter,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
}

val MaterialTypography = Typography(
    displayLarge = AppType.largeTitle,
    titleLarge = AppType.title2,
    titleMedium = AppType.headline,
    bodyLarge = AppType.body,
    bodyMedium = AppType.subheadline,
    bodySmall = AppType.footnote,
)
