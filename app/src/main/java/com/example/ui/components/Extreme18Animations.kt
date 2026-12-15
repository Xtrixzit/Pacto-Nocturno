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
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChallengeIntensity
import com.example.ui.theme.ChullaVidaTheme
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

    Canvas(modifier = modifier) {
        val emberPhase = emberPhaseState.value
        val auraPulse = auraPulseState.value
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
        for (idx in particles.indices) {
            val p = particles[idx]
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
            val pos = Offset(x, y)

            drawCircle(
                color = baseColor.copy(alpha = alpha * 0.35f),
                radius = r * 2.1f,
                center = pos
            )
            drawCircle(
                color = baseColor.copy(alpha = alpha),
                radius = r,
                center = pos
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
    val glowAlphaState = infiniteTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "border_glow_alpha"
    )

    Canvas(modifier = modifier) {
        val glowAlpha = glowAlphaState.value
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
    isCouplesMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "extreme18_pill_pulse")
    val pulseScaleState = infiniteTransition.animateFloat(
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
                val pulseScale = pulseScaleState.value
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
    val popInScale = remember { Animatable(0.45f) }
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
                    modifier = Modifier
                        .size(190.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Anillos de energía detrás del diablito
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    CrimsonPrimary.copy(alpha = 0.55f),
                                    QuitoGold.copy(alpha = 0.20f),
                                    Color.Transparent
                                ),
                                center = c,
                                radius = size.minDimension * 0.48f
                            ),
                            radius = size.minDimension * 0.48f,
                            center = c
                        )
                        drawCircle(
                            color = QuitoGold.copy(alpha = 0.55f),
                            radius = size.minDimension * 0.36f,
                            center = c,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    // Globos de risa animándose alrededor (GPU graphicsLayer en vez de relayout)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = QuitoGold,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = 8.dp, y = 16.dp)
                            .graphicsLayer {
                                translationY = bubbleFloatState.value.dp.toPx()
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
                                translationY = (-bubbleFloatState.value * 0.7f).dp.toPx()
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

                    // Emoji del diablito riéndose y saltando
                    Text(
                        text = "😈",
                        fontSize = 96.sp,
                        modifier = Modifier
                            .graphicsLayer {
                                val squash = laughSquashState.value
                                translationY = laughJumpYState.value.dp.toPx()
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

