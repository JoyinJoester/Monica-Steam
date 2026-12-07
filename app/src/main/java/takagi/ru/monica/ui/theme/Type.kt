package takagi.ru.monica.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import takagi.ru.monica.R

/**
 * Google Sans Flex instances used for the expressive Steam account data
 * hierarchy. CJK text falls back to the platform font automatically.
 */
val GoogleSansFlexFontFamily = FontFamily(
    Font(R.font.google_sans_flex_regular, weight = FontWeight.Normal),
    Font(R.font.google_sans_flex_regular, weight = FontWeight.Medium),
    Font(R.font.google_sans_flex_metric, weight = FontWeight.SemiBold),
    Font(R.font.google_sans_flex_metric, weight = FontWeight.Bold),
    Font(R.font.google_sans_flex_display, weight = FontWeight.ExtraBold)
)

private val BaseTypography = Typography()

/**
 * Material 3 Expressive typography scale pairing Google Sans Flex for display,
 * headline, title, and emphasized roles with crisp default body readability.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val Typography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = BaseTypography.displayMedium.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp
    ),
    displaySmall = BaseTypography.displaySmall.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    ),
    headlineLarge = BaseTypography.headlineLarge.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    ),
    headlineMedium = BaseTypography.headlineMedium.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.15).sp
    ),
    headlineSmall = BaseTypography.headlineSmall.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.sp
    ),
    titleLarge = BaseTypography.titleLarge.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp
    ),
    titleMedium = BaseTypography.titleMedium.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp
    ),
    titleSmall = BaseTypography.titleSmall.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.25.sp
    ),
    bodyMedium = BaseTypography.bodyMedium.copy(
        fontFamily = FontFamily.Default,
        letterSpacing = 0.2.sp
    ),
    bodySmall = BaseTypography.bodySmall.copy(
        fontFamily = FontFamily.Default,
        letterSpacing = 0.25.sp
    ),
    labelLarge = BaseTypography.labelLarge.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp
    ),
    labelMedium = BaseTypography.labelMedium.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.25.sp
    ),
    labelSmall = BaseTypography.labelSmall.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.3.sp
    ),
    displayLargeEmphasized = BaseTypography.displayLargeEmphasized.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.6).sp
    ),
    displayMediumEmphasized = BaseTypography.displayMediumEmphasized.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.4).sp
    ),
    displaySmallEmphasized = BaseTypography.displaySmallEmphasized.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.25).sp
    ),
    headlineLargeEmphasized = BaseTypography.headlineLargeEmphasized.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.25).sp
    ),
    headlineMediumEmphasized = BaseTypography.headlineMediumEmphasized.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.2).sp
    ),
    headlineSmallEmphasized = BaseTypography.headlineSmallEmphasized.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.1).sp
    ),
    titleLargeEmphasized = BaseTypography.titleLargeEmphasized.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.sp
    ),
    titleMediumEmphasized = BaseTypography.titleMediumEmphasized.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.05.sp
    ),
    titleSmallEmphasized = BaseTypography.titleSmallEmphasized.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.1.sp
    ),
    bodyLargeEmphasized = BaseTypography.bodyLargeEmphasized.copy(
        fontWeight = FontWeight.Medium
    ),
    bodyMediumEmphasized = BaseTypography.bodyMediumEmphasized.copy(
        fontWeight = FontWeight.Medium
    ),
    bodySmallEmphasized = BaseTypography.bodySmallEmphasized.copy(
        fontWeight = FontWeight.Medium
    ),
    labelLargeEmphasized = BaseTypography.labelLargeEmphasized.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.1.sp
    ),
    labelMediumEmphasized = BaseTypography.labelMediumEmphasized.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.25.sp
    ),
    labelSmallEmphasized = BaseTypography.labelSmallEmphasized.copy(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.3.sp
    )
)
