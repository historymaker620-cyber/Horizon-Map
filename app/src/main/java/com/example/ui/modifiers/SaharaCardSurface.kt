package com.example.ui.modifiers

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardWhite
import com.example.ui.theme.TextPrimaryInk

fun Modifier.saharaCardSurface(
    shape: Shape
): Modifier = composed {
    this
        .shadow(
            elevation = 0.5.dp,
            shape = shape,
            ambientColor = TextPrimaryInk.copy(alpha = 0.05f),
            spotColor = TextPrimaryInk.copy(alpha = 0.06f)
        )
        .background(CardWhite, shape = shape)
        .border(1.dp, BorderHairline, shape = shape)
}
