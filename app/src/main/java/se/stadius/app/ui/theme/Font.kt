package se.stadius.app.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import se.stadius.app.R

val fonts = FontFamily(
    Font(R.font.plus_jakarta_sans_bold_semi),
    Font(R.font.plus_jakarta_sans_bold, weight = FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_light, weight = FontWeight.Light),
    Font(R.font.plus_jakarta_sans_light_extra, weight = FontWeight.Thin),
    Font(R.font.plus_jakarta_sans_italic, weight = FontWeight.Normal, style = FontStyle.Italic),
)