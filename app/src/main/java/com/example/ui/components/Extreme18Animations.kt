package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChallengeIntensity
import com.example.ui.theme.ChullaVidaTheme
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DeckRed
import com.example.ui.theme.DustyRoseText
import com.example.ui.theme.InkBlack
import com.example.ui.theme.NightObsidian
import com.example.ui.theme.PearlText
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.RoseContainerDark
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetWineSurface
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
 * Fondo animado exclusivo para cartas extremas (+18) con caché de pinceles y transformaciones
 * por GPU (`drawWithCache`) para evitar asignaciones de memoria durante la animación:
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
            animationSpec = tween(durationMillis = 920, easing = FastOutSlowInEasing)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "extreme18_embers_loop")
    val emberPhaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ember_cycle"
    )
    val auraPulseState = infiniteTransition.animateFloat(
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

    Box(
        modifier = modifier.drawWithCache {
            val center = Offset(size.width / 2f, size.height * 0.44f)
            val maxRingRadius = size.minDimension * 0.68f
            val auraRadius = (maxRingRadius * 0.95f).coerceAtLeast(1f)
            val auraBrush = Brush.radialGradient(
                colors = listOf(
                    CrimsonPrimary.copy(alpha = 0.28f),
                    QuitoGold.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = center,
                radius = auraRadius
            )
            val stroke1MaxPx = 5.dp.toPx()
            val stroke2MaxPx = 3.5.dp.toPx()
            val minStrokePx = 1.dp.toPx()
            val radiiPx = FloatArray(particles.size) { particles[it].radiusDp.dp.toPx() }
            val haloRadiiPx = FloatArray(particles.size) { particles[it].radiusDp.dp.toPx() * 2.1f }
            val swayPx = FloatArray(particles.size) { particles[it].swayAmplitudeDp.dp.toPx() }

            onDrawBehind {
                val emberPhase = emberPhaseState.value
                val auraPulse = auraPulseState.value

                // Aura radial pulsante pre-cacheada
                drawCircle(
                    brush = auraBrush,
                    radius = auraRadius,
                    center = center,
                    alpha = auraPulse
                )

                // Onda expansiva doble al revelar la carta +18
                val sw = shockwaveProgress.value
                if (sw in 0.01f..0.99f) {
                    val r1 = maxRingRadius * (0.20f + 0.95f * sw)
                    val alpha1 = (1f - sw).coerceIn(0f, 1f)
                    drawCircle(
                        color = QuitoGold,
                        radius = r1,
                        center = center,
                        alpha = 0.72f * alpha1,
                        style = Stroke(width = (stroke1MaxPx * (1f - sw * 0.65f)).coerceAtLeast(minStrokePx))
                    )

                    val sw2 = ((sw - 0.14f) / 0.86f).coerceIn(0f, 1f)
                    if (sw2 > 0f) {
                        val r2 = maxRingRadius * (0.15f + 0.92f * sw2)
                        val alpha2 = (1f - sw2).coerceIn(0f, 1f)
                        drawCircle(
                            color = RoseGlow,
                            radius = r2,
                            center = center,
                            alpha = 0.80f * alpha2,
                            style = Stroke(width = (stroke2MaxPx * (1f - sw2 * 0.5f)).coerceAtLeast(minStrokePx))
                        )
                    }
                }

                // Chispas / brasas ascendentes continuas
                for (idx in particles.indices) {
                    val p = particles[idx]
                    val progress = (emberPhase * p.speedMultiplier + p.phaseOffset) % 1f
                    val y = size.height * (1.02f - 1.08f * progress)
                    val sway = sin(progress * 2f * PI + p.phaseOffset * 6f).toFloat() * swayPx[idx]
                    val x = (size.width * p.startXFraction + sway).coerceIn(0f, size.width)
                    val fadeIn = (progress / 0.18f).coerceIn(0f, 1f)
                    val fadeOut = ((1f - progress) / 0.25f).coerceIn(0f, 1f)
                    val alpha = fadeIn * fadeOut * (0.45f + 0.45f * auraPulse)
                    val baseColor = if (p.isGold) QuitoGold else RoseGlow
                    val pos = Offset(x, y)

                    drawCircle(
                        color = baseColor,
                        radius = haloRadiiPx[idx],
                        center = pos,
                        alpha = alpha * 0.35f
                    )
                    drawCircle(
                        color = baseColor,
                        radius = radiiPx[idx],
                        center = pos,
                        alpha = alpha
                    )
                }
            }
        }
    )
}

/**
 * Superposición de destello metálico diagonal y borde pulsante sobre el cuerpo de la carta +18
 * optimizada con `drawWithCache` y `clipPath`.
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
            animationSpec = tween(durationMillis = 820, delayMillis = 200, easing = FastOutSlowInEasing)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "extreme18_border_glow")
    val glowAlphaState = infiniteTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "border_glow_alpha"
    )

    Box(
        modifier = modifier.drawWithCache {
            val corner = CornerRadius(22.dp.toPx(), 22.dp.toPx())
            val borderInset = 1.dp.toPx()
            val borderTopLeft = Offset(borderInset, borderInset)
            val borderSize = Size(
                (size.width - borderInset * 2f).coerceAtLeast(0f),
                (size.height - borderInset * 2f).coerceAtLeast(0f)
            )
            val borderStroke = Stroke(width = 2.6.dp.toPx())
            val borderBrush = Brush.linearGradient(
                colors = listOf(QuitoGold, RoseGlow.copy(alpha = 0.85f), QuitoGold),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
            val bandW = (size.width * 0.42f).coerceAtLeast(1f)
            val sheenBrush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    QuitoGold.copy(alpha = 0.24f),
                    Color.White.copy(alpha = 0.26f),
                    Color.Transparent
                ),
                start = Offset(-bandW, 0f),
                end = Offset(bandW, size.height * 0.75f)
            )
            val cardClipPath = Path().apply {
                addRoundRect(
                    RoundRect(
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
                drawRoundRect(
                    brush = borderBrush,
                    topLeft = borderTopLeft,
                    size = borderSize,
                    cornerRadius = corner,
                    alpha = glowAlpha,
                    style = borderStroke
                )

                val progress = sheenAnim.value
                if (progress in -0.45f..1.55f) {
                    val shiftX = size.width * progress
                    clipPath(cardClipPath) {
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
 * Insignia superior animada estilo joya nocturna que anuncia un reto o pregunta extrema +18.
 */
@Composable
fun Extreme18AlertPill(
    isDare: Boolean,
    isCouplesMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "extreme18_pill_pulse")
    val pulseScaleState = infiniteTransition.animateFloat(
        initialValue = 0.975f,
        targetValue = 1.038f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pill_pulse_scale"
    )
    val rimBrush = remember {
        Brush.horizontalGradient(
            listOf(
                QuitoGold.copy(alpha = 0.92f),
                RoseGlow,
                QuitoGold.copy(alpha = 0.92f)
            )
        )
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                val pulseScale = pulseScaleState.value
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .testTag("extreme_18_alert_pill"),
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        shadowElevation = 8.dp,
        border = BorderStroke(1.5.dp, rimBrush)
    ) {
        Box(
            modifier = Modifier.background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF641528), RoseContainerDark, CrimsonDeep)
                )
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Whatshot,
                    contentDescription = null,
                    tint = QuitoGold,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = when {
                        isCouplesMode && isDare -> "ALERTA: PASIÓN EN PAREJA +18"
                        isCouplesMode -> "ALERTA: CONFESIÓN ÍNTIMA +18"
                        isDare -> "ALERTA: RETO EXTREMO +18"
                        else -> "ALERTA: PREGUNTA PICANTE +18"
                    },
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
}

@Preview(name = "Reto Extremo +18 Animado", showBackground = true, backgroundColor = 0xFF0E0509)
@Composable
private fun Extreme18RevealPreview() {
    ChullaVidaTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Extreme18BackdropEffects(
                cardKey = "preview_18",
                modifier = Modifier.matchParentSize()
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Extreme18AlertPill(isDare = true)
                ChallengeDeckCardShell(
                    intensity = ChallengeIntensity.PICANTE_18,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Extreme18CardSheenOverlay(
                        cardKey = "preview_18",
                        modifier = Modifier.matchParentSize()
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "RETO +18",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        ChallengeDeckEmblem(
                            intensity = ChallengeIntensity.PICANTE_18,
                            modifier = Modifier.size(84.dp)
                        )
                        Text(
                            text = "Reto extremo +18 con giro 3D, ondas expansivas y chispas.",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * Pantalla previa de suspenso (~1.3 s, o tocable para destapar al instante) que muestra un emoji
 * de diablito (`😈`) riéndose y animándose antes de revelar la carta extrema +18.
 */
@Composable
fun Extreme18DevilLaughIntro(
    playerName: String,
    isDare: Boolean,
    onSkipToReveal: () -> Unit,
    isCouplesMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val popInScale = remember { Animatable(0.55f) }
    val density = LocalDensity.current.density
    LaunchedEffect(Unit) {
        popInScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    val laughTransition = rememberInfiniteTransition(label = "devil_laugh_loop")
    val laughJumpYState = laughTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 480
                0f at 0
                -18f at 95
                3f at 185
                -14f at 285
                2f at 375
                0f at 480
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "devil_jump_y"
    )
    val laughTiltZState = laughTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 190, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "devil_tilt_z"
    )
    val laughSquashState = laughTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 160, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "devil_squash"
    )
    val bubbleFloatState = laughTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "devil_bubble_float"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .graphicsLayer {
                scaleX = popInScale.value
                scaleY = popInScale.value
            }
            .clickable(onClick = onSkipToReveal)
            .testTag("extreme_18_devil_laugh_intro"),
        shape = RoundedCornerShape(26.dp),
        color = VelvetBurgundy,
        shadowElevation = 14.dp,
        border = BorderStroke(2.dp, QuitoGold)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            CrimsonPrimary.copy(alpha = 0.45f),
                            VelvetWineSurface,
                            NightObsidian
                        )
                    )
                )
                .padding(horizontal = 24.dp, vertical = 34.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Extreme18AlertPill(isDare = isDare, isCouplesMode = isCouplesMode)

                Box(
                    modifier = Modifier.size(190.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Anillos de energía pre-cacheados detrás del diablito
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .drawWithCache {
                                val c = Offset(size.width / 2f, size.height / 2f)
                                val rOuter = size.minDimension * 0.48f
                                val rRing = size.minDimension * 0.36f
                                val radial = Brush.radialGradient(
                                    colors = listOf(
                                        CrimsonPrimary.copy(alpha = 0.55f),
                                        QuitoGold.copy(alpha = 0.20f),
                                        Color.Transparent
                                    ),
                                    center = c,
                                    radius = rOuter
                                )
                                val ringStroke = Stroke(width = 2.dp.toPx())
                                val ringColor = QuitoGold.copy(alpha = 0.55f)
                                onDrawBehind {
                                    drawCircle(brush = radial, radius = rOuter, center = c)
                                    drawCircle(color = ringColor, radius = rRing, center = c, style = ringStroke)
                                }
                            }
                    )

                    // Globos de risa en formato píldora nocturna
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = QuitoGold,
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = 8.dp, y = 16.dp)
                            .graphicsLayer {
                                translationY = bubbleFloatState.value * density
                            }
                    ) {
                        Text(
                            text = "¡JAJAJA!",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkBlack,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = RoseContainerDark,
                        border = BorderStroke(1.2.dp, RoseGlow),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-10).dp, y = 24.dp)
                            .graphicsLayer {
                                translationY = (-bubbleFloatState.value * 0.7f) * density
                            }
                    ) {
                        Text(
                            text = "+18 🔥",
                            style = MaterialTheme.typography.labelMedium,
                            color = PearlText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = "😈",
                        fontSize = 96.sp,
                        modifier = Modifier
                            .graphicsLayer {
                                val squash = laughSquashState.value
                                translationY = laughJumpYState.value * density
                                rotationZ = laughTiltZState.value
                                scaleX = squash
                                scaleY = 2.08f - squash * 0.96f
                            }
                            .testTag("devil_laugh_emoji")
                    )
                }

                Text(
                    text = "¡Prepárate, $playerName!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PearlText,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isCouplesMode) {
                        "El diablito eligió un momento ardiente para ustedes dos..."
                    } else {
                        "El diablito ya eligió un reto extremo para ti..."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = DustyRoseText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Destapando carta en un segundo • Toca para abrir ya",
                    style = MaterialTheme.typography.labelSmall,
                    color = QuitoGold
                )
            }
        }
    }
}

@Preview(name = "Diablito +18 Riéndose", showBackground = true, backgroundColor = 0xFF0E0509)
@Composable
private fun Extreme18DevilLaughPreview() {
    ChullaVidaTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NightObsidian)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Extreme18DevilLaughIntro(
                playerName = "Camila",
                isDare = true,
                onSkipToReveal = {}
            )
        }
    }
}
