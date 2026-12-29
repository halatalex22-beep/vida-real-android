package com.vidareal.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidareal.game.BuildConfig
import com.vidareal.game.model.Gender
import com.vidareal.game.model.LifeState
import com.vidareal.game.ui.theme.BorderSubtle
import com.vidareal.game.ui.theme.CoralRed
import com.vidareal.game.ui.theme.CyanNeon
import com.vidareal.game.ui.theme.EmeraldBright
import com.vidareal.game.ui.theme.EmeraldNeon
import com.vidareal.game.ui.theme.IndigoRoyal
import com.vidareal.game.ui.theme.ObsidianBg
import com.vidareal.game.ui.theme.RoseNeon
import com.vidareal.game.ui.theme.SurfaceCardAlt
import com.vidareal.game.ui.theme.SurfaceElevated
import com.vidareal.game.ui.theme.TextPrimary
import com.vidareal.game.ui.theme.TextSecondary
import com.vidareal.game.util.CurrencyFormatter
import com.vidareal.game.util.UpdateCheckResult

@Composable
fun ConfigScreen(
    state: LifeState,
    updateStatus: UpdateCheckResult?,
    isCheckingUpdate: Boolean,
    isDownloadingUpdate: Boolean,
    downloadProgress: Float,
    onUpdateProfile: (String, Gender, String) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onExportBackupKey: () -> String,
    onImportBackupKey: (String) -> Unit,
    onCheckUpdate: () -> Unit,
    onDownloadAndInstall: (String) -> Unit,
    onRestartLife: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var nameInput by remember(state.playerName) { mutableStateOf(state.playerName) }
    var genderInput by remember(state.gender) { mutableStateOf(state.gender) }
    var importInput by remember { mutableStateOf("") }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyanNeon,
        unfocusedBorderColor = BorderSubtle,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = CyanNeon,
        unfocusedLabelColor = TextSecondary
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Perfil do Personagem", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Nome") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = textFieldColors
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Gender.entries.forEach { g ->
                            val selected = genderInput == g
                            OutlinedButton(
                                onClick = { genderInput = g },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(11.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (selected) CyanNeon else Color.Transparent,
                                    contentColor = if (selected) ObsidianBg else TextSecondary
                                ),
                                border = BorderStroke(1.dp, if (selected) CyanNeon else BorderSubtle)
                            ) {
                                Text(g.label, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                            }
                        }
                    }
                    Button(
                        onClick = { onUpdateProfile(nameInput, genderInput, state.city) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoRoyal, contentColor = Color.White)
                    ) {
                        Text("Salvar Perfil", fontWeight = FontWeight.ExtraBold)
                    }
                    Text(
                        text = "Recorde: ${CurrencyFormatter.formatFullBrl(state.bestNetWorth)} • Vidas concluídas: ${state.livesCompleted}",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Experiência", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Efeitos Sonoros", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Sons de caixa, promoções e decisões", fontSize = 11.5.sp, color = TextSecondary)
                        }
                        Switch(checked = state.soundEnabled, onCheckedChange = onToggleSound)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Vibração Tátil", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Feedback leve ao tomar decisões", fontSize = 11.5.sp, color = TextSecondary)
                        }
                        Switch(checked = state.hapticsEnabled, onCheckedChange = onToggleHaptics)
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Atualizações do App", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Text(
                        text = "Versão instalada: v${BuildConfig.VERSION_NAME}",
                        fontSize = 12.5.sp,
                        color = CyanNeon
                    )
                    if (isDownloadingUpdate) {
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.fillMaxWidth(),
                            color = EmeraldNeon,
                            trackColor = SurfaceCardAlt
                        )
                        Text(
                            text = "Baixando atualização... ${(downloadProgress * 100).toInt()}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldBright
                        )
                    } else {
                        when (val status = updateStatus) {
                            is UpdateCheckResult.UpdateAvailable -> {
                                Button(
                                    onClick = { onDownloadAndInstall(status.downloadUrl) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = ObsidianBg)
                                ) {
                                    Text("Atualizar para v${status.latestVersion}", fontWeight = FontWeight.Black)
                                }
                            }
                            is UpdateCheckResult.UpToDate -> {
                                Text("Seu app está atualizado!", fontSize = 12.sp, color = EmeraldBright, fontWeight = FontWeight.Bold)
                            }
                            is UpdateCheckResult.Error -> {
                                Text(status.message, fontSize = 12.sp, color = RoseNeon)
                            }
                            null -> Unit
                        }
                        OutlinedButton(
                            onClick = onCheckUpdate,
                            enabled = !isCheckingUpdate,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CyanNeon)
                        ) {
                            Text(
                                text = if (isCheckingUpdate) "Verificando..." else "Verificar Atualização Agora",
                                fontWeight = FontWeight.Bold,
                                color = CyanNeon
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Chave de Backup", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Button(
                        onClick = {
                            val key = onExportBackupKey()
                            clipboard.setText(AnnotatedString(key))
                            onShowMessage("Chave VIDAREAL-KEY-1 copiada!")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceCardAlt, contentColor = TextPrimary)
                    ) {
                        Text("Copiar Chave de Backup", fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(
                        value = importInput,
                        onValueChange = { importInput = it },
                        label = { Text("Colar chave VIDAREAL-KEY-1:...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = textFieldColors
                    )
                    OutlinedButton(
                        onClick = {
                            onImportBackupKey(importInput)
                            importInput = ""
                        },
                        enabled = importInput.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldNeon)
                    ) {
                        Text("Restaurar Progresso", fontWeight = FontWeight.Bold, color = EmeraldBright)
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onRestartLife,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, CoralRed)
            ) {
                Text("Recomeçar Nova Vida (18 anos)", fontWeight = FontWeight.ExtraBold, color = RoseNeon)
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}
