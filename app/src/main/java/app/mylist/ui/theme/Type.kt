package app.mylist.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.mylist.R

/** Nunito (SIL Open Font License 1.1, see licences/nunito-OFL.txt), bundled so it works offline. */
val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
)

private val base = Typography()

private fun TextStyle.nunito(size: Int? = null, weight: FontWeight? = null, line: Int? = null) = copy(
    fontFamily = Nunito,
    fontSize = size?.sp ?: fontSize,
    fontWeight = weight ?: fontWeight,
    lineHeight = line?.sp ?: lineHeight,
    letterSpacing = 0.sp,
)

/** Sizes and weights from the 1.3 design (docs/superpowers/specs/2026-12-17-new-look-design.md). */
val MyListTypography = Typography(
    displayLarge = base.displayLarge.nunito(weight = FontWeight.ExtraBold),
    displayMedium = base.displayMedium.nunito(weight = FontWeight.ExtraBold),
    displaySmall = base.displaySmall.nunito(weight = FontWeight.ExtraBold),
    // The big "My List" title.
    headlineLarge = base.headlineLarge.nunito(size = 34, weight = FontWeight.ExtraBold, line = 40),
    headlineMedium = base.headlineMedium.nunito(weight = FontWeight.ExtraBold),
    headlineSmall = base.headlineSmall.nunito(weight = FontWeight.ExtraBold),
    // Panel title.
    titleLarge = base.titleLarge.nunito(size = 20, weight = FontWeight.ExtraBold, line = 26),
    titleMedium = base.titleMedium.nunito(weight = FontWeight.Bold),
    // "Finished" heading.
    titleSmall = base.titleSmall.nunito(size = 15, weight = FontWeight.Bold, line = 20),
    // To-do text.
    bodyLarge = base.bodyLarge.nunito(size = 17, weight = FontWeight.SemiBold, line = 24),
    // Count line and hints.
    bodyMedium = base.bodyMedium.nunito(size = 15, weight = FontWeight.SemiBold, line = 20),
    bodySmall = base.bodySmall.nunito(),
    // Buttons.
    labelLarge = base.labelLarge.nunito(size = 16, weight = FontWeight.ExtraBold, line = 22),
    labelMedium = base.labelMedium.nunito(weight = FontWeight.Bold),
    labelSmall = base.labelSmall.nunito(weight = FontWeight.Bold),
)
