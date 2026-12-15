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
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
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
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.NightObsidian
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.WingPink
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal data class MysticMistLayer(
    val baseXFraction: Float,
    val baseYFraction: Float,
    val widthMultiplier: Float,
    val heightMultiplier: Float,
    val xOrbitFraction: Float,
    val yOrbitFraction: Float,
    val speedFactor: Float,
    val phaseOffset: Float,
    val baseAlpha: Float,
    val tintKind: Int
)

internal data class MysticParticle(
    val xFraction: Float,
    val speed: Float,
    val phase: Float,
    val radiusDp: Float,
    val driftDp: Float,
    val twinkleSpeed: Float,
    val isStarSparkle: Boolean,
    val tintType: Int
)

/**
 * Fondo ambiental nocturno presente detrás de todas las pantallas principales de **Pacto Nocturno**:
 * - Niebla animada multicapa que flota suavemente con brumas carmesí, ciruela y oro tenue.
 * - Partículas místicas en profundidad (luciérnagas luminosas, chispas y destellos estelares).
 *
 * Optimizado para renderizar directamente en fase de dibujo (`drawWithCache`) leyendo los
 * estados animados dentro del bloque de dibujo para evitar recomposiciones en cada frame.
 */
@Composable
fun NocturnalAmbientBackdrop(
    intenseAccent: Boolean = false,
    couplesAccent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "nocturnal_ambient_loop")
    val driftPhaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_drift_phase"
    )
    val mistPhaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_mist_phase"
    )
    val glowPulseState = infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambient_glow_pulse"
    )

    val mistLayers = remember {
        listOf(
            MysticMistLayer(0.24f, 0.16f, 0.78f, 0.38f, 0.12f, 0.04f, 1.0f, 0.2f, 0.22f, 0),
            MysticMistLayer(0.76f, 0.34f, 0.82f, 0.42f, 0.14f, 0.05f, 1.0f, 1.9f, 0.18f, 1),
            MysticMistLayer(0.32f, 0.62f, 0.88f, 0.44f, 0.15f, 0.04f, 1.0f, 3.6f, 0.20f, 2),
            MysticMistLayer(0.66f, 0.88f, 0.96f, 0.46f, 0.11f, 0.05f, 1.0f, 5.0f, 0.24f, 0),
            MysticMistLayer(0.50f, 0.96f, 1.15f, 0.36f, 0.08f, 0.03f, 1.0f, 2.7f, 0.22f, 3)
        )
    }

    val particles = remember {
        listOf(
            MysticParticle(0.07f, 0.82f, 0.08f, 2.6f, 14f, 2.2f, isStarSparkle = true, tintType = 0),
            MysticParticle(0.14f, 1.12f, 0.42f, 1.9f, 10f, 3.0f, isStarSparkle = false, tintType = 1),
            MysticParticle(0.21f, 0.74f, 0.76f, 3.1f, 16f, 1.8f, isStarSparkle = false, tintType = 2),
            MysticParticle(0.29f, 1.06f, 0.21f, 2.1f, 11f, 2.6f, isStarSparkle = true, tintType = 0),
            MysticParticle(0.37f, 1.24f, 0.61f, 2.5f, 15f, 2.0f, isStarSparkle = false, tintType = 1),
            MysticParticle(0.45f, 0.86f, 0.89f, 2.2f, 12f, 3.2f, isStarSparkle = true, tintType = 3),
            MysticParticle(0.53f, 1.16f, 0.34f, 1.8f, 13f, 2.4f, isStarSparkle = false, tintType = 0),
            MysticParticle(0.60f, 0.92f, 0.56f, 2.9f, 10f, 1.9f, isStarSparkle = false, tintType = 2),
            MysticParticle(0.68f, 1.28f, 0.14f, 2.0f, 12f, 2.8f, isStarSparkle = true, tintType = 0),
            MysticParticle(0.75f, 1.02f, 0.69f, 1.7f, 14f, 2.1f, isStarSparkle = false, tintType = 1),
            MysticParticle(0.83f, 0.88f, 0.04f, 2.6f, 11f, 2.5f, isStarSparkle = true, tintType = 3),
            MysticParticle(0.91f, 1.32f, 0.71f, 2.0f, 13f, 2.9f, isStarSparkle = false, tintType = 2),
            MysticParticle(0.11f, 0.66f, 0.52f, 3.4f, 18f, 1.6f, isStarSparkle = false, tintType = 3),
            MysticParticle(0.48f, 0.71f, 0.19f, 3.0f, 17f, 1.7f, isStarSparkle = true, tintType = 0),
            MysticParticle(0.79f, 0.68f, 0.84f, 3.2f, 15f, 1.5f, isStarSparkle = false, tintType = 1),
            MysticParticle(0.34f, 1.38f, 0.93f, 1.6f, 9f, 3.4f, isStarSparkle = true, tintType = 2),
            MysticParticle(0.64f, 1.19f, 0.46f, 2.3f, 12f, 2.7f, isStarSparkle = false, tintType = 0),
            MysticParticle(0.88f, 0.97f, 0.30f, 2.4f, 14f, 2.3f, isStarSparkle = true, tintType = 1)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val twoPi = (2.0 * PI).toFloat()
                val accentBoost = when {
                    intenseAccent -> 1.28f
                    couplesAccent -> 1.14f
                    else -> 1f
                }
                val topCenter = Offset(size.width * 0.5f, size.height * 0.13f)
                val haloRadius = size.maxDimension * 0.56f
                val densityPx = density
                val particleRadiiPx = FloatArray(particles.size) { idx ->
                    particles[idx].radiusDp * densityPx
                }
                val particleDriftPx = FloatArray(particles.size) { idx ->
                    particles[idx].driftDp * densityPx
                }

                val mistPrimaryTint = if (couplesAccent) WingPink else CrimsonPrimary
                val mistSecondaryTint = if (couplesAccent) RoseGlow else VelvetBurgundy
                val mistDeepTint = CrimsonDeep
                val mistGoldTint = QuitoGold

                onDrawBehind {
                    val glowPulse = glowPulseState.value
                    val mistPhase = mistPhaseState.value
                    val driftPhase = driftPhaseState.value

                    // Halo místico superior respirando
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                mistPrimaryTint.copy(alpha = (0.14f * glowPulse * accentBoost).coerceAtMost(0.30f)),
                                mistGoldTint.copy(alpha = (0.05f * glowPulse * accentBoost).coerceAtMost(0.14f)),
                                Color.Transparent
                            ),
                            center = topCenter,
                            radius = haloRadius
                        ),
                        radius = haloRadius,
                        center = topCenter
                    )

                    // Niebla animada multicapa (volumétrica ovalada suave)
                    for (i in mistLayers.indices) {
                        val layer = mistLayers[i]
                        val angle = mistPhase * layer.speedFactor + layer.phaseOffset
                        val cx = size.width * (layer.baseXFraction + sin(angle) * layer.xOrbitFraction)
                        val cy = size.height * (layer.baseYFraction + cos(angle * 0.8f) * layer.yOrbitFraction)
                        val rx = size.width * layer.widthMultiplier
                        val ry = size.height * layer.heightMultiplier
                        val mistColor = when (layer.tintKind) {
                            0 -> mistPrimaryTint
                            1 -> mistSecondaryTint
                            2 -> mistDeepTint
                            else -> mistGoldTint
                        }
                        val layerAlpha = (layer.baseAlpha * (0.72f + 0.28f * glowPulse) * accentBoost)
                            .coerceAtMost(0.32f)

                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    mistColor.copy(alpha = layerAlpha),
                                    mistColor.copy(alpha = layerAlpha * 0.35f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = rx.coerceAtLeast(ry)
                            ),
                            topLeft = Offset(cx - rx, cy - ry),
                            size = Size(rx * 2f, ry * 2f)
                        )
                    }

                    // Partículas místicas ascendentes y destellos estelares
                    for (i in particles.indices) {
                        val pItem = particles[i]
                        val p = (driftPhase * pItem.speed + pItem.phase) % 1f
                        val y = size.height * (1.05f - 1.12f * p)
                        val sway = sin((p * twoPi + pItem.phase * 5.2f).toDouble()).toFloat() * particleDriftPx[i]
                        val x = (size.width * pItem.xFraction + sway).coerceIn(0f, size.width)
                        val fadeIn = (p / 0.14f).coerceIn(0f, 1f)
                        val fadeOut = ((1f - p) / 0.22f).coerceIn(0f, 1f)
                        val twinkle = 0.62f + 0.38f * sin((mistPhase * pItem.twinkleSpeed + pItem.phase * 7f).toDouble()).toFloat()

                        val baseColor = when (pItem.tintType) {
                            0 -> QuitoGold
                            1 -> RoseGlow
                            2 -> WingPink
                            else -> Color(0xFFFFD8EC)
                        }
                        val alpha = (fadeIn * fadeOut * twinkle * (0.28f + 0.26f * glowPulse) * accentBoost)
                            .coerceAtMost(0.75f)
                        val r = particleRadiiPx[i]
                        val center = Offset(x, y)

                        // Halo difuso exterior de la partícula
                        drawCircle(
                            color = baseColor.copy(alpha = alpha * 0.22f),
                            radius = r * 2.5f,
                            center = center
                        )
                        // Núcleo luminoso
                        drawCircle(
                            color = baseColor.copy(alpha = alpha),
                            radius = r,
                            center = center
                        )

                        // Destello místico en cruz para motas brillantes
                        if (pItem.isStarSparkle && twinkle > 0.72f) {
                            val rayLen = r * (2.6f + 1.1f * twinkle)
                            val rayColor = Color.White.copy(alpha = (alpha * 0.75f).coerceAtMost(0.65f))
                            drawLine(
                                color = rayColor,
                                start = Offset(x - rayLen, y),
                                end = Offset(x + rayLen, y),
                                strokeWidth = (r * 0.45f).coerceAtLeast(1f)
                            )
                            drawLine(
                                color = rayColor,
                                start = Offset(x, y - rayLen),
                                end = Offset(x, y + rayLen),
                                strokeWidth = (r * 0.45f).coerceAtLeast(1f)
                            )
                        }
                    }
                }
            }
    )
}

/**
 * Envuelve tarjetas, secciones y botones de cada menú para que entren con un desplazamiento
 * elástico escalonado (`staggered spring`) sin recomponer su contenido en cada frame.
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
        val delayMs = (index.coerceIn(0, 8) * 44L)
        if (delayMs > 0L) delay(delayMs)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.80f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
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
 * destacadas de cada menú (sin recomposiciones por frame).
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
    val sheenProgressState = infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = sweepDurationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "menu_sheen_sweep"
    )
    val glowAlphaState = infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "menu_border_glow"
    )

    Box(
        modifier = modifier.drawWithCache {
            val cornerPx = cornerRadius.toPx()
            val corner = CornerRadius(cornerPx, cornerPx)
            val borderOffsetPx = 1.dp.toPx()
            val stroke = Stroke(width = borderWidth.toPx())
            val borderTopLeft = Offset(borderOffsetPx, borderOffsetPx)
            val borderSize = Size(
                (size.width - borderOffsetPx * 2f).coerceAtLeast(0f),
                (size.height - borderOffsetPx * 2f).coerceAtLeast(0f)
            )
            onDrawBehind {
                val glowAlpha = glowAlphaState.value
                val sheenProgress = sheenProgressState.value

                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            accentColor.copy(alpha = glowAlpha),
                            secondaryColor.copy(alpha = glowAlpha * 0.7f),
                            accentColor.copy(alpha = glowAlpha)
                        )
                    ),
                    topLeft = borderTopLeft,
                    size = borderSize,
                    cornerRadius = corner,
                    style = stroke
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
    )
}

/**
 * Envuelve botones o acciones principales con escala elástica al presionar y pulso opcional
 * únicamente cuando `pulseWhenReady == true` (evita animaciones activas ociosas).
 */
@Composable
fun SpringActionButtonContainer(
    pulseWhenReady: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(MutableInteractionSource) -> Unit
) {
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "spring_btn_press"
    )
    val readyPulseState: State<Float> = if (pulseWhenReady) {
        val pulseTransition = rememberInfiniteTransition(label = "ready_btn_pulse")
        pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.022f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 880, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ready_pulse_scale"
        )
    } else {
        remember { mutableFloatStateOf(1f) }
    }

    Box(
        modifier = modifier.graphicsLayer {
            val scale = pressScaleState.value * readyPulseState.value
            scaleX = scale
            scaleY = scale
        }
    ) {
        content(interactionSource)
    }
}

/**
 * Fondo de celebración para el menú final (`GAME_FINISHED`): halo dorado y chispas festivas
 * orbitando y subiendo detrás de la tarjeta del ganador (sin recomposiciones por frame).
 */
@Composable
fun VictoryCelebrationBackdrop(
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "victory_celebration_loop")
    val burstPhaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "victory_burst_phase"
    )
    val haloScaleState = infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "victory_halo_scale"
    )

    Canvas(modifier = modifier) {
        val burstPhase = burstPhaseState.value
        val haloScale = haloScaleState.value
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
        val liftPx = 18.dp.toPx()
        val bigR = 3.4.dp.toPx()
        val smallR = 2.2.dp.toPx()
        for (i in 0 until confettiCount) {
            val angle = (i * (2f * PI / confettiCount)) + burstPhase * 2.2f
            val cycle = (burstPhase * 1.4f + i * 0.13f) % 1f
            val dist = size.minDimension * (0.16f + 0.42f * cycle)
            val px = center.x + cos(angle).toFloat() * dist
            val py = center.y + sin(angle).toFloat() * dist - cycle * liftPx
            val alpha = (1f - cycle).coerceIn(0f, 1f) * 0.85f
            val color = when (i % 3) {
                0 -> QuitoGold
                1 -> RoseGlow
                else -> Color.White
            }
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = if (i % 2 == 0) bigR else smallR,
                center = Offset(px, py)
            )
        }
    }
}

@Preview(name = "Fondo Ambiental Nocturno con Niebla y Partículas", showBackground = true, backgroundColor = 0xFF0E0509)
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
