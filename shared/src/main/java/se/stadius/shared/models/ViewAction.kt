package se.stadius.shared.models

import androidx.compose.ui.graphics.painter.Painter

data class ViewAction(
    val name: String,
    val onCommand: () -> Unit,
    val showOnToolbar: Boolean,
    val icon: Painter
)