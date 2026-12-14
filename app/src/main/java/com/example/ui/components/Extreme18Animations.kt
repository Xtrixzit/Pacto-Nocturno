package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DeckRed
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PearlText
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.RoseContainerDark
import com.example.ui.theme.RoseGlow
import kotlin.math.PI
import kotlin.math.sin

private data class EmberParticle(
    val startXFraction: Float,
    val speedMultiplier: Float,
    val phaseOffset: Float,
    val radiusDp: Float,
    val swayAmplitudeDp: Float,
    val isGold: Boolean
)

/**
 * Fondo animado exclusivo para cartas extremas (+18):
 * - Onda expansiva inicial (shockwave doble carmesí y dorado) al destapar la carta.
 * - Aura pulsante de calor nocturno detrás del naipe.
 * - Partículas ascendentes tipo chispas/brasas flotando suavemente sin bloquear toques.
 */
@Composable
fun Extreme18BackdropEffects(
    cardKey: String,
    modifier: Modifier = Modifier
) {
    val shockwaveProgress = remember(cardKey) { Animatable(0f) }
    LaunchedEffect(cardKey) {
        shockwaveProgress.snapTo(0f)
        shockwaveProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "extreme18_embers_loop")
    val emberPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ember_cycle"
    )
    val auraPulse by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_pulse"
    )

    val particles = remember {
        listOf(
            EmberParticle(0.08f, 1.0f, 0.05f, 3.2f, 10f, true),
            EmberParticle(0.15f, 1.3f, 0.42f, 2.5f, 14f, false),
            EmberParticle(0.22f, 0.9f, 0.78f, 3.8f, 8f, false),
            EmberParticle(0.29f, 1.4f, 0.19f, 2.4f, 12f, true),
            EmberParticle(0.36f, 1.1f, 0.61f, 3.5f, 9f, false),
            EmberParticle(0.44f, 1.25f, 0.88f, 2.8f, 15f, true),
            EmberParticle(0.51f, 0.95f, 0.33f, 3.6f, 11f, false),
            EmberParticle(0.59f, 1.35f, 0.72f, 2.2f, 13f, true),
            EmberParticle(0.67f, 1.05f, 0.14f, 3.3f, 10f, false),
            EmberParticle(0.74f, 1.2f, 0.54f, 2.9f, 14f, true),
            EmberParticle(0.82f, 0.9f, 0.91f, 3.7f, 9f, false),
            EmberParticle(0.90f, 1.3f, 0.27f, 2.6f, 12f, true),
            EmberParticle(0.12f, 1.15f, 0.66f, 2.1f, 16f, true),
            EmberParticle(0.40f, 1.45f, 0.48f, 2.3f, 11f, false),
            EmberParticle(0.63f, 0.85f, 0.11f, 4.0f, 8f, false),
            EmberParticle(0.86f, 1.1f, 0.59f, 2.7f, 13f, true)
        )
    }

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height * 0.44f)
        val maxRingRadius = size.minDimension * 0.68f

        // Aura radial pulsante carmesí-dorado detrás del mazo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    CrimsonPrimary.copy(alpha = 0.28f * auraPulse),
                    QuitoGold.copy(alpha = 0.10f * auraPulse),
                    Color.Transparent
                ),
                center = center,
                radius = maxRingRadius * 0.95f
            ),
            radius = maxRingRadius * 0.95f,
            center = center
        )

        // Onda expansiva doble al revelar la carta +18
        val sw = shockwaveProgress.value
        if (sw in 0.01f..0.99f) {
            val r1 = maxRingRadius * (0.20f + 0.95f * sw)
            val alpha1 = (1f - sw).coerceIn(0f, 1f)
            drawCircle(
                color = QuitoGold.copy(alpha = 0.72f * alpha1),
                radius = r1,
                center = center,
                style = Stroke(width = (5.dp.toPx() * (1f - sw * 0.65f)).coerceAtLeast(1.dp.toPx()))
            )

            val sw2 = ((sw - 0.14f) / 0.86f).coerceIn(0f, 1f)
            if (sw2 > 0f) {
                val r2 = maxRingRadius * (0.15f + 0.92f * sw2)
                val alpha2 = (1f - sw2).coerceIn(0f, 1f)
                drawCircle(
                    color = RoseGlow.copy(alpha = 0.80f * alpha2),
                    radius = r2,
                    center = center,
                    style = Stroke(width = (3.5.dp.toPx() * (1f - sw2 * 0.5f)).coerceAtLeast(1.dp.toPx()))
                )
            }
        }

        // Chispas / brasas ascendentes continuas
        particles.forEach { p ->
            val progress = (emberPhase * p.speedMultiplier + p.phaseOffset) % 1f
            val y = size.height * (1.02f - 1.08f * progress)
            val sway = sin((progress * 2f * PI + p.phaseOffset * 6f).toDouble()).toFloat() *
                p.swayAmplitudeDp.dp.toPx()
            val x = (size.width * p.startXFraction + sway).coerceIn(0f, size.width)
            val fadeIn = (progress / 0.18f).coerceIn(0f, 1f)
            val fadeOut = ((1f - progress) / 0.25f).coerceIn(0f, 1f)
            val alpha = fadeIn * fadeOut * (0.45f + 0.45f * auraPulse)
            val baseColor = if (p.isGold) QuitoGold else RoseGlow
            val r = p.radiusDp.dp.toPx()

            drawCircle(
                color = baseColor.copy(alpha = alpha * 0.35f),
                radius = r * 2.1f,
                center = Offset(x, y)
            )
            drawCircle(
                color = baseColor.copy(alpha = alpha),
                radius = r,
                center = Offset(x, y)
            )
        }
    }
}

/**
 * Superposición de destello metálico diagonal y borde pulsante sobre el cuerpo de la carta +18.
 */
@Composable
fun Extreme18CardSheenOverlay(
    cardKey: String,
    modifier: Modifier = Modifier
) {
    val sheenAnim = remember(cardKey) { Animatable(-0.5f) }
    LaunchedEffect(cardKey) {
        sheenAnim.snapTo(-0.5f)
        sheenAnim.animateTo(
            targetValue = 1.6f,
            animationSpec = tween(durationMillis = 820, delayMillis = 220, easing = FastOutSlowInEasing)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "extreme18_border_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "border_glow_alpha"
    )

    Canvas(modifier = modifier) {
        val corner = CornerRadius(22.dp.toPx(), 22.dp.toPx())

        // Borde neón pulsante dorado/carmesí
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    QuitoGold.copy(alpha = glowAlpha),
                    RoseGlow.copy(alpha = glowAlpha * 0.85f),
                    QuitoGold.copy(alpha = glowAlpha)
                )
            ),
            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
            size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
            cornerRadius = corner,
            style = Stroke(width = 2.6.dp.toPx())
        )

        // Barrido luminoso diagonal al revelar la carta
        val progress = sheenAnim.value
        if (progress in -0.45f..1.55f) {
            val bandX = size.width * progress
            val bandWidth = size.width * 0.42f
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        QuitoGold.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.26f),
                        Color.Transparent
                    ),
                    start = Offset(bandX - bandWidth, 0f),
                    end = Offset(bandX + bandWidth, size.height * 0.75f)
                ),
                cornerRadius = corner
            )
        }
    }
}

/**
 * Insignia superior animada que anuncia un reto o pregunta extrema +18.
 */
@Composable
fun Extreme18AlertPill(
    isDare: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "extreme18_pill_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pill_pulse_scale"
    )

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .testTag("extreme_18_alert_pill"),
        shape = RoundedCornerShape(50),
        color = RoseContainerDark,
        shadowElevation = 6.dp,
        border = BorderStroke(1.5.dp, QuitoGold)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Whatshot,
                contentDescription = null,
                tint = QuitoGold,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = if (isDare) "ALERTA: RETO EXTREMO +18" else "ALERTA: PREGUNTA PICANTE +18",
                style = MaterialTheme.typography.labelMedium,
                color = PearlText,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.9.sp
            )
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = DeckRed,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}
