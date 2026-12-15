package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DustyRoseText
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PearlText
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.RoseContainerDark
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.VelvetBorder
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetWineElevated
import com.example.ui.theme.VelvetWineSurface

/**
 * Píldora seleccionable tipo joya nocturna que sustituye a los `FilterChip` genéricos.
 * Incluye gradiente con profundidad, bisel especular superior, resorte táctil al presionar
 * y transición fluida de borde y color activo.
 */
@Composable
fun NocturnalSelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = QuitoGold,
    selectedTextColor: Color = PearlText,
    showCheckWhenSelected: Boolean = true,
    leadingIcon: ImageVector? = null,
    fontSize: TextUnit = 13.sp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 13.dp, vertical = 8.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.935f
            selected -> 1.02f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pill_select_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor else VelvetBorder,
        animationSpec = tween(220),
        label = "pill_select_border"
    )
    val topBgColor by animateColorAsState(
        targetValue = if (selected) RoseContainerDark else VelvetWineElevated,
        animationSpec = tween(220),
        label = "pill_select_top_bg"
    )
    val bottomBgColor by animateColorAsState(
        targetValue = if (selected) CrimsonDeep.copy(alpha = 0.78f) else VelvetBurgundy,
        animationSpec = tween(220),
        label = "pill_select_bottom_bg"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = Color.Transparent,
        shadowElevation = if (selected) 5.dp else 1.dp,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = borderColor
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
    ) {
        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(topBgColor, bottomBgColor)))
                .drawWithCache {
                    val glossAlpha = if (selected) 0.24f else 0.10f
                    val startX = size.width * 0.14f
                    val endX = size.width * 0.86f
                    val y = 1.5f
                    onDrawBehind {
                        drawLine(
                            color = Color.White,
                            start = Offset(startX, y),
                            end = Offset(endX, y),
                            strokeWidth = 1.6f,
                            alpha = glossAlpha
                        )
                    }
                }
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (selected) accentColor else DustyRoseText,
                        modifier = Modifier.size(15.dp)
                    )
                } else if (showCheckWhenSelected) {
                    AnimatedVisibility(
                        visible = selected,
                        enter = fadeIn(tween(180)) + expandHorizontally(tween(180)) + scaleIn(initialScale = 0.6f),
                        exit = fadeOut(tween(140)) + shrinkHorizontally(tween(140)) + scaleOut(targetScale = 0.6f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = fontSize,
                    color = if (selected) selectedTextColor else PearlText.copy(alpha = 0.90f),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Botón tipo píldora de acción secundario/navegación con gradiente nocturno, brillo superior sutil
 * y respuesta elástica táctil (para barra superior, Tirar dados, Pasar turno, GPS, Instrucciones, etc.).
 */
@Composable
fun NocturnalActionPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentBorderColor: Color = VelvetBorder,
    topGradientColor: Color = VelvetWineElevated,
    bottomGradientColor: Color = VelvetWineSurface,
    contentPadding: PaddingValues = PaddingValues(horizontal = 13.dp, vertical = 9.dp),
    shadowElevation: Dp = 3.dp,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "action_pill_scale"
    )
    val resolvedBorder by animateColorAsState(
        targetValue = if (enabled) accentBorderColor else VelvetBorder.copy(alpha = 0.35f),
        animationSpec = tween(180),
        label = "action_pill_border"
    )

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = Color.Transparent,
        shadowElevation = if (enabled) shadowElevation else 0.dp,
        border = BorderStroke(1.1.dp, resolvedBorder),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = if (enabled) 1f else 0.55f
            }
    ) {
        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(topGradientColor, bottomGradientColor)))
                .drawWithCache {
                    val startX = size.width * 0.16f
                    val endX = size.width * 0.84f
                    onDrawBehind {
                        drawLine(
                            color = Color.White,
                            start = Offset(startX, 1.5f),
                            end = Offset(endX, 1.5f),
                            strokeWidth = 1.5f,
                            alpha = if (enabled) 0.16f else 0.05f
                        )
                    }
                }
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                content = content
            )
        }
    }
}

/**
 * Insignia / etiqueta tipo píldora compacta con acabado metálico o cristal oscuro.
 */
@Composable
fun NocturnalBadgePill(
    text: String,
    modifier: Modifier = Modifier,
    topColor: Color = RoseContainerDark,
    bottomColor: Color = VelvetBurgundy,
    borderColor: Color = RoseGlow.copy(alpha = 0.55f),
    textColor: Color = PearlText,
    leadingIcon: ImageVector? = null,
    iconTint: Color = textColor,
    fontSize: TextUnit = 11.sp,
    letterSpacing: TextUnit = 0.35.sp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = Color.Transparent,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .drawWithCache {
                    val startX = size.width * 0.18f
                    val endX = size.width * 0.82f
                    onDrawBehind {
                        drawLine(
                            color = Color.White,
                            start = Offset(startX, 1.2f),
                            end = Offset(endX, 1.2f),
                            strokeWidth = 1.2f,
                            alpha = 0.18f
                        )
                    }
                }
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = fontSize,
                    color = textColor,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = letterSpacing,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
