package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.TouchApp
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.RegionalCatalog
import com.example.data.RegionalProfile
import com.example.data.RegionalStyleId
import com.example.data.model.GameMode
import com.example.data.model.Player
import com.example.data.model.PunishmentRouletteCatalog
import com.example.data.model.PunishmentRouletteGeometry
import com.example.data.model.PunishmentSpinOption
import com.example.ui.theme.ChullaVidaTheme
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DeckRed
import com.example.ui.theme.DustyRoseText
import com.example.ui.theme.ExitoVerde
import com.example.ui.theme.InkBlack
import com.example.ui.theme.NightObsidian
import com.example.ui.theme.PearlText
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.QuitoGoldDarkContainer
import com.example.ui.theme.RoseContainerDark
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.VelvetBorder
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetWineSurface
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Diálogo modal con la ruleta interactiva de castigos / prendas rápidas (+18)
 * para jugadores que decidan no responder o fallen una carta extrema.
 */
@Composable
fun PunishmentRouletteDialog(
    activePlayer: Player,
    regionalProfile: RegionalProfile,
    selectedPunishment: PunishmentSpinOption?,
    onWheelTick: () -> Unit,
    onSpinLanded: (PunishmentSpinOption) -> Unit,
    onConfirmPunishment: () -> Unit,
    onDismiss: () -> Unit,
    gameMode: GameMode = GameMode.FIESTA,
    partnerName: String? = null
) {
    val options = remember(gameMode) { PunishmentRouletteCatalog.optionsFor(gameMode) }
    val scope = rememberCoroutineScope()
    val rotationAnim = remember { Animatable(0f) }
    val pointerKick = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }

    val currentPointerOption by remember(options) {
        derivedStateOf {
            val idx = PunishmentRouletteGeometry.sliceIndexAtTopPointer(
                rotationDegrees = rotationAnim.value,
                sliceCount = options.size
            )
            options[idx]
        }
    }

    // Dispara tick auditivo/háptico y rebote de la aguja cada vez que cruza una división.
    LaunchedEffect(isSpinning, options.size) {
        if (!isSpinning) return@LaunchedEffect
        snapshotFlow { rotationAnim.value }
            .map { angle ->
                PunishmentRouletteGeometry.sliceIndexAtTopPointer(angle, options.size)
            }
            .distinctUntilChanged()
            .collect {
                onWheelTick()
                scope.launch {
                    pointerKick.snapTo(-16f)
                    pointerKick.animateTo(0f, tween(durationMillis = 95))
                }
            }
    }

    val canSpin = !isSpinning && selectedPunishment == null
    val canDismiss = !isSpinning && selectedPunishment == null

    fun triggerSpin(clockwise: Boolean = true) {
        if (!canSpin || options.isEmpty()) return
        scope.launch {
            isSpinning = true
            val chosenIndex = Random.nextInt(options.size)
            val targetRotation = PunishmentRouletteGeometry.computeTargetRotation(
                currentRotation = rotationAnim.value,
                targetSliceIndex = chosenIndex,
                sliceCount = options.size,
                clockwise = clockwise,
                extraFullSpins = Random.nextInt(5, 8)
            )
            rotationAnim.animateTo(
                targetValue = targetRotation,
                animationSpec = tween(
                    durationMillis = 3600,
                    easing = CubicBezierEasing(0.10f, 0.88f, 0.22f, 1.0f)
                )
            )
            val landedIdx = PunishmentRouletteGeometry.sliceIndexAtTopPointer(
                rotationDegrees = rotationAnim.value,
                sliceCount = options.size
            )
            isSpinning = false
            onSpinLanded(options[landedIdx])
        }
    }

    Dialog(
        onDismissRequest = { if (canDismiss) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = canDismiss,
            dismissOnClickOutside = canDismiss
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp)
                .widthIn(max = 520.dp)
                .testTag("punishment_roulette_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = VelvetBurgundy,
            shadowElevation = 16.dp,
            border = BorderStroke(1.8.dp, QuitoGold.copy(alpha = 0.72f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF2E0B1A), NightObsidian, VelvetBurgundy)
                        )
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cabecera modal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RoseContainerDark,
                        border = BorderStroke(1.dp, QuitoGold.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = if (gameMode == GameMode.PAREJAS) {
                                "💘 RULETA DE PAREJA +18"
                            } else {
                                "🎡 RULETA DE CASTIGOS +18"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = QuitoGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    if (canDismiss) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("close_punishment_roulette_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cerrar ruleta de castigos",
                                tint = DustyRoseText
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Prenda rápida para ${activePlayer.avatarEmoji} ${activePlayer.name}",
                        style = MaterialTheme.typography.titleLarge,
                        color = PearlText,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (selectedPunishment == null) {
                            "¿Pasas o fallaste el +18? Gira o desliza la ruleta para revelar tu castigo."
                        } else if (gameMode == GameMode.PAREJAS) {
                            "Prenda asignada en pareja. Cúmplela para pasar al siguiente turno (0 pts)."
                        } else {
                            "Castigo asignado. Cúmplelo en la mesa para pasar al siguiente turno (0 pts)."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = DustyRoseText,
                        textAlign = TextAlign.Center
                    )
                }

                // Indicador en vivo bajo la aguja mientras gira
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSpinning) RoseContainerDark else VelvetWineSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isSpinning || selectedPunishment != null) QuitoGold else VelvetBorder
                    )
                ) {
                    Text(
                        text = when {
                            selectedPunishment != null ->
                                "${selectedPunishment.wheelEmoji} ${selectedPunishment.resolvedTitle(regionalProfile, partnerName)}"
                            isSpinning ->
                                "${currentPointerOption.wheelEmoji} ${currentPointerOption.wheelShortLabel}"
                            else ->
                                "👆 Toca GIRAR o desliza el disco"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selectedPunishment != null) QuitoGold else PearlText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                // Ruleta circular interactiva (lee estados dentro del Canvas sin recomponer durante el giro)
                InteractivePunishmentWheel(
                    options = options,
                    rotationState = rotationAnim.asState(),
                    pointerKickState = pointerKick.asState(),
                    canInteract = canSpin,
                    isSpinning = isSpinning,
                    onFlickOrTapSpin = { clockwise -> triggerSpin(clockwise) },
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .widthIn(max = 310.dp)
                        .aspectRatio(1f)
                        .testTag("punishment_roulette_wheel")
                )

                // Tarjeta de resultado o botón principal de giro
                AnimatedVisibility(
                    visible = selectedPunishment != null,
                    enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.92f)
                ) {
                    val outcome = selectedPunishment ?: return@AnimatedVisibility
                    PunishmentOutcomeCard(
                        option = outcome,
                        regionalProfile = regionalProfile,
                        partnerName = partnerName,
                        modifier = Modifier.testTag("punishment_result_card")
                    )
                }

                if (selectedPunishment != null) {
                    Button(
                        onClick = onConfirmPunishment,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("confirm_punishment_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ExitoVerde,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Castigo Cumplido (0 pts • Siguiente)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Button(
                        onClick = { triggerSpin(clockwise = true) },
                        enabled = canSpin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("spin_punishment_roulette_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = QuitoGold,
                            contentColor = InkBlack,
                            disabledContainerColor = VelvetWineSurface,
                            disabledContentColor = RoseGlow
                        )
                    ) {
                        Icon(
                            imageVector = if (isSpinning) Icons.Rounded.Casino else Icons.Rounded.TouchApp,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSpinning) "Girando ruleta..." else "¡Girar Ruleta de Castigos!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractivePunishmentWheel(
    options: List<PunishmentSpinOption>,
    rotationState: State<Float>,
    pointerKickState: State<Float>,
    canInteract: Boolean,
    isSpinning: Boolean,
    onFlickOrTapSpin: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    var accumulatedDragX by remember { mutableFloatStateOf(0f) }

    val sliceColors = remember {
        listOf(
            Color(0xFFB81432), // Carmesí intenso
            Color(0xFF3E1028), // Ciruela oscuro
            Color(0xFF8C0D24), // Vino profundo
            Color(0xFF280918), // Obsidiana rosa
            Color(0xFFD1284B), // Rubí neón
            Color(0xFF4D1532), // Terciopelo púrpura
            Color(0xFF7D1128), // Borgoña nocturno
            Color(0xFF3A1D0E)  // Ámbar oscuro dorado
        )
    }

    val emojiStyle = remember {
        TextStyle(
            fontSize = 18.sp,
            color = PearlText,
            textAlign = TextAlign.Center
        )
    }
    val labelStyle = remember {
        TextStyle(
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = PearlText,
            textAlign = TextAlign.Center
        )
    }

    val measuredSlices = remember(options) {
        options.map { opt ->
            textMeasurer.measure(opt.wheelEmoji, emojiStyle) to
                textMeasurer.measure(opt.wheelShortLabel, labelStyle)
        }
    }

    Box(
        modifier = modifier
            .pointerInput(canInteract) {
                if (!canInteract) return@pointerInput
                detectDragGestures(
                    onDragStart = { accumulatedDragX = 0f },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        accumulatedDragX += dragAmount.x
                    },
                    onDragEnd = {
                        if (abs(accumulatedDragX) > 22f) {
                            onFlickOrTapSpin(accumulatedDragX >= 0f)
                        }
                        accumulatedDragX = 0f
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val diameter = size.minDimension
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outerRadius = diameter * 0.455f
                    val wheelRadius = outerRadius * 0.90f
                    val topLeft = Offset(center.x - wheelRadius, center.y - wheelRadius)
                    val wheelSize = Size(wheelRadius * 2f, wheelRadius * 2f)
                    val sweep = if (options.isNotEmpty()) 360f / options.size else 360f

                    val outerGlowBrush = Brush.radialGradient(
                        colors = listOf(
                            CrimsonPrimary.copy(alpha = 0.42f),
                            QuitoGold.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = outerRadius * 1.12f
                    )
                    val outerRimBrush = Brush.sweepGradient(
                        colors = listOf(QuitoGold, CrimsonPrimary, QuitoGold, RoseGlow, QuitoGold),
                        center = center
                    )
                    val rimStroke = Stroke(width = 6.dp.toPx())
                    val innerRingStroke = Stroke(width = 2.2.dp.toPx())
                    val dividerWidth = 2.dp.toPx()
                    val pegRadius = 3.2.dp.toPx()
                    val pegOrbit = outerRadius * 0.945f

                    val needleTipY = center.y - wheelRadius + 10.dp.toPx()
                    val needleBaseY = center.y - outerRadius - 6.dp.toPx()
                    val needlePivot = Offset(center.x, needleBaseY)
                    val needleCapCenter = Offset(center.x, needleBaseY + 2.dp.toPx())
                    val needleCapRadius = 5.5.dp.toPx()
                    val needleStroke = Stroke(width = 2.dp.toPx())
                    val pointerPath = Path().apply {
                        moveTo(center.x, needleTipY)
                        lineTo(center.x - 13.dp.toPx(), needleBaseY)
                        lineTo(center.x + 13.dp.toPx(), needleBaseY)
                        close()
                    }

                    onDrawBehind {
                        val rotationDegrees = rotationState.value
                        val pointerKickDegrees = pointerKickState.value

                        // Resplandor exterior
                        drawCircle(
                            brush = outerGlowBrush,
                            radius = outerRadius * 1.12f,
                            center = center
                        )

                        // Aro metálico exterior oscuro + borde dorado
                        drawCircle(
                            color = NightObsidian,
                            radius = outerRadius,
                            center = center
                        )
                        drawCircle(
                            brush = outerRimBrush,
                            radius = outerRadius,
                            center = center,
                            style = rimStroke
                        )

                        // Segmentos giratorios
                        rotate(degrees = rotationDegrees, pivot = center) {
                            options.forEachIndexed { index, _ ->
                                val startAngle = index * sweep
                                val sliceColor = sliceColors[index % sliceColors.size]
                                drawArc(
                                    color = sliceColor,
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = true,
                                    topLeft = topLeft,
                                    size = wheelSize
                                )
                                val rad = startAngle * (PI.toFloat() / 180f)
                                val endX = center.x + wheelRadius * cos(rad)
                                val endY = center.y + wheelRadius * sin(rad)
                                drawLine(
                                    color = QuitoGold.copy(alpha = 0.72f),
                                    start = center,
                                    end = Offset(endX, endY),
                                    strokeWidth = dividerWidth
                                )

                                val midAngle = startAngle + sweep / 2f
                                val (emojiLayout, textLayout) = measuredSlices[index]
                                rotate(degrees = midAngle + 90f, pivot = center) {
                                    drawText(
                                        textLayoutResult = emojiLayout,
                                        topLeft = Offset(
                                            x = center.x - emojiLayout.size.width / 2f,
                                            y = center.y - wheelRadius * 0.80f
                                        )
                                    )
                                    drawText(
                                        textLayoutResult = textLayout,
                                        topLeft = Offset(
                                            x = center.x - textLayout.size.width / 2f,
                                            y = center.y - wheelRadius * 0.56f
                                        )
                                    )
                                }
                            }

                            val pegCount = options.size * 2
                            val pegStep = 360f / pegCount
                            for (i in 0 until pegCount) {
                                val rad = (i * pegStep) * (PI.toFloat() / 180f)
                                val px = center.x + pegOrbit * cos(rad)
                                val py = center.y + pegOrbit * sin(rad)
                                drawCircle(
                                    color = if (i % 2 == 0) QuitoGold else RoseGlow,
                                    radius = pegRadius,
                                    center = Offset(px, py)
                                )
                            }
                        }

                        // Borde interior limpio del disco
                        drawCircle(
                            color = QuitoGold.copy(alpha = 0.85f),
                            radius = wheelRadius,
                            center = center,
                            style = innerRingStroke
                        )

                        // Aguja superior fija con leve rebote al paso de cada división
                        rotate(degrees = pointerKickDegrees, pivot = needlePivot) {
                            drawPath(path = pointerPath, color = QuitoGold)
                            drawPath(path = pointerPath, color = InkBlack, style = needleStroke)
                            drawCircle(
                                color = CrimsonPrimary,
                                radius = needleCapRadius,
                                center = needleCapCenter
                            )
                        }
                    }
                }
        )

        // Botón central táctil "GIRAR"
        Surface(
            modifier = Modifier
                .size(74.dp)
                .clip(CircleShape)
                .clickable(enabled = canInteract) { onFlickOrTapSpin(true) }
                .testTag("wheel_center_spin_hub"),
            shape = CircleShape,
            color = if (isSpinning) RoseContainerDark else CrimsonDeep,
            shadowElevation = 8.dp,
            border = BorderStroke(2.5.dp, QuitoGold)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = if (isSpinning) "⚡" else "GIRAR",
                    style = if (isSpinning) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.labelLarge,
                    color = if (isSpinning) QuitoGold else PearlText,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

@Composable
private fun PunishmentOutcomeCard(
    option: PunishmentSpinOption,
    regionalProfile: RegionalProfile,
    partnerName: String? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = VelvetWineSurface,
        border = BorderStroke(1.5.dp, QuitoGold)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = QuitoGoldDarkContainer,
                    border = BorderStroke(1.dp, QuitoGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = option.category.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = QuitoGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                if (option.extraShots > 0) {
                    val shotWord = if (option.extraShots == 1) {
                        regionalProfile.drinkWordSingular
                    } else {
                        regionalProfile.drinkWordPlural
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RoseContainerDark,
                        border = BorderStroke(1.dp, DeckRed)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalBar,
                                contentDescription = null,
                                tint = RoseGlow,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "+${option.extraShots} $shotWord",
                                style = MaterialTheme.typography.labelSmall,
                                color = PearlText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Text(
                text = "${option.wheelEmoji} ${option.resolvedTitle(regionalProfile, partnerName)}",
                style = MaterialTheme.typography.titleLarge,
                color = PearlText,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = option.resolvedDescription(regionalProfile, partnerName),
                style = MaterialTheme.typography.bodyMedium,
                color = DustyRoseText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(name = "Ruleta de Castigos +18", showBackground = true, backgroundColor = 0xFF0E0509)
@Composable
private fun PunishmentRouletteWheelPreview() {
    val profile = RegionalCatalog.profileFor(RegionalStyleId.QUITO)
    val options = PunishmentRouletteCatalog.options
    ChullaVidaTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(NightObsidian)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InteractivePunishmentWheel(
                options = options,
                rotationState = remember { mutableFloatStateOf(18f) },
                pointerKickState = remember { mutableFloatStateOf(0f) },
                canInteract = true,
                isSpinning = false,
                onFlickOrTapSpin = {},
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .aspectRatio(1f)
            )
            PunishmentOutcomeCard(
                option = options.first(),
                regionalProfile = profile
            )
        }
    }
}
