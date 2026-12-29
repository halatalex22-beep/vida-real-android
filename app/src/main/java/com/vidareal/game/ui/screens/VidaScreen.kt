package com.vidareal.game.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vidareal.game.data.VidaCatalog
import com.vidareal.game.domain.VidaEngine
import com.vidareal.game.model.Gender
import com.vidareal.game.model.LifeDilemma
import com.vidareal.game.model.LifeEventEntry
import com.vidareal.game.model.LifeState
import com.vidareal.game.model.YearSummary
import com.vidareal.game.ui.theme.AmberWarm
import com.vidareal.game.ui.theme.CanvasLight
import com.vidareal.game.ui.theme.CardBorder
import com.vidareal.game.ui.theme.CardWhite
import com.vidareal.game.ui.theme.CoralRed
import com.vidareal.game.ui.theme.CyanBright
import com.vidareal.game.ui.theme.CyanElectric
import com.vidareal.game.ui.theme.EmeraldMint
import com.vidareal.game.ui.theme.EmeraldSoft
import com.vidareal.game.ui.theme.GoldBright
import com.vidareal.game.ui.theme.IndigoRoyal
import com.vidareal.game.ui.theme.NavyDeep
import com.vidareal.game.ui.theme.SlateDark
import com.vidareal.game.ui.theme.SlateMuted
import com.vidareal.game.ui.theme.VioletAccent
import com.vidareal.game.util.CurrencyFormatter
import kotlin.math.roundToInt

@Composable
fun VidaScreen(
    state: LifeState,
    onChooseDilemma: (Boolean) -> Unit,
    onAdvanceYear: () -> Unit,
    onRestartLife: () -> Unit
) {
    val dilemma = VidaCatalog.dilemmaById(state.currentDilemmaId)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasLight),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 4 Life Stats + Energy Card
        item {
            LifeStatsCard(state = state)
        }

        // Game over banner OR Swipeable Dilemma Card
        item {
            if (state.isGameOver) {
                GameOverCard(state = state, onRestartLife = onRestartLife)
            } else {
                SwipeDilemmaCard(
                    dilemma = dilemma,
                    onChooseLeft = { onChooseDilemma(false) },
                    onChooseRight = { onChooseDilemma(true) }
                )
            }
        }

        // Prominent +1 Year Action Button
        if (!state.isGameOver) {
            item {
                Button(
                    onClick = onAdvanceYear,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IndigoRoyal,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "AVANÇAR +1 ANO (${state.age + 1} ANOS)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        // Life Timeline Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Linha do Tempo",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NavyDeep
                )
                Text(
                    text = "${state.year} • ${state.dilemmasResolvedThisYear} decisões neste ano",
                    fontSize = 11.sp,
                    color = SlateMuted
                )
            }
        }

        items(state.lifeLog.take(15), key = { it.id }) { entry ->
            LifeLogRow(entry = entry)
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun LifeStatsCard(state: LifeState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatBarItem(
                    label = "Saúde",
                    value = state.health,
                    color = CoralRed,
                    icon = Icons.Rounded.Favorite,
                    modifier = Modifier.weight(1f)
                )
                StatBarItem(
                    label = "Felicidade",
                    value = state.happiness,
                    color = AmberWarm,
                    icon = Icons.Rounded.Mood,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatBarItem(
                    label = "Inteligência",
                    value = state.intelligence,
                    color = CyanElectric,
                    icon = Icons.Rounded.Psychology,
                    modifier = Modifier.weight(1f)
                )
                StatBarItem(
                    label = "Carisma",
                    value = state.charisma,
                    color = VioletAccent,
                    icon = Icons.Rounded.AutoAwesome,
                    modifier = Modifier.weight(1f)
                )
            }
            HorizontalDivider(color = CardBorder)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Energia do Ano", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                }
                Text("${state.energy}%", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldMint)
            }
            LinearProgressIndicator(
                progress = { (state.energy / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = EmeraldMint,
                trackColor = EmeraldSoft
            )
        }
    }
}

@Composable
private fun StatBarItem(
    label: String,
    value: Int,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = SlateDark)
            }
            Text("$value", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = color)
        }
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.14f)
        )
    }
}

@Composable
private fun SwipeDilemmaCard(
    dilemma: LifeDilemma,
    onChooseLeft: () -> Unit,
    onChooseRight: () -> Unit
) {
    var dragX by remember(dilemma.id) { mutableFloatStateOf(0f) }
    val animatedX by animateFloatAsState(targetValue = dragX, label = "swipeX")
    val swipeThreshold = 150f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(animatedX.roundToInt(), 0) }
            .rotate((animatedX / 36f).coerceIn(-8f, 8f))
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
                        dragX = (dragX + dragAmount).coerceIn(-240f, 240f)
                    }
                )
            },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(
            width = if (kotlin.math.abs(animatedX) > 40f) 2.dp else 1.dp,
            color = when {
                animatedX > 40f -> EmeraldMint
                animatedX < -40f -> CoralRed
                else -> CardBorder
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = IndigoRoyal.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = dilemma.category.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = IndigoRoyal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Arraste ← ou →",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = SlateMuted
                )
            }

            Text(
                text = dilemma.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = NavyDeep
            )

            Text(
                text = dilemma.description,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                color = SlateDark
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onChooseLeft,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.2.dp, SlateMuted.copy(alpha = 0.45f)),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text(
                        text = dilemma.leftOption.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateDark,
                        maxLines = 1
                    )
                }
                Button(
                    onClick = onChooseRight,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldMint,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text(
                        text = dilemma.rightOption.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun LifeLogRow(entry: LifeEventEntry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (entry.isPositive) EmeraldSoft else CoralRed.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${entry.age}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (entry.isPositive) EmeraldMint else CoralRed
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(entry.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NavyDeep)
                Text(entry.detail, fontSize = 11.5.sp, color = SlateMuted, lineHeight = 16.sp)
            }
            if (entry.cashDelta != 0L) {
                Text(
                    text = (if (entry.cashDelta > 0) "+" else "") + CurrencyFormatter.formatCompactBrl(entry.cashDelta),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (entry.cashDelta > 0) EmeraldMint else CoralRed
                )
            }
        }
    }
}

@Composable
private fun GameOverCard(state: LifeState, onRestartLife: () -> Unit) {
    val netWorth = VidaEngine.calculateNetWorth(state)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = NavyDeep)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldBright, modifier = Modifier.size(38.dp))
            Text("Fim de uma Jornada", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(
                text = state.deathReason ?: "Sua história chegou ao fim aos ${state.age} anos.",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Patrimônio Final: ${CurrencyFormatter.formatFullBrl(netWorth)}",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyanBright
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onRestartLife,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = Color.White)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("COMEÇAR NOVA VIDA", fontWeight = FontWeight.ExtraBold)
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
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(NavyDeep, IndigoRoyal)))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "RESUMO DO ANO ${summary.newYear}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanBright
                        )
                        Text(
                            text = "Você completou ${summary.newAge} anos!",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                SummaryLine("Salário Anual (com 13º)", summary.annualSalary, EmeraldMint)
                SummaryLine("Renda Passiva (Aluguéis/FIIs)", summary.annualPassiveIncome, EmeraldMint)
                SummaryLine("Rendimento de Investimentos", summary.investmentReturn, if (summary.investmentReturn >= 0) CyanElectric else CoralRed)
                SummaryLine("Custo de Vida Anual", -summary.annualLivingCost, CoralRed)
                HorizontalDivider(color = CardBorder)
                SummaryLine("Balanço Líquido no Caixa", summary.netCashChange, if (summary.netCashChange >= 0) EmeraldMint else CoralRed, bold = true)

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CanvasLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(summary.randomEventTitle, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = NavyDeep)
                        Text(summary.randomEventDetail, fontSize = 12.sp, color = SlateDark)
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoRoyal, contentColor = Color.White)
                ) {
                    Text("CONTINUAR", fontWeight = FontWeight.ExtraBold)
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
            color = if (bold) NavyDeep else SlateDark
        )
        Text(
            text = (if (value > 0) "+" else "") + CurrencyFormatter.formatFullBrl(value),
            fontSize = if (bold) 14.sp else 13.sp,
            fontWeight = FontWeight.ExtraBold,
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
            .background(Brush.verticalGradient(listOf(NavyDeep, IndigoRoyal, NavyDeep)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = IndigoRoyal.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "SIMULADOR BRASILEIRO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IndigoRoyal,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = "Crie sua vida no VIDA REAL",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = NavyDeep
                    )
                    Text(
                        text = "Você começa aos 18 anos com R$ 2.500 no bolso. Estude, suba na carreira, invista na B3, compre imóveis e construa sua família.",
                        fontSize = 13.sp,
                        color = SlateMuted,
                        lineHeight = 18.sp
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Seu Nome") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Text("Perfil", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NavyDeep)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Gender.entries.forEach { g ->
                            val selected = gender == g
                            OutlinedButton(
                                onClick = { gender = g },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (selected) IndigoRoyal else Color.Transparent,
                                    contentColor = if (selected) Color.White else SlateDark
                                ),
                                border = BorderStroke(1.dp, if (selected) IndigoRoyal else CardBorder)
                            ) {
                                Text(g.label, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Text("Cidade Natal", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NavyDeep)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        VidaCatalog.cities.chunked(2).forEach { rowCities ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowCities.forEach { city ->
                                    val selected = selectedCity == city
                                    Surface(
                                        onClick = { selectedCity = city },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) EmeraldSoft else CanvasLight,
                                        border = BorderStroke(1.dp, if (selected) EmeraldMint else CardBorder)
                                    ) {
                                        Text(
                                            text = city,
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                            color = if (selected) NavyDeep else SlateDark,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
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
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = Color.White)
                ) {
                    Text("INICIAR JORNADA", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
