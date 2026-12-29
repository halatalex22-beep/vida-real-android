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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidareal.game.data.VidaCatalog
import com.vidareal.game.domain.VidaEngine
import com.vidareal.game.model.InvestmentAsset
import com.vidareal.game.model.LifeState
import com.vidareal.game.model.LifestyleAsset
import com.vidareal.game.ui.theme.BorderSubtle
import com.vidareal.game.ui.theme.CyanNeon
import com.vidareal.game.ui.theme.EmeraldBright
import com.vidareal.game.ui.theme.EmeraldNeon
import com.vidareal.game.ui.theme.GoldNeon
import com.vidareal.game.ui.theme.IndigoDeep
import com.vidareal.game.ui.theme.IndigoRoyal
import com.vidareal.game.ui.theme.ObsidianBg
import com.vidareal.game.ui.theme.SurfaceCardAlt
import com.vidareal.game.ui.theme.SurfaceElevated
import com.vidareal.game.ui.theme.TextMuted
import com.vidareal.game.ui.theme.TextPrimary
import com.vidareal.game.ui.theme.TextSecondary
import com.vidareal.game.util.CurrencyFormatter

@Composable
fun PatrimonioScreen(
    state: LifeState,
    onInvest: (String, Long) -> Unit,
    onWithdraw: (String, Long) -> Unit,
    onBuyAsset: (String) -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val totalInvested = VidaEngine.totalInvestments(state)
    val totalAssets = VidaEngine.totalAssetsValue(state)
    val passiveMonth = VidaEngine.monthlyPassiveIncome(state)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SubTabPill("Investimentos (B3)", selectedSubTab == 0, Modifier.weight(1f)) { selectedSubTab = 0 }
            SubTabPill("Imóveis & Bens", selectedSubTab == 1, Modifier.weight(1f)) { selectedSubTab = 1 }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceElevated),
                    border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(Color(0xFF063B34), IndigoDeep)))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("PATRIMÔNIO LÍQUIDO", fontSize = 10.5.sp, fontWeight = FontWeight.Black, color = CyanNeon, letterSpacing = 0.8.sp)
                        Text(
                            text = CurrencyFormatter.formatFullBrl(VidaEngine.calculateNetWorth(state)),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "Investido: ${CurrencyFormatter.formatCompactBrl(totalInvested)}",
                                fontSize = 11.5.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "Bens: ${CurrencyFormatter.formatCompactBrl(totalAssets)}",
                                fontSize = 11.5.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "+${CurrencyFormatter.formatCompactBrl(passiveMonth)}/mês",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldBright
                            )
                        }
                    }
                }
            }

            if (selectedSubTab == 0) {
                items(VidaCatalog.investments, key = { it.id }) { inv ->
                    InvestmentCard(
                        asset = inv,
                        investedAmount = state.investments[inv.id] ?: 0L,
                        onInvest = { amt -> onInvest(inv.id, amt) },
                        onWithdrawAll = { onWithdraw(inv.id, state.investments[inv.id] ?: 0L) }
                    )
                }
            } else {
                items(VidaCatalog.assets, key = { it.id }) { asset ->
                    LifestyleAssetCard(
                        asset = asset,
                        owned = state.ownedAssets.contains(asset.id),
                        canAfford = state.cash >= asset.price,
                        onBuy = { onBuyAsset(asset.id) }
                    )
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun InvestmentCard(
    asset: InvestmentAsset,
    investedAmount: Long,
    onInvest: (Long) -> Unit,
    onWithdrawAll: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(asset.name, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Text("${asset.ticker} • ${asset.riskLabel}", fontSize = 11.5.sp, color = CyanNeon)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Aplicado", fontSize = 10.sp, color = TextSecondary)
                    Text(
                        text = CurrencyFormatter.formatFullBrl(investedAmount),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = if (investedAmount > 0) EmeraldBright else TextSecondary
                    )
                }
            }
            Text(asset.description, fontSize = 12.sp, color = TextSecondary)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QuickInvestButton("+R$ 500", Modifier.weight(1f)) { onInvest(500L) }
                QuickInvestButton("+R$ 2k", Modifier.weight(1f)) { onInvest(2_000L) }
                QuickInvestButton("+R$ 10k", Modifier.weight(1f)) { onInvest(10_000L) }
                if (investedAmount > 0L) {
                    OutlinedButton(
                        onClick = onWithdrawAll,
                        modifier = Modifier.weight(1f).height(38.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Text("Resgatar", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickInvestButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = IndigoRoyal, contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun LifestyleAssetCard(
    asset: LifestyleAsset,
    owned: Boolean,
    canAfford: Boolean,
    onBuy: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, if (owned) EmeraldNeon else BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(asset.name, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Text(asset.category.label, fontSize = 11.5.sp, color = TextSecondary)
                }
                if (owned) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = EmeraldNeon.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, EmeraldNeon)
                    ) {
                        Text(
                            text = "ADQUIRIDO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = EmeraldBright,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Text(
                        text = CurrencyFormatter.formatFullBrl(asset.price),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Black,
                        color = GoldNeon
                    )
                }
            }
            Text(asset.description, fontSize = 12.sp, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val rentText = if (asset.monthlyRentIncome > 0L) {
                    "Aluguel +${CurrencyFormatter.formatCompactBrl(asset.monthlyRentIncome)}/mês • "
                } else ""
                Text(
                    text = "${rentText}+${asset.happinessBonus} Fel • +${asset.charismaBonus} Car",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyanNeon
                )
                if (!owned) {
                    Button(
                        onClick = onBuy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (canAfford) EmeraldNeon else SurfaceCardAlt,
                            contentColor = if (canAfford) ObsidianBg else TextMuted
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("Comprar", fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}
