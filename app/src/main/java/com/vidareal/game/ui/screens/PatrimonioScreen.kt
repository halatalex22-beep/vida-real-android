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
import com.vidareal.game.ui.theme.CanvasLight
import com.vidareal.game.ui.theme.CardBorder
import com.vidareal.game.ui.theme.CardWhite
import com.vidareal.game.ui.theme.CyanBright
import com.vidareal.game.ui.theme.EmeraldMint
import com.vidareal.game.ui.theme.EmeraldSoft
import com.vidareal.game.ui.theme.IndigoRoyal
import com.vidareal.game.ui.theme.NavyDeep
import com.vidareal.game.ui.theme.SlateDark
import com.vidareal.game.ui.theme.SlateMuted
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
            .background(CanvasLight)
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
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyDeep)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(NavyDeep, IndigoRoyal)))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("RESUMO PATRIMONIAL", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = CyanBright)
                        Text(
                            text = CurrencyFormatter.formatFullBrl(VidaEngine.calculateNetWorth(state)),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "Investido: ${CurrencyFormatter.formatCompactBrl(totalInvested)}",
                                fontSize = 11.5.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "Bens: ${CurrencyFormatter.formatCompactBrl(totalAssets)}",
                                fontSize = 11.5.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "Passiva: ${CurrencyFormatter.formatCompactBrl(passiveMonth)}/m",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldMint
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(asset.name, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = NavyDeep)
                    Text("${asset.ticker} • ${asset.riskLabel}", fontSize = 11.5.sp, color = SlateMuted)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Aplicado", fontSize = 10.sp, color = SlateMuted)
                    Text(
                        text = CurrencyFormatter.formatFullBrl(investedAmount),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (investedAmount > 0) EmeraldMint else SlateDark
                    )
                }
            }
            Text(asset.description, fontSize = 12.sp, color = SlateDark)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QuickInvestButton("+R$ 500", Modifier.weight(1f)) { onInvest(500L) }
                QuickInvestButton("+R$ 2k", Modifier.weight(1f)) { onInvest(2_000L) }
                QuickInvestButton("+R$ 10k", Modifier.weight(1f)) { onInvest(10_000L) }
                if (investedAmount > 0L) {
                    OutlinedButton(
                        onClick = onWithdrawAll,
                        modifier = Modifier.weight(1f).height(36.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Text("Resgatar", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateDark)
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
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = IndigoRoyal, contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LifestyleAssetCard(
    asset: LifestyleAsset,
    owned: Boolean,
    canAfford: Boolean,
    onBuy: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, if (owned) EmeraldMint else CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(asset.name, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = NavyDeep)
                    Text(asset.category.label, fontSize = 11.5.sp, color = SlateMuted)
                }
                if (owned) {
                    Surface(shape = RoundedCornerShape(99.dp), color = EmeraldSoft) {
                        Text(
                            text = "ADQUIRIDO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldMint,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Text(
                        text = CurrencyFormatter.formatFullBrl(asset.price),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = IndigoRoyal
                    )
                }
            }
            Text(asset.description, fontSize = 12.sp, color = SlateDark)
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
                    fontWeight = FontWeight.SemiBold,
                    color = EmeraldMint
                )
                if (!owned) {
                    Button(
                        onClick = onBuy,
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (canAfford) EmeraldMint else SlateMuted.copy(alpha = 0.4f),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("Comprar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
