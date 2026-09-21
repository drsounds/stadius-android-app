package se.stadius.app.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import se.stadius.app.R

val fonts = FontFamily(
    Font(R.font.bungalow_sans_regular, weight = FontWeight.Normal),
    Font(R.font.bungalow_sans_bold_low, weight = FontWeight.Bold),
    Font(R.font.bungalow_sans_bold, weight = FontWeight.ExtraBold),
    Font(R.font.bungalow_sans_black_low, weight = FontWeight.Black),
)

// Decorative outline face - not a weight step of the regular family, so it's
// kept separate for callers that want it explicitly (e.g. a big headline)
// rather than folded into the normal weight ramp above.
val bungalowSansHollowFonts = FontFamily(
    Font(R.font.bungalow_sans_hollow_bold, weight = FontWeight.Bold),
)