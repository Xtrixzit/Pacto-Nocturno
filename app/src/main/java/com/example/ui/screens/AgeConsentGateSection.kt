package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.ChullaVidaUiState
import com.example.ui.components.AnimatedMenuEntrance
import com.example.ui.components.ChullaVidaBoxHeader
import com.example.ui.components.MenuSheenGlowOverlay
import com.example.ui.components.SpringActionButtonContainer
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DustyRoseText
import com.example.ui.theme.ExitoVerde
import com.example.ui.theme.PearlText
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.QuitoGoldDarkContainer
import com.example.ui.theme.RoseContainerDark
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.VelvetBorder
import com.example.ui.theme.VelvetWineSurface

/**
 * Puerta inicial de verificación estricta de mayoría de edad (+18), Política de Privacidad,
 * Términos y Condiciones, y consentimiento mutuo antes de permitir el ingreso a la partida.
 */
@Composable
fun AgeConsentGateSection(
    state: ChullaVidaUiState,
    onSetAge18Confirmed: (Boolean) -> Unit,
    onSetTermsAccepted: (Boolean) -> Unit,
    onSetPrivacyPolicyAccepted: (Boolean) -> Unit = {},
    onSetMutualConsentConfirmed: (Boolean) -> Unit,
    onSetBirthYearInput: (String) -> Unit = {},
    onReportMinorDetected: () -> Unit = {},
    onResetMinorBlock: () -> Unit = {},
    onAcceptAllClauses: () -> Unit,
    onEnterGame: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit = {},
    onOpenTermsAndConditions: () -> Unit = {}
) {
    val warnPulseTransition = rememberInfiniteTransition(label = "consent_warn_pulse")
    val warnScaleState = warnPulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "warn_icon_scale"
    )

    val agreement = state.consentAgreement
    val isAdultYearVerified = state.hasEnteredSession || agreement.isAdultBirthYear()
    val canProceedButton = state.canEnterGame && isAdultYearVerified

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AnimatedMenuEntrance(menuKey = "consent_gate", index = 0) {
            ChullaVidaBoxHeader(
                regionalProfile = state.regionalProfile,
                detectedPlaceLabel = state.detectedPlaceLabel
            )
        }

        AnimatedMenuEntrance(menuKey = "consent_gate", index = 1) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = CrimsonDeep,
                shadowElevation = 6.dp,
                border = BorderStroke(1.2.dp, RoseGlow.copy(alpha = 0.5f))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(CrimsonPrimary, CrimsonDeep)))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "Solo mayores de 18 años",
                            tint = QuitoGold,
                            modifier = Modifier
                                .size(34.dp)
                                .graphicsLayer {
                                    val sc = warnScaleState.value
                                    scaleX = sc
                                    scaleY = sc
                                }
                        )
                        Column {
                            Text(
                                text = "ACCESO EXCLUSIVO +18",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Verificamos tu edad y la aceptación de Privacidad y Condiciones para evitar que menores ingresen a Pacto Nocturno.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PearlText.copy(alpha = 0.92f)
                            )
                        }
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

        if (agreement.isMinorBlocked) {
            AnimatedMenuEntrance(menuKey = "consent_gate", index = 2) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("minor_blocked_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = CrimsonDeep,
                    border = BorderStroke(1.8.dp, CrimsonPrimary)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Block,
                                contentDescription = "Acceso bloqueado para menores de edad",
                                tint = QuitoGold,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = "Acceso Restringido a Menores (-18)",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Se detectó una edad menor de 18 años. Pacto Nocturno contiene retos y temáticas exclusivas para adultos, por lo que el ingreso queda bloqueado y no almacenamos ningún dato.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PearlText
                        )
                        Text(
                            text = "Por favor, cierra la aplicación si eres menor de edad. Si ingresaste el año por error siendo adulto (+18), puedes corregirlo abajo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DustyRoseText
                        )
                        OutlinedButton(
                            onClick = onResetMinorBlock,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reset_minor_block_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, RoseGlow.copy(alpha = 0.65f))
                        ) {
                            Text("Corregir fecha (solo adultos +18)", color = PearlText)
                        }
                    }
                }
            }
        } else {
            AnimatedMenuEntrance(menuKey = "consent_gate", index = 2) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("age_verification_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = VelvetWineSurface,
                    border = BorderStroke(
                        width = if (isAdultYearVerified) 1.5.dp else 1.2.dp,
                        color = if (isAdultYearVerified) ExitoVerde.copy(alpha = 0.8f) else QuitoGold.copy(alpha = 0.55f)
                    )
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
                                imageVector = if (isAdultYearVerified) Icons.Rounded.CheckCircle else Icons.Rounded.Cake,
                                contentDescription = null,
                                tint = if (isAdultYearVerified) ExitoVerde else QuitoGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Verificación obligatoria de edad (+18)",
                                style = MaterialTheme.typography.titleMedium,
                                color = PearlText
                            )
                        }
                        Text(
                            text = "Ingresa tu año de nacimiento de 4 dígitos (validación local inmediata, sin guardar tus datos).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DustyRoseText
                        )
                        OutlinedTextField(
                            value = agreement.birthYearInput,
                            onValueChange = onSetBirthYearInput,
                            label = { Text("Año de nacimiento (ej. 1998)") },
                            placeholder = { Text("AAAA") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = QuitoGold,
                                unfocusedBorderColor = VelvetBorder,
                                focusedLabelColor = QuitoGold,
                                unfocusedLabelColor = DustyRoseText,
                                focusedTextColor = PearlText,
                                unfocusedTextColor = PearlText,
                                cursorColor = QuitoGold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("birth_year_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (agreement.isAdultBirthYear()) {
                                    "✓ Mayoría de edad verificada"
                                } else {
                                    "Solo mayores de 18 años"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (agreement.isAdultBirthYear()) ExitoVerde else QuitoGold
                            )
                            TextButton(
                                onClick = onReportMinorDetected,
                                modifier = Modifier.testTag("minor_exit_button")
                            ) {
                                Text(
                                    text = "Soy menor de 18",
                                    color = RoseGlow,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            AnimatedMenuEntrance(menuKey = "consent_gate", index = 3) {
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
                                text = "Política de Privacidad y Condiciones",
                                style = MaterialTheme.typography.titleMedium,
                                color = PearlText
                            )
                        }

                        Text(
                            text = "1. Prohibido para menores (-18): El acceso es exclusivo para adultos mayores de 18 años y está prohibido jugar en presencia o compañía de menores.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PearlText
                        )
                        Text(
                            text = "2. Privacidad local sin cuentas: No vendemos datos ni rastreamos menores; nombres y preferencias permanecen únicamente en este dispositivo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PearlText
                        )
                        Text(
                            text = "3. Consentimiento mutuo y uso responsable: Todo reto es voluntario; puedes elegir tomar un shot (o bebida sin alcohol) en cualquier turno.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DustyRoseText
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenPrivacyPolicy,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_privacy_policy_from_consent_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, QuitoGold.copy(alpha = 0.55f))
                            ) {
                                Icon(Icons.Rounded.PrivacyTip, contentDescription = null, modifier = Modifier.size(16.dp), tint = QuitoGold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Privacidad", color = PearlText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = onOpenTermsAndConditions,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_terms_from_consent_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, RoseGlow.copy(alpha = 0.55f))
                            ) {
                                Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(16.dp), tint = RoseGlow)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Condiciones", color = PearlText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            AnimatedMenuEntrance(menuKey = "consent_gate", index = 4) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ConsentCheckboxRow(
                        checked = agreement.allPlayersOver18,
                        onCheckedChange = onSetAge18Confirmed,
                        text = "Confirmamos que TODOS los participantes somos mayores de 18 años (+18).",
                        testTag = "checkbox_age_18"
                    )
                    ConsentCheckboxRow(
                        checked = agreement.termsAccepted,
                        onCheckedChange = onSetTermsAccepted,
                        text = "Hemos leído y aceptamos los Términos y Condiciones (+18 y uso responsable).",
                        testTag = "checkbox_terms"
                    )
                    ConsentCheckboxRow(
                        checked = agreement.privacyPolicyAccepted,
                        onCheckedChange = onSetPrivacyPolicyAccepted,
                        text = "Aceptamos la Política de Privacidad y Protección de Menores.",
                        testTag = "checkbox_privacy_policy"
                    )
                    ConsentCheckboxRow(
                        checked = agreement.mutualConsentConfirmed,
                        onCheckedChange = onSetMutualConsentConfirmed,
                        text = "Aceptamos respetar límites personales y exigir consentimiento mutuo en cada reto.",
                        testTag = "checkbox_mutual_consent"
                    )
                }
            }

            if (!canProceedButton) {
                AnimatedMenuEntrance(menuKey = "consent_gate", index = 5) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!state.canEnterGame) {
                            SpringActionButtonContainer(modifier = Modifier.fillMaxWidth()) { interactionSource ->
                                OutlinedButton(
                                    onClick = onAcceptAllClauses,
                                    interactionSource = interactionSource,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("accept_all_consent_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.2.dp, RoseGlow.copy(alpha = 0.6f))
                                ) {
                                    Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp), tint = RoseGlow)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Aceptar todo (+18, Privacidad y Condiciones)", color = PearlText)
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = QuitoGoldDarkContainer,
                            border = BorderStroke(1.dp, QuitoGold.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = if (!isAdultYearVerified) {
                                    "Ingresa un año de nacimiento válido (+18) y marca las 4 casillas para poder continuar."
                                } else {
                                    "Marca las 4 casillas legales para confirmar y continuar."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = PearlText,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            AnimatedMenuEntrance(menuKey = "consent_gate", index = 6) {
                SpringActionButtonContainer(
                    pulseWhenReady = canProceedButton,
                    modifier = Modifier.fillMaxWidth()
                ) { interactionSource ->
                    Button(
                        onClick = onEnterGame,
                        enabled = canProceedButton,
                        interactionSource = interactionSource,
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
                }
            }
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
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val rowScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.97f
            checked -> 1.012f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "consent_row_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (checked) RoseContainerDark else VelvetWineSurface,
        animationSpec = tween(220),
        label = "consent_row_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) QuitoGold.copy(alpha = 0.85f) else VelvetBorder,
        animationSpec = tween(220),
        label = "consent_row_border"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = rowScale
                scaleY = rowScale
            }
            .clip(RoundedCornerShape(16.dp))
            .clickable(interactionSource = interactionSource, indication = null) {
                onCheckedChange(!checked)
            }
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (checked) 1.6.dp else 1.2.dp,
            color = borderColor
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
