package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.RegionalCatalog
import com.example.data.RegionalProfile
import com.example.data.RegionalStyleId
import com.example.ui.components.ChullaVidaBoxHeader
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DustyRoseText
import com.example.ui.theme.PearlText
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.RoseContainerDark
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.VelvetBorder
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetWineSurface

/**
 * Guía rápida de reglas del juego (4 pasos: dados, nivel de carta, carta fija, meta final).
 * Se muestra automáticamente una vez tras aceptar los términos +18 y puede abrirse luego desde "Guía".
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HowToPlaySection(
    hasPlayersInRoom: Boolean,
    regionalProfile: RegionalProfile = RegionalCatalog.profileFor(RegionalStyleId.GLOBAL),
    detectedPlaceLabel: String? = null,
    onContinueToDice: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ChullaVidaBoxHeader(
            regionalProfile = regionalProfile,
            detectedPlaceLabel = detectedPlaceLabel
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = CrimsonDeep,
            border = BorderStroke(1.2.dp, RoseGlow.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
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
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "¿De qué va ${regionalProfile.displayTitle}?",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Es un juego social +18 de preguntas, confesiones y retos ('Reto o Shot') con mecánica original de dados y cartas por intensidad, adaptado automáticamente por GPS al ${regionalProfile.styleBadge.lowercase()} (${regionalProfile.defaultPlaceLabel}).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PearlText
                )
            }
        }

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
                    text = "Cómo se juega",
                    style = MaterialTheme.typography.titleMedium,
                    color = PearlText,
                    fontWeight = FontWeight.Bold
                )

                GuideStepRow(
                    icon = Icons.Rounded.Casino,
                    title = "1. Dados para definir tu número",
                    detail = "Agrega los nombres (la app reconoce el género para adaptar las preguntas) y tiren los dados para asignar el número de jugador (#1, #2, #3...) y el orden."
                )
                GuideStepRow(
                    icon = Icons.Rounded.Style,
                    title = "2. Elige tu nivel de carta",
                    detail = "En cada turno escoges entre Azul (suave · 1 shot), Verde (adulto · 2 shots) o Roja (+18 extremo · 3 a 4 shots)."
                )
                GuideStepRow(
                    icon = Icons.Rounded.Lock,
                    title = "3. Sin vuelta atrás ni trampas",
                    detail = "Una vez que destapas una carta ya no puedes volver atrás a ver otra: o cumples el reto, o tomas los shots correspondientes."
                )
                GuideStepRow(
                    icon = Icons.Rounded.Casino,
                    title = "4. Retos con dados y meta final",
                    detail = "Cuando una carta pida tirar los dados, lanzarás el dado para ver qué número de jugador sale y cumplirás el reto solo con esa persona. Al alcanzar la meta de puntos (o terminar la partida), se proclamará al ganador."
                )
            }
        }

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
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = RoseContainerDark,
                            border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = occasion,
                                style = MaterialTheme.typography.labelLarge,
                                color = PearlText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = onContinueToDice,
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
