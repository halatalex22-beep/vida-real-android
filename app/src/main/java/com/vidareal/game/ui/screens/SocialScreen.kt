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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidareal.game.model.LifeState
import com.vidareal.game.model.PersonRelation
import com.vidareal.game.model.RelationRole
import com.vidareal.game.ui.theme.CanvasLight
import com.vidareal.game.ui.theme.CardBorder
import com.vidareal.game.ui.theme.CardWhite
import com.vidareal.game.ui.theme.CoralRed
import com.vidareal.game.ui.theme.CyanElectric
import com.vidareal.game.ui.theme.EmeraldMint
import com.vidareal.game.ui.theme.IndigoRoyal
import com.vidareal.game.ui.theme.NavyDeep
import com.vidareal.game.ui.theme.SlateDark
import com.vidareal.game.ui.theme.SlateMuted
import com.vidareal.game.ui.theme.VioletAccent

@Composable
fun SocialScreen(
    state: LifeState,
    onInteractPerson: (String, String) -> Unit,
    onMeetNewPerson: () -> Unit,
    onSelfCare: (String) -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }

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
            SubTabPill("Pessoas & Família", selectedSubTab == 0, Modifier.weight(1f)) { selectedSubTab = 0 }
            SubTabPill("Bem-Estar & Rotina", selectedSubTab == 1, Modifier.weight(1f)) { selectedSubTab = 1 }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (selectedSubTab == 0) {
                item {
                    Button(
                        onClick = onMeetNewPerson,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoRoyal, contentColor = Color.White)
                    ) {
                        Text("Conhecer Nova Pessoa (-12 Energia)", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
                items(state.relationships, key = { it.id }) { person ->
                    PersonCard(
                        person = person,
                        onAction = { action -> onInteractPerson(person.id, action) }
                    )
                }
            } else {
                item {
                    SelfCareCard(
                        title = "Treinar na Academia",
                        subtitle = "+10 Saúde • +5 Felicidade • +2 Carisma • -15 Energia",
                        costLabel = "R$ 150",
                        accent = CoralRed,
                        onClick = { onSelfCare("gym") }
                    )
                }
                item {
                    SelfCareCard(
                        title = "Estudar & Ler Livros",
                        subtitle = "+8 Inteligência • +2 Felicidade • -15 Energia",
                        costLabel = "Grátis",
                        accent = CyanElectric,
                        onClick = { onSelfCare("study") }
                    )
                }
                item {
                    SelfCareCard(
                        title = "Sessão de Terapia",
                        subtitle = "+14 Felicidade • +4 Saúde • +18 Energia",
                        costLabel = "R$ 300",
                        accent = VioletAccent,
                        onClick = { onSelfCare("therapy") }
                    )
                }
                item {
                    SelfCareCard(
                        title = "Férias no Litoral / Resort",
                        subtitle = "+24 Felicidade • +10 Saúde • Energia 100%",
                        costLabel = "R$ 2.500",
                        accent = EmeraldMint,
                        onClick = { onSelfCare("vacation") }
                    )
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun PersonCard(
    person: PersonRelation,
    onAction: (String) -> Unit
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
                Column {
                    Text(person.name, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = NavyDeep)
                    Text("${person.role.label} • ${person.age} anos", fontSize = 11.5.sp, color = SlateMuted)
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = IndigoRoyal.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "Vínculo ${person.closeness}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoRoyal,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { (person.closeness / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = EmeraldMint,
                trackColor = EmeraldMint.copy(alpha = 0.15f)
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = { onAction("hangout") },
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text("Sair (R$ 120)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                }
                OutlinedButton(
                    onClick = { onAction("gift") },
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text("Presente", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                }
                when (person.role) {
                    RelationRole.FRIEND -> {
                        Button(
                            onClick = { onAction("date") },
                            modifier = Modifier.weight(1f).height(36.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VioletAccent, contentColor = Color.White)
                        ) {
                            Text("Namorar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    RelationRole.PARTNER -> {
                        Button(
                            onClick = { onAction("marry") },
                            modifier = Modifier.weight(1f).height(36.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = Color.White)
                        ) {
                            Text("Casar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    RelationRole.SPOUSE -> {
                        Button(
                            onClick = { onAction("child") },
                            modifier = Modifier.weight(1f).height(36.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = IndigoRoyal, contentColor = Color.White)
                        ) {
                            Text("Ter Filho", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun SelfCareCard(
    title: String,
    subtitle: String,
    costLabel: String,
    accent: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = NavyDeep)
                Text(subtitle, fontSize = 11.5.sp, color = SlateMuted)
            }
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(costLabel, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
