package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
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
 * - Niebla animada multicapa con transiciones suaves de intensidad y modo pareja.
 * - Partículas místicas en profundidad (luciérnagas luminosas, chispas y destellos estelares).
 *
 * Pre-cachea todos los `Brush` radiales normalizados y matrices de transformación dentro de
 * `drawWithCache` para lograr **0 asignaciones de memoria por frame**.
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
            animation = tween(durationMillis = 15500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_drift_phase"
    )
    val mistPhaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 23000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_mist_phase"
    )
    val glowPulseState = infinite.animateFloat(
        initialValue = 0.36f,
        targetValue = 0.80f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambient_glow_pulse"
    )

    val accentBoostState = animateFloatAsState(
        targetValue = when {
            intenseAccent -> 1.28f
            couplesAccent -> 1.15f
            else -> 1f
        },
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "ambient_accent_boost"
    )
    val mistPrimaryTint by animateColorAsState(
        targetValue = if (couplesAccent) WingPink else CrimsonPrimary,
        animationSpec = tween(durationMillis = 520),
        label = "ambient_primary_tint"
    )
    val mistSecondaryTint by animateColorAsState(
        targetValue = if (couplesAccent) RoseGlow else VelvetBurgundy,
        animationSpec = tween(durationMillis = 520),
        label = "ambient_secondary_tint"
    )

    val mistLayers = remember {
        listOf(
            MysticMistLayer(0.24f, 0.16f, 0.78f, 0.38f, 0.12f, 0.04f, 1.0f, 0.2f, 0.24f, 0),
            MysticMistLayer(0.76f, 0.34f, 0.82f, 0.42f, 0.14f, 0.05f, 1.0f, 1.9f, 0.20f, 1),
            MysticMistLayer(0.32f, 0.62f, 0.88f, 0.44f, 0.15f, 0.04f, 1.0f, 3.6f, 0.22f, 2),
            MysticMistLayer(0.66f, 0.88f, 0.96f, 0.46f, 0.11f, 0.05f, 1.0f, 5.0f, 0.25f, 0),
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
                val topCenter = Offset(size.width * 0.5f, size.height * 0.13f)
                val haloRadius = size.maxDimension * 0.56f
                val densityPx = density

                val particleRadiiPx = FloatArray(particles.size) { idx ->
                    particles[idx].radiusDp * densityPx
                }
                val particleHaloRadiiPx = FloatArray(particles.size) { idx ->
                    particles[idx].radiusDp * densityPx * 2.55f
                }
                val particleDriftPx = FloatArray(particles.size) { idx ->
                    particles[idx].driftDp * densityPx
                }
                val particleRayStrokePx = FloatArray(particles.size) { idx ->
                    (particles[idx].radiusDp * densityPx * 0.45f).coerceAtLeast(1f)
                }
                val particleColors = arrayOf(
                    QuitoGold,
                    RoseGlow,
                    WingPink,
                    Color(0xFFFFD8EC)
                )

                val unitRadius = 100f
                fun buildMistUnitBrush(color: Color): Brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = 0.95f),
                        color.copy(alpha = 0.36f),
                        Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = unitRadius
                )

                val topHaloBrush = Brush.radialGradient(
                    colors = listOf(
                        mistPrimaryTint.copy(alpha = 0.24f),
                        QuitoGold.copy(alpha = 0.09f),
                        Color.Transparent
                    ),
                    center = topCenter,
                    radius = haloRadius
                )
                val mistUnitBrushes = arrayOf(
                    buildMistUnitBrush(mistPrimaryTint),
                    buildMistUnitBrush(mistSecondaryTint),
                    buildMistUnitBrush(CrimsonDeep),
                    buildMistUnitBrush(QuitoGold)
                )

                onDrawBehind {
                    val glowPulse = glowPulseState.value
                    val mistPhase = mistPhaseState.value
                    val driftPhase = driftPhaseState.value
                    val accentBoost = accentBoostState.value

                    // Halo místico superior pre-cacheado
                    drawCircle(
                        brush = topHaloBrush,
                        radius = haloRadius,
                        center = topCenter,
                        alpha = (0.58f * glowPulse * accentBoost).coerceIn(0f, 1f)
                    )

                    // Niebla animada multicapa con transformación en GPU (0 asignaciones por frame)
                    for (i in mistLayers.indices) {
                        val layer = mistLayers[i]
                        val angle = mistPhase * layer.speedFactor + layer.phaseOffset
                        val cx = size.width * (layer.baseXFraction + sin(angle) * layer.xOrbitFraction)
                        val cy = size.height * (layer.baseYFraction + cos(angle * 0.8f) * layer.yOrbitFraction)
                        val rx = (size.width * layer.widthMultiplier) / unitRadius
                        val ry = (size.height * layer.heightMultiplier) / unitRadius
                        val mistBrush = mistUnitBrushes[layer.tintKind.coerceIn(0, mistUnitBrushes.lastIndex)]
                        val layerAlpha = (layer.baseAlpha * (0.74f + 0.26f * glowPulse) * accentBoost)
                            .coerceAtMost(0.32f)

                        withTransform({
                            translate(left = cx, top = cy)
                            scale(scaleX = rx, scaleY = ry, pivot = Offset.Zero)
                        }) {
                            drawCircle(
                                brush = mistBrush,
                                radius = unitRadius,
                                center = Offset.Zero,
                                alpha = layerAlpha
                            )
                        }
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

                        val baseColor = particleColors[pItem.tintType.coerceIn(0, particleColors.lastIndex)]
                        val alpha = (fadeIn * fadeOut * twinkle * (0.28f + 0.26f * glowPulse) * accentBoost)
                            .coerceAtMost(0.76f)
                        val r = particleRadiiPx[i]
                        val center = Offset(x, y)

                        drawCircle(
                            color = baseColor,
                            radius = particleHaloRadiiPx[i],
                            center = center,
                            alpha = alpha * 0.22f
                        )
                        drawCircle(
                            color = baseColor,
                            radius = r,
                            center = center,
                            alpha = alpha
                        )

                        if (pItem.isStarSparkle && twinkle > 0.72f) {
                            val rayLen = r * (2.6f + 1.1f * twinkle)
                            val rayAlpha = (alpha * 0.75f).coerceAtMost(0.65f)
                            val strokeW = particleRayStrokePx[i]
                            drawLine(
                                color = Color.White,
                                start = Offset(x - rayLen, y),
                                end = Offset(x + rayLen, y),
                                strokeWidth = strokeW,
                                alpha = rayAlpha
                            )
                            drawLine(
                                color = Color.White,
                                start = Offset(x, y - rayLen),
                                end = Offset(x, y + rayLen),
                                strokeWidth = strokeW,
                                alpha = rayAlpha
                            )
                        }
                    }
                }
            }
    )
}

/**
 * Envuelve tarjetas, secciones y botones de cada menú para que entren con un desplazamiento
 * elástico escalonado (`staggered spring`) ágil y sin recomponer ni recalcular píxeles por frame.
 */
@Composable
fun AnimatedMenuEntrance(
    menuKey: Any,
    index: Int = 0,
    initialScale: Float = 0.955f,
    slideDp: Float = 16f,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val progress = remember(menuKey, index) { Animatable(0f) }
    val slidePx = with(LocalDensity.current) { slideDp.dp.toPx() }

    LaunchedEffect(menuKey, index) {
        progress.snapTo(0f)
        val delayMs = (index.coerceIn(0, 6) * 24L)
        if (delayMs > 0L) delay(delayMs)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = 460f
            )
        )
    }

    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p.coerceIn(0f, 1f)
            translationY = (1f - p) * slidePx
            val sc = initialScale + (1f - initialScale) * p
            scaleX = sc
            scaleY = sc
        },
        content = content
    )
}

/**
 * Destello metálico diagonal y borde brillante animado reutilizable para cabeceras y tarjetas
 * destacadas de cada menú (cero asignaciones por frame gracias a `drawWithCache` + `clipPath`).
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
        initialValue = -0.55f,
        targetValue = 1.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = sweepDurationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "menu_sheen_sweep"
    )
    val glowAlphaState = infinite.animateFloat(
        initialValue = 0.24f,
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
            val borderBrush = Brush.linearGradient(
                colors = listOf(
                    accentColor,
                    secondaryColor.copy(alpha = 0.75f),
                    accentColor
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
            val bandW = (size.width * 0.36f).coerceAtLeast(1f)
            val sheenBrush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    accentColor.copy(alpha = 0.14f),
                    Color.White.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                start = Offset(-bandW, 0f),
                end = Offset(bandW, size.height * 0.75f)
            )
            val clipRoundedPath = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = 0f,
                        top = 0f,
                        right = size.width,
                        bottom = size.height,
                        cornerRadius = corner
                    )
                )
            }

            onDrawBehind {
                val glowAlpha = glowAlphaState.value
                val sheenProgress = sheenProgressState.value

                drawRoundRect(
                    brush = borderBrush,
                    topLeft = borderTopLeft,
                    size = borderSize,
                    cornerRadius = corner,
                    alpha = glowAlpha,
                    style = stroke
                )

                if (sheenProgress in -0.45f..1.45f) {
                    val shiftX = size.width * sheenProgress
                    clipPath(clipRoundedPath) {
                        withTransform({
                            translate(left = shiftX, top = 0f)
                        }) {
                            drawRect(
                                brush = sheenBrush,
                                topLeft = Offset(-bandW, 0f),
                                size = Size(bandW * 2f, size.height)
                            )
                        }
                    }
                }
            }
        }
    )
}

/**
 * Envuelve botones o acciones principales con respuesta táctil elástica de resorte (`spring`)
 * y pulso sutil cuando está listo para avanzar (`pulseWhenReady == true`).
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
        targetValue = if (isPressed) 0.955f else 1f,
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
            targetValue = 1.018f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 920, easing = FastOutSlowInEasing),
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
 * orbitando y subiendo detrás de la tarjeta del ganador con cero asignaciones por frame.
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

    Box(
        modifier = modifier.drawWithCache {
            val center = Offset(size.width * 0.5f, size.height * 0.36f)
            val baseR = size.minDimension * 0.56f
            val liftPx = 18.dp.toPx()
            val bigR = 3.4.dp.toPx()
            val smallR = 2.2.dp.toPx()
            val unitHaloBrush = Brush.radialGradient(
                colors = listOf(
                    QuitoGold.copy(alpha = 0.28f),
                    CrimsonPrimary.copy(alpha = 0.16f),
                    Color.Transparent
                ),
                center = Offset.Zero,
                radius = baseR.coerceAtLeast(1f)
            )
            val confettiColors = arrayOf(QuitoGold, RoseGlow, Color.White)
            val confettiCount = 14

            onDrawBehind {
                val burstPhase = burstPhaseState.value
                val haloScale = haloScaleState.value

                withTransform({
                    translate(left = center.x, top = center.y)
                    scale(scaleX = haloScale, scaleY = haloScale, pivot = Offset.Zero)
                }) {
                    drawCircle(
                        brush = unitHaloBrush,
                        radius = baseR,
                        center = Offset.Zero
                    )
                }

                for (i in 0 until confettiCount) {
                    val angle = (i * (2f * PI / confettiCount)) + burstPhase * 2.2f
                    val cycle = (burstPhase * 1.4f + i * 0.13f) % 1f
                    val dist = size.minDimension * (0.16f + 0.42f * cycle)
                    val px = center.x + cos(angle).toFloat() * dist
                    val py = center.y + sin(angle).toFloat() * dist - cycle * liftPx
                    val alpha = (1f - cycle).coerceIn(0f, 1f) * 0.85f
                    drawCircle(
                        color = confettiColors[i % 3],
                        radius = if (i % 2 == 0) bigR else smallR,
                        center = Offset(px, py),
                        alpha = alpha
                    )
                }
            }
        }
    )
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
