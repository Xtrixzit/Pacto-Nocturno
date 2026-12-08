package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.ChullaVidaUiState
import com.example.ui.components.ChullaVidaBoxHeader
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DustyRoseText
import com.example.ui.theme.PearlText
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.QuitoGoldDarkContainer
import com.example.ui.theme.RoseContainerDark
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.VelvetBorder
import com.example.ui.theme.VelvetWineSurface

/**
 * Puerta inicial de verificación de mayoría de edad (+18), consentimiento mutuo y consumo responsable.
 * Solo se solicita en el primer inicio (persistido en DataStore via [PreferencesRepository]),
 * y puede reabrirse manualmente desde el panel de marcador.
 */
@Composable
fun AgeConsentGateSection(
    state: ChullaVidaUiState,
    onSetAge18Confirmed: (Boolean) -> Unit,
    onSetTermsAccepted: (Boolean) -> Unit,
    onSetMutualConsentConfirmed: (Boolean) -> Unit,
    onAcceptAllClauses: () -> Unit,
    onEnterGame: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ChullaVidaBoxHeader(
            regionalProfile = state.regionalProfile,
            detectedPlaceLabel = state.detectedPlaceLabel
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = CrimsonDeep,
            shadowElevation = 6.dp,
            border = BorderStroke(1.2.dp, RoseGlow.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .background(Brush.horizontalGradient(listOf(CrimsonPrimary, CrimsonDeep)))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = "Solo mayores de 18 años",
                    tint = QuitoGold,
                    modifier = Modifier.size(34.dp)
                )
                Column {
                    Text(
                        text = "JUEGO EXCLUSIVO +18",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Este permiso inicial solo se solicita la primera vez que abres la app. Todos los participantes deben ser mayores de edad.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PearlText.copy(alpha = 0.92f)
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
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Gavel,
                        contentDescription = null,
                        tint = RoseGlow,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Términos, Condiciones y Consentimiento",
                        style = MaterialTheme.typography.titleMedium,
                        color = PearlText
                    )
                }

                Text(
                    text = "1. Solo mayores de edad (+18): Está prohibido jugar con menores de 18 años.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PearlText
                )
                Text(
                    text = "2. Consentimiento mutuo obligatorio: En retos +18 con contacto o confesiones, todas las personas involucradas deben aceptar libremente sin presión.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PearlText
                )
                Text(
                    text = "3. Reto o Shot responsable: Quien no quiera cumplir un reto puede elegir tomar los shots indicados (o bebida sin alcohol) con total respeto.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DustyRoseText
                )
            }
        }

        ConsentCheckboxRow(
            checked = state.consentAgreement.allPlayersOver18,
            onCheckedChange = onSetAge18Confirmed,
            text = "Confirmamos que TODOS los participantes somos mayores de 18 años (+18).",
            testTag = "checkbox_age_18"
        )
        ConsentCheckboxRow(
            checked = state.consentAgreement.termsAccepted,
            onCheckedChange = onSetTermsAccepted,
            text = "Aceptamos los Términos, Condiciones y el consumo responsable.",
            testTag = "checkbox_terms"
        )
        ConsentCheckboxRow(
            checked = state.consentAgreement.mutualConsentConfirmed,
            onCheckedChange = onSetMutualConsentConfirmed,
            text = "Aceptamos respetar límites personales y exigir consentimiento mutuo en cada reto.",
            testTag = "checkbox_mutual_consent"
        )

        if (!state.canEnterGame) {
            OutlinedButton(
                onClick = onAcceptAllClauses,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("accept_all_consent_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, RoseGlow.copy(alpha = 0.6f))
            ) {
                Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp), tint = RoseGlow)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Aceptar todo (+18 y Consentimiento)", color = PearlText)
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = QuitoGoldDarkContainer,
                border = BorderStroke(1.dp, QuitoGold.copy(alpha = 0.7f))
            ) {
                Text(
                    text = "Marca las 3 casillas para confirmar y continuar (no se volverá a pedir al abrir la app).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PearlText,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Button(
            onClick = onEnterGame,
            enabled = state.canEnterGame,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("enter_game_after_consent_button"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CrimsonPrimary,
                contentColor = Color.White,
                disabledContainerColor = VelvetWineSurface,
                disabledContentColor = DustyRoseText.copy(alpha = 0.5f)
            )
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (state.hasEnteredSession) "Volver al Juego" else "Aceptamos y Continuar",
                style = MaterialTheme.typography.titleMedium
            )
        }

        TextButton(
            onClick = onOpenPrivacyPolicy,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("open_privacy_policy_from_consent_button")
        ) {
            Text(
                text = "Política de Privacidad y Uso de Datos",
                color = DustyRoseText,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun ConsentCheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    text: String,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onCheckedChange(!checked) }
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = if (checked) RoseContainerDark else VelvetWineSurface,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (checked) CrimsonPrimary else VelvetBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = CrimsonPrimary,
                    uncheckedColor = DustyRoseText,
                    checkmarkColor = Color.White
                )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = PearlText
            )
        }
    }
}
