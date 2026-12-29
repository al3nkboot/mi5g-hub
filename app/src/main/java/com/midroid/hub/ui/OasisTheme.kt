@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package com.midroid.hub.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.midroid.hub.R

/**
 * «متجر الواحة» — أساس الهوية المعتمد في مقترح إعادة التصميم (2026-12-29):
 * لون أساسي واحد #0E7C86 من عائلة بحر الواحة، سمتان (فاتحة على أسطح رملية
 * وداكنة بدرجات مشتقة من الأساسي)، خط Noto Sans Arabic واحد بسلم Typography
 * معلن، وثوابت أشكال ومسافات واحدة في [Oasis] تستهلكها كل الشاشات.
 */
val OasisPrimary = Color(0xFF0E7C86)

/** درجة فاتحة مشتقة من الأساسي لاستعماله لونًا أساسيًا في السمة الداكنة (تباين مقروء). */
private val OasisPrimaryDark = Color(0xFF5FBAC2)

/** لون دلالي وحيد خارج العائلة: نجمة المفضلة. */
val OasisStar = Color(0xFFF9A825)

private val OasisLightScheme =
  lightColorScheme(
    primary = OasisPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC7E6E9),
    onPrimaryContainer = Color(0xFF063A40),
    secondary = Color(0xFF406A70),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9E8E4),
    onSecondaryContainer = Color(0xFF1D3330),
    tertiary = Color(0xFF5F7161),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE2E8D8),
    onTertiaryContainer = Color(0xFF2A3324),
    background = Color(0xFFFAF5EA),
    onBackground = Color(0xFF1C2422),
    surface = Color(0xFFFFFDF7),
    onSurface = Color(0xFF1C2422),
    surfaceVariant = Color(0xFFEFE7D3),
    onSurfaceVariant = Color(0xFF5A655E),
    outline = Color(0xFFD3C7AB),
    outlineVariant = Color(0xFFE4DCC6),
    surfaceContainerLowest = Color(0xFFFFFDF8),
    surfaceContainerLow = Color(0xFFFCF7EC),
    surfaceContainer = Color(0xFFF8F1E1),
    surfaceContainerHigh = Color(0xFFF2EADA),
    surfaceContainerHighest = Color(0xFFECE1CB),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
  )

private val OasisDarkScheme =
  darkColorScheme(
    primary = OasisPrimaryDark,
    onPrimary = Color(0xFF04323A),
    primaryContainer = Color(0xFF0C4A52),
    onPrimaryContainer = Color(0xFFC7E6E9),
    secondary = Color(0xFF9DB8B4),
    onSecondary = Color(0xFF1E3335),
    secondaryContainer = Color(0xFF2E4340),
    onSecondaryContainer = Color(0xFFC9DDD6),
    tertiary = Color(0xFFB9C6A5),
    onTertiary = Color(0xFF2A3324),
    tertiaryContainer = Color(0xFF3E4A38),
    onTertiaryContainer = Color(0xFFDCE8CC),
    background = Color(0xFF101614),
    onBackground = Color(0xFFE6EDE8),
    surface = Color(0xFF171D1B),
    onSurface = Color(0xFFE6EDE8),
    surfaceVariant = Color(0xFF232B29),
    onSurfaceVariant = Color(0xFFA9B4AC),
    outline = Color(0xFF4A554F),
    outlineVariant = Color(0xFF333D3A),
    surfaceContainerLowest = Color(0xFF0C100F),
    surfaceContainerLow = Color(0xFF141917),
    surfaceContainer = Color(0xFF171D1B),
    surfaceContainerHigh = Color(0xFF1E2624),
    surfaceContainerHighest = Color(0xFF28302E),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF2B0A0A),
    errorContainer = Color(0xFF4A1C1C),
    onErrorContainer = Color(0xFFFFDAD6),
  )

// ===== خط التطبيق الوحيد: Noto Sans Arabic المتغير (نفس وصفة مواقيتي) =====
private fun noto(weight: FontWeight) =
  Font(
    R.font.noto_sans_arabic,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
  )

val NotoArabic =
  FontFamily(
    noto(FontWeight.Normal),
    noto(FontWeight.Medium),
    noto(FontWeight.SemiBold),
    noto(FontWeight.Bold),
  )

private fun TextStyle.n(weight: FontWeight) = copy(fontFamily = NotoArabic, fontWeight = weight)

private val BaseType = Typography()

val OasisTypography =
  Typography(
    displayLarge = BaseType.displayLarge.n(FontWeight.Bold),
    displayMedium = BaseType.displayMedium.n(FontWeight.Bold),
    displaySmall = BaseType.displaySmall.n(FontWeight.Bold),
    headlineLarge = BaseType.headlineLarge.n(FontWeight.SemiBold),
    headlineMedium = BaseType.headlineMedium.n(FontWeight.SemiBold),
    headlineSmall = BaseType.headlineSmall.n(FontWeight.SemiBold),
    titleLarge = BaseType.titleLarge.n(FontWeight.SemiBold),
    titleMedium = BaseType.titleMedium.n(FontWeight.Medium),
    titleSmall = BaseType.titleSmall.n(FontWeight.Medium),
    bodyLarge = BaseType.bodyLarge.n(FontWeight.Normal),
    bodyMedium = BaseType.bodyMedium.n(FontWeight.Normal),
    bodySmall = BaseType.bodySmall.n(FontWeight.Normal),
    labelLarge = BaseType.labelLarge.n(FontWeight.Medium),
    labelMedium = BaseType.labelMedium.n(FontWeight.Medium),
    labelSmall = BaseType.labelSmall.n(FontWeight.Medium),
  )

/** سلم الأشكال والمسافات المعلن الوحيد للمتجر — لا أرقام حرفية في الشاشات. */
object Oasis {
  val shapeSm = RoundedCornerShape(12.dp)
  val shapeMd = RoundedCornerShape(16.dp)
  val shapeLg = RoundedCornerShape(24.dp)
  val pill = RoundedCornerShape(percent = 50)
  val gapXs = 4.dp
  val gapSm = 8.dp
  val gapMd = 12.dp
  val gapLg = 16.dp
  val gapXl = 24.dp
}

/**
 * سمة المتجر. [darkTheme] يقرّره المتصل من إعداد النظام؛ الشاشات تستهلك
 * MaterialTheme فقط، فلا لون حرفيًا ولا خط جهاز بعد هذا الأساس.
 */
@Composable
fun HubTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = if (darkTheme) OasisDarkScheme else OasisLightScheme,
    typography = OasisTypography,
    content = content,
  )
}
