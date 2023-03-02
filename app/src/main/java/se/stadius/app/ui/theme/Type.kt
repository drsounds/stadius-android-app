package se.stadius.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp


// Set of Material typography styles to start with
val Typography = Typography(
    labelSmall = TextStyle(
        fontFamily = fonts
    ),
    labelMedium = TextStyle(
        fontFamily = fonts
    ),
    displaySmall = TextStyle(
        fontFamily = fonts
    ),
    displayLarge = TextStyle(
        fontFamily = fonts
    ),
    displayMedium = TextStyle(
        fontFamily = fonts
    ),
    bodySmall = TextStyle(
        fontFamily = fonts
    ),
    bodyLarge = TextStyle(
        fontFamily = fonts
    ),
    bodyMedium = TextStyle(
        fontFamily = fonts,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp
    ),
    // Other default text styles to override
    titleMedium = TextStyle(
        fontFamily = fonts,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp
    ),
    labelLarge = TextStyle(
        fontFamily = fonts
    ),
    titleSmall = TextStyle(
        fontFamily = fonts
    ),
    titleLarge = TextStyle(
        fontFamily = fonts
    ),
    headlineLarge = TextStyle(
        fontFamily = fonts
    ),
    headlineMedium = TextStyle(
        fontFamily = fonts
    ),
    headlineSmall = TextStyle(
        fontFamily = fonts
    )
)