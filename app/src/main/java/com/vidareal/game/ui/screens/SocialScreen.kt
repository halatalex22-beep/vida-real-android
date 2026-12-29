package com.vidareal.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidareal.game.model.LifeState
import com.vidareal.game.model.PersonRelation
import com.vidareal.game.model.RelationRole
import com.vidareal.game.ui.theme.BorderSubtle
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
import com.vidareal.game.ui.theme.VioletNeon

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
            .background(ObsidianBg)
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
                            .height(48.dp),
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
                        accent = RoseNeon,
                        onClick = { onSelfCare("gym") }
                    )
                }
                item {
                    SelfCareCard(
                        title = "Estudar & Ler Livros",
                        subtitle = "+8 Inteligência • +2 Felicidade • -15 Energia",
                        costLabel = "Grátis",
                        accent = CyanNeon,
                        onClick = { onSelfCare("study") }
                    )
                }
                item {
                    SelfCareCard(
                        title = "Sessão de Terapia",
                        subtitle = "+14 Felicidade • +4 Saúde • +18 Energia",
                        costLabel = "R$ 300",
                        accent = VioletNeon,
                        onClick = { onSelfCare("therapy") }
                    )
                }
                item {
                    SelfCareCard(
                        title = "Férias no Litoral / Resort",
                        subtitle = "+24 Felicidade • +10 Saúde • Energia 100%",
                        costLabel = "R$ 2.500",
                        accent = EmeraldNeon,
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
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(person.name, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Text("${person.role.label} • ${person.age} anos", fontSize = 11.5.sp, color = TextSecondary)
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = SurfaceCardAlt,
                    border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Vínculo ${person.closeness}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            // Custom smooth relationship bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(EmeraldNeon.copy(alpha = 0.16f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((person.closeness / 100f).coerceIn(0.03f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(99.dp))
                        .background(Brush.horizontalGradient(listOf(EmeraldNeon, CyanNeon)))
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = { onAction("hangout") },
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text("Sair (R$ 120)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                OutlinedButton(
                    onClick = { onAction("gift") },
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text("Presente", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                when (person.role) {
                    RelationRole.FRIEND -> {
                        Button(
                            onClick = { onAction("date") },
                            modifier = Modifier.weight(1f).height(38.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VioletNeon, contentColor = ObsidianBg)
                        ) {
                            Text("Namorar", fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    RelationRole.PARTNER -> {
                        Button(
                            onClick = { onAction("marry") },
                            modifier = Modifier.weight(1f).height(38.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = ObsidianBg)
                        ) {
                            Text("Casar", fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    RelationRole.SPOUSE -> {
                        Button(
                            onClick = { onAction("child") },
                            modifier = Modifier.weight(1f).height(38.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CyanNeon, contentColor = ObsidianBg)
                        ) {
                            Text("Ter Filho", fontSize = 11.sp, fontWeight = FontWeight.Black)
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
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                Text(subtitle, fontSize = 11.5.sp, color = TextSecondary)
            }
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianBg),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(costLabel, fontSize = 12.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}
