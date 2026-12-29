package com.vidareal.game

import com.vidareal.game.domain.VidaEngine
import com.vidareal.game.model.LifeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class VidaRealEngineTest {

    @Test
    fun resolveDilemma_updatesStateAndIncrementsCounter() {
        val initial = LifeState(cash = 2_500L, currentDilemmaId = "dil_freela_site")
        val (next, msg) = VidaEngine.resolveDilemma(initial, chooseRight = true, random = Random(42))

        assertEquals(3_400L, next.cash)
        assertEquals(1, next.dilemmasResolvedThisYear)
        assertTrue(msg.isNotBlank())
    }

    @Test
    fun enrollCourse_andApplyForJob_enforcesRequirements() {
        val initial = LifeState(cash = 5_000L, intelligence = 55, charisma = 40)

        // Should fail without edu_tecnico
        val (failedState, _) = VidaEngine.applyForJob(initial, "job_suporte")
        assertEquals(null, failedState.currentJobId)

        // Enroll in edu_tecnico and apply again
        val (educated, _) = VidaEngine.enrollCourse(initial, "edu_tecnico")
        assertTrue(educated.completedEducationIds.contains("edu_tecnico"))
        assertEquals(3_200L, educated.cash)

        val (hired, _) = VidaEngine.applyForJob(educated, "job_suporte")
        assertEquals("job_suporte", hired.currentJobId)
        assertEquals(4_200L, VidaEngine.monthlySalary(hired))
    }

    @Test
    fun investmentsAndNetWorth_calculateCorrectly() {
        val initial = LifeState(cash = 10_000L)
        val (invested, _) = VidaEngine.investMoney(initial, "inv_cdb", 4_000L)

        assertEquals(6_000L, invested.cash)
        assertEquals(4_000L, VidaEngine.totalInvestments(invested))
        assertEquals(10_000L, VidaEngine.calculateNetWorth(invested))

        val (withdrawn, _) = VidaEngine.withdrawInvestment(invested, "inv_cdb", 4_000L)
        assertEquals(10_000L, withdrawn.cash)
        assertEquals(0L, VidaEngine.totalInvestments(withdrawn))
    }

    @Test
    fun advanceYear_incrementsAgeAndPaysSalary() {
        val state = LifeState(
            age = 20,
            year = 2028,
            cash = 1_000L,
            currentJobId = "job_entregador",
            jobLevel = 1
        )
        val (next, summary) = VidaEngine.advanceYear(state, random = Random(7))

        assertEquals(21, next.age)
        assertEquals(2029, next.year)
        assertEquals(2_400L * 13L, summary.annualSalary)
        assertEquals(100, next.energy)
    }
}
