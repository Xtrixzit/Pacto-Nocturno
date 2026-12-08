package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QuitoRanks
import com.example.ui.ChullaVidaUiState
import com.example.ui.components.ChullaVidaBoxHeader
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DustyRoseText
import com.example.ui.theme.PearlText
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.QuitoGoldDarkContainer
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.VelvetBorder
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetWineSurface

/**
 * Pantalla final de partida: muestra ganador, tabla de posiciones (por puntaje y menor cantidad de shots)
 * y el aviso legal de no responsabilidad para juegos de adultos (+18).
 */
@Composable
fun GameFinishedSection(
    state: ChullaVidaUiState,
    onPlayAgain: () -> Unit
) {
    val winner = state.winnerPlayer
    val reachedGoal = winner != null && winner.score >= state.targetWinnerScore
    val sortedStandings = state.players.sortedWith(
        compareByDescending<com.example.data.model.Player> { it.score }
            .thenBy { it.shotsTaken }
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ChullaVidaBoxHeader(
            regionalProfile = state.regionalProfile,
            detectedPlaceLabel = state.detectedPlaceLabel
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("game_finished_winner_card"),
            shape = RoundedCornerShape(22.dp),
            color = CrimsonDeep,
            border = BorderStroke(1.5.dp, QuitoGold.copy(alpha = 0.75f))
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.verticalGradient(listOf(CrimsonPrimary.copy(alpha = 0.9f), CrimsonDeep)))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Ganador de la partida",
                    tint = QuitoGold,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = if (reachedGoal) {
                        "¡META DE ${state.targetWinnerScore} PTS ALCANZADA!"
                    } else {
                        "PARTIDA FINALIZADA"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = QuitoGold,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                if (winner != null) {
                    Text(
                        text = "${winner.avatarEmoji} ${winner.name}",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${winner.score} pts • ${winner.completedRetos} retos cumplidos • 🥃 ${winner.shotsTaken} shots",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PearlText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("finish_disclaimer_card"),
            shape = RoundedCornerShape(18.dp),
            color = QuitoGoldDarkContainer,
            border = BorderStroke(1.5.dp, QuitoGold.copy(alpha = 0.8f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = "Aviso importante",
                    tint = QuitoGold,
                    modifier = Modifier.size(24.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Aviso de No Responsabilidad",
                        style = MaterialTheme.typography.titleMedium,
                        color = QuitoGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${state.regionalProfile.displayTitle} es únicamente un juego de entretenimiento para adultos (+18). Al terminar la partida o alcanzar la meta del ganador, no nos responsabilizamos de lo que pueda o no suceder con los participantes, sus decisiones, acciones o consumo de bebidas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PearlText
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = VelvetWineSurface,
            border = BorderStroke(1.dp, VelvetBorder)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Tabla Final",
                    style = MaterialTheme.typography.titleMedium,
                    color = PearlText,
                    fontWeight = FontWeight.Bold
                )
                sortedStandings.forEachIndexed { index, player ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = VelvetBurgundy,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (index == 0) QuitoGold.copy(alpha = 0.7f) else VelvetBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${index + 1}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (index == 0) QuitoGold else RoseGlow,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = player.avatarEmoji, fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = player.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PearlText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${QuitoRanks.getRankTitle(player.score)} • 🥃 ${player.shotsTaken} shots",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DustyRoseText
                                )
                            }
                            Text(
                                text = "${player.score} pts",
                                style = MaterialTheme.typography.titleMedium,
                                color = QuitoGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = onPlayAgain,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("play_again_button"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CrimsonPrimary,
                contentColor = Color.White
            )
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Jugar otra partida", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun FinishDisclaimerDialog(
    state: ChullaVidaUiState,
    onDismiss: () -> Unit
) {
    val winner = state.winnerPlayer
    val reachedGoal = winner != null && winner.score >= state.targetWinnerScore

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
                    tint = QuitoGold
                )
                Text(
                    text = if (reachedGoal && winner != null) {
                        "¡Ganó ${winner.name}!"
                    } else {
                        "Partida terminada"
                    }
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (winner != null) {
                    Text(
                        text = if (reachedGoal) {
                            "${winner.name} alcanzó la meta establecida de ${state.targetWinnerScore} puntos (${winner.score} pts)."
                        } else {
                            "Líder actual: ${winner.name} con ${winner.score} puntos."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = PearlText
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = QuitoGoldDarkContainer,
                    border = BorderStroke(1.dp, QuitoGold.copy(alpha = 0.75f))
                ) {
                    Text(
                        text = "Aviso importante: No nos responsabilizamos de lo que pueda o no suceder con los participantes antes, durante o después de la partida. Todo reto y consumo es bajo responsabilidad exclusiva de los jugadores.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PearlText,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("acknowledge_finish_disclaimer_button")
            ) {
                Text("Entendido")
            }
        }
    )
}
