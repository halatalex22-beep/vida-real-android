package com.vidareal.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vidareal.game.domain.VidaEngine
import com.vidareal.game.model.LifeState
import com.vidareal.game.ui.VidaRealViewModel
import com.vidareal.game.ui.screens.CarreiraScreen
import com.vidareal.game.ui.screens.ConfigScreen
import com.vidareal.game.ui.screens.OnboardingScreen
import com.vidareal.game.ui.screens.PatrimonioScreen
import com.vidareal.game.ui.screens.SocialScreen
import com.vidareal.game.ui.screens.VidaScreen
import com.vidareal.game.ui.screens.YearSummaryDialog
import com.vidareal.game.ui.theme.CanvasLight
import com.vidareal.game.ui.theme.CardBorder
import com.vidareal.game.ui.theme.CardWhite
import com.vidareal.game.ui.theme.CyanBright
import com.vidareal.game.ui.theme.EmeraldMint
import com.vidareal.game.ui.theme.GoldBright
import com.vidareal.game.ui.theme.IndigoRoyal
import com.vidareal.game.ui.theme.NavyDeep
import com.vidareal.game.ui.theme.SlateMuted
import com.vidareal.game.ui.theme.VidaRealTheme
import com.vidareal.game.util.CurrencyFormatter
import com.vidareal.game.util.UpdateCheckResult

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0F172A")),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE
            )
        )
        setContent {
            VidaRealTheme {
                VidaRealApp()
            }
        }
    }
}

private data class NavTab(val label: String, val icon: ImageVector)

@Composable
private fun VidaRealApp(vm: VidaRealViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val feedback by vm.feedback.collectAsState()
    val yearSummary by vm.yearSummary.collectAsState()
    val updateStatus by vm.updateStatus.collectAsState()
    val isCheckingUpdate by vm.isCheckingUpdate.collectAsState()
    val isDownloadingUpdate by vm.isDownloadingUpdate.collectAsState()
    val downloadProgress by vm.downloadProgress.collectAsState()
    val startupUpdate by vm.startupUpdatePrompt.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }

    if (!state.hasSeenOnboarding) {
        OnboardingScreen(
            initialName = state.playerName,
            initialGender = state.gender,
            initialCity = state.city,
            onStart = { name, gender, city -> vm.completeOnboarding(name, gender, city) }
        )
    } else {
        val tabs = remember {
            listOf(
                NavTab("Vida", Icons.Rounded.AutoAwesome),
                NavTab("Carreira", Icons.Rounded.Work),
                NavTab("Patrimônio", Icons.Rounded.AccountBalance),
                NavTab("Social", Icons.Rounded.Groups),
                NavTab("Config", Icons.Rounded.Settings)
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = CanvasLight,
                topBar = { VidaTopHud(state = state) },
                bottomBar = {
                    VidaBottomNavBar(
                        tabs = tabs,
                        selectedIndex = selectedTab,
                        onSelect = { selectedTab = it }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (selectedTab) {
                        0 -> VidaScreen(
                            state = state,
                            onChooseDilemma = vm::chooseDilemma,
                            onAdvanceYear = vm::advanceYear,
                            onRestartLife = vm::restartLife
                        )
                        1 -> CarreiraScreen(
                            state = state,
                            onApplyJob = vm::applyForJob,
                            onWorkExtra = vm::workExtra,
                            onRequestPromotion = vm::requestPromotion,
                            onEnrollCourse = vm::enrollCourse
                        )
                        2 -> PatrimonioScreen(
                            state = state,
                            onInvest = vm::investMoney,
                            onWithdraw = vm::withdrawInvestment,
                            onBuyAsset = vm::buyAsset
                        )
                        3 -> SocialScreen(
                            state = state,
                            onInteractPerson = vm::interactWithPerson,
                            onMeetNewPerson = vm::meetNewPerson,
                            onSelfCare = vm::doSelfCare
                        )
                        4 -> ConfigScreen(
                            state = state,
                            updateStatus = updateStatus,
                            isCheckingUpdate = isCheckingUpdate,
                            isDownloadingUpdate = isDownloadingUpdate,
                            downloadProgress = downloadProgress,
                            onUpdateProfile = vm::updateProfile,
                            onToggleSound = vm::toggleSound,
                            onToggleHaptics = vm::toggleHaptics,
                            onExportBackupKey = vm::exportBackupKey,
                            onImportBackupKey = vm::importBackupKey,
                            onCheckUpdate = vm::checkForUpdatesManual,
                            onDownloadAndInstall = vm::downloadAndInstallUpdate,
                            onRestartLife = vm::restartLife,
                            onShowMessage = vm::showFeedback
                        )
                    }
                }
            }

            // Bottom floating feedback toast
            AnimatedVisibility(
                visible = feedback != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 80.dp, start = 16.dp, end = 16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NavyDeep.copy(alpha = 0.94f),
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = feedback.orEmpty(),
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }

    yearSummary?.let { summary ->
        YearSummaryDialog(summary = summary, onDismiss = vm::dismissYearSummary)
    }

    startupUpdate?.let { available ->
        AutoUpdateModalDialog(
            update = available,
            isDownloading = isDownloadingUpdate,
            progress = downloadProgress,
            onDownload = { vm.downloadAndInstallUpdate(available.downloadUrl) },
            onDismiss = vm::dismissStartupUpdatePrompt
        )
    }
}

@Composable
private fun VidaTopHud(state: LifeState) {
    val netWorth = VidaEngine.calculateNetWorth(state)
    val monthlyIncome = VidaEngine.monthlySalary(state) + VidaEngine.monthlyPassiveIncome(state)
    val initials = state.playerName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "VR" }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(NavyDeep, IndigoRoyal)))
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(CyanBright.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(initials, fontSize = 14.sp, fontWeight = FontWeight.Black, color = CyanBright)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = state.playerName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${state.city} • ${state.year}",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, CyanBright.copy(alpha = 0.4f))
            ) {
                Text(
                    text = "${state.age} anos",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldBright,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HudMetricChip("Saldo", CurrencyFormatter.formatCompactBrl(state.cash), EmeraldMint, Modifier.weight(1f))
            HudMetricChip("Patrimônio", CurrencyFormatter.formatCompactBrl(netWorth), CyanBright, Modifier.weight(1f))
            HudMetricChip("Renda/mês", CurrencyFormatter.formatCompactBrl(monthlyIncome), GoldBright, Modifier.weight(1f))
        }
    }
}

@Composable
private fun HudMetricChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(label, fontSize = 9.5.sp, color = Color.White.copy(alpha = 0.72f), maxLines = 1)
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = accent, maxLines = 1)
        }
    }
}

@Composable
private fun VidaBottomNavBar(
    tabs: List<NavTab>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = CardWhite,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { idx, tab ->
                val selected = idx == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(idx) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) NavyDeep else SlateMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = tab.label,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (selected) NavyDeep else SlateMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun AutoUpdateModalDialog(
    update: UpdateCheckResult.UpdateAvailable,
    isDownloading: Boolean,
    progress: Float,
    onDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = { if (!isDownloading) onDismiss() }) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = IndigoRoyal,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = "Atualização Disponível!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NavyDeep
                )
                Text(
                    text = "A versão v${update.latestVersion} do VIDA REAL está pronta para instalar direto por aqui.",
                    fontSize = 13.sp,
                    color = SlateMuted
                )
                if (isDownloading) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = EmeraldMint
                    )
                    Text(
                        text = "Baixando... ${(progress * 100).toInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldMint
                    )
                } else {
                    Button(
                        onClick = onDownload,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = Color.White)
                    ) {
                        Text("ATUALIZAR AGORA", fontWeight = FontWeight.ExtraBold)
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Mais tarde", color = SlateMuted)
                    }
                }
            }
        }
    }
}
