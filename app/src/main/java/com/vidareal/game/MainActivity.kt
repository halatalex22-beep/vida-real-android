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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vidareal.game.data.VidaCatalog
import com.vidareal.game.domain.VidaEngine
import com.vidareal.game.model.Gender
import com.vidareal.game.model.LifeState
import com.vidareal.game.ui.VidaRealViewModel
import com.vidareal.game.ui.screens.CarreiraScreen
import com.vidareal.game.ui.screens.ConfigScreen
import com.vidareal.game.ui.screens.OnboardingScreen
import com.vidareal.game.ui.screens.PatrimonioScreen
import com.vidareal.game.ui.screens.SocialScreen
import com.vidareal.game.ui.screens.VidaScreen
import com.vidareal.game.ui.screens.YearSummaryDialog
import com.vidareal.game.ui.theme.BorderSubtle
import com.vidareal.game.ui.theme.CyanNeon
import com.vidareal.game.ui.theme.EmeraldBright
import com.vidareal.game.ui.theme.EmeraldNeon
import com.vidareal.game.ui.theme.GoldNeon
import com.vidareal.game.ui.theme.IndigoRoyal
import com.vidareal.game.ui.theme.ObsidianBg
import com.vidareal.game.ui.theme.SurfaceCardAlt
import com.vidareal.game.ui.theme.SurfaceDock
import com.vidareal.game.ui.theme.SurfaceElevated
import com.vidareal.game.ui.theme.TextMuted
import com.vidareal.game.ui.theme.TextPrimary
import com.vidareal.game.ui.theme.TextSecondary
import com.vidareal.game.ui.theme.VidaRealTheme
import com.vidareal.game.util.CurrencyFormatter
import com.vidareal.game.util.UpdateCheckResult

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#090D16")),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0E1525"))
        )
        setContent {
            VidaRealTheme {
                VidaRealApp()
            }
        }
    }
}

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

    // 0 = Vida, 1 = Carreira, 2 = Patrimônio, 3 = Social
    var selectedTab by remember { mutableIntStateOf(0) }
    var showConfig by remember { mutableStateOf(false) }

    if (!state.hasSeenOnboarding) {
        OnboardingScreen(
            initialName = state.playerName,
            initialGender = state.gender,
            initialCity = state.city,
            onStart = { name, gender, city -> vm.completeOnboarding(name, gender, city) }
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
        ) {
            Scaffold(
                containerColor = ObsidianBg,
                topBar = {
                    VidaGameTopHud(
                        state = state,
                        showConfig = showConfig,
                        onToggleConfig = { showConfig = !showConfig }
                    )
                },
                bottomBar = {
                    VidaGameBottomDock(
                        selectedTab = if (showConfig) -1 else selectedTab,
                        age = state.age,
                        isGameOver = state.isGameOver,
                        onSelectTab = { idx ->
                            showConfig = false
                            selectedTab = idx
                        },
                        onAdvanceYear = {
                            showConfig = false
                            selectedTab = 0
                            vm.advanceYear()
                        }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showConfig) {
                        ConfigScreen(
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
                    } else {
                        when (selectedTab) {
                            0 -> VidaScreen(
                                state = state,
                                onChooseDilemma = vm::chooseDilemma,
                                onRestartLife = vm::restartLife,
                                onQuickAction = { targetTab ->
                                    selectedTab = targetTab
                                }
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
                        }
                    }
                }
            }

            // Bottom floating neon-glass feedback toast
            AnimatedVisibility(
                visible = feedback != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 96.dp, start = 16.dp, end = 16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCardAlt.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.45f)),
                    shadowElevation = 10.dp
                ) {
                    Text(
                        text = feedback.orEmpty(),
                        color = TextPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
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
private fun VidaGameTopHud(
    state: LifeState,
    showConfig: Boolean,
    onToggleConfig: () -> Unit
) {
    val netWorth = VidaEngine.calculateNetWorth(state)
    val monthlyIncome = VidaEngine.monthlySalary(state) + VidaEngine.monthlyPassiveIncome(state)
    val currentJob = VidaCatalog.jobById(state.currentJobId)
    val avatarRes = if (state.gender == Gender.FEMALE) R.drawable.avatar_vida_female else R.drawable.avatar_vida_male

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianBg)
    ) {
        // Subtle twilight city skyline backdrop behind HUD
        Image(
            painter = painterResource(R.drawable.banner_vida_city),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.22f,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianBg.copy(alpha = 0.55f),
                            ObsidianBg.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Row 1: Portrait Avatar + Name/Job + Energy Pill + Settings Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Character Portrait with Glowing Ring & Age Badge
                Box(modifier = Modifier.size(48.dp)) {
                    Image(
                        painter = painterResource(avatarRes),
                        contentDescription = state.playerName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(listOf(CyanNeon, EmeraldNeon)),
                                shape = CircleShape
                            )
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GoldNeon,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 2.dp)
                    ) {
                        Text(
                            text = "${state.age}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = ObsidianBg,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.playerName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(state.city.substringBefore(" -"))
                            append(" • ")
                            append(currentJob?.title ?: "Em busca de vaga")
                        },
                        fontSize = 11.5.sp,
                        color = CyanNeon.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Energy Pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceCardAlt.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Bolt,
                            contentDescription = "Energia",
                            tint = EmeraldBright,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${state.energy}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldBright
                        )
                    }
                }

                // Settings toggle button
                Surface(
                    onClick = onToggleConfig,
                    shape = CircleShape,
                    color = if (showConfig) CyanNeon else SurfaceCardAlt.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, if (showConfig) CyanNeon else BorderSubtle),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (showConfig) Icons.Rounded.Close else Icons.Rounded.Settings,
                            contentDescription = "Configurações",
                            tint = if (showConfig) ObsidianBg else TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Row 2: Unified Glass Financial Strip (auto height, zero clipping!)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceElevated.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FinanceStripMetric(
                        label = "SALDO",
                        value = CurrencyFormatter.formatCompactBrl(state.cash),
                        accent = EmeraldBright,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(26.dp)
                            .background(BorderSubtle)
                    )
                    FinanceStripMetric(
                        label = "PATRIMÔNIO",
                        value = CurrencyFormatter.formatCompactBrl(netWorth),
                        accent = CyanNeon,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(26.dp)
                            .background(BorderSubtle)
                    )
                    FinanceStripMetric(
                        label = "RENDA/MÊS",
                        value = CurrencyFormatter.formatCompactBrl(monthlyIncome),
                        accent = GoldNeon,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FinanceStripMetric(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 0.6.sp,
            maxLines = 1
        )
        Text(
            text = value,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Black,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun VidaGameBottomDock(
    selectedTab: Int,
    age: Int,
    isGameOver: Boolean,
    onSelectTab: (Int) -> Unit,
    onAdvanceYear: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = SurfaceDock,
            border = BorderStroke(1.dp, BorderSubtle),
            shadowElevation = 16.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                DockTabItem("Vida", Icons.Rounded.AutoAwesome, selectedTab == 0, Modifier.weight(1f)) {
                    onSelectTab(0)
                }
                DockTabItem("Carreira", Icons.Rounded.Work, selectedTab == 1, Modifier.weight(1f)) {
                    onSelectTab(1)
                }

                // Center Glowing +1 ANO Game Action Orb
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .clickable(enabled = !isGameOver) { onAdvanceYear() },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(10.dp, CircleShape, ambientColor = EmeraldNeon, spotColor = CyanNeon)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (isGameOver) listOf(TextMuted, TextMuted)
                                    else listOf(EmeraldNeon, CyanNeon)
                                )
                            )
                            .border(2.dp, TextPrimary.copy(alpha = 0.28f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.FastForward,
                                contentDescription = "Avançar 1 Ano",
                                tint = ObsidianBg,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "+1 ANO",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black,
                                color = ObsidianBg
                            )
                        }
                    }
                    Text(
                        text = "${age + 1} anos",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldBright
                    )
                }

                DockTabItem("Patrimônio", Icons.Rounded.AccountBalance, selectedTab == 2, Modifier.weight(1f)) {
                    onSelectTab(2)
                }
                DockTabItem("Social", Icons.Rounded.Groups, selectedTab == 3, Modifier.weight(1f)) {
                    onSelectTab(3)
                }
            }
        }
    }
}

@Composable
private fun DockTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) CyanNeon else TextMuted,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (selected) TextPrimary else TextMuted,
            maxLines = 1
        )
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
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceElevated),
            border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(CyanNeon.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = CyanNeon,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "Atualização Disponível!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text(
                    text = "A versão v${update.latestVersion} do VIDA REAL está pronta para instalar direto por aqui.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                if (isDownloading) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = EmeraldNeon,
                        trackColor = SurfaceCardAlt
                    )
                    Text(
                        text = "Baixando... ${(progress * 100).toInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldBright
                    )
                } else {
                    Button(
                        onClick = onDownload,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = ObsidianBg)
                    ) {
                        Text("ATUALIZAR AGORA", fontWeight = FontWeight.Black)
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Mais tarde", color = TextSecondary)
                    }
                }
            }
        }
    }
}
