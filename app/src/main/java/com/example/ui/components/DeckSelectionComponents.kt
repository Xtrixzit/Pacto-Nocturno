package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RegionalProfile
import com.example.data.model.ChallengeIntensity
import com.example.data.model.CouplesFocus
import com.example.ui.theme.ChullaVidaTheme
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DeckBlue
import com.example.ui.theme.DeckBlueDark
import com.example.ui.theme.DeckGreen
import com.example.ui.theme.DeckGreenDark
import com.example.ui.theme.DeckRed
import com.example.ui.theme.DeckRedDark
import com.example.ui.theme.DustyRoseText
import com.example.ui.theme.InkBlack
import com.example.ui.theme.NightObsidian
import com.example.ui.theme.PearlText
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.RoseContainerDark
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.VelvetBorder
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetWineSurface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Envuelve cada mazo de selección con cartas apiladas visibles detrás, brillo sutil y respuesta
 * táctil elástica al presionar.
 */
@Composable
fun StackedDeckCardFrame(
    intensity: ChallengeIntensity,
    isSelectedPending: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScaleState = animateFloatAsState(
        targetValue = when {
            isSelectedPending -> 1.07f
            isPressed -> 0.94f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "deck_press_scale"
    )
    val pressLiftYState = animateFloatAsState(
        targetValue = when {
            isSelectedPending -> -10f
            isPressed -> 4f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 140),
        label = "deck_press_lift"
    )

    val liftYPx = with(LocalDensity.current) { pressLiftYState.value.dp.toPx() }
    val tiltXState = animateFloatAsState(
        targetValue = if (isPressed) 5f else 0f,
        animationSpec = tween(durationMillis = 120),
        label = "deck_press_tilt_x"
    )

    val (backTop, backBottom) = when (intensity) {
        ChallengeIntensity.SUAVE -> DeckBlue to DeckBlueDark
        ChallengeIntensity.INTERMEDIO -> DeckGreen to DeckGreenDark
        ChallengeIntensity.PICANTE_18 -> DeckRed to DeckRedDark
    }

    val shimmerPhaseState: State<Float> = if (intensity != ChallengeIntensity.SUAVE) {
        val shimmerTransition = rememberInfiniteTransition(label = "deck_shimmer_loop")
        shimmerTransition.animateFloat(
            initialValue = -0.55f,
            targetValue = 1.75f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (intensity == ChallengeIntensity.PICANTE_18) 2600 else 3600,
                    delayMillis = intensity.ordinal * 450,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "deck_shimmer_phase"
        )
    } else {
        remember { mutableFloatStateOf(-1f) }
    }

    Box(
        modifier = modifier.graphicsLayer {
            val sc = pressScaleState.value
            scaleX = sc
            scaleY = sc
            translationY = liftYPx
            rotationX = tiltXState.value
            cameraDistance = 14f * density
        }
    ) {
        // Carta trasera #2 (fondo del mazo)
        Surface(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .graphicsLayer {
                    rotationZ = -4.2f
                    translationX = -3.dp.toPx()
                    translationY = 6.dp.toPx()
                },
            shape = RoundedCornerShape(22.dp),
            color = backBottom.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
        ) {}

        // Carta trasera #1 (intermedia del mazo)
        Surface(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 2.dp, vertical = 1.dp)
                .graphicsLayer {
                    rotationZ = 3.2f
                    translationX = 3.dp.toPx()
                    translationY = 3.dp.toPx()
                },
            shape = RoundedCornerShape(22.dp),
            color = backTop.copy(alpha = 0.58f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f))
        ) {}

        // Carta superior interactiva
        Surface(
            modifier = Modifier
                .matchParentSize()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .testTag("deck_card_${intensity.name.lowercase()}"),
            shape = RoundedCornerShape(22.dp),
            shadowElevation = if (isSelectedPending) 14.dp else 8.dp,
            border = BorderStroke(
                width = if (isSelectedPending) 2.2.dp else 1.2.dp,
                color = if (isSelectedPending) QuitoGold else Color.White.copy(alpha = 0.28f)
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(backTop, backBottom)))
            ) {
                // Marco interior y destello diagonal pre-cacheado
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .drawWithCache {
                            val inset = 9.dp.toPx()
                            val rectW = (size.width - inset * 2).coerceAtLeast(0f)
                            val rectH = (size.height - inset * 2).coerceAtLeast(0f)
                            val borderInk = InkBlack.copy(alpha = 0.74f)
                            val innerCorner = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                            val innerStroke = Stroke(width = 1.8.dp.toPx())
                            val outerCorner = CornerRadius(22.dp.toPx(), 22.dp.toPx())
                            val cardClip = Path().apply {
                                addRoundRect(RoundRect(0f, 0f, size.width, size.height, outerCorner))
                            }
                            val bandW = (size.width * 0.45f).coerceAtLeast(1f)
                            val sheenAlpha = if (intensity == ChallengeIntensity.PICANTE_18) 0.18f else 0.14f
                            val sheenBrush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = sheenAlpha),
                                    Color.Transparent
                                ),
                                start = Offset(-bandW, 0f),
                                end = Offset(bandW, size.height * 0.7f)
                            )

                            onDrawBehind {
                                drawRoundRect(
                                    color = borderInk,
                                    topLeft = Offset(inset, inset),
                                    size = Size(rectW, rectH),
                                    cornerRadius = innerCorner,
                                    style = innerStroke
                                )

                                val shimmerPhase = shimmerPhaseState.value
                                if (intensity != ChallengeIntensity.SUAVE && shimmerPhase in -0.45f..1.45f) {
                                    val shiftX = size.width * shimmerPhase
                                    clipPath(cardClip) {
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

                content()
            }
        }
    }
}

/**
 * Animación detallada de selección de carta (~920 ms, o tocable para abrir al instante):
 * 1. El mazo elegido pasa al centro con foco de luz radial.
 * 2. Se abren 4 naipes en abanico simulando barajado rápido.
 * 3. La carta superior se separa, asciende con halo dorado y gira en 3D antes de destaparse.
 */
@Composable
fun DeckSelectionAnimationOverlay(
    intensity: ChallengeIntensity,
    playerName: String,
    isCouplesMode: Boolean,
    onAnimationFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember(intensity, playerName) { Animatable(0f) }

    LaunchedEffect(intensity, playerName) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 920, easing = FastOutSlowInEasing)
        )
        onAnimationFinished()
    }

    val deckTitle = when {
        isCouplesMode && intensity == ChallengeIntensity.SUAVE -> "CONOCERSE"
        isCouplesMode && intensity == ChallengeIntensity.INTERMEDIO -> "SEDUCCIÓN"
        isCouplesMode -> "PASIÓN +18"
        intensity == ChallengeIntensity.SUAVE -> "SUAVE"
        intensity == ChallengeIntensity.INTERMEDIO -> "PICARDÍA"
        else -> "+18 EXTREMO"
    }
    val (accentColor, darkColor) = when (intensity) {
        ChallengeIntensity.SUAVE -> DeckBlue to DeckBlueDark
        ChallengeIntensity.INTERMEDIO -> DeckGreen to DeckGreenDark
        ChallengeIntensity.PICANTE_18 -> DeckRed to DeckRedDark
    }

    val phaseText by remember(deckTitle, playerName, progress) {
        derivedStateOf {
            val p = progress.value
            when {
                p < 0.35f -> "Barajando mazo $deckTitle..."
                p < 0.75f -> "Eligiendo carta para $playerName..."
                else -> "¡Carta fijada! Destapando..."
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(InkBlack.copy(alpha = 0.82f))
            .clickable(onClick = onAnimationFinished)
            .testTag("deck_selection_animation_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = RoseContainerDark,
                border = BorderStroke(1.5.dp, accentColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (intensity == ChallengeIntensity.PICANTE_18) {
                            Icons.Rounded.Whatshot
                        } else {
                            Icons.Rounded.Style
                        },
                        contentDescription = null,
                        tint = QuitoGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = phaseText,
                        style = MaterialTheme.typography.labelLarge,
                        color = PearlText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(
                modifier = Modifier.size(width = 250.dp, height = 285.dp),
                contentAlignment = Alignment.Center
            ) {
                // Foco luminoso y chispas giratorias pre-cacheados detrás del abanico
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .drawWithCache {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val haloRadius = (size.minDimension * 0.58f).coerceAtLeast(1f)
                            val haloBrush = Brush.radialGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = 0.48f),
                                    QuitoGold.copy(alpha = 0.16f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = haloRadius
                            )
                            val sparkCount = 8
                            val bigR = 4.dp.toPx()
                            val smallR = 2.8.dp.toPx()

                            onDrawBehind {
                                val p = progress.value
                                val fanProgress = sin((p / 0.65f).coerceIn(0f, 1f) * PI).toFloat()
                                val liftProgress = ((p - 0.34f) / 0.42f).coerceIn(0f, 1f)
                                val flipProgress = ((p - 0.74f) / 0.26f).coerceIn(0f, 1f)

                                drawCircle(
                                    brush = haloBrush,
                                    radius = haloRadius,
                                    center = center,
                                    alpha = (0.76f + 0.24f * liftProgress).coerceIn(0f, 1f)
                                )

                                val orbitR = size.minDimension * (0.35f + 0.12f * fanProgress)
                                for (k in 0 until sparkCount) {
                                    val angle = (k * (2f * PI / sparkCount)) + p * 3.4f
                                    val sx = center.x + cos(angle).toFloat() * orbitR
                                    val sy = center.y + sin(angle).toFloat() * orbitR
                                    drawCircle(
                                        color = if (k % 2 == 0) QuitoGold else accentColor,
                                        radius = if (k % 2 == 0) bigR else smallR,
                                        center = Offset(sx, sy),
                                        alpha = 0.75f * (1f - flipProgress * 0.6f)
                                    )
                                }
                            }
                        }
                )

                // 3 cartas secundarias abriéndose en abanico
                val fanAngles = remember { listOf(-19f, -6.5f, 16f) }
                val fanOffsetsX = remember { listOf(-46f, -18f, 42f) }
                val fanOffsetsY = remember { listOf(14f, 5f, 12f) }
                fanAngles.forEachIndexed { idx, maxAngle ->
                    Surface(
                        modifier = Modifier
                            .size(width = 136.dp, height = 196.dp)
                            .graphicsLayer {
                                val p = progress.value
                                val fanProgress = sin((p / 0.65f).coerceIn(0f, 1f) * PI).toFloat()
                                val liftProgress = ((p - 0.34f) / 0.42f).coerceIn(0f, 1f)
                                rotationZ = maxAngle * fanProgress
                                translationX = (fanOffsetsX[idx] * fanProgress).dp.toPx()
                                translationY = (fanOffsetsY[idx] * fanProgress + liftProgress * 18f).dp.toPx()
                                alpha = (0.90f - liftProgress * 0.55f).coerceAtLeast(0.15f)
                                scaleX = 0.92f - idx * 0.02f
                                scaleY = 0.92f - idx * 0.02f
                            },
                        shape = RoundedCornerShape(20.dp),
                        color = darkColor,
                        shadowElevation = 6.dp,
                        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.85f), darkColor))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "?",
                                style = MaterialTheme.typography.displayMedium,
                                color = Color.White.copy(alpha = 0.45f),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Carta elegida que emerge al frente, brilla y comienza giro 3D
                ChallengeDeckCardShell(
                    intensity = intensity,
                    modifier = Modifier
                        .size(width = 152.dp, height = 216.dp)
                        .graphicsLayer {
                            val p = progress.value
                            val liftProgress = ((p - 0.34f) / 0.42f).coerceIn(0f, 1f)
                            val flipProgress = ((p - 0.74f) / 0.26f).coerceIn(0f, 1f)
                            translationY = (-36f * liftProgress).dp.toPx()
                            rotationZ = 4f * sin(p * PI.toFloat())
                            rotationY = 88f * flipProgress
                            val cardScale = 0.94f + 0.18f * liftProgress
                            scaleX = cardScale
                            scaleY = cardScale
                            cameraDistance = 14f * density
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = deckTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        ChallengeDeckEmblem(
                            intensity = intensity,
                            modifier = Modifier.size(66.dp)
                        )
                        NocturnalBadgePill(
                            text = if (intensity == ChallengeIntensity.PICANTE_18) "SIN PIEDAD" else intensity.shotTag,
                            topColor = QuitoGold,
                            bottomColor = Color(0xFFD9902B),
                            borderColor = Color.White.copy(alpha = 0.55f),
                            textColor = InkBlack,
                            fontSize = 11.sp,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 11.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = "Toca en cualquier parte para abrir al instante",
                style = MaterialTheme.typography.labelMedium,
                color = QuitoGold,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Tarjeta compacta de instrucciones rápidas visible en la pantalla de selección de mazos.
 * Permite recordar las reglas del turno al instante o abrir el modal completo en 1 toque.
 */
@Composable
fun QuickTurnInstructionsCard(
    isCouplesMode: Boolean,
    couplesFocus: CouplesFocus = CouplesFocus.MIXTO,
    onOpenFullInstructions: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("quick_turn_instructions_card"),
        shape = RoundedCornerShape(18.dp),
        color = VelvetWineSurface,
        border = BorderStroke(1.dp, VelvetBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = QuitoGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "¿Cómo funciona este turno?",
                            style = MaterialTheme.typography.titleSmall,
                            color = PearlText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Toca un mazo • Cumple o toma shots • Sin vuelta atrás",
                            style = MaterialTheme.typography.labelSmall,
                            color = DustyRoseText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NocturnalActionPill(
                        onClick = onOpenFullInstructions,
                        accentBorderColor = QuitoGold.copy(alpha = 0.72f),
                        topGradientColor = RoseContainerDark,
                        bottomGradientColor = VelvetBurgundy,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 11.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("open_quick_instructions_button")
                    ) {
                        Text(
                            text = "Instrucciones",
                            style = MaterialTheme.typography.labelMedium,
                            color = QuitoGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (expanded) "Ocultar resumen" else "Ver resumen rápido",
                            tint = RoseGlow
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                ) {
                    QuickRuleBullet(
                        emoji = "🃏",
                        text = if (isCouplesMode) {
                            "Enfoque activo (${couplesFocus.label}): Azul para conocerse a fondo (1 shot), Verde de seducción y novedad (2 shots) y Roja Pasión +18 (3-4 shots)."
                        } else {
                            "Azul rompe el hielo (1 shot), Verde sube con Picardía y confesiones sin filtro (2 shots) y Roja +18 mezcla 50% preguntas y 50% retos extremos."
                        }
                    )
                    QuickRuleBullet(
                        emoji = "🔒",
                        text = "Al destapar una carta ya no puedes volver atrás: o la cumples para sumar puntos, o tomas los shots."
                    )
                    QuickRuleBullet(
                        emoji = "🎲",
                        text = if (isCouplesMode) {
                            "En cartas Pasión +18 también puedes girar la Ruleta de Prendas Íntimas si prefieres cambiar el reto."
                        } else {
                            "Si sale 🎲 lanzas los dados para elegir pareja al azar. En +18 puedes girar la Ruleta de Castigos (0 pts)."
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickRuleBullet(
    emoji: String,
    text: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(text = emoji, fontSize = 14.sp)
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = PearlText.copy(alpha = 0.92f)
        )
    }
}

/**
 * Modal de instrucciones completas accesible en medio de una partida sin perder el turno ni el marcador.
 */
@Composable
fun QuickInstructionsDialog(
    regionalProfile: RegionalProfile,
    isCouplesMode: Boolean,
    couplesFocus: CouplesFocus = CouplesFocus.MIXTO,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VelvetBurgundy,
        titleContentColor = PearlText,
        textContentColor = PearlText,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = QuitoGold)
                    Text("Instrucciones del Juego", style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar instrucciones", tint = PearlText)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InstructionModalBlock(
                    icon = Icons.Rounded.AutoAwesome,
                    title = if (isCouplesMode) "Modo Parejas 💘 • ${couplesFocus.label}" else "Modo Fiesta 🔥 (${regionalProfile.styleBadge})",
                    body = if (isCouplesMode) {
                        "Diseñado para 2 personas: tanto si quieren atreverse a conocerse mejor antes de ser pareja como si ya lo son y buscan probar cosas nuevas y reforzar la relación."
                    } else {
                        "Partida grupal con detección automática de género y jerga local (${regionalProfile.defaultPlaceLabel})."
                    }
                )
                InstructionModalBlock(
                    icon = Icons.Rounded.Style,
                    title = "Los 3 Mazos de Intensidad",
                    body = if (isCouplesMode) {
                        "• Azul (Para conocerse · 1 shot): Preguntas profundas, límites y conexión real.\n" +
                            "• Verde (Seducción · 2 shots): Química, cercanía y dinámicas nuevas.\n" +
                            "• Roja (Pasión +18 · 3-4 shots): 50% preguntas sin censura y 50% retos ardientes."
                    } else {
                        "• Azul (Suave · 1 shot): Ideal para romper el hielo y calentar la mesa.\n" +
                            "• Verde (Picardía · 2 shots): Confesiones directas sobre atracción en la mesa, secretos y retos de tensión.\n" +
                            "• Roja (+18 · 3-4 shots): Probabilidad 50/50 entre preguntas calientes y retos extremos con diablito 😈."
                    }
                )
                InstructionModalBlock(
                    icon = Icons.Rounded.Lock,
                    title = "Regla de Oro: Sin Vuelta Atrás",
                    body = "Cuando tocas un mazo se baraja y fija tu carta. No puedes cambiarla ni retroceder: cumple el reto para ganar puntos hacia la meta, o acepta los ${regionalProfile.drinkWordPlural}."
                )
                InstructionModalBlock(
                    icon = Icons.Rounded.Casino,
                    title = "Dados de Pareja y Ruleta de Castigos",
                    body = if (isCouplesMode) {
                        "Si una carta Pasión +18 es demasiado intensa, puedes girar la Ruleta de Prendas Rápidas (0 pts) como alternativa."
                    } else {
                        "En cartas con 🎲 tiras los dados para sortear pareja (75% género opuesto), incluido El Paraíso +18. En +18 también puedes usar la Ruleta de Castigos (0 pts)."
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("close_quick_instructions_button")
            ) {
                Text("¡Listo, a jugar!")
            }
        }
    )
}

@Composable
private fun InstructionModalBlock(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = VelvetWineSurface,
        border = BorderStroke(1.dp, VelvetBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(icon, contentDescription = null, tint = RoseGlow, modifier = Modifier.size(18.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = QuitoGold,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = PearlText
            )
        }
    }
}

@Preview(name = "Animación Selección Mazo Verde", showBackground = true, backgroundColor = 0xFF0E0509)
@Composable
private fun DeckSelectionAnimationPreview() {
    ChullaVidaTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .background(NightObsidian)
        ) {
            DeckSelectionAnimationOverlay(
                intensity = ChallengeIntensity.INTERMEDIO,
                playerName = "Camila",
                isCouplesMode = false,
                onAnimationFinished = {}
            )
        }
    }
}
