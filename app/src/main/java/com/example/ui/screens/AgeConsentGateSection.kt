package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues
import com.example.ui.ChullaVidaUiState
import com.example.ui.components.AnimatedMenuEntrance
import com.example.ui.components.ChullaVidaBoxHeader
import com.example.ui.components.MenuSheenGlowOverlay
import com.example.ui.components.NocturnalActionPill
import com.example.ui.components.NocturnalBadgePill
import com.example.ui.components.SpringActionButtonContainer
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DustyRoseText
import com.example.ui.theme.ExitoVerde
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PearlText
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.QuitoGoldDarkContainer
import com.example.ui.theme.RoseContainerDark
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.VelvetBorder
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetWineSurface

/**
 * Puerta inicial de verificación estricta de mayoría de edad (+18) mediante fecha de nacimiento
 * completa (DD / MM / AAAA), bloqueo persistente de 24 h para menores, Política de Privacidad,
 * Términos y Condiciones, y consentimiento mutuo antes de permitir el ingreso a la partida.
 */
@Composable
fun AgeConsentGateSection(
    state: ChullaVidaUiState,
    onSetAge18Confirmed: (Boolean) -> Unit,
    onSetTermsAccepted: (Boolean) -> Unit,
    onSetPrivacyPolicyAccepted: (Boolean) -> Unit = {},
    onSetMutualConsentConfirmed: (Boolean) -> Unit,
    onSetBirthDayInput: (String) -> Unit = {},
    onSetBirthMonthInput: (String) -> Unit = {},
    onSetBirthYearInput: (String) -> Unit = {},
    onConfirmBirthDate: () -> Unit = {},
    onEditBirthDate: () -> Unit = {},
    onReportMinorDetected: () -> Unit = {},
    onResetMinorBlock: () -> Unit = {},
    onAcceptAllClauses: () -> Unit,
    onEnterGame: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit = {},
    onOpenTermsAndConditions: () -> Unit = {}
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val monthFocusRequester = remember { FocusRequester() }
    val yearFocusRequester = remember { FocusRequester() }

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
    val nowMillis = System.currentTimeMillis()
    val isMinorLocked = agreement.isEffectivelyMinorBlocked(nowMillis)
    val isAdultVerified = state.hasEnteredSession ||
        (agreement.isBirthDateConfirmed && agreement.isAdultBirthDate())
    val canProceedButton = state.canEnterGame && isAdultVerified && !isMinorLocked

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
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "CONTROL DE EDAD +18",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Validamos tu fecha de nacimiento de forma local (sin guardarla) y pedimos aceptación de Privacidad y Condiciones antes de entrar.",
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

        if (isMinorLocked) {
            val remainingMs = (agreement.minorLockUntilEpochMillis - nowMillis).coerceAtLeast(0L)
            val lockExpired = remainingMs == 0L
            val remainingHours = remainingMs / (1000L * 60L * 60L)
            val remainingMinutes = (remainingMs / (1000L * 60L)) % 60L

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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                text = "Acceso Bloqueado (-18)",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Pacto Nocturno es exclusivo para adultos (+18). Al declararse o detectarse una edad menor a 18 años, el acceso queda restringido durante 24 horas y no se guarda ningún dato personal.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PearlText
                        )

                        if (!lockExpired) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = RoseContainerDark,
                                border = BorderStroke(1.dp, QuitoGold.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LockClock,
                                        contentDescription = null,
                                        tint = QuitoGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Bloqueo de seguridad activo: ${remainingHours} h ${remainingMinutes} min restantes",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = QuitoGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { (context as? Activity)?.finishAffinity() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("exit_app_minor_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cerrar aplicación", fontWeight = FontWeight.Bold)
                        }

                        if (lockExpired) {
                            OutlinedButton(
                                onClick = onResetMinorBlock,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("reset_minor_block_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, RoseGlow.copy(alpha = 0.65f))
                            ) {
                                Text("Volver a verificar edad (+18)", color = PearlText)
                            }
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
                        width = if (isAdultVerified) 1.6.dp else 1.2.dp,
                        color = if (isAdultVerified) ExitoVerde.copy(alpha = 0.85f) else QuitoGold.copy(alpha = 0.6f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (isAdultVerified) Icons.Rounded.VerifiedUser else Icons.Rounded.Cake,
                                    contentDescription = null,
                                    tint = if (isAdultVerified) ExitoVerde else QuitoGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "1. Fecha de nacimiento",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PearlText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            NocturnalBadgePill(
                                text = if (isAdultVerified) "VERIFICADO +18" else "PASO 1",
                                topColor = if (isAdultVerified) ExitoVerde.copy(alpha = 0.28f) else RoseContainerDark,
                                bottomColor = VelvetBurgundy,
                                borderColor = if (isAdultVerified) ExitoVerde else QuitoGold.copy(alpha = 0.6f),
                                textColor = if (isAdultVerified) ExitoVerde else QuitoGold,
                                fontSize = 10.5.sp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        if (isAdultVerified) {
                            val verifiedAge = agreement.exactAgeYears()
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = VelvetBurgundy,
                                border = BorderStroke(1.dp, ExitoVerde.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = ExitoVerde,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = if (verifiedAge != null) {
                                                "Mayoría de edad confirmada ($verifiedAge años • +18)"
                                            } else {
                                                "Mayoría de edad confirmada (+18)"
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = PearlText,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    if (!state.hasEnteredSession) {
                                        NocturnalActionPill(
                                            onClick = onEditBirthDate,
                                            accentBorderColor = QuitoGold.copy(alpha = 0.65f),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "Cambiar",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = QuitoGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "Ingresa tu fecha real de nacimiento (día, mes y año). Se valida al instante en tu dispositivo sin almacenarse.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DustyRoseText
                            )

                            val dateFieldColors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = QuitoGold,
                                unfocusedBorderColor = VelvetBorder,
                                focusedLabelColor = QuitoGold,
                                unfocusedLabelColor = DustyRoseText,
                                focusedTextColor = PearlText,
                                unfocusedTextColor = PearlText,
                                cursorColor = QuitoGold
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = agreement.birthDayInput,
                                    onValueChange = { raw ->
                                        val digits = raw.filter { it.isDigit() }.take(2)
                                        onSetBirthDayInput(digits)
                                        if (digits.length == 2) {
                                            monthFocusRequester.requestFocus()
                                        }
                                    },
                                    label = { Text("Día") },
                                    placeholder = { Text("DD") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { monthFocusRequester.requestFocus() }
                                    ),
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Center),
                                    colors = dateFieldColors,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("birth_day_input")
                                )

                                OutlinedTextField(
                                    value = agreement.birthMonthInput,
                                    onValueChange = { raw ->
                                        val digits = raw.filter { it.isDigit() }.take(2)
                                        onSetBirthMonthInput(digits)
                                        if (digits.length == 2) {
                                            yearFocusRequester.requestFocus()
                                        }
                                    },
                                    label = { Text("Mes") },
                                    placeholder = { Text("MM") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { yearFocusRequester.requestFocus() }
                                    ),
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Center),
                                    colors = dateFieldColors,
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(monthFocusRequester)
                                        .testTag("birth_month_input")
                                )

                                OutlinedTextField(
                                    value = agreement.birthYearInput,
                                    onValueChange = { raw ->
                                        val digits = raw.filter { it.isDigit() }.take(4)
                                        onSetBirthYearInput(digits)
                                        if (digits.length == 4) {
                                            focusManager.clearFocus()
                                        }
                                    },
                                    label = { Text("Año") },
                                    placeholder = { Text("AAAA") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            focusManager.clearFocus()
                                            onConfirmBirthDate()
                                        }
                                    ),
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Center),
                                    colors = dateFieldColors,
                                    modifier = Modifier
                                        .weight(1.45f)
                                        .focusRequester(yearFocusRequester)
                                        .testTag("birth_year_input")
                                )
                            }

                            AnimatedVisibility(visible = agreement.birthDateError != null) {
                                Text(
                                    text = agreement.birthDateError.orEmpty(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoseGlow,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        focusManager.clearFocus()
                                        onConfirmBirthDate()
                                    },
                                    enabled = agreement.hasCompleteDateInputs,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = QuitoGold,
                                        contentColor = InkBlack,
                                        disabledContainerColor = VelvetBurgundy,
                                        disabledContentColor = DustyRoseText.copy(alpha = 0.55f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("verify_birth_date_button")
                                ) {
                                    Text("Verificar edad", fontWeight = FontWeight.Bold)
                                }

                                NocturnalActionPill(
                                    onClick = onReportMinorDetected,
                                    accentBorderColor = RoseGlow.copy(alpha = 0.62f),
                                    topGradientColor = RoseContainerDark,
                                    bottomGradientColor = VelvetBurgundy,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("minor_exit_button")
                                ) {
                                    Text(
                                        text = "Soy menor",
                                        color = RoseGlow,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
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
                                text = "2. Política de Privacidad y Condiciones",
                                style = MaterialTheme.typography.titleMedium,
                                color = PearlText,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "• Prohibido para menores (-18): El acceso es exclusivo para adultos mayores de 18 años y está prohibido jugar con menores.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PearlText
                        )
                        Text(
                            text = "• Privacidad local sin cuentas: No guardamos tu fecha de nacimiento ni vendemos datos personales.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PearlText
                        )
                        Text(
                            text = "• Consentimiento mutuo y uso responsable: Todo reto es voluntario y los tragos pueden sustituirse por bebidas sin alcohol.",
                            style = MaterialTheme.typography.bodySmall,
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
                                    .minimumInteractiveComponentSize()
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
                                    .minimumInteractiveComponentSize()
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
                    Text(
                        text = "3. Confirmación de los participantes",
                        style = MaterialTheme.typography.titleMedium,
                        color = PearlText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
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
                                        .minimumInteractiveComponentSize()
                                        .testTag("accept_all_consent_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.2.dp, RoseGlow.copy(alpha = 0.6f))
                                ) {
                                    Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp), tint = RoseGlow)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Marcar las 4 confirmaciones", color = PearlText)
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
                                text = when {
                                    !isAdultVerified && !state.canEnterGame ->
                                        "Paso pendiente: verifica tu fecha de nacimiento (+18) arriba y marca las 4 casillas."
                                    !isAdultVerified ->
                                        "Paso pendiente: ingresa tu fecha de nacimiento completa arriba y toca 'Verificar edad'."
                                    else ->
                                        "Paso pendiente: marca las 4 casillas legales para confirmar y entrar."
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
            .minimumInteractiveComponentSize()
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
