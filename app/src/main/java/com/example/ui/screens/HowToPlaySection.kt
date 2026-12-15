package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues
import com.example.data.RegionalCatalog
import com.example.data.RegionalProfile
import com.example.data.RegionalStyleId
import com.example.ui.components.AnimatedMenuEntrance
import com.example.ui.components.ChullaVidaBoxHeader
import com.example.ui.components.MenuSheenGlowOverlay
import com.example.ui.components.NocturnalBadgePill
import com.example.ui.components.SpringActionButtonContainer
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DeckBlue
import com.example.ui.theme.DeckGreen
import com.example.ui.theme.DeckRed
import com.example.ui.theme.DustyRoseText
import com.example.ui.theme.PearlText
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.RoseContainerDark
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.VelvetBorder
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetWineSurface

/**
 * Guía rápida e integral de instrucciones del juego (5 pasos + resumen de mazos).
 * Se muestra automáticamente una vez tras aceptar los términos +18 y puede abrirse luego desde "Guía" o "Instrucciones".
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HowToPlaySection(
    hasPlayersInRoom: Boolean,
    regionalProfile: RegionalProfile = RegionalCatalog.profileFor(RegionalStyleId.GLOBAL),
    detectedPlaceLabel: String? = null,
    onContinueToDice: () -> Unit
) {
    val sparkleTransition = rememberInfiniteTransition(label = "how_to_play_sparkle")
    val sparkleScaleState = sparkleTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle_scale"
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AnimatedMenuEntrance(menuKey = "how_to_play", index = 0) {
            ChullaVidaBoxHeader(
                regionalProfile = regionalProfile,
                detectedPlaceLabel = detectedPlaceLabel
            )
        }

        AnimatedMenuEntrance(menuKey = "how_to_play", index = 1) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = CrimsonDeep,
                border = BorderStroke(1.2.dp, RoseGlow.copy(alpha = 0.45f))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(CrimsonPrimary.copy(alpha = 0.85f), CrimsonDeep)))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = QuitoGold,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        val sc = sparkleScaleState.value
                                        scaleX = sc
                                        scaleY = sc
                                    }
                            )
                            Text(
                                text = "¿De qué va ${regionalProfile.displayTitle}?",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Es un juego social +18 de confesiones picantes, preguntas sin filtro y retos ('Reto o ${regionalProfile.drinkWordSingular.replaceFirstChar { it.uppercase() }}') con dados, ruleta de castigos y modo exclusivo para parejas, adaptado al ${regionalProfile.styleBadge.lowercase()} (${regionalProfile.defaultPlaceLabel}).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PearlText
                        )
                    }
                    MenuSheenGlowOverlay(
                        accentColor = QuitoGold,
                        secondaryColor = RoseGlow,
                        cornerRadius = 20.dp,
                        modifier = Modifier.matchParentSize()
                    )
                }
            }
        }

        AnimatedMenuEntrance(menuKey = "how_to_play", index = 2) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = VelvetWineSurface,
                border = BorderStroke(1.dp, VelvetBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Instrucciones paso a paso",
                        style = MaterialTheme.typography.titleMedium,
                        color = PearlText,
                        fontWeight = FontWeight.Bold
                    )

                    GuideStepRow(
                        icon = Icons.Rounded.Casino,
                        title = "1. Elige modo, nombres y tira los dados",
                        detail = "Juega en Modo Fiesta (2+ personas, 120 cartas) o activa Modo Parejas 💘 (90 cartas íntimas para quienes se atreven a conocerse antes de ser pareja o para parejas que buscan probar cosas nuevas y reforzar su relación)."
                    )
                    GuideStepRow(
                        icon = Icons.Rounded.Style,
                        title = "2. Escoge tu mazo y baraja tu carta",
                        detail = "En tu turno tocas un mazo (Azul Suave, Verde Picardía o Roja +18). Verás cómo se baraja y sale tu carta al azar."
                    )
                    GuideStepRow(
                        icon = Icons.Rounded.Lock,
                        title = "3. Sin vuelta atrás ni trampas",
                        detail = "Cuando destapas la carta queda fijada y ya no puedes cambiarla: o respondes/cumples para sumar puntos hacia la meta, o tomas los ${regionalProfile.drinkWordPlural} (0 pts)."
                    )
                    GuideStepRow(
                        icon = Icons.Rounded.Whatshot,
                        title = "4. Dados de pareja y Alerta Diablito 😈",
                        detail = "Si sale 🎲, lanzas el dado para sortear compañero al azar (75% género opuesto), incluyendo El Paraíso +18. Las cartas Roja +18 mezclan 50% preguntas picantes y 50% retos extremos."
                    )
                    GuideStepRow(
                        icon = Icons.Rounded.Celebration,
                        title = "5. Ruleta de Castigos y Meta Final",
                        detail = "Si prefieres no cumplir una carta +18 ni tomar shots, gira la Ruleta Interactiva de Prendas Rápidas (0 pts). Quien alcance primero la meta gana la noche."
                    )
                }
            }
        }

        AnimatedMenuEntrance(menuKey = "how_to_play", index = 3) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = VelvetWineSurface,
                border = BorderStroke(1.dp, VelvetBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Los 3 niveles de cartas",
                        style = MaterialTheme.typography.titleMedium,
                        color = PearlText,
                        fontWeight = FontWeight.Bold
                    )
                    DeckGuidePill(
                        dotColor = DeckBlue,
                        title = "Azul · Suave / Para conocerse (1 shot)",
                        description = "Para romper el hielo, atreverse a conocerse antes de dar el paso o rescatar lo mejor de su vínculo."
                    )
                    DeckGuidePill(
                        dotColor = DeckGreen,
                        title = "Verde · Picardía / Seducción (2 shots)",
                        description = "Confesiones directas sobre química y atracción, secretos sin censura y retos para salir de la rutina."
                    )
                    DeckGuidePill(
                        dotColor = DeckRed,
                        title = "Roja · +18 Extremo / Pasión (3–4 shots)",
                        description = "50% preguntas atrevidas / 50% retos extremos con Diablito 😈 y Ruleta de Castigos."
                    )
                }
            }
        }

        AnimatedMenuEntrance(menuKey = "how_to_play", index = 4) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = VelvetWineSurface,
                border = BorderStroke(1.dp, VelvetBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Celebration,
                            contentDescription = null,
                            tint = QuitoGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "¿Para qué ocasiones está hecho?",
                            style = MaterialTheme.typography.titleMedium,
                            color = PearlText,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Está diseñado exclusivamente para mayores de 18 años en ambientes de confianza:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DustyRoseText
                    )

                    val occasions = listOf(
                        "Previas antes de salir",
                        "Fiestas en casa",
                        "Cumpleaños +18",
                        "Reuniones de amigos",
                        "Despedidas",
                        "Noches de pareja o grupo"
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        occasions.forEach { occasion ->
                            NocturnalBadgePill(
                                text = occasion,
                                topColor = RoseContainerDark,
                                bottomColor = VelvetBurgundy,
                                borderColor = CrimsonPrimary.copy(alpha = 0.55f),
                                textColor = PearlText,
                                fontSize = 12.sp,
                                letterSpacing = 0.15.sp,
                                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        AnimatedMenuEntrance(menuKey = "how_to_play", index = 5) {
            SpringActionButtonContainer(
                pulseWhenReady = true,
                modifier = Modifier.fillMaxWidth()
            ) { interactionSource ->
                Button(
                    onClick = onContinueToDice,
                    interactionSource = interactionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("continue_to_dice_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (hasPlayersInRoom) "Volver a los Dados" else "¡Entendido, vamos a jugar!",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun GuideStepRow(
    icon: ImageVector,
    title: String,
    detail: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            modifier = Modifier.size(34.dp),
            shape = RoundedCornerShape(10.dp),
            color = VelvetBurgundy,
            border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.4f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RoseGlow,
                modifier = Modifier.padding(7.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = PearlText,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = DustyRoseText
            )
        }
    }
}

@Composable
private fun DeckGuidePill(
    dotColor: Color,
    title: String,
    description: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = VelvetBurgundy,
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                modifier = Modifier
                    .padding(top = 5.dp)
                    .size(11.dp),
                shape = RoundedCornerShape(50),
                color = dotColor
            ) {}
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = PearlText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = DustyRoseText
                )
            }
        }
    }
}

