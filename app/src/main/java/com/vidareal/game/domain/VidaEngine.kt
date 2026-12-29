package com.vidareal.game.domain

import com.vidareal.game.data.VidaCatalog
import com.vidareal.game.model.Gender
import com.vidareal.game.model.LifeEventEntry
import com.vidareal.game.model.LifeState
import com.vidareal.game.model.PersonRelation
import com.vidareal.game.model.RelationRole
import com.vidareal.game.model.YearSummary
import java.util.UUID
import kotlin.math.roundToLong
import kotlin.random.Random

object VidaEngine {

    fun clampStat(value: Int): Int = value.coerceIn(0, 100)

    fun monthlySalary(state: LifeState): Long {
        val job = VidaCatalog.jobById(state.currentJobId) ?: return 0L
        val levelMultiplier = 1.0 + (state.jobLevel - 1) * 0.18
        return (job.baseMonthlySalary * levelMultiplier).roundToLong()
    }

    fun monthlyPassiveIncome(state: LifeState): Long {
        val rentIncome = state.ownedAssets.sumOf { id ->
            VidaCatalog.assetById(id)?.monthlyRentIncome ?: 0L
        }
        val fiiBalance = state.investments["inv_fiis"] ?: 0L
        val fiiMonthlyDiv = (fiiBalance * 0.0085).roundToLong()
        return rentIncome + fiiMonthlyDiv
    }

    fun monthlyExpenses(state: LifeState): Long {
        val baseLiving = when {
            state.age < 24 -> 1_350L
            state.age < 35 -> 2_400L
            else -> 3_400L
        }
        val assetMaintenance = state.ownedAssets.sumOf { id ->
            VidaCatalog.assetById(id)?.monthlyMaintenance ?: 0L
        }
        val childrenCount = state.relationships.count { it.role == RelationRole.CHILD }
        val familyCost = childrenCount * 1_100L
        return baseLiving + assetMaintenance + familyCost
    }

    fun totalInvestments(state: LifeState): Long = state.investments.values.sum()

    fun totalAssetsValue(state: LifeState): Long = state.ownedAssets.sumOf { id ->
        VidaCatalog.assetById(id)?.price ?: 0L
    }

    fun calculateNetWorth(state: LifeState): Long =
        state.cash + totalInvestments(state) + totalAssetsValue(state)

    fun resolveDilemma(
        state: LifeState,
        chooseRight: Boolean,
        random: Random = Random.Default
    ): Pair<LifeState, String> {
        if (state.isGameOver) return state to "Esta vida já foi encerrada."
        val dilemma = VidaCatalog.dilemmaById(state.currentDilemmaId)
        val option = if (chooseRight) dilemma.rightOption else dilemma.leftOption

        val newCash = state.cash + option.cashDelta
        val nextDilemma = pickNextDilemma(dilemma.id, random)
        val entry = LifeEventEntry(
            id = UUID.randomUUID().toString(),
            age = state.age,
            year = state.year,
            title = dilemma.title,
            detail = option.resultText,
            cashDelta = option.cashDelta,
            isPositive = option.cashDelta >= 0 && option.healthDelta >= 0 && option.happinessDelta >= 0
        )

        val updated = state.copy(
            cash = newCash,
            health = clampStat(state.health + option.healthDelta),
            happiness = clampStat(state.happiness + option.happinessDelta),
            intelligence = clampStat(state.intelligence + option.intelligenceDelta),
            charisma = clampStat(state.charisma + option.charismaDelta),
            energy = clampStat(state.energy + option.energyDelta),
            currentDilemmaId = nextDilemma,
            dilemmasResolvedThisYear = state.dilemmasResolvedThisYear + 1,
            lifeLog = (listOf(entry) + state.lifeLog).take(60)
        ).withUpdatedBestNetWorth()

        return updated to option.resultText
    }

    fun enrollCourse(state: LifeState, courseId: String): Pair<LifeState, String> {
        val course = VidaCatalog.courseById(courseId) ?: return state to "Curso não encontrado."
        if (state.completedEducationIds.contains(courseId)) {
            return state to "Você já concluiu ${course.title}."
        }
        if (state.cash < course.cost) {
            return state to "Saldo insuficiente para pagar ${course.title}."
        }
        val entry = LifeEventEntry(
            id = UUID.randomUUID().toString(),
            age = state.age,
            year = state.year,
            title = "Diploma conquistado!",
            detail = "Concluiu ${course.title} (${course.institution}). +${course.intelligenceBoost} Inteligência.",
            cashDelta = -course.cost,
            isPositive = true
        )
        val updated = state.copy(
            cash = state.cash - course.cost,
            intelligence = clampStat(state.intelligence + course.intelligenceBoost),
            charisma = clampStat(state.charisma + course.charismaBoost),
            happiness = clampStat(state.happiness + 6),
            energy = clampStat(state.energy - 18),
            completedEducationIds = state.completedEducationIds + courseId,
            lifeLog = (listOf(entry) + state.lifeLog).take(60)
        ).withUpdatedBestNetWorth()
        return updated to "Parabéns! Você concluiu ${course.title}!"
    }

    fun applyForJob(state: LifeState, jobId: String): Pair<LifeState, String> {
        val job = VidaCatalog.jobById(jobId) ?: return state to "Vaga não encontrada."
        if (state.currentJobId == jobId) return state to "Você já trabalha como ${job.title}."
        if (job.requiredEducationId != null && !state.completedEducationIds.contains(job.requiredEducationId)) {
            val req = VidaCatalog.courseById(job.requiredEducationId)?.title ?: "formação exigida"
            return state to "Requisito pendente: conclua $req primeiro."
        }
        if (state.intelligence < job.minIntelligence) {
            return state to "Precisa de Inteligência ${job.minIntelligence}+ (atual: ${state.intelligence})."
        }
        if (state.charisma < job.minCharisma) {
            return state to "Precisa de Carisma ${job.minCharisma}+ (atual: ${state.charisma})."
        }

        val entry = LifeEventEntry(
            id = UUID.randomUUID().toString(),
            age = state.age,
            year = state.year,
            title = "Novo emprego: ${job.title}",
            detail = "Contratado na área de ${job.area} com salário inicial de R$ ${job.baseMonthlySalary}/mês.",
            isPositive = true
        )
        val updated = state.copy(
            currentJobId = job.id,
            jobLevel = 1,
            happiness = clampStat(state.happiness + 8),
            lifeLog = (listOf(entry) + state.lifeLog).take(60)
        )
        return updated to "Contratado como ${job.title}!"
    }

    fun workExtra(state: LifeState): Pair<LifeState, String> {
        val job = VidaCatalog.jobById(state.currentJobId) ?: return state to "Consiga um emprego antes de fazer hora extra."
        if (state.energy < 20) return state to "Sem energia! Avance o ano ou descanse em Bem-Estar."
        val bonus = (monthlySalary(state) * 0.35).roundToLong().coerceAtLeast(350L)
        val entry = LifeEventEntry(
            id = UUID.randomUUID().toString(),
            age = state.age,
            year = state.year,
            title = "Hora extra em ${job.title}",
            detail = "Você entregou um projeto urgente e recebeu bônus extra.",
            cashDelta = bonus,
            isPositive = true
        )
        val updated = state.copy(
            cash = state.cash + bonus,
            energy = clampStat(state.energy - 20),
            happiness = clampStat(state.happiness - 2),
            intelligence = clampStat(state.intelligence + 2),
            lifeLog = (listOf(entry) + state.lifeLog).take(60)
        ).withUpdatedBestNetWorth()
        return updated to "Bônus de hora extra recebido!"
    }

    fun requestPromotion(state: LifeState, random: Random = Random.Default): Pair<LifeState, String> {
        val job = VidaCatalog.jobById(state.currentJobId) ?: return state to "Você precisa de um emprego primeiro."
        if (state.jobLevel >= 6) return state to "Você já atingiu o nível máximo nesta vaga!"
        if (state.energy < 15) return state to "Energia baixa para negociar promoção agora."

        val chance = (0.35 + (state.intelligence + state.charisma) / 360.0).coerceIn(0.25, 0.88)
        val approved = random.nextDouble() < chance
        return if (approved) {
            val newLevel = state.jobLevel + 1
            val entry = LifeEventEntry(
                id = UUID.randomUUID().toString(),
                age = state.age,
                year = state.year,
                title = "Promoção aprovada!",
                detail = "Subiu para Nível $newLevel como ${job.title} (+18% no salário).",
                isPositive = true
            )
            val updated = state.copy(
                jobLevel = newLevel,
                happiness = clampStat(state.happiness + 9),
                charisma = clampStat(state.charisma + 3),
                energy = clampStat(state.energy - 15),
                lifeLog = (listOf(entry) + state.lifeLog).take(60)
            )
            updated to "Promoção aprovada! Agora você é Nível $newLevel!"
        } else {
            val updated = state.copy(
                happiness = clampStat(state.happiness - 3),
                energy = clampStat(state.energy - 15)
            )
            updated to "A chefia pediu mais resultados antes da promoção. Tente evoluir Inteligência e Carisma!"
        }
    }

    fun investMoney(state: LifeState, investmentId: String, amount: Long): Pair<LifeState, String> {
        val asset = VidaCatalog.investmentById(investmentId) ?: return state to "Ativo não encontrado."
        if (amount <= 0L) return state to "Valor inválido."
        if (state.cash < amount) return state to "Saldo em conta insuficiente para aplicar."

        val updatedMap = state.investments.toMutableMap()
        updatedMap[investmentId] = (updatedMap[investmentId] ?: 0L) + amount

        val updated = state.copy(
            cash = state.cash - amount,
            investments = updatedMap,
            intelligence = clampStat(state.intelligence + 1)
        ).withUpdatedBestNetWorth()
        return updated to "Aplicação realizada em ${asset.name}!"
    }

    fun withdrawInvestment(state: LifeState, investmentId: String, amount: Long): Pair<LifeState, String> {
        val asset = VidaCatalog.investmentById(investmentId) ?: return state to "Ativo não encontrado."
        val current = state.investments[investmentId] ?: 0L
        if (current <= 0L) return state to "Você não possui saldo em ${asset.name}."
        val actual = amount.coerceAtMost(current)
        val updatedMap = state.investments.toMutableMap()
        val remaining = current - actual
        if (remaining <= 0L) updatedMap.remove(investmentId) else updatedMap[investmentId] = remaining

        val updated = state.copy(
            cash = state.cash + actual,
            investments = updatedMap
        ).withUpdatedBestNetWorth()
        return updated to "Resgate concluído de ${asset.name}!"
    }

    fun buyAsset(state: LifeState, assetId: String): Pair<LifeState, String> {
        val asset = VidaCatalog.assetById(assetId) ?: return state to "Bem não encontrado."
        if (state.ownedAssets.contains(assetId)) return state to "Você já possui ${asset.name}."
        if (state.cash < asset.price) return state to "Saldo insuficiente para comprar ${asset.name}."

        val entry = LifeEventEntry(
            id = UUID.randomUUID().toString(),
            age = state.age,
            year = state.year,
            title = "Nova conquista: ${asset.name}",
            detail = "Adquirido à vista! +${asset.happinessBonus} Felicidade, +${asset.charismaBonus} Carisma.",
            cashDelta = -asset.price,
            isPositive = true
        )
        val updated = state.copy(
            cash = state.cash - asset.price,
            ownedAssets = state.ownedAssets + assetId,
            happiness = clampStat(state.happiness + asset.happinessBonus),
            charisma = clampStat(state.charisma + asset.charismaBonus),
            lifeLog = (listOf(entry) + state.lifeLog).take(60)
        ).withUpdatedBestNetWorth()
        return updated to "${asset.name} agora é seu!"
    }

    fun interactWithPerson(
        state: LifeState,
        personId: String,
        action: String,
        random: Random = Random.Default
    ): Pair<LifeState, String> {
        val person = state.relationships.firstOrNull { it.id == personId }
            ?: return state to "Pessoa não encontrada."

        return when (action) {
            "hangout" -> {
                if (state.energy < 10) return state to "Sem energia para sair agora."
                val updatedList = state.relationships.map {
                    if (it.id == personId) it.copy(closeness = clampStat(it.closeness + 10)) else it
                }
                state.copy(
                    cash = state.cash - 120L,
                    energy = clampStat(state.energy - 10),
                    happiness = clampStat(state.happiness + 8),
                    charisma = clampStat(state.charisma + 2),
                    relationships = updatedList
                ) to "Você passou um ótimo momento com ${person.name}!"
            }

            "gift" -> {
                if (state.cash < 500L) return state to "Precisa de R$ 500 para comprar um presente caprichado."
                val updatedList = state.relationships.map {
                    if (it.id == personId) it.copy(closeness = clampStat(it.closeness + 18)) else it
                }
                state.copy(
                    cash = state.cash - 500L,
                    happiness = clampStat(state.happiness + 6),
                    charisma = clampStat(state.charisma + 3),
                    relationships = updatedList
                ) to "${person.name} amou o presente! (+18 vínculo)"
            }

            "date" -> {
                if (person.role != RelationRole.FRIEND) return state to "Ação disponível apenas para amizades."
                val alreadyHasPartner = state.relationships.any {
                    it.role == RelationRole.PARTNER || it.role == RelationRole.SPOUSE
                }
                if (alreadyHasPartner) return state to "Você já está em um relacionamento sério."
                if (person.closeness < 75) return state to "Aumente o vínculo para 75+ antes de pedir em namoro."

                val updatedList = state.relationships.map {
                    if (it.id == personId) it.copy(role = RelationRole.PARTNER, closeness = clampStat(it.closeness + 10))
                    else it
                }
                val entry = LifeEventEntry(
                    id = UUID.randomUUID().toString(),
                    age = state.age,
                    year = state.year,
                    title = "Início de namoro!",
                    detail = "Você e ${person.name} oficializaram o namoro.",
                    isPositive = true
                )
                state.copy(
                    happiness = clampStat(state.happiness + 14),
                    relationships = updatedList,
                    lifeLog = (listOf(entry) + state.lifeLog).take(60)
                ) to "${person.name} disse SIM! Agora vocês estão namorando!"
            }

            "marry" -> {
                if (person.role != RelationRole.PARTNER) return state to "Só é possível casar com seu(sua) namorado(a)."
                if (person.closeness < 85) return state to "Aumente o vínculo para 85+ antes do pedido de casamento."
                val weddingCost = 8_000L
                if (state.cash < weddingCost) return state to "Você precisa de R$ 8.000 para a cerimônia e festa."

                val updatedList = state.relationships.map {
                    if (it.id == personId) it.copy(role = RelationRole.SPOUSE, closeness = 100) else it
                }
                val entry = LifeEventEntry(
                    id = UUID.randomUUID().toString(),
                    age = state.age,
                    year = state.year,
                    title = "Casamento com ${person.name}!",
                    detail = "Festa inesquecível com amigos e família celebrando a nova fase.",
                    cashDelta = -weddingCost,
                    isPositive = true
                )
                state.copy(
                    cash = state.cash - weddingCost,
                    happiness = clampStat(state.happiness + 20),
                    charisma = clampStat(state.charisma + 5),
                    relationships = updatedList,
                    lifeLog = (listOf(entry) + state.lifeLog).take(60)
                ).withUpdatedBestNetWorth() to "Felicidades ao casal! Você casou com ${person.name}!"
            }

            "child" -> {
                if (person.role != RelationRole.SPOUSE) return state to "Case primeiro para planejar filhos."
                val childName = VidaCatalog.childNames.random(random)
                val isFemale = childName in listOf("Sofia", "Helena", "Alice", "Laura")
                val child = PersonRelation(
                    id = "rel_child_${UUID.randomUUID()}",
                    name = childName,
                    role = RelationRole.CHILD,
                    age = 0,
                    closeness = 95,
                    isFemale = isFemale
                )
                val entry = LifeEventEntry(
                    id = UUID.randomUUID().toString(),
                    age = state.age,
                    year = state.year,
                    title = "Nascimento de $childName!",
                    detail = "A família cresceu! Um novo capítulo cheio de alegria e responsabilidade.",
                    isPositive = true
                )
                state.copy(
                    happiness = clampStat(state.happiness + 18),
                    relationships = state.relationships + child,
                    lifeLog = (listOf(entry) + state.lifeLog).take(60)
                ) to "Parabéns! $childName nasceu cheio(a) de saúde!"
            }

            else -> state to "Ação desconhecida."
        }
    }

    fun meetNewPerson(state: LifeState, random: Random = Random.Default): Pair<LifeState, String> {
        if (state.energy < 12) return state to "Sem energia para conhecer pessoas novas agora."
        val preferFemale = if (state.gender == Gender.MALE) random.nextFloat() < 0.7f else random.nextFloat() < 0.3f
        val pool = if (preferFemale) VidaCatalog.femalePartnerNames else VidaCatalog.malePartnerNames
        val existingNames = state.relationships.map { it.name }.toSet()
        val chosenName = pool.firstOrNull { it !in existingNames } ?: pool.random(random)
        val newPerson = PersonRelation(
            id = "rel_${UUID.randomUUID()}",
            name = chosenName,
            role = RelationRole.FRIEND,
            age = (state.age + random.nextInt(-3, 5)).coerceAtLeast(18),
            closeness = random.nextInt(45, 68),
            isFemale = preferFemale
        )
        val updated = state.copy(
            energy = clampStat(state.energy - 12),
            charisma = clampStat(state.charisma + 3),
            happiness = clampStat(state.happiness + 5),
            relationships = state.relationships + newPerson
        )
        return updated to "Você conheceu $chosenName em ${state.city}!"
    }

    fun doSelfCare(state: LifeState, action: String): Pair<LifeState, String> {
        return when (action) {
            "gym" -> {
                if (state.energy < 15) return state to "Sem energia para treinar agora."
                state.copy(
                    cash = state.cash - 150L,
                    health = clampStat(state.health + 10),
                    happiness = clampStat(state.happiness + 5),
                    charisma = clampStat(state.charisma + 2),
                    energy = clampStat(state.energy - 15)
                ) to "Treino pesado concluído! +10 Saúde, +5 Felicidade."
            }

            "study" -> {
                if (state.energy < 15) return state to "Sem energia para estudar agora."
                state.copy(
                    intelligence = clampStat(state.intelligence + 8),
                    energy = clampStat(state.energy - 15),
                    happiness = clampStat(state.happiness + 2)
                ) to "Sessão de estudos concluída! +8 Inteligência."
            }

            "therapy" -> {
                if (state.cash < 300L) return state to "Sessão de terapia custa R$ 300."
                state.copy(
                    cash = state.cash - 300L,
                    happiness = clampStat(state.happiness + 14),
                    health = clampStat(state.health + 4),
                    energy = clampStat(state.energy + 18)
                ) to "Mente leve e renovada! +14 Felicidade, +18 Energia."
            }

            "vacation" -> {
                if (state.cash < 2_500L) return state to "Viagem de descanso custa R$ 2.500."
                state.copy(
                    cash = state.cash - 2_500L,
                    happiness = clampStat(state.happiness + 24),
                    health = clampStat(state.health + 10),
                    energy = 100
                ) to "Férias perfeitas! Energia 100% restaurada!"
            }

            else -> state to "Ação indisponível."
        }
    }

    fun advanceYear(
        state: LifeState,
        random: Random = Random.Default
    ): Pair<LifeState, YearSummary> {
        val newAge = state.age + 1
        val newYear = state.year + 1

        val annualSalary = monthlySalary(state) * 13L // inclui 13º salário brasileiro!
        val annualPassive = monthlyPassiveIncome(state) * 12L
        val annualLiving = monthlyExpenses(state) * 12L

        // Apply annual investment returns
        var totalInvReturn = 0L
        val updatedInvestments = state.investments.mapValues { (invId, balance) ->
            val spec = VidaCatalog.investmentById(invId)
            if (spec == null || balance <= 0L) {
                balance
            } else {
                val pct = random.nextDouble(spec.annualMinReturnPct, spec.annualMaxReturnPct) / 100.0
                val delta = (balance * pct).roundToLong()
                totalInvReturn += delta
                (balance + delta).coerceAtLeast(0L)
            }
        }

        // Random Brazilian annual event
        val (evtTitle, evtDetail, evtCash, evtHealth, evtHappy) = generateAnnualEvent(newAge, random)

        val netCashChange = annualSalary + annualPassive - annualLiving + evtCash
        val newCash = state.cash + netCashChange

        // Natural aging health curve
        val agingHealthDelta = when {
            newAge < 40 -> 0
            newAge < 60 -> -2
            newAge < 75 -> -4
            else -> -8
        }
        val newHealth = clampStat(state.health + agingHealthDelta + evtHealth)
        val newHappiness = clampStat(state.happiness + evtHappy + if (newCash < 0) -6 else 1)

        // Age relationships
        val agedRelations = state.relationships.map {
            it.copy(
                age = it.age + 1,
                closeness = clampStat(it.closeness - 2)
            )
        }

        val died = newHealth <= 0 || newAge >= 92
        val deathReason = when {
            newHealth <= 0 -> "Sua saúde chegou a zero aos $newAge anos."
            newAge >= 92 -> "Você viveu uma longa e memorável vida até os $newAge anos!"
            else -> null
        }

        val yearLogEntry = LifeEventEntry(
            id = UUID.randomUUID().toString(),
            age = newAge,
            year = newYear,
            title = "Ano $newYear ($newAge anos) — $evtTitle",
            detail = evtDetail,
            cashDelta = netCashChange,
            isPositive = netCashChange >= 0 && !died
        )

        val nextState = state.copy(
            age = newAge,
            year = newYear,
            cash = newCash,
            health = newHealth,
            happiness = newHappiness,
            energy = 100,
            investments = updatedInvestments,
            relationships = agedRelations,
            currentDilemmaId = pickNextDilemma(state.currentDilemmaId, random),
            dilemmasResolvedThisYear = 0,
            isGameOver = died,
            deathReason = deathReason,
            livesCompleted = if (died) state.livesCompleted + 1 else state.livesCompleted,
            lifeLog = (listOf(yearLogEntry) + state.lifeLog).take(60)
        ).withUpdatedBestNetWorth()

        val summary = YearSummary(
            newAge = newAge,
            newYear = newYear,
            annualSalary = annualSalary,
            annualPassiveIncome = annualPassive,
            annualLivingCost = annualLiving,
            investmentReturn = totalInvReturn,
            netCashChange = netCashChange,
            randomEventTitle = evtTitle,
            randomEventDetail = evtDetail,
            died = died,
            deathReason = deathReason
        )
        return nextState to summary
    }

    private data class AnnualEvent(
        val title: String,
        val detail: String,
        val cashDelta: Long,
        val healthDelta: Int,
        val happinessDelta: Int
    )

    private fun generateAnnualEvent(age: Int, random: Random): AnnualEvent {
        val events = listOf(
            AnnualEvent("13º & PLR em dia", "A economia aqueceu e você fechou o ano com fôlego extra.", 1_500L, 0, 4),
            AnnualEvent("Inflação no supermercado", "Os preços subiram forte neste ano e pesaram no orçamento.", -1_800L, 0, -3),
            AnnualEvent("Virose de inverno", "Você pegou uma gripe forte e precisou gastar com farmácia.", -650L, -6, -3),
            AnnualEvent("Ano tranquilo e produtivo", "Você manteve boa rotina e construiu hábitos saudáveis.", 0L, 4, 5),
            AnnualEvent("Prêmio na rifa da firma", "A sorte sorriu para você no sorteio de fim de ano!", 2_200L, 0, 7),
            AnnualEvent("Reajuste de aluguel e contas", "Luz e condomínio vieram mais salgados este ano.", -1_200L, 0, -2)
        )
        return events[random.nextInt(events.size)]
    }

    private fun pickNextDilemma(currentId: String, random: Random): String {
        val pool = VidaCatalog.dilemmas.filter { it.id != currentId }
        return if (pool.isEmpty()) currentId else pool[random.nextInt(pool.size)].id
    }

    private fun LifeState.withUpdatedBestNetWorth(): LifeState {
        val currentNw = calculateNetWorth(this)
        return if (currentNw > bestNetWorth) copy(bestNetWorth = currentNw) else this
    }
}
