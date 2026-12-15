package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CouplesFocus
import com.example.data.model.GameMode
import com.example.data.model.Player
import com.example.ui.theme.ChullaVidaTheme
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DustyRoseText
import com.example.ui.theme.InkBlack
import com.example.ui.theme.NightObsidian
import com.example.ui.theme.PearlText
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.RoseContainerDark
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.VelvetBorder
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetWineElevated
import com.example.ui.theme.VelvetWineSurface
import com.example.ui.theme.WingPink

/**
 * Selector de modalidad de juego en sala:
 * - **Modo Fiesta**: grupos de 2 o más jugadores con el mazo clásico de 120 cartas.
 * - **Modo Parejas**: para 2 personas (quienes se atreven a conocerse antes de ser pareja o parejas
 *   que buscan probar cosas nuevas y reforzar su relación) con selector de enfoque ([CouplesFocus]).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameModeSelectorCard(
    selectedMode: GameMode,
    playerCount: Int,
    onSelectMode: (GameMode) -> Unit,
    onTrimToCouple: () -> Unit,
    selectedCouplesFocus: CouplesFocus = CouplesFocus.MIXTO,
    onSelectCouplesFocus: (CouplesFocus) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("game_mode_selector_card"),
        shape = RoundedCornerShape(20.dp),
        color = VelvetWineSurface,
        border = BorderStroke(
            width = if (selectedMode == GameMode.PAREJAS) 1.6.dp else 1.dp,
            color = if (selectedMode == GameMode.PAREJAS) WingPink else VelvetBorder
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (selectedMode == GameMode.PAREJAS) {
                MenuSheenGlowOverlay(
                    accentColor = WingPink,
                    secondaryColor = QuitoGold,
                    cornerRadius = 20.dp,
                    sweepDurationMs = 3600,
                    borderWidth = 1.4.dp,
                    modifier = Modifier.matchParentSize()
                )
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Modalidad de la noche",
                        style = MaterialTheme.typography.titleMedium,
                        color = PearlText,
                        fontWeight = FontWeight.Bold
                    )
                    AnimatedVisibility(
                        visible = selectedMode == GameMode.PAREJAS,
                        enter = fadeIn(tween(200)) + expandVertically(tween(200)),
                        exit = fadeOut(tween(160)) + shrinkVertically(tween(160))
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = RoseContainerDark,
                            border = BorderStroke(1.dp, WingPink)
                        ) {
                            Text(
                                text = "SOLO 2 JUGADORES",
                                style = MaterialTheme.typography.labelSmall,
                                color = WingPink,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val sideBySide = maxWidth >= 290.dp
                    if (sideBySide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GameModeOptionTile(
                                mode = GameMode.FIESTA,
                                selected = selectedMode == GameMode.FIESTA,
                                onClick = { onSelectMode(GameMode.FIESTA) },
                                modifier = Modifier.weight(1f)
                            )
                            GameModeOptionTile(
                                mode = GameMode.PAREJAS,
                                selected = selectedMode == GameMode.PAREJAS,
                                onClick = { onSelectMode(GameMode.PAREJAS) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GameModeOptionTile(
                                mode = GameMode.FIESTA,
                                selected = selectedMode == GameMode.FIESTA,
                                onClick = { onSelectMode(GameMode.FIESTA) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            GameModeOptionTile(
                                mode = GameMode.PAREJAS,
                                selected = selectedMode == GameMode.PAREJAS,
                                onClick = { onSelectMode(GameMode.PAREJAS) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = selectedMode == GameMode.PAREJAS,
                    enter = expandVertically(tween(260, easing = FastOutSlowInEasing)) + fadeIn(tween(240)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(180))
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = VelvetBurgundy,
                        border = BorderStroke(1.dp, WingPink.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "💘 Para 2 personas: ideal si quieren atreverse a conocerse antes de ser pareja o si ya lo son y buscan probar cosas nuevas y reforzar su relación.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DustyRoseText
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Enfoque de esta partida:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = QuitoGold,
                                    fontWeight = FontWeight.Bold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CouplesFocus.entries.forEach { focus ->
                                        val isFocused = selectedCouplesFocus == focus
                                        FilterChip(
                                            selected = isFocused,
                                            onClick = { onSelectCouplesFocus(focus) },
                                            label = {
                                                Text(
                                                    text = focus.label,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = VelvetWineSurface,
                                                labelColor = PearlText,
                                                selectedContainerColor = RoseContainerDark,
                                                selectedLabelColor = WingPink
                                            ),
                                            border = FilterChipDefaults.filterChipBorder(
                                                enabled = true,
                                                selected = isFocused,
                                                borderColor = VelvetBorder,
                                                selectedBorderColor = WingPink
                                            ),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("couples_focus_${focus.name.lowercase()}")
                                        )
                                    }
                                }
                                Text(
                                    text = "${selectedCouplesFocus.badge}: ${selectedCouplesFocus.subtitle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PearlText.copy(alpha = 0.9f)
                                )
                            }

                            if (playerCount > 2) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Hay $playerCount jugadores. Parejas usa 2.",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = QuitoGold,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilledTonalButton(
                                        onClick = onTrimToCouple,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = RoseContainerDark,
                                            contentColor = PearlText
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("trim_to_couple_button")
                                    ) {
                                        Text("Dejar 2 primeros", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameModeOptionTile(
    mode: GameMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCouples = mode == GameMode.PAREJAS
    val accent = if (isCouples) WingPink else QuitoGold
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val tileScaleState = animateFloatAsState(
        targetValue = when {
            isPressed -> 0.96f
            selected -> 1.015f
            else -> 0.985f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mode_tile_scale"
    )

    val iconPulseState: State<Float> = if (selected) {
        val heartTransition = rememberInfiniteTransition(label = "mode_heart_pulse")
        heartTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.14f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (isCouples) 720 else 980, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mode_icon_pulse"
        )
    } else {
        remember { mutableFloatStateOf(1f) }
    }

    val bgBrush = remember(selected, isCouples) {
        if (selected) {
            Brush.verticalGradient(
                colors = if (isCouples) {
                    listOf(Color(0xFF541432), RoseContainerDark)
                } else {
                    listOf(VelvetWineElevated, RoseContainerDark)
                }
            )
        } else {
            Brush.verticalGradient(colors = listOf(VelvetBurgundy, VelvetBurgundy))
        }
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                val sc = tileScaleState.value
                scaleX = sc
                scaleY = sc
            }
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .minimumInteractiveComponentSize()
            .testTag("mode_card_${mode.name.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else VelvetBorder
        ),
        shadowElevation = if (selected) 6.dp else 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
        ) {
            if (selected) {
                MenuSheenGlowOverlay(
                    accentColor = accent,
                    secondaryColor = if (isCouples) RoseGlow else CrimsonPrimary,
                    cornerRadius = 16.dp,
                    sweepDurationMs = 2800,
                    borderWidth = 1.2.dp,
                    modifier = Modifier.matchParentSize()
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isCouples) Icons.Rounded.Favorite else Icons.Rounded.Group,
                            contentDescription = null,
                            tint = if (selected) accent else DustyRoseText,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer {
                                    val pulse = iconPulseState.value
                                    scaleX = pulse
                                    scaleY = pulse
                                }
                        )
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = PearlText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Seleccionado",
                            tint = accent,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                if (isCouples) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) QuitoGold else VelvetWineSurface
                    ) {
                        Text(
                            text = "CITAS Y PAREJAS",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) InkBlack else QuitoGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) PearlText.copy(alpha = 0.9f) else DustyRoseText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Insignia de encabezado para la pantalla de cartas cuando está activo el Modo Parejas.
 */
@Composable
fun CouplesModeActiveBanner(
    activePlayer: Player,
    partner: Player?,
    couplesFocus: CouplesFocus = CouplesFocus.MIXTO,
    modifier: Modifier = Modifier
) {
    val heartPulse = rememberInfiniteTransition(label = "couples_banner_heart")
    val heartScaleState = heartPulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "couples_heart_scale"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("couples_mode_active_banner"),
        shape = RoundedCornerShape(16.dp),
        color = RoseContainerDark,
        border = BorderStroke(1.2.dp, WingPink.copy(alpha = 0.85f))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            MenuSheenGlowOverlay(
                accentColor = WingPink,
                secondaryColor = QuitoGold,
                cornerRadius = 16.dp,
                sweepDurationMs = 3400,
                borderWidth = 1.dp,
                modifier = Modifier.matchParentSize()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = WingPink,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer {
                                val sc = heartScaleState.value
                                scaleX = sc
                                scaleY = sc
                            }
                    )
                    Column {
                        Text(
                            text = "MODO PAREJAS • SOLO PARA DOS",
                            style = MaterialTheme.typography.labelMedium,
                            color = WingPink,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (partner != null) {
                            Text(
                                text = "${activePlayer.avatarEmoji} ${activePlayer.name}  ❤️  ${partner.avatarEmoji} ${partner.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PearlText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = CrimsonPrimary.copy(alpha = 0.3f),
                    border = BorderStroke(1.dp, QuitoGold.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = couplesFocus.shortTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = QuitoGold,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Preview(name = "Selector Modo Parejas", showBackground = true, backgroundColor = 0xFF0E0509)
@Composable
private fun GameModeSelectorPreview() {
    ChullaVidaTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NightObsidian)
                .padding(16.dp)
        ) {
            GameModeSelectorCard(
                selectedMode = GameMode.PAREJAS,
                playerCount = 2,
                onSelectMode = {},
                onTrimToCouple = {},
                selectedCouplesFocus = CouplesFocus.MIXTO,
                onSelectCouplesFocus = {}
            )
        }
    }
}
