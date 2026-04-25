package com.example.myfi.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val DarkColorScheme = darkColorScheme(
    primary             = Blue500,
    onPrimary           = TextPrimary,
    primaryContainer    = Blue600,
    onPrimaryContainer  = Blue300,

    secondary           = Indigo500,
    onSecondary         = TextPrimary,
    secondaryContainer  = Indigo800,
    onSecondaryContainer = Indigo300,

    tertiary            = Green500,
    onTertiary          = Navy900,
    tertiaryContainer   = Green800,
    onTertiaryContainer = Green300,

    error               = Red500,
    onError             = TextPrimary,
    errorContainer      = Red800,
    onErrorContainer    = Red300,

    background          = Navy800,
    onBackground        = TextPrimary,

    surface             = Navy700,
    onSurface           = TextPrimary,
    surfaceVariant      = Navy600,
    onSurfaceVariant    = TextSecondary,
    surfaceTint         = Blue500,

    inverseSurface      = InverseSurface,
    inverseOnSurface    = Navy800,
    inversePrimary      = Blue600,

    outline             = Navy500,
    outlineVariant      = Navy400,
    scrim               = Scrim
)

private val LightColorScheme = lightColorScheme(
    primary              = Blue600Light,
    onPrimary            = TextPrimary,
    primaryContainer     = Blue700,
    onPrimaryContainer   = Blue300Light,

    secondary            = Slate400,
    onSecondary          = TextPrimary,
    secondaryContainer   = Slate100,
    onSecondaryContainer = Slate900,

    tertiary             = Green500Light,
    onTertiary           = TextPrimary,
    tertiaryContainer    = TertiaryContainerLight,
    onTertiaryContainer  = OnTertiaryContainerLight,

    error                = Red500Light,
    onError              = TextPrimary,
    errorContainer       = ErrorContainerLight,
    onErrorContainer     = OnErrorContainerLight,

    background           = Background,
    onBackground         = Slate900,

    surface              = TextPrimary,
    onSurface            = Slate900,
    surfaceVariant       = Slate100,
    onSurfaceVariant     = Slate400,
    surfaceTint          = Blue600Light,

    inverseSurface       = Slate900,
    inverseOnSurface     = Background,
    inversePrimary       = Blue300Light,

    outline              = Slate300,
    outlineVariant       = Slate200,

    scrim                = ScrimLight
)


// Extended colors
// Brand-specific tokens that have no Material3 slot.
// Access via: MaterialTheme.extendedColors.incomeGreen
// ─────────────────────────────────────────────────────────────────────────────

@Immutable
data class ExtendedColors(
    val balanceCardBg: Color,
    val balanceCardHighlight: Color,
    val balanceButtonBg: Color,
    val balanceSubtleText: Color,

    val incomeGreen: Color,
    val incomeGreenSubtle: Color,
    val incomeGreenContainer: Color,

    val expenseRed: Color,
    val expenseRedSubtle: Color,
    val expenseRedContainer: Color,

    val chartLine: Color,
    val progressNormal: Color,
    val progressOverBudget: Color,
    val progressTrack: Color,
    val ledgerIconBg: Color,
    val ledgerIconTint: Color,
    val navActiveBg: Color,
    val navActiveContent: Color,
    val navInactive: Color,
    val textMeta: Color,
    val textDanger: Color,


)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        balanceCardBg = Blue700,
        balanceCardHighlight = Blue500Light,
        balanceButtonBg = OnCardButtonBg,
        balanceSubtleText = OnCardSubtle,
        incomeGreen = Green500Light,
        incomeGreenSubtle = Green300Light,
        incomeGreenContainer = Color(0xFFD1FAE5),
        expenseRed = Red500Light,
        expenseRedSubtle = Red300Light,
        expenseRedContainer = Color(0xFFFEE2E2),

        chartLine = Blue600Light,

        progressNormal = Blue600Light,
        progressOverBudget = Red500Light,
        progressTrack = Slate200,

        ledgerIconBg = Slate100,
        ledgerIconTint = Blue600Light,

        navActiveBg = NavActiveBg,
        navActiveContent = NavActiveBg,
        navInactive = Slate400,

        textMeta = Slate400,
        textDanger = Red500Light
    )
}


val MaterialTheme.extendedColors: ExtendedColors
    @Composable get() = LocalExtendedColors.current



@Immutable
data class ExtendedTypography(
    /** "LIQUID WEALTH PORTFOLIO" — all-caps wide-tracked label on balance card */
    val balanceCardLabel: TextStyle,
    /** "+12.5%" badge text */
    val badgeText: TextStyle,
    /** "$380 LEFT" — small caps remaining budget label (normal state) */
    val budgetRemaining: TextStyle,
    /** "View All" — mixed-case link next to section headers */
    val viewAllLink: TextStyle,
)

val LocalExtendedTypography = staticCompositionLocalOf {
    ExtendedTypography(
        balanceCardLabel = TextStyle(
            fontFamily   = InterFontFamily,
            fontWeight   = FontWeight.Medium,
            fontSize     = 10.sp,
            letterSpacing = 1.5.sp,
        ),
        badgeText = TextStyle(
            fontFamily   = InterFontFamily,
            fontWeight   = FontWeight.Bold,
            fontSize     = 11.sp,
            letterSpacing = 0.sp,
        ),
        budgetRemaining = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 0.5.sp,
        ),
        viewAllLink = TextStyle(
            fontFamily   = InterFontFamily,
            fontWeight   = FontWeight.SemiBold,
            fontSize     = 13.sp,
            letterSpacing = 0.sp,
        ),
    )
}

val MaterialTheme.extendedTypography: ExtendedTypography
    @Composable get() = LocalExtendedTypography.current

@Composable
fun MyFiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalExtendedColors provides LocalExtendedColors.current,
        LocalExtendedTypography provides LocalExtendedTypography.current
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MyFiTypography,
            content = content,
        )
    }
}