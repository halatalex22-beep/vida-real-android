package com.vidareal.game.model

import kotlinx.serialization.Serializable

@Serializable
enum class Gender(val label: String) {
    MALE("Masculino"),
    FEMALE("Feminino")
}

@Serializable
enum class AssetCategory(val label: String) {
    PROPERTY("Imóveis"),
    VEHICLE("Veículos"),
    LUXURY("Estilo de Vida")
}

@Serializable
enum class RelationRole(val label: String) {
    MOTHER("Mãe"),
    FATHER("Pai"),
    FRIEND("Amizade"),
    PARTNER("Namoro"),
    SPOUSE("Cônjuge"),
    CHILD("Filho(a)")
}

@Serializable
data class PersonRelation(
    val id: String,
    val name: String,
    val role: RelationRole,
    val age: Int,
    val closeness: Int, // 0..100
    val isFemale: Boolean
)

@Serializable
data class LifeEventEntry(
    val id: String,
    val age: Int,
    val year: Int,
    val title: String,
    val detail: String,
    val cashDelta: Long = 0L,
    val isPositive: Boolean = true
)

data class DilemmaOption(
    val label: String,
    val resultText: String,
    val cashDelta: Long = 0L,
    val healthDelta: Int = 0,
    val happinessDelta: Int = 0,
    val intelligenceDelta: Int = 0,
    val charismaDelta: Int = 0,
    val energyDelta: Int = 0
)

data class LifeDilemma(
    val id: String,
    val category: String,
    val title: String,
    val description: String,
    val leftOption: DilemmaOption,
    val rightOption: DilemmaOption
)

data class CareerJob(
    val id: String,
    val title: String,
    val area: String,
    val baseMonthlySalary: Long,
    val minIntelligence: Int,
    val minCharisma: Int,
    val requiredEducationId: String? = null,
    val energyCost: Int = 18,
    val description: String
)

data class EducationCourse(
    val id: String,
    val title: String,
    val institution: String,
    val cost: Long,
    val intelligenceBoost: Int,
    val charismaBoost: Int,
    val description: String
)

data class InvestmentAsset(
    val id: String,
    val name: String,
    val ticker: String,
    val annualMinReturnPct: Double,
    val annualMaxReturnPct: Double,
    val riskLabel: String,
    val description: String
)

data class LifestyleAsset(
    val id: String,
    val name: String,
    val category: AssetCategory,
    val price: Long,
    val monthlyRentIncome: Long = 0L,
    val monthlyMaintenance: Long = 0L,
    val happinessBonus: Int = 0,
    val charismaBonus: Int = 0,
    val description: String
)

data class YearSummary(
    val newAge: Int,
    val newYear: Int,
    val annualSalary: Long,
    val annualPassiveIncome: Long,
    val annualLivingCost: Long,
    val investmentReturn: Long,
    val netCashChange: Long,
    val randomEventTitle: String,
    val randomEventDetail: String,
    val died: Boolean = false,
    val deathReason: String? = null
)

@Serializable
data class LifeState(
    val playerName: String = "Alex Silva",
    val gender: Gender = Gender.MALE,
    val city: String = "São Paulo - SP",
    val age: Int = 18,
    val year: Int = 2026,
    val cash: Long = 2_500L,
    val health: Int = 88,
    val happiness: Int = 78,
    val intelligence: Int = 48,
    val charisma: Int = 50,
    val energy: Int = 100,
    val currentJobId: String? = null,
    val jobLevel: Int = 1,
    val completedEducationIds: List<String> = emptyList(),
    val investments: Map<String, Long> = emptyMap(),
    val ownedAssets: List<String> = emptyList(),
    val relationships: List<PersonRelation> = defaultStartingRelations(),
    val lifeLog: List<LifeEventEntry> = listOf(
        LifeEventEntry(
            id = "start_1",
            age = 18,
            year = 2026,
            title = "Maioridade alcançada!",
            detail = "Você completou 18 anos com R$ 2.500 guardados. O futuro no Brasil depende das suas escolhas.",
            cashDelta = 2_500L,
            isPositive = true
        )
    ),
    val currentDilemmaId: String = "dil_freela_site",
    val dilemmasResolvedThisYear: Int = 0,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val hasSeenOnboarding: Boolean = false,
    val isGameOver: Boolean = false,
    val deathReason: String? = null,
    val livesCompleted: Int = 0,
    val bestNetWorth: Long = 2_500L
)

fun defaultStartingRelations(): List<PersonRelation> = listOf(
    PersonRelation("rel_mom", "Dona Helena", RelationRole.MOTHER, 44, 86, true),
    PersonRelation("rel_dad", "Seu Carlos", RelationRole.FATHER, 47, 80, false),
    PersonRelation("rel_friend", "Lucas Ferreira", RelationRole.FRIEND, 19, 74, false)
)
