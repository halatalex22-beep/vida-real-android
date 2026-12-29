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
import androidx.compose.foundation.layout.width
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
import com.vidareal.game.model.CareerJob
import com.vidareal.game.model.EducationCourse
import com.vidareal.game.model.LifeState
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
fun CarreiraScreen(
    state: LifeState,
    onApplyJob: (String) -> Unit,
    onWorkExtra: () -> Unit,
    onRequestPromotion: () -> Unit,
    onEnrollCourse: (String) -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val currentJob = VidaCatalog.jobById(state.currentJobId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasLight)
    ) {
        // Sub-tab switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SubTabPill("Empregos", selectedSubTab == 0, Modifier.weight(1f)) { selectedSubTab = 0 }
            SubTabPill("Estudos & Diplomas", selectedSubTab == 1, Modifier.weight(1f)) { selectedSubTab = 1 }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (selectedSubTab == 0) {
                item {
                    CurrentJobHeroCard(
                        state = state,
                        job = currentJob,
                        onWorkExtra = onWorkExtra,
                        onRequestPromotion = onRequestPromotion
                    )
                }
                item {
                    Text(
                        text = "Vagas Disponíveis no Mercado",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NavyDeep,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(VidaCatalog.jobs, key = { it.id }) { job ->
                    JobCard(
                        job = job,
                        state = state,
                        isCurrent = state.currentJobId == job.id,
                        onApply = { onApplyJob(job.id) }
                    )
                }
            } else {
                item {
                    Text(
                        text = "Cursos e Faculdades Brasileiras",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NavyDeep
                    )
                }
                items(VidaCatalog.courses, key = { it.id }) { course ->
                    CourseCard(
                        course = course,
                        completed = state.completedEducationIds.contains(course.id),
                        canAfford = state.cash >= course.cost,
                        onEnroll = { onEnrollCourse(course.id) }
                    )
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

@Composable
internal fun SubTabPill(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) NavyDeep else CardWhite,
        border = BorderStroke(1.dp, if (selected) NavyDeep else CardBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else SlateDark
            )
        }
    }
}

@Composable
private fun CurrentJobHeroCard(
    state: LifeState,
    job: CareerJob?,
    onWorkExtra: () -> Unit,
    onRequestPromotion: () -> Unit
) {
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (job != null) "CARGO ATUAL • NÍVEL ${state.jobLevel}/6" else "SITUAÇÃO PROFISSIONAL",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyanBright
            )
            Text(
                text = job?.title ?: "Sem emprego fixo",
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = if (job != null) {
                    "Salário atual: ${CurrencyFormatter.formatFullBrl(VidaEngine.monthlySalary(state))}/mês (+13º no fim do ano)"
                } else {
                    "Escolha sua primeira vaga abaixo ou estude para desbloquear carreiras maiores."
                },
                fontSize = 12.5.sp,
                color = Color.White.copy(alpha = 0.85f)
            )
            if (job != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onWorkExtra,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = Color.White)
                    ) {
                        Text("Hora Extra", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = onRequestPromotion,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CyanBright)
                    ) {
                        Text("Pedir Promoção", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun JobCard(
    job: CareerJob,
    state: LifeState,
    isCurrent: Boolean,
    onApply: () -> Unit
) {
    val reqCourse = job.requiredEducationId?.let { VidaCatalog.courseById(it) }
    val hasEdu = job.requiredEducationId == null || state.completedEducationIds.contains(job.requiredEducationId)
    val meetsStats = state.intelligence >= job.minIntelligence && state.charisma >= job.minCharisma
    val eligible = hasEdu && meetsStats

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, if (isCurrent) EmeraldMint else CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(job.title, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = NavyDeep)
                    Text(job.area, fontSize = 11.5.sp, color = SlateMuted)
                }
                Text(
                    text = "${CurrencyFormatter.formatFullBrl(job.baseMonthlySalary)}/mês",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = EmeraldMint
                )
            }
            Text(job.description, fontSize = 12.sp, color = SlateDark)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Int ${job.minIntelligence}+ • Car ${job.minCharisma}+",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (meetsStats) EmeraldMint else SlateMuted
                    )
                    if (reqCourse != null) {
                        Text(
                            text = "Exige: ${reqCourse.title}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (hasEdu) EmeraldMint else IndigoRoyal
                        )
                    }
                }
                Button(
                    onClick = onApply,
                    enabled = !isCurrent,
                    shape = RoundedCornerShape(11.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (eligible) IndigoRoyal else SlateMuted.copy(alpha = 0.35f),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isCurrent) "Atual" else "Candidatar",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CourseCard(
    course: EducationCourse,
    completed: Boolean,
    canAfford: Boolean,
    onEnroll: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, if (completed) EmeraldMint else CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(course.title, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = NavyDeep)
                    Text(course.institution, fontSize = 11.5.sp, color = SlateMuted)
                }
                if (completed) {
                    Surface(shape = RoundedCornerShape(99.dp), color = EmeraldSoft) {
                        Text(
                            text = "CONCLUÍDO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldMint,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Text(
                        text = CurrencyFormatter.formatFullBrl(course.cost),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = IndigoRoyal
                    )
                }
            }
            Text(course.description, fontSize = 12.sp, color = SlateDark)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "+${course.intelligenceBoost} Inteligência • +${course.charismaBoost} Carisma",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldMint
                )
                if (!completed) {
                    Button(
                        onClick = onEnroll,
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (canAfford) EmeraldMint else SlateMuted.copy(alpha = 0.4f),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("Matricular", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
