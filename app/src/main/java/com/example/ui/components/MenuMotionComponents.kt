package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChullaVidaTheme
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.NightObsidian
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.WingPink
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class AmbientParticle(
    val xFraction: Float,
    val speed: Float,
    val phase: Float,
    val radiusDp: Float,
    val driftDp: Float,
    val tintType: Int
)

/**
 * Fondo ambiental nocturno presente detrás de todos los menús de la app:
 * partículas suaves ascendentes y un halo respirando en la parte superior para dar profundidad.
 */
@Composable
fun NocturnalAmbientBackdrop(
    intenseAccent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "nocturnal_ambient_loop")
    val driftPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_drift_phase"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambient_glow_pulse"
    )

    val specks = remember {
        listOf(
            AmbientParticle(0.08f, 0.9f, 0.10f, 2.2f, 12f, 0),
            AmbientParticle(0.18f, 1.2f, 0.45f, 1.8f, 10f, 1),
            AmbientParticle(0.28f, 0.8f, 0.78f, 2.5f, 14f, 2),
            AmbientParticle(0.39f, 1.1f, 0.23f, 1.9f, 9f, 0),
            AmbientParticle(0.49f, 1.3f, 0.62f, 2.4f, 15f, 1),
            AmbientParticle(0.61f, 0.85f, 0.89f, 2.1f, 11f, 2),
            AmbientParticle(0.72f, 1.15f, 0.34f, 1.7f, 13f, 0),
            AmbientParticle(0.83f, 0.95f, 0.56f, 2.6f, 10f, 1),
            AmbientParticle(0.92f, 1.25f, 0.14f, 2.0f, 12f, 2),
            AmbientParticle(0.14f, 1.05f, 0.69f, 1.6f, 14f, 1),
            AmbientParticle(0.55f, 0.92f, 0.04f, 2.3f, 11f, 0),
            AmbientParticle(0.78f, 1.35f, 0.71f, 1.9f, 13f, 2)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val topCenter = Offset(size.width * 0.5f, size.height * 0.14f)
        val haloRadius = size.maxDimension * 0.55f
        val accentBoost = if (intenseAccent) 1.35f else 1f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    CrimsonPrimary.copy(alpha = (0.14f * glowPulse * accentBoost).coerceAtMost(0.32f)),
                    QuitoGold.copy(alpha = (0.05f * glowPulse * accentBoost).coerceAtMost(0.14f)),
                    Color.Transparent
                ),
                center = topCenter,
                radius = haloRadius
            ),
            radius = haloRadius,
            center = topCenter
        )

        specks.forEach { speck ->
            val p = (driftPhase * speck.speed + speck.phase) % 1f
            val y = size.height * (1.04f - 1.12f * p)
            val sway = sin((p * 2f * PI + speck.phase * 5f).toDouble()).toFloat() * speck.driftDp.dp.toPx()
            val x = (size.width * speck.xFraction + sway).coerceIn(0f, size.width)
            val fadeIn = (p / 0.15f).coerceIn(0f, 1f)
            val fadeOut = ((1f - p) / 0.2f).coerceIn(0f, 1f)
            val baseColor = when (speck.tintType) {
                0 -> QuitoGold
                1 -> RoseGlow
                else -> WingPink
            }
            val alpha = fadeIn * fadeOut * (0.20f + 0.18f * glowPulse) * accentBoost
            val r = speck.radiusDp.dp.toPx()
            drawCircle(
                color = baseColor.copy(alpha = alpha.coerceAtMost(0.55f)),
                radius = r,
                center = Offset(x, y)
            )
        }
    }
}

/**
 * Envuelve tarjetas, secciones y botones de cada menú para que entren con un desplazamiento
 * elástico escalonado (`staggered spring`) al abrir o cambiar de pantalla.
 */
@Composable
fun AnimatedMenuEntrance(
    menuKey: Any,
    index: Int = 0,
    initialScale: Float = 0.94f,
    slideDp: Float = 20f,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val progress = remember(menuKey, index) { Animatable(0f) }

    LaunchedEffect(menuKey, index) {
        progress.snapTo(0f)
        val delayMs = (index.coerceIn(0, 8) * 48L)
        if (delayMs > 0L) delay(delayMs)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val p = progress.value
    Box(
        modifier = modifier.graphicsLayer {
            val clampedAlpha = p.coerceIn(0f, 1f)
            alpha = clampedAlpha
            translationY = ((1f - p) * slideDp).dp.toPx()
            val sc = initialScale + (1f - initialScale) * p
            scaleX = sc
            scaleY = sc
        },
        content = content
    )
}

/**
 * Destello metálico diagonal y borde brillante animado reutilizable para cabeceras y tarjetas
 * destacadas de cada menú.
 */
@Composable
fun MenuSheenGlowOverlay(
    accentColor: Color = QuitoGold,
    secondaryColor: Color = RoseGlow,
    cornerRadius: Dp = 20.dp,
    sweepDurationMs: Int = 3400,
    borderWidth: Dp = 1.4.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "menu_sheen_glow")
    val sheenProgress by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = sweepDurationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "menu_sheen_sweep"
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "menu_border_glow"
    )

    Canvas(modifier = modifier) {
        val corner = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = glowAlpha),
                    secondaryColor.copy(alpha = glowAlpha * 0.7f),
                    accentColor.copy(alpha = glowAlpha)
                )
            ),
            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
            size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
            cornerRadius = corner,
            style = Stroke(width = borderWidth.toPx())
        )

        if (sheenProgress in -0.45f..1.55f) {
            val bandX = size.width * sheenProgress
            val bandW = size.width * 0.36f
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        accentColor.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    start = Offset(bandX - bandW, 0f),
                    end = Offset(bandX + bandW, size.height * 0.75f)
                ),
                cornerRadius = corner
            )
        }
    }
}

/**
 * Envuelve botones o acciones principales con escala elástica al presionar y pulso opcional
 * cuando están listos para avanzar de menú.
 */
@Composable
fun SpringActionButtonContainer(
    pulseWhenReady: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(MutableInteractionSource) -> Unit
) {
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "spring_btn_press"
    )
    val pulseTransition = rememberInfiniteTransition(label = "ready_btn_pulse")
    val readyPulse by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (pulseWhenReady) 1.022f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 880, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ready_pulse_scale"
    )

    Box(
        modifier = modifier.graphicsLayer {
            val scale = pressScale * readyPulse
            scaleX = scale
            scaleY = scale
        }
    ) {
        content(interactionSource)
    }
}

/**
 * Fondo de celebración para el menú final (`GAME_FINISHED`): halo dorado y chispas festivas
 * orbitando y subiendo detrás de la tarjeta del ganador.
 */
@Composable
fun VictoryCelebrationBackdrop(
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "victory_celebration_loop")
    val burstPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "victory_burst_phase"
    )
    val haloScale by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "victory_halo_scale"
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width * 0.5f, size.height * 0.36f)
        val maxR = size.minDimension * 0.56f * haloScale

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    QuitoGold.copy(alpha = 0.28f),
                    CrimsonPrimary.copy(alpha = 0.16f),
                    Color.Transparent
                ),
                center = center,
                radius = maxR
            ),
            radius = maxR,
            center = center
        )

        val confettiCount = 14
        for (i in 0 until confettiCount) {
            val angle = (i * (2f * PI / confettiCount)) + burstPhase * 2.2f
            val cycle = (burstPhase * 1.4f + i * 0.13f) % 1f
            val dist = size.minDimension * (0.16f + 0.42f * cycle)
            val px = center.x + cos(angle).toFloat() * dist
            val py = center.y + sin(angle).toFloat() * dist - cycle * 18.dp.toPx()
            val alpha = (1f - cycle).coerceIn(0f, 1f) * 0.85f
            val color = when (i % 3) {
                0 -> QuitoGold
                1 -> RoseGlow
                else -> Color.White
            }
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = if (i % 2 == 0) 3.4.dp.toPx() else 2.2.dp.toPx(),
                center = Offset(px, py)
            )
        }
    }
}

@Preview(name = "Fondo Ambiental Nocturno", showBackground = true, backgroundColor = 0xFF0E0509)
@Composable
private fun NocturnalBackdropPreview() {
    ChullaVidaTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            NocturnalAmbientBackdrop(intenseAccent = true)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                color = NightObsidian.copy(alpha = 0.7f)
            ) {
                MenuSheenGlowOverlay()
            }
        }
    }
}
