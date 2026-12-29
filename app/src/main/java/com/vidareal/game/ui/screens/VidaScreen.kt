package com.vidareal.game.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vidareal.game.R
import com.vidareal.game.data.VidaCatalog
import com.vidareal.game.domain.VidaEngine
import com.vidareal.game.model.Gender
import com.vidareal.game.model.LifeDilemma
import com.vidareal.game.model.LifeEventEntry
import com.vidareal.game.model.LifeState
import com.vidareal.game.model.YearSummary
import com.vidareal.game.ui.theme.AmberNeon
import com.vidareal.game.ui.theme.BorderSubtle
import com.vidareal.game.ui.theme.CoralRed
import com.vidareal.game.ui.theme.CyanNeon
import com.vidareal.game.ui.theme.EmeraldBright
import com.vidareal.game.ui.theme.EmeraldNeon
import com.vidareal.game.ui.theme.GoldNeon
import com.vidareal.game.ui.theme.IndigoDeep
import com.vidareal.game.ui.theme.IndigoRoyal
import com.vidareal.game.ui.theme.ObsidianBg
import com.vidareal.game.ui.theme.RoseNeon
import com.vidareal.game.ui.theme.SurfaceCardAlt
import com.vidareal.game.ui.theme.SurfaceElevated
import com.vidareal.game.ui.theme.TextMuted
import com.vidareal.game.ui.theme.TextPrimary
import com.vidareal.game.ui.theme.TextSecondary
import com.vidareal.game.ui.theme.VioletNeon
import com.vidareal.game.util.CurrencyFormatter
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun VidaScreen(
    state: LifeState,
    onChooseDilemma: (Boolean) -> Unit,
    onRestartLife: () -> Unit,
    onQuickAction: (Int) -> Unit
) {
    val dilemma = VidaCatalog.dilemmaById(state.currentDilemmaId)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Sleek 4-column Neon Stat Gauges (zero Material 3 stop dots!)
        item {
            CompactNeonStatsRow(state = state)
        }

        // 2. Stacked Swipeable Dilemma Deck OR Game Over Card
        item {
            if (state.isGameOver) {
                GameOverCard(state = state, onRestartLife = onRestartLife)
            } else {
                StackedSwipeDilemmaDeck(
                    dilemma = dilemma,
                    onChooseLeft = { onChooseDilemma(false) },
                    onChooseRight = { onChooseDilemma(true) }
                )
            }
        }

        // 3. Quick Action Shortcuts
        if (!state.isGameOver) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickShortcutChip("Carreira", Icons.Rounded.Work, CyanNeon, Modifier.weight(1f)) {
                        onQuickAction(1)
                    }
                    QuickShortcutChip("Investir", Icons.Rounded.TrendingUp, EmeraldBright, Modifier.weight(1f)) {
                        onQuickAction(2)
                    }
                    QuickShortcutChip("Social", Icons.Rounded.Groups, VioletNeon, Modifier.weight(1f)) {
                        onQuickAction(3)
                    }
                }
            }
        }

        // 4. Timeline Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Diário de Vida",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = SurfaceCardAlt,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text(
                        text = "${state.year} • ${state.dilemmasResolvedThisYear} escolhas",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        items(state.lifeLog.take(15), key = { it.id }) { entry ->
            LifeLogRow(entry = entry)
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun CompactNeonStatsRow(state: LifeState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NeonStatTile("Saúde", state.health, RoseNeon, Icons.Rounded.Favorite, Modifier.weight(1f))
        NeonStatTile("Feliz", state.happiness, AmberNeon, Icons.Rounded.Mood, Modifier.weight(1f))
        NeonStatTile("Intel.", state.intelligence, CyanNeon, Icons.Rounded.Psychology, Modifier.weight(1f))
        NeonStatTile("Carisma", state.charisma, VioletNeon, Icons.Rounded.AutoAwesome, Modifier.weight(1f))
    }
}

@Composable
private fun NeonStatTile(
    label: String,
    value: Int,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(14.dp))
                Text(
                    text = "$value",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
            }
            // Custom smooth glowing bar (zero stop-indicator dots)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(color.copy(alpha = 0.16f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((value / 100f).coerceIn(0.03f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(99.dp))
                        .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.75f), color)))
                )
            }
            Text(
                text = label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}

private data class CategoryVisual(
    val gradient: List<Color>,
    val icon: ImageVector,
    val accent: Color
)

private fun categoryVisual(category: String): CategoryVisual = when (category.lowercase()) {
    "oportunidade", "carreira", "empreender" -> CategoryVisual(
        listOf(Color(0xFF0F2F4F), Color(0xFF0E7490)),
        Icons.Rounded.Work,
        CyanNeon
    )
    "finanças", "consumo" -> CategoryVisual(
        listOf(Color(0xFF064E3B), Color(0xFF047857)),
        Icons.Rounded.AccountBalance,
        EmeraldBright
    )
    "saúde" -> CategoryVisual(
        listOf(Color(0xFF4C1D3D), Color(0xFF9F1239)),
        Icons.Rounded.Favorite,
        RoseNeon
    )
    "evolução" -> CategoryVisual(
        listOf(Color(0xFF1E1B4B), Color(0xFF4338CA)),
        Icons.Rounded.School,
        VioletNeon
    )
    "amizade", "social" -> CategoryVisual(
        listOf(Color(0xFF3B1D5E), Color(0xFF6D28D9)),
        Icons.Rounded.Groups,
        VioletNeon
    )
    "lazer" -> CategoryVisual(
        listOf(Color(0xFF451A03), Color(0xFFB45309)),
        Icons.Rounded.BeachAccess,
        GoldNeon
    )
    "imprevisto" -> CategoryVisual(
        listOf(Color(0xFF3F1D1D), Color(0xFF991B1B)),
        Icons.Rounded.Build,
        AmberNeon
    )
    else -> CategoryVisual(
        listOf(IndigoDeep, IndigoRoyal),
        Icons.Rounded.LocalFireDepartment,
        CyanNeon
    )
}

@Composable
private fun StackedSwipeDilemmaDeck(
    dilemma: LifeDilemma,
    onChooseLeft: () -> Unit,
    onChooseRight: () -> Unit
) {
    var dragX by remember(dilemma.id) { mutableFloatStateOf(0f) }
    val animatedX by animateFloatAsState(targetValue = dragX, label = "deckSwipeX")
    val swipeThreshold = 145f
    val visual = categoryVisual(dilemma.category)
    val dragRatio = (abs(animatedX) / swipeThreshold).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        // Peeking stacked deck card behind the active card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .align(Alignment.BottomCenter)
                .offset(y = 8.dp)
                .scale(0.95f),
            shape = RoundedCornerShape(24.dp),
            color = SurfaceCardAlt.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, BorderSubtle.copy(alpha = 0.6f))
        ) {}

        // Active Swipeable Game Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(animatedX.roundToInt(), 0) }
                .rotate((animatedX / 34f).coerceIn(-9f, 9f))
                .pointerInput(dilemma.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            when {
                                dragX > swipeThreshold -> {
                                    dragX = 0f
                                    onChooseRight()
                                }
                                dragX < -swipeThreshold -> {
                                    dragX = 0f
                                    onChooseLeft()
                                }
                                else -> dragX = 0f
                            }
                        },
                        onDragCancel = { dragX = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            dragX = (dragX + dragAmount).coerceIn(-250f, 250f)
                        }
                    )
                },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceElevated),
            border = BorderStroke(
                width = if (abs(animatedX) > 35f) 2.dp else 1.2.dp,
                color = when {
                    animatedX > 35f -> EmeraldNeon
                    animatedX < -35f -> RoseNeon
                    else -> BorderSubtle
                }
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Illustrated Gradient Hero Header inside the Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(114.dp)
                        .background(Brush.linearGradient(visual.gradient))
                        .padding(16.dp)
                ) {
                    // Decorative oversized emblem on right
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .size(92.dp)
                            .align(Alignment.CenterEnd)
                            .offset(x = 12.dp)
                    )

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = ObsidianBg.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, visual.accent.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = visual.icon,
                                        contentDescription = null,
                                        tint = visual.accent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = dilemma.category.uppercase(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = visual.accent,
                                        letterSpacing = 0.6.sp
                                    )
                                }
                            }
                            Text(
                                text = "← Arraste →",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }

                        Text(
                            text = dilemma.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Live Swipe Stamp Overlay
                    if (abs(animatedX) > 35f) {
                        val isRight = animatedX > 0
                        Surface(
                            modifier = Modifier
                                .align(if (isRight) Alignment.TopStart else Alignment.TopEnd)
                                .alpha(dragRatio)
                                .rotate(if (isRight) -10f else 10f),
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianBg.copy(alpha = 0.85f),
                            border = BorderStroke(2.dp, if (isRight) EmeraldBright else RoseNeon)
                        ) {
                            Text(
                                text = if (isRight) "ACEITAR" else "PASSAR",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isRight) EmeraldBright else RoseNeon,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Body & Action Buttons
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = dilemma.description,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = TextPrimary.copy(alpha = 0.92f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onChooseLeft,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SurfaceCardAlt,
                                contentColor = TextPrimary
                            ),
                            border = BorderStroke(1.dp, BorderSubtle),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(
                                text = dilemma.leftOption.label,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = onChooseRight,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldNeon,
                                contentColor = ObsidianBg
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(
                                text = dilemma.rightOption.label,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickShortcutChip(
    label: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(42.dp),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1)
        }
    }
}

@Composable
private fun LifeLogRow(entry: LifeEventEntry) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (entry.isPositive) EmeraldNeon.copy(alpha = 0.16f) else RoseNeon.copy(alpha = 0.16f))
                    .border(
                        1.dp,
                        if (entry.isPositive) EmeraldNeon.copy(alpha = 0.45f) else RoseNeon.copy(alpha = 0.45f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${entry.age}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = if (entry.isPositive) EmeraldBright else RoseNeon
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(entry.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(entry.detail, fontSize = 11.5.sp, color = TextSecondary, lineHeight = 16.sp)
            }
            if (entry.cashDelta != 0L) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (entry.cashDelta > 0) EmeraldNeon.copy(alpha = 0.14f) else RoseNeon.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = (if (entry.cashDelta > 0) "+" else "") + CurrencyFormatter.formatCompactBrl(entry.cashDelta),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (entry.cashDelta > 0) EmeraldBright else RoseNeon,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GameOverCard(state: LifeState, onRestartLife: () -> Unit) {
    val netWorth = VidaEngine.calculateNetWorth(state)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceElevated),
        border = BorderStroke(1.5.dp, GoldNeon.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldNeon, modifier = Modifier.size(42.dp))
            Text("Legado Concluído", fontSize = 21.sp, fontWeight = FontWeight.Black, color = TextPrimary)
            Text(
                text = state.deathReason ?: "Sua história chegou ao fim aos ${state.age} anos.",
                fontSize = 13.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Patrimônio Final: ${CurrencyFormatter.formatFullBrl(netWorth)}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = CyanNeon
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onRestartLife,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = ObsidianBg)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("COMEÇAR NOVA VIDA", fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
fun YearSummaryDialog(summary: YearSummary, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .statusBarsPadding()
                .navigationBarsPadding(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceElevated),
            border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(IndigoDeep, IndigoRoyal)))
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = "FECHAMENTO DE ${summary.newYear}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CyanNeon,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Você completou ${summary.newAge} anos!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }

                SummaryLine("Salário Anual (com 13º)", summary.annualSalary, EmeraldBright)
                SummaryLine("Renda Passiva (Aluguéis/FIIs)", summary.annualPassiveIncome, EmeraldBright)
                SummaryLine("Rendimento de Investimentos", summary.investmentReturn, if (summary.investmentReturn >= 0) CyanNeon else RoseNeon)
                SummaryLine("Custo de Vida Anual", -summary.annualLivingCost, RoseNeon)
                HorizontalDivider(color = BorderSubtle)
                SummaryLine("Balanço Líquido no Caixa", summary.netCashChange, if (summary.netCashChange >= 0) EmeraldBright else RoseNeon, bold = true)

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceCardAlt,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(summary.randomEventTitle, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = GoldNeon)
                        Text(summary.randomEventDetail, fontSize = 12.sp, color = TextSecondary)
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = ObsidianBg)
                ) {
                    Text("CONTINUAR", fontSize = 14.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: Long, color: Color, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = if (bold) 13.5.sp else 12.5.sp,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (bold) TextPrimary else TextSecondary
        )
        Text(
            text = (if (value > 0) "+" else "") + CurrencyFormatter.formatFullBrl(value),
            fontSize = if (bold) 14.5.sp else 13.sp,
            fontWeight = FontWeight.Black,
            color = color
        )
    }
}

@Composable
fun OnboardingScreen(
    initialName: String,
    initialGender: Gender,
    initialCity: String,
    onStart: (String, Gender, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var gender by remember { mutableStateOf(initialGender) }
    var selectedCity by remember { mutableStateOf(initialCity) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Full-bleed Brazilian twilight city backdrop on top
        Image(
            painter = painterResource(R.drawable.banner_vida_city),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .align(Alignment.TopCenter)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianBg.copy(alpha = 0.25f),
                        0.28f to ObsidianBg.copy(alpha = 0.92f),
                        1.0f to ObsidianBg
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = ObsidianBg.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "VIDA REAL • SIMULADOR BRASILEIRO",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = CyanNeon,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Text(
                    text = "Construa sua história do zero",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary,
                    lineHeight = 32.sp
                )

                // Selectable 3D Character Portraits
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PortraitChoiceCard(
                        label = "Masculino",
                        drawableRes = R.drawable.avatar_vida_male,
                        selected = gender == Gender.MALE,
                        modifier = Modifier.weight(1f),
                        onClick = { gender = Gender.MALE }
                    )
                    PortraitChoiceCard(
                        label = "Feminino",
                        drawableRes = R.drawable.avatar_vida_female,
                        selected = gender == Gender.FEMALE,
                        modifier = Modifier.weight(1f),
                        onClick = { gender = Gender.FEMALE }
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do Personagem") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanNeon,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = CyanNeon,
                        unfocusedLabelColor = TextSecondary
                    )
                )

                Text("Cidade Natal", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    VidaCatalog.cities.chunked(2).forEach { rowCities ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowCities.forEach { city ->
                                val selected = selectedCity == city
                                Surface(
                                    onClick = { selectedCity = city },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) EmeraldNeon.copy(alpha = 0.16f) else SurfaceElevated,
                                    border = BorderStroke(1.2.dp, if (selected) EmeraldNeon else BorderSubtle)
                                ) {
                                    Text(
                                        text = city,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (selected) EmeraldBright else TextSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { onStart(name, gender, selectedCity) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = ObsidianBg)
            ) {
                Text("COMEÇAR AOS 18 ANOS", fontSize = 15.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
            }
        }
    }
}

@Composable
private fun PortraitChoiceCard(
    label: String,
    drawableRes: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) SurfaceCardAlt else SurfaceElevated,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) CyanNeon else BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(drawableRes),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .border(2.dp, if (selected) CyanNeon else BorderSubtle, CircleShape)
            )
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (selected) CyanNeon else TextSecondary
            )
        }
    }
}
