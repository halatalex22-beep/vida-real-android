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
import com.vidareal.game.model.CareerJob
import com.vidareal.game.model.EducationCourse
import com.vidareal.game.model.LifeState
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
            .background(ObsidianBg)
    ) {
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
                        text = "Mercado de Trabalho",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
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
                        text = "Cursos e Universidades",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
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
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) CyanNeon else SurfaceElevated,
        border = BorderStroke(1.dp, if (selected) CyanNeon else BorderSubtle)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) ObsidianBg else TextSecondary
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
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceElevated),
        border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(IndigoDeep, SurfaceElevated)))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (job != null) "CARGO ATUAL • NÍVEL ${state.jobLevel}/6" else "SITUAÇÃO PROFISSIONAL",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Black,
                color = CyanNeon,
                letterSpacing = 0.8.sp
            )
            Text(
                text = job?.title ?: "Sem emprego fixo",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary
            )
            Text(
                text = if (job != null) {
                    "Salário atual: ${CurrencyFormatter.formatFullBrl(VidaEngine.monthlySalary(state))}/mês (+13º salário)"
                } else {
                    "Escolha sua primeira vaga abaixo ou estude para desbloquear carreiras de alto salário."
                },
                fontSize = 12.5.sp,
                color = TextSecondary
            )
            if (job != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onWorkExtra,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = ObsidianBg)
                    ) {
                        Text("Hora Extra", fontSize = 12.5.sp, fontWeight = FontWeight.Black)
                    }
                    OutlinedButton(
                        onClick = onRequestPromotion,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.2.dp, CyanNeon)
                    ) {
                        Text("Pedir Promoção", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = CyanNeon)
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

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, if (isCurrent) EmeraldNeon else BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(job.title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Text(job.area, fontSize = 11.5.sp, color = TextSecondary)
                }
                Text(
                    text = "${CurrencyFormatter.formatFullBrl(job.baseMonthlySalary)}/mês",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black,
                    color = EmeraldBright
                )
            }
            Text(job.description, fontSize = 12.sp, color = TextSecondary)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Int ${job.minIntelligence}+ • Car ${job.minCharisma}+",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (meetsStats) EmeraldBright else TextMuted
                    )
                    if (reqCourse != null) {
                        Text(
                            text = "Exige: ${reqCourse.title}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasEdu) EmeraldBright else GoldNeon
                        )
                    }
                }
                Button(
                    onClick = onApply,
                    enabled = !isCurrent,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (eligible) IndigoRoyal else SurfaceCardAlt,
                        contentColor = if (eligible) Color.White else TextMuted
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
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, if (completed) EmeraldNeon else BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(course.title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Text(course.institution, fontSize = 11.5.sp, color = TextSecondary)
                }
                if (completed) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = EmeraldNeon.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, EmeraldNeon)
                    ) {
                        Text(
                            text = "CONCLUÍDO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = EmeraldBright,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Text(
                        text = CurrencyFormatter.formatFullBrl(course.cost),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Black,
                        color = GoldNeon
                    )
                }
            }
            Text(course.description, fontSize = 12.sp, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "+${course.intelligenceBoost} Inteligência • +${course.charismaBoost} Carisma",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyanNeon
                )
                if (!completed) {
                    Button(
                        onClick = onEnroll,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (canAfford) EmeraldNeon else SurfaceCardAlt,
                            contentColor = if (canAfford) ObsidianBg else TextMuted
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("Matricular", fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}
