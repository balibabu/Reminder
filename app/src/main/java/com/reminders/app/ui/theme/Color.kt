package com.reminders.app.ui.theme

import androidx.compose.ui.graphics.Color

data class AppColors(
    val background: Color,
    val card: Color,
    val sheetBackground: Color,
    val sheetCard: Color,
    val button: Color,
    val field: Color,
    val menu: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val green: Color,
    val red: Color,
    val circleOutline: Color,
    val highlight: Color,
    val toggleOff: Color,
    val selectedRing: Color,
    val actionButton: Color,
    val scrim: Color,
    val isDark: Boolean,
)

val DarkColors = AppColors(
    background = Color(0xFF000000),
    card = Color(0xFF1C1C1E),
    sheetBackground = Color(0xFF1C1C1E),
    sheetCard = Color(0xFF2C2C2E),
    button = Color(0xFF2C2C2E),
    field = Color(0xFF3A3A3C),
    menu = Color(0xF52C2C2E),
    divider = Color(0xFF38383A),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF8D8D92),
    textTertiary = Color(0xFF606065),
    accent = Color(0xFF0A84FF),
    green = Color(0xFF34C759),
    red = Color(0xFFFF453A),
    circleOutline = Color(0xFF5A5A5E),
    highlight = Color(0xFF3A3A3C),
    toggleOff = Color(0xFF39393D),
    selectedRing = Color(0xFF8E8E93),
    actionButton = Color(0xFF48484A),
    scrim = Color.Black.copy(alpha = 0.45f),
    isDark = true,
)

val LightColors = AppColors(
    background = Color(0xFFF2F2F7),
    card = Color(0xFFFFFFFF),
    sheetBackground = Color(0xFFF2F2F7),
    sheetCard = Color(0xFFFFFFFF),
    button = Color(0xFFE3E3E8),
    field = Color(0xFFE9E9EB),
    menu = Color(0xF7F2F2F7),
    divider = Color(0xFFD1D1D6),
    textPrimary = Color(0xFF000000),
    textSecondary = Color(0xFF7C7C80),
    textTertiary = Color(0xFFB9B9BE),
    accent = Color(0xFF007AFF),
    green = Color(0xFF34C759),
    red = Color(0xFFFF3B30),
    circleOutline = Color(0xFFC7C7CC),
    highlight = Color(0xFFE9E9EB),
    toggleOff = Color(0xFFE9E9EA),
    selectedRing = Color(0xFF8E8E93),
    actionButton = Color(0xFFE3E3E8),
    scrim = Color.Black.copy(alpha = 0.3f),
    isDark = false,
)

/** Colours of the reminder form, measured from the iPhone's "Details" sheet. */
data class FormColors(
    val secondary: Color,
    val divider: Color,
    val band: Color,
    val chevron: Color,
    val switchOn: Color,
)

private val DarkForm = FormColors(
    secondary = Color(0xFF9B9BA2),
    divider = Color(0xFF404042),
    band = Color(0xFF39393C),
    chevron = Color(0xFF66666A),
    switchOn = Color(0xFF30D158),
)

private val LightForm = FormColors(
    secondary = Color(0xFF85858B),
    divider = Color(0xFFE2E2E4),
    band = Color(0xFFEDEDEF),
    chevron = Color(0xFFBFBFC3),
    switchOn = Color(0xFF34C759),
)

val AppColors.form: FormColors get() = if (isDark) DarkForm else LightForm
