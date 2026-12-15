package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.text.style.TextOverflow
import com.example.BuildConfig
import com.example.data.GitHubReleaseInfo
import com.example.data.QuitoContentCatalog
import com.example.data.RegionalCatalog
import com.example.data.RegionalProfile
import com.example.data.RegionalStyleId
import com.example.data.UpdateCheckResult
import com.example.data.model.ChallengeIntensity
import com.example.data.model.NameGenderDetector
import com.example.data.model.Player
import com.example.data.model.PlayerGender
import com.example.data.model.QuitoRanks
import com.example.ui.ChullaVidaUiState
import com.example.ui.GameStage
import com.example.ui.theme.ExitoVerde
import com.example.ui.theme.RoseContainerDark
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DustyRoseText
import com.example.ui.theme.EmojiYellow
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PearlText
import com.example.ui.theme.DeckBlue
import com.example.ui.theme.DeckBlueDark
import com.example.ui.theme.DeckGreen
import com.example.ui.theme.DeckGreenDark
import com.example.ui.theme.DeckRed
import com.example.ui.theme.DeckRedDark
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.VelvetBorder
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetWineElevated
import com.example.ui.theme.VelvetWineSurface
import com.example.ui.theme.WingPink

/** Cabecera visual principal; adapta título y subtítulo según el perfil regional GPS activo. */
@Composable
fun ChullaVidaBoxHeader(
    regionalProfile: RegionalProfile = RegionalCatalog.profileFor(RegionalStyleId.GLOBAL),
    detectedPlaceLabel: String? = null,
    onRegionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val headerLoop = rememberInfiniteTransition(label = "box_header_glow")
    val burstAlphaState = headerLoop.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "header_burst_alpha"
    )
    val subtitleText = remember(regionalProfile, detectedPlaceLabel) {
        val drinkPluralCap = regionalProfile.drinkWordPlural.replaceFirstChar { it.uppercase() }
        val partyCap = regionalProfile.partyWord.replaceFirstChar { it.uppercase() }
        val locationSubtitle = detectedPlaceLabel?.takeIf { it.isNotBlank() }?.let { "📍 $it • " } ?: ""
        "${locationSubtitle}${regionalProfile.styleBadge} • $partyCap, Dados y $drinkPluralCap"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onRegionClick != null) Modifier.clickable(onClick = onRegionClick) else Modifier
            ),
        shape = RoundedCornerShape(24.dp),
        color = VelvetBurgundy,
        shadowElevation = 6.dp,
        border = BorderStroke(1.5.dp, CrimsonPrimary.copy(alpha = 0.55f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(VelvetWineElevated, VelvetBurgundy)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            MenuSheenGlowOverlay(
                accentColor = QuitoGold,
                secondaryColor = RoseGlow,
                cornerRadius = 24.dp,
                sweepDurationMs = 4200,
                borderWidth = 1.2.dp,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp, horizontal = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .drawWithCache {
                            val cx = size.width / 2f
                            val topY = 4f
                            val rayCoords = (-5..5).map { i ->
                                Offset(cx + i * (size.width * 0.065f), topY) to
                                    Offset(cx + i * (size.width * 0.095f), 16f)
                            }
                            val pad = 8f
                            val arm = 18f
                            val brackets = listOf(
                                Offset(pad, pad) to Offset(pad + arm, pad),
                                Offset(pad, pad) to Offset(pad, pad + arm),
                                Offset(size.width - pad, pad) to Offset(size.width - pad - arm, pad),
                                Offset(size.width - pad, pad) to Offset(size.width - pad, pad + arm),
                                Offset(pad, size.height - pad) to Offset(pad + arm, size.height - pad),
                                Offset(pad, size.height - pad) to Offset(pad, size.height - pad - arm),
                                Offset(size.width - pad, size.height - pad) to Offset(size.width - pad - arm, size.height - pad),
                                Offset(size.width - pad, size.height - pad) to Offset(size.width - pad, size.height - pad - arm)
                            )
                            onDrawBehind {
                                val burstAlpha = burstAlphaState.value
                                val bracketAlpha = (burstAlpha + 0.25f).coerceAtMost(0.95f)
                                rayCoords.forEach { (start, end) ->
                                    drawLine(
                                        color = RoseGlow,
                                        start = start,
                                        end = end,
                                        strokeWidth = 2.2f,
                                        cap = StrokeCap.Round,
                                        alpha = burstAlpha
                                    )
                                }
                                brackets.forEach { (start, end) ->
                                    drawLine(
                                        color = QuitoGold,
                                        start = start,
                                        end = end,
                                        strokeWidth = 2.5f,
                                        alpha = bracketAlpha
                                    )
                                }
                            }
                        }
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = regionalProfile.editionTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = RoseGlow,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = regionalProfile.displayTitle,
                        style = MaterialTheme.typography.displayLarge,
                        color = PearlText
                    )
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.labelMedium,
                        color = DustyRoseText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ChallengeDeckCardShell(
    intensity: ChallengeIntensity,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val (bgTop, bgBottom) = when (intensity) {
        ChallengeIntensity.SUAVE -> DeckBlue to DeckBlueDark
        ChallengeIntensity.INTERMEDIO -> DeckGreen to DeckGreenDark
        ChallengeIntensity.PICANTE_18 -> DeckRed to DeckRedDark
    }

    val clickableModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = clickableModifier,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 8.dp,
        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.25f))
    ) {
        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawWithCache {
                        val inset = 10.dp.toPx()
                        val rectW = (size.width - inset * 2).coerceAtLeast(0f)
                        val rectH = (size.height - inset * 2).coerceAtLeast(0f)
                        val borderInk = InkBlack.copy(alpha = 0.78f)
                        val cornerR = 14.dp.toPx()
                        val innerCorner = CornerRadius(cornerR, cornerR)
                        val stroke2 = Stroke(width = 2.dp.toPx())
                        val stroke16 = Stroke(width = 1.6.dp.toPx())
                        val ringRadius = 4.dp.toPx()
                        val leftRingCenter = Offset(inset + cornerR * 0.45f, inset + cornerR * 0.45f)
                        val rightRingCenter = Offset(size.width - inset - cornerR * 0.45f, inset + cornerR * 0.45f)
                        val arcTopLeft = Offset(size.width / 2f - 10.dp.toPx(), size.height - inset - 8.dp.toPx())
                        val arcSize = Size(20.dp.toPx(), 16.dp.toPx())

                        onDrawBehind {
                            drawRoundRect(
                                color = borderInk,
                                topLeft = Offset(inset, inset),
                                size = Size(rectW, rectH),
                                cornerRadius = innerCorner,
                                style = stroke2
                            )
                            drawCircle(color = borderInk, radius = ringRadius, center = leftRingCenter, style = stroke16)
                            drawCircle(color = borderInk, radius = ringRadius, center = rightRingCenter, style = stroke16)
                            drawArc(
                                color = borderInk,
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcSize,
                                style = stroke2
                            )
                        }
                    }
            )

            content()
        }
    }
}

@Composable
fun ChallengeDeckEmblem(
    intensity: ChallengeIntensity,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val stroke = Stroke(
                width = (w * 0.042f).coerceAtLeast(2.5f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )

            when (intensity) {
                ChallengeIntensity.SUAVE -> {
                    val leftWing = Path().apply {
                        moveTo(cx - w * 0.12f, cy - h * 0.04f)
                        cubicTo(cx - w * 0.36f, cy - h * 0.28f, cx - w * 0.46f, cy - h * 0.08f, cx - w * 0.28f, cy + h * 0.05f)
                        cubicTo(cx - w * 0.40f, cy + h * 0.14f, cx - w * 0.24f, cy + h * 0.20f, cx - w * 0.12f, cy + h * 0.10f)
                        close()
                    }
                    val rightWing = Path().apply {
                        moveTo(cx + w * 0.12f, cy - h * 0.04f)
                        cubicTo(cx + w * 0.36f, cy - h * 0.28f, cx + w * 0.46f, cy - h * 0.08f, cx + w * 0.28f, cy + h * 0.05f)
                        cubicTo(cx + w * 0.40f, cy + h * 0.14f, cx + w * 0.24f, cy + h * 0.20f, cx + w * 0.12f, cy + h * 0.10f)
                        close()
                    }
                    val heart = Path().apply {
                        moveTo(cx, cy + h * 0.26f)
                        cubicTo(cx - w * 0.28f, cy + h * 0.06f, cx - w * 0.26f, cy - h * 0.22f, cx, cy - h * 0.07f)
                        cubicTo(cx + w * 0.26f, cy - h * 0.22f, cx + w * 0.28f, cy + h * 0.06f, cx, cy + h * 0.26f)
                        close()
                    }
                    onDrawBehind {
                        drawPath(leftWing, color = Color.White)
                        drawPath(leftWing, color = InkBlack, style = stroke)
                        drawPath(rightWing, color = Color.White)
                        drawPath(rightWing, color = InkBlack, style = stroke)
                        drawPath(heart, color = WingPink)
                        drawPath(heart, color = InkBlack, style = stroke)
                    }
                }

                ChallengeIntensity.INTERMEDIO -> {
                    val r = w * 0.27f
                    val centerOffset = Offset(cx, cy)
                    val leftEyeTopLeft = Offset(cx - r * 0.55f, cy - r * 0.36f)
                    val rightEyeTopLeft = Offset(cx + r * 0.17f, cy - r * 0.36f)
                    val eyeSize = Size(r * 0.38f, r * 0.28f)
                    val smileTopLeft = Offset(cx - r * 0.50f, cy - r * 0.02f)
                    val smileSize = Size(r * 1.0f, r * 0.62f)
                    val tongueCenter = Offset(cx - r * 0.48f, cy + r * 0.42f)
                    onDrawBehind {
                        drawCircle(color = EmojiYellow, radius = r, center = centerOffset)
                        drawCircle(color = InkBlack, radius = r, center = centerOffset, style = stroke)
                        drawArc(color = InkBlack, startAngle = 190f, sweepAngle = 160f, useCenter = false, topLeft = leftEyeTopLeft, size = eyeSize, style = stroke)
                        drawArc(color = InkBlack, startAngle = 190f, sweepAngle = 160f, useCenter = false, topLeft = rightEyeTopLeft, size = eyeSize, style = stroke)
                        drawArc(color = InkBlack, startAngle = 15f, sweepAngle = 150f, useCenter = false, topLeft = smileTopLeft, size = smileSize, style = stroke)
                        drawCircle(color = EmojiYellow, radius = r * 0.22f, center = tongueCenter)
                        drawCircle(color = InkBlack, radius = r * 0.22f, center = tongueCenter, style = stroke)
                    }
                }

                ChallengeIntensity.PICANTE_18 -> {
                    val leftHorn = Path().apply {
                        moveTo(cx - w * 0.14f, cy - h * 0.11f)
                        quadraticTo(cx - w * 0.25f, cy - h * 0.34f, cx - w * 0.10f, cy - h * 0.36f)
                        quadraticTo(cx - w * 0.12f, cy - h * 0.22f, cx - w * 0.05f, cy - h * 0.13f)
                        close()
                    }
                    val rightHorn = Path().apply {
                        moveTo(cx + w * 0.14f, cy - h * 0.11f)
                        quadraticTo(cx + w * 0.25f, cy - h * 0.34f, cx + w * 0.10f, cy - h * 0.36f)
                        quadraticTo(cx + w * 0.12f, cy - h * 0.22f, cx + w * 0.05f, cy - h * 0.13f)
                        close()
                    }
                    val tailPath = Path().apply {
                        moveTo(cx + w * 0.04f, cy + h * 0.22f)
                        cubicTo(cx + w * 0.34f, cy + h * 0.28f, cx + w * 0.34f, cy + h * 0.02f, cx + w * 0.26f, cy - h * 0.04f)
                    }
                    val heart = Path().apply {
                        moveTo(cx, cy + h * 0.28f)
                        cubicTo(cx - w * 0.30f, cy + h * 0.08f, cx - w * 0.28f, cy - h * 0.22f, cx, cy - h * 0.07f)
                        cubicTo(cx + w * 0.28f, cy - h * 0.22f, cx + w * 0.30f, cy + h * 0.08f, cx, cy + h * 0.28f)
                        close()
                    }
                    val devilHeartColor = Color(0xFF8C0818)
                    onDrawBehind {
                        drawPath(leftHorn, color = InkBlack)
                        drawPath(rightHorn, color = InkBlack)
                        drawPath(tailPath, color = InkBlack, style = stroke)
                        drawPath(heart, color = devilHeartColor)
                        drawPath(heart, color = InkBlack, style = stroke)
                    }
                }
            }
        }
    )
}

@Composable
fun DieFace(
    value: Int?,
    isRolling: Boolean = false,
    size: Dp = 42.dp,
    accentColor: Color = CrimsonPrimary,
    modifier: Modifier = Modifier
) {
    val rollAngleState: State<Float>
    val rollTiltXState: State<Float>
    val rollBounceState: State<Float>
    if (isRolling) {
        val tumbleLoop = rememberInfiniteTransition(label = "die_tumble")
        rollAngleState = tumbleLoop.animateFloat(
            initialValue = -22f,
            targetValue = 22f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 115, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "die_roll_angle"
        )
        rollTiltXState = tumbleLoop.animateFloat(
            initialValue = -16f,
            targetValue = 16f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 140, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "die_roll_tilt_x"
        )
        rollBounceState = tumbleLoop.animateFloat(
            initialValue = 1f,
            targetValue = 1.14f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 140, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "die_roll_bounce"
        )
    } else {
        rollAngleState = remember { mutableFloatStateOf(0f) }
        rollTiltXState = remember { mutableFloatStateOf(0f) }
        rollBounceState = remember { mutableFloatStateOf(1f) }
    }

    val landScale = remember { Animatable(1f) }
    LaunchedEffect(value, isRolling) {
        if (!isRolling && value != null) {
            landScale.snapTo(1.24f)
            landScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    Surface(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                val activeScale = if (isRolling) rollBounceState.value else landScale.value
                scaleX = activeScale
                scaleY = activeScale
                rotationZ = if (isRolling) rollAngleState.value else 0f
                rotationX = if (isRolling) rollTiltXState.value else 0f
                cameraDistance = 10f * density
            },
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.8.dp,
            color = if (value != null) accentColor else VelvetBorder
        ),
        shadowElevation = if (value != null) 4.dp else 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (value != null) {
                            listOf(VelvetWineElevated, VelvetBurgundy)
                        } else {
                            listOf(VelvetWineSurface, VelvetBurgundy)
                        }
                    )
                )
        ) {
            if (value == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "?",
                        style = MaterialTheme.typography.titleMedium,
                        color = DustyRoseText
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                        .drawWithCache {
                            val w = this.size.width
                            val h = this.size.height
                            val r = (w * 0.118f).coerceAtLeast(3f)

                            val tl = Offset(w * 0.2f, h * 0.2f)
                            val tr = Offset(w * 0.8f, h * 0.2f)
                            val ml = Offset(w * 0.2f, h * 0.5f)
                            val mc = Offset(w * 0.5f, h * 0.5f)
                            val mr = Offset(w * 0.8f, h * 0.5f)
                            val bl = Offset(w * 0.2f, h * 0.8f)
                            val br = Offset(w * 0.8f, h * 0.8f)

                            val pips = when (value) {
                                1 -> listOf(mc)
                                2 -> listOf(tl, br)
                                3 -> listOf(tl, mc, br)
                                4 -> listOf(tl, tr, bl, br)
                                5 -> listOf(tl, tr, mc, bl, br)
                                else -> listOf(tl, tr, ml, mr, bl, br)
                            }
                            onDrawBehind {
                                pips.forEach { pos ->
                                    drawCircle(
                                        color = accentColor,
                                        radius = r * 1.35f,
                                        center = pos,
                                        alpha = 0.22f
                                    )
                                    drawCircle(color = PearlText, radius = r, center = pos)
                                }
                            }
                        }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddPlayerDialog(
    onDismiss: () -> Unit,
    onAddPlayer: (name: String, emoji: String, genderOverride: PlayerGender?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf(QuitoContentCatalog.suggestedAvatars.first()) }
    var manualGender by remember { mutableStateOf<PlayerGender?>(null) }
    val resolvedGender = manualGender ?: NameGenderDetector.detect(name)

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
                Text("Agregar Jugador", style = MaterialTheme.typography.headlineMedium)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = PearlText)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        manualGender = null
                    },
                    label = { Text("Nombre del jugador") },
                    placeholder = { Text("Ej: Camila, Mateo, Sofía...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("player_name_input")
                )

                Text(
                    text = "Género detectado (para adaptar las cartas):",
                    style = MaterialTheme.typography.labelMedium,
                    color = DustyRoseText
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlayerGender.entries.forEach { gender ->
                        val selected = resolvedGender == gender
                        NocturnalSelectablePill(
                            label = "${gender.badge} ${gender.label}",
                            selected = selected,
                            onClick = { manualGender = gender },
                            accentColor = RoseGlow,
                            fontSize = 12.sp,
                            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }

                Text(
                    text = "Sugerencias rápidas:",
                    style = MaterialTheme.typography.labelMedium,
                    color = DustyRoseText
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    QuitoContentCatalog.defaultPlayerSuggestions.take(4).forEach { suggestion ->
                        AssistChip(
                            onClick = {
                                name = suggestion
                                manualGender = null
                            },
                            label = { Text(suggestion) }
                        )
                    }
                }

                Text(
                    text = "Elige un avatar:",
                    style = MaterialTheme.typography.labelMedium,
                    color = DustyRoseText
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuitoContentCatalog.suggestedAvatars.forEach { emoji ->
                        val isSelected = emoji == selectedEmoji
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { selectedEmoji = emoji },
                            shape = CircleShape,
                            color = if (isSelected) CrimsonPrimary.copy(alpha = 0.28f) else VelvetWineSurface,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) CrimsonPrimary else VelvetBorder
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = emoji, fontSize = 22.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAddPlayer(name, selectedEmoji, resolvedGender)
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("confirm_add_player_button")
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = DustyRoseText)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditPlayerDialog(
    player: Player,
    onDismiss: () -> Unit,
    onSave: (name: String, gender: PlayerGender) -> Unit
) {
    var name by remember(player.id) { mutableStateOf(player.name) }
    var selectedGender by remember(player.id) { mutableStateOf(player.gender) }
    var manualGenderOverride by remember(player.id) { mutableStateOf(false) }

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
                Text("Corregir Jugador", style = MaterialTheme.typography.headlineMedium)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = PearlText)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (!manualGenderOverride) {
                            selectedGender = NameGenderDetector.detect(it)
                        }
                    },
                    label = { Text("Nombre del jugador") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_player_name_input")
                )

                Text(
                    text = "Género:",
                    style = MaterialTheme.typography.labelMedium,
                    color = DustyRoseText
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlayerGender.entries.forEach { gender ->
                        NocturnalSelectablePill(
                            label = "${gender.badge} ${gender.label}",
                            selected = selectedGender == gender,
                            onClick = {
                                selectedGender = gender
                                manualGenderOverride = true
                            },
                            accentColor = RoseGlow,
                            fontSize = 12.sp,
                            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name, selectedGender)
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("confirm_edit_player_button")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = DustyRoseText)
            }
        }
    )
}

/**
 * Hoja modal de marcador, historial de shots, ajustes de vibración, política de privacidad y
 * (solo en builds `debug`) comprobador de actualizaciones por GitHub.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreboardModalSheet(
    state: ChullaVidaUiState,
    onDismiss: () -> Unit,
    onRemovePlayer: (String) -> Unit,
    onResetScores: () -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onSetSound: (Boolean) -> Unit = {},
    onSetRequireAgeCheckEveryLaunch: (Boolean) -> Unit = {},
    onOpenTermsAndConsent: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit = {},
    onOpenTermsAndConditions: () -> Unit = {},
    onSaveGithubRepo: (String) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenReleaseUrl: (String) -> Unit
) {
    val sortedPlayers = remember(state.players) {
        state.players.sortedByDescending { it.score }
    }

    val isCardLocked = state.stage == GameStage.REVEAL_CARD
    val effectiveGithubSlug = state.preferences.githubRepoSlug.ifBlank { BuildConfig.DEFAULT_GITHUB_REPO }
    var repoInput by remember(effectiveGithubSlug) {
        mutableStateOf(effectiveGithubSlug)
    }

    val hasScoredLeader = (sortedPlayers.firstOrNull()?.score ?: 0) > 0
    val trophyPulseState: State<Float> = if (hasScoredLeader) {
        val leaderLoop = rememberInfiniteTransition(label = "scoreboard_leader_trophy")
        leaderLoop.animateFloat(
            initialValue = 1f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 760, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scoreboard_trophy_scale"
        )
    } else {
        remember { mutableFloatStateOf(1f) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = VelvetBurgundy,
        contentColor = PearlText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedMenuEntrance(menuKey = "scoreboard_sheet", index = 0) {
                Column {
                    Text("Marcador y Shots", style = MaterialTheme.typography.headlineMedium, color = PearlText)
                    Text(
                        text = "Retos cumplidos: ${state.preferences.totalRetosDone} • Shots totales: ${state.preferences.totalShotsServed}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DustyRoseText
                    )
                }
            }

            if (sortedPlayers.isEmpty()) {
                Text(
                    text = "Aún no hay jugadores registrados en esta ronda.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DustyRoseText
                )
            } else {
                sortedPlayers.forEachIndexed { idx, player ->
                    AnimatedMenuEntrance(menuKey = "scoreboard_sheet", index = idx + 1) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = VelvetWineSurface,
                            border = BorderStroke(
                                width = if (idx == 0 && player.score > 0) 1.5.dp else 1.dp,
                                color = if (idx == 0 && player.score > 0) QuitoGold.copy(alpha = 0.75f) else VelvetBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (idx == 0 && player.score > 0) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = "Líder",
                                        tint = QuitoGold,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .graphicsLayer {
                                                val sc = trophyPulseState.value
                                                scaleX = sc
                                                scaleY = sc
                                            }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(text = player.avatarEmoji, fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${player.name} (${player.gender.badge})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PearlText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val turnStr = player.turnOrder?.let { "Jugador #$it • " } ?: ""
                                    Text(
                                        text = "$turnStr${QuitoRanks.getRankTitle(player.score)} • 🥃 ${player.shotsTaken} shots",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (player.shotsTaken > 0) RoseGlow else DustyRoseText
                                    )
                                }
                                Text(
                                    text = "${player.score} pts",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = QuitoGold
                                )
                                if (!isCardLocked) {
                                    IconButton(
                                        onClick = { onRemovePlayer(player.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Quitar jugador",
                                            tint = RoseGlow
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Vibración inmersiva (+18 y dados)", style = MaterialTheme.typography.bodyLarge, color = PearlText)
                Switch(
                    checked = state.preferences.hapticsEnabled,
                    onCheckedChange = onSetHaptics
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Efectos de sonido (+18 y dados)", style = MaterialTheme.typography.bodyLarge, color = PearlText)
                Switch(
                    checked = state.preferences.soundEnabled,
                    onCheckedChange = onSetSound
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Pedir control +18 en cada inicio",
                        style = MaterialTheme.typography.bodyLarge,
                        color = PearlText
                    )
                    Text(
                        text = "Recomendado si prestas el celular: solicita fecha de nacimiento al abrir.",
                        style = MaterialTheme.typography.labelSmall,
                        color = DustyRoseText
                    )
                }
                Switch(
                    checked = state.preferences.requireAgeCheckEveryLaunch,
                    onCheckedChange = onSetRequireAgeCheckEveryLaunch,
                    modifier = Modifier.testTag("require_age_every_launch_switch")
                )
            }

            if (!isCardLocked) {
                if (BuildConfig.ENABLE_GITHUB_APK_UPDATES) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = VelvetWineSurface,
                        border = BorderStroke(1.dp, VelvetBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    contentDescription = null,
                                    tint = QuitoGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Actualizaciones desde GitHub (v${BuildConfig.VERSION_NAME})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PearlText
                                )
                            }

                            Text(
                                text = "Vincula tu repositorio (ej: tu-usuario/Pacto-Nocturno o pega el enlace completo). Revisamos Releases, Tags y actualizaciones directas en GitHub.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DustyRoseText
                            )

                            OutlinedTextField(
                                value = repoInput,
                                onValueChange = { repoInput = it },
                                label = { Text("Repositorio GitHub") },
                                placeholder = { Text("usuario/Pacto-Nocturno") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("github_repo_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onSaveGithubRepo(repoInput) },
                                    enabled = !state.isCheckingUpdates,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("save_github_repo_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(if (state.isCheckingUpdates) "Buscando..." else "Vincular y buscar")
                                }

                                if (effectiveGithubSlug.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = onCheckUpdates,
                                        enabled = !state.isCheckingUpdates,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, VelvetBorder)
                                    ) {
                                        Text(
                                            text = if (state.isCheckingUpdates) "Buscando..." else "Verificar",
                                            color = PearlText
                                        )
                                    }
                                }
                            }

                            when (val status = state.updateCheckResult) {
                                UpdateCheckResult.NotConfigured -> Unit
                                is UpdateCheckResult.UpToDate -> {
                                    Text(
                                        text = "Estás al día (${status.latestVersion}).",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ExitoVerde
                                    )
                                }
                                is UpdateCheckResult.UpdateAvailable -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Nueva versión: ${status.release.tagName}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = QuitoGold
                                            )
                                            Text(
                                                text = if (status.release.apkDownloadUrl != null) {
                                                    "APK actualizable listo en GitHub Releases"
                                                } else {
                                                    "Abrir página del Release en GitHub"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DustyRoseText
                                            )
                                        }
                                        TextButton(onClick = { onOpenReleaseUrl(status.release.preferredOpenUrl) }) {
                                            Text(
                                                text = if (status.release.apkDownloadUrl != null) "Descargar APK" else "Actualizar",
                                                color = RoseGlow
                                            )
                                        }
                                    }
                                }
                                is UpdateCheckResult.Error -> {
                                    Text(
                                        text = status.message,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = RoseGlow
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = VelvetWineSurface,
                        border = BorderStroke(1.dp, VelvetBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Pacto Nocturno · Versión ${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PearlText
                            )
                            Text(
                                text = "Todas las partidas y preferencias se guardan solo en tu dispositivo, sin cuentas ni anuncios.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DustyRoseText
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenTermsAndConsent()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, VelvetBorder)
                    ) {
                        Text("Términos +18", color = PearlText)
                    }

                    OutlinedButton(
                        onClick = onResetScores,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, VelvetBorder)
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp), tint = RoseGlow)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reiniciar", color = PearlText)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenPrivacyPolicy()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("scoreboard_privacy_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, VelvetBorder)
                    ) {
                        Icon(Icons.Rounded.PrivacyTip, contentDescription = null, modifier = Modifier.size(16.dp), tint = QuitoGold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Privacidad", color = PearlText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenTermsAndConditions()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("scoreboard_terms_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, VelvetBorder)
                    ) {
                        Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(16.dp), tint = RoseGlow)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Condiciones", color = PearlText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
fun RegionStylePickerDialog(
    currentProfile: RegionalProfile,
    detectedPlaceLabel: String?,
    isDetectingLocation: Boolean,
    isAutoGpsActive: Boolean,
    onRequestGpsDetect: () -> Unit,
    onSelectRegion: (RegionalStyleId) -> Unit,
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
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = QuitoGold
                    )
                    Text("Estilo y Jerga Regional", style = MaterialTheme.typography.headlineMedium)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = PearlText)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "El juego siempre se llama Pacto Nocturno, pero la jerga, expresiones, bebidas y zonas nocturnas de las cartas se adaptan al país o ciudad donde estés jugando.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DustyRoseText
                )

                Button(
                    onClick = {
                        onRequestGpsDetect()
                        onDismiss()
                    },
                    enabled = !isDetectingLocation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gps_detect_region_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = QuitoGold,
                        contentColor = InkBlack
                    )
                ) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isDetectingLocation) {
                            "Detectando GPS..."
                        } else if (isAutoGpsActive && detectedPlaceLabel != null) {
                            "Actualizar por GPS ($detectedPlaceLabel)"
                        } else {
                            "Detectar automáticamente por GPS"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                RegionalCatalog.allProfiles.forEach { profile ->
                    val selected = profile.id == currentProfile.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSelectRegion(profile.id)
                                onDismiss()
                            }
                            .testTag("region_option_${profile.id.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) RoseContainerDark else VelvetWineSurface,
                        border = BorderStroke(
                            width = if (selected) 1.8.dp else 1.dp,
                            color = if (selected) QuitoGold else VelvetBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${profile.defaultPlaceLabel} • ${profile.styleBadge}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PearlText
                                )
                                Text(
                                    text = "Jerga: ${profile.friendTerm} • ${profile.partyWord} • ${profile.drinkWordPlural} • ${profile.partyZone}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) RoseGlow else DustyRoseText
                                )
                            }
                            if (selected) {
                                Text(
                                    text = "Activo",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = QuitoGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Listo", color = PearlText)
            }
        }
    )
}

@Composable
fun UpdateAvailableDialog(
    release: GitHubReleaseInfo,
    appTitle: String = "Pacto Nocturno",
    onDismiss: () -> Unit,
    onOpenDownload: (String) -> Unit
) {
    val hasDirectApk = release.apkDownloadUrl != null
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VelvetBurgundy,
        titleContentColor = PearlText,
        textContentColor = PearlText,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = QuitoGold
                )
                Text("¡Nueva versión ${release.tagName}!")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (hasDirectApk) {
                        "Hay una actualización de $appTitle (tienes v${BuildConfig.VERSION_NAME}). Al pulsar descargar se bajará el APK instalable desde GitHub."
                    } else {
                        "Hay una actualización de $appTitle (tienes v${BuildConfig.VERSION_NAME}) disponible en GitHub."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = PearlText
                )
                if (release.notes.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VelvetWineSurface,
                        border = BorderStroke(1.dp, VelvetBorder)
                    ) {
                        Text(
                            text = release.notes.take(240),
                            style = MaterialTheme.typography.bodyMedium,
                            color = DustyRoseText,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onOpenDownload(release.preferredOpenUrl) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("download_update_button")
            ) {
                Text(if (hasDirectApk) "Descargar APK" else "Actualizar ahora")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Más tarde", color = DustyRoseText)
            }
        }
    )
}

/**
 * Diálogo transparente de Política de Privacidad y Uso de Datos dentro de la app.
 * Requisito recomendado para Google Play Console cuando se declara `ACCESS_COARSE_LOCATION`.
 */
@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VelvetBurgundy,
        titleContentColor = PearlText,
        textContentColor = PearlText,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PrivacyTip,
                    contentDescription = null,
                    tint = QuitoGold
                )
                Text("Política de Privacidad")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "1. Protección estricta de menores (+18): Pacto Nocturno está dirigido exclusivamente a personas mayores de 18 años. Tu fecha de nacimiento (día, mes y año) se valida únicamente en memoria para comprobar la mayoría de edad y nunca se guarda ni envía a servidores; si se detecta o declara un menor de edad, solo se activa un bloqueo temporal local de 24 horas sin datos personales.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PearlText
                )
                Text(
                    text = "2. Ubicación aproximada (opcional): Si activas el GPS, se consulta tu zona en primer plano únicamente para adaptar la jerga regional de las cartas. Nunca se solicita ubicación en segundo plano ni se almacena historial de coordenadas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PearlText
                )
                Text(
                    text = "3. Datos de jugadores y preferencias: Los nombres y puntajes viven únicamente durante la partida activa en tu dispositivo. Tus preferencias (sonido, vibración, región elegida y aceptación legal +18) se guardan de forma local.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PearlText
                )
                Text(
                    text = "4. Sin cuentas, publicidad ni rastreo: Pacto Nocturno no vende información, no utiliza SDKs publicitarios ni recopila analíticas personales en servidores externos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DustyRoseText
                )
                Text(
                    text = "5. Consumo responsable: Recomendamos jugar con moderación o usar bebidas sin alcohol y respetar siempre los límites de cada persona.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DustyRoseText
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Entendido", color = QuitoGold)
            }
        }
    )
}

/**
 * Diálogo completo de Términos y Condiciones de Uso de Pacto Nocturno (+18).
 */
@Composable
fun TermsAndConditionsDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VelvetBurgundy,
        titleContentColor = PearlText,
        textContentColor = PearlText,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Gavel,
                    contentDescription = null,
                    tint = RoseGlow
                )
                Text("Términos y Condiciones")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "1. Restricción de edad (+18): Queda estrictamente prohibido el acceso o uso de Pacto Nocturno a menores de 18 años (o menores de la mayoría de edad legal en su país). Si un participante es menor de edad, debe abandonar la aplicación de inmediato.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PearlText
                )
                Text(
                    text = "2. Consentimiento y límites personales: Cada pregunta o reto en Modo Fiesta o Modo Parejas es voluntario. Todas las personas participantes deben aceptar libremente cualquier dinámica física o confesión; el rechazo debe respetarse sin presión ni coerción.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PearlText
                )
                Text(
                    text = "3. Uso responsable y sustituto sin alcohol: Los shots o tragos indicados en las cartas son sugerencias lúdicas y pueden reemplazarse libremente por agua, jugos o bebidas sin alcohol. No conduzcas ni realices actividades de riesgo tras beber.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PearlText
                )
                Text(
                    text = "4. Exención de responsabilidad: Los jugadores asumen la responsabilidad total por sus decisiones, su salud y su comportamiento durante la partida. El desarrollador no se responsabiliza por el uso indebido de la aplicación ni por el acceso fraudulento declarando una edad falsa.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DustyRoseText
                )
                Text(
                    text = "5. Contenido y actualizaciones: Todas las cartas, jergas regionales y mecánicas son obra original de Pacto Nocturno y se ofrecen exclusivamente con fines de entretenimiento adulto.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DustyRoseText
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Aceptar y cerrar", color = QuitoGold)
            }
        }
    )
}

/** Abre un enlace externo de forma segura en el navegador del sistema sin crashear si la URI es inválida. */
fun openExternalUrl(context: android.content.Context, url: String) {
    val safeUri = runCatching { url.toUri() }.getOrNull() ?: return
    val intent = Intent(Intent.ACTION_VIEW, safeUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}
