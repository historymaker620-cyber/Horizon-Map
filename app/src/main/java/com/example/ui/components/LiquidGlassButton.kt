package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalHorizonPalette

/**
 * Tactile liquid-glass pill action button inspired by 21st.dev @designali-in/liquid-glass-button:
 * frosted translucent glass surface, crisp vertical specular rim highlight,
 * inner top-half sheen, soft depth shadow, and spring press scale.
 */
@Composable
fun LiquidGlassButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = text
) {
    val palette = LocalHorizonPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "liquidGlassScale"
    )
    val shadowElevation by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 12.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "liquidGlassElevation"
    )

    val glassTop = if (palette.isDark) {
        palette.cardWhite.copy(alpha = 0.82f)
    } else {
        Color.White.copy(alpha = 0.84f)
    }
    val glassBottom = if (palette.isDark) {
        palette.surfaceSecondary.copy(alpha = 0.78f)
    } else {
        palette.accentSoftTint.copy(alpha = 0.72f)
    }
    val rimTop = if (palette.isDark) {
        Color.White.copy(alpha = 0.42f)
    } else {
        Color.White.copy(alpha = 0.95f)
    }
    val rimMid = palette.accentMutedBlue.copy(alpha = if (palette.isDark) 0.36f else 0.28f)
    val rimBottom = if (palette.isDark) {
        Color.White.copy(alpha = 0.16f)
    } else {
        Color.White.copy(alpha = 0.65f)
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = shadowElevation,
                shape = CircleShape,
                ambientColor = palette.accentMutedBlue.copy(alpha = 0.35f),
                spotColor = palette.textPrimaryInk.copy(alpha = 0.25f)
            )
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(glassTop, glassBottom)
                )
            )
            .drawBehind {
                // Upper specular refraction highlight
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (palette.isDark) 0.16f else 0.55f),
                            Color.Transparent
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(0f, size.height * 0.58f)
                    )
                )
                // Subtle lower liquid tint bounce
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            palette.accentMutedBlue.copy(alpha = if (palette.isDark) 0.14f else 0.10f)
                        ),
                        startY = size.height * 0.55f,
                        endY = size.height
                    )
                )
            }
            .border(
                border = BorderStroke(
                    width = 1.25.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(rimTop, rimMid, rimBottom)
                    )
                ),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.accentMutedBlue.copy(alpha = 0.24f)),
                role = Role.Button,
                onClick = onClick
            )
            .defaultMinSize(minHeight = 52.dp)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = palette.accentMutedBlue,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = palette.textPrimaryInk,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
