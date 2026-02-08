package net.cryptobrewery.mediumarticleproject.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import net.cryptobrewery.mediumarticleproject.R

val CodingFontFamily = FontFamily(
    Font(R.font.firacode, FontWeight.Normal)
)

val CodingTypography = Typography(
    bodyLarge = TextStyle(
        fontFamily = CodingFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = CodingFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    ),
    titleLarge = TextStyle(
        fontFamily = CodingFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp
    ),
    labelSmall = TextStyle(
        fontFamily = CodingFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp
    )
)
