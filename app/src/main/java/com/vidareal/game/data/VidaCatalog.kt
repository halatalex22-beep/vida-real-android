package com.vidareal.game.data

import com.vidareal.game.model.AssetCategory
import com.vidareal.game.model.CareerJob
import com.vidareal.game.model.DilemmaOption
import com.vidareal.game.model.EducationCourse
import com.vidareal.game.model.InvestmentAsset
import com.vidareal.game.model.LifeDilemma
import com.vidareal.game.model.LifestyleAsset

object VidaCatalog {

    val cities: List<String> = listOf(
        "São Paulo - SP",
        "Rio de Janeiro - RJ",
        "Curitiba - PR",
        "Belo Horizonte - MG",
        "Florianópolis - SC",
        "Salvador - BA"
    )

    val courses: List<EducationCourse> = listOf(
        EducationCourse(
            id = "edu_tecnico",
            title = "Curso Técnico em TI",
            institution = "SENAI / ETEC",
            cost = 1_800L,
            intelligenceBoost = 12,
            charismaBoost = 4,
            description = "Abre portas rápido no mercado de tecnologia e manutenção."
        ),
        EducationCourse(
            id = "edu_adm",
            title = "Bacharelado em Administração",
            institution = "Faculdade Paulista",
            cost = 9_500L,
            intelligenceBoost = 14,
            charismaBoost = 12,
            description = "Base sólida para gestão, finanças corporativas e negócios próprios."
        ),
        EducationCourse(
            id = "edu_cc",
            title = "Ciência da Computação",
            institution = "Universidade Federal",
            cost = 14_000L,
            intelligenceBoost = 22,
            charismaBoost = 5,
            description = "Essencial para cargos sênior de Engenharia de Software e Tech Lead."
        ),
        EducationCourse(
            id = "edu_direito",
            title = "Bacharelado em Direito + OAB",
            institution = "Faculdade de Direito",
            cost = 18_000L,
            intelligenceBoost = 18,
            charismaBoost = 16,
            description = "Permite atuar na advocacia privada e escritórios corporativos."
        ),
        EducationCourse(
            id = "edu_medicina",
            title = "Faculdade de Medicina",
            institution = "Universidade de Medicina",
            cost = 65_000L,
            intelligenceBoost = 28,
            charismaBoost = 10,
            description = "Investimento alto, mas garante uma das carreiras mais valorizadas do país."
        ),
        EducationCourse(
            id = "edu_mba",
            title = "MBA em Finanças & Liderança",
            institution = "Insper / FGV",
            cost = 32_000L,
            intelligenceBoost = 16,
            charismaBoost = 20,
            description = "Acelera sua chegada à diretoria executiva e conselhos de empresas."
        )
    )

    val jobs: List<CareerJob> = listOf(
        CareerJob(
            id = "job_entregador",
            title = "Entregador de App",
            area = "Autônomo",
            baseMonthlySalary = 2_400L,
            minIntelligence = 20,
            minCharisma = 20,
            energyCost = 22,
            description = "Sem requisitos. Horários flexíveis, mas exige disposição física."
        ),
        CareerJob(
            id = "job_barista",
            title = "Atendente / Barista",
            area = "Comércio",
            baseMonthlySalary = 2_200L,
            minIntelligence = 25,
            minCharisma = 35,
            energyCost = 18,
            description = "Bom para desenvolver comunicação e fazer contatos na cidade."
        ),
        CareerJob(
            id = "job_estagiario",
            title = "Estagiário Administrativo",
            area = "Corporativo",
            baseMonthlySalary = 2_900L,
            minIntelligence = 45,
            minCharisma = 40,
            energyCost = 16,
            description = "Primeiro passo dentro de um grande escritório brasileiro."
        ),
        CareerJob(
            id = "job_suporte",
            title = "Técnico de Suporte TI",
            area = "Tecnologia",
            baseMonthlySalary = 4_200L,
            minIntelligence = 52,
            minCharisma = 35,
            requiredEducationId = "edu_tecnico",
            energyCost = 18,
            description = "Salário estável com ótimas chances de migrar para desenvolvimento."
        ),
        CareerJob(
            id = "job_vendedor",
            title = "Consultor de Vendas Premium",
            area = "Comercial",
            baseMonthlySalary = 5_800L,
            minIntelligence = 48,
            minCharisma = 65,
            energyCost = 20,
            description = "Comissões agressivas para quem tem lábia e carisma alto."
        ),
        CareerJob(
            id = "job_dev_jr",
            title = "Desenvolvedor Android / Fullstack",
            area = "Tecnologia",
            baseMonthlySalary = 7_500L,
            minIntelligence = 65,
            minCharisma = 38,
            requiredEducationId = "edu_tecnico",
            energyCost = 20,
            description = "Trabalho híbrido criando apps e sistemas de alta escala."
        ),
        CareerJob(
            id = "job_analista_fin",
            title = "Analista Financeiro (Faria Lima)",
            area = "Finanças",
            baseMonthlySalary = 9_200L,
            minIntelligence = 68,
            minCharisma = 60,
            requiredEducationId = "edu_adm",
            energyCost = 24,
            description = "Ritmo acelerado no mercado financeiro com bônus anuais."
        ),
        CareerJob(
            id = "job_advogado",
            title = "Advogado Corporativo",
            area = "Jurídico",
            baseMonthlySalary = 12_500L,
            minIntelligence = 74,
            minCharisma = 72,
            requiredEducationId = "edu_direito",
            energyCost = 22,
            description = "Contratos milionários e defesa de grandes empresas."
        ),
        CareerJob(
            id = "job_eng_sr",
            title = "Engenheiro de Software Sênior",
            area = "Tecnologia",
            baseMonthlySalary = 18_000L,
            minIntelligence = 82,
            minCharisma = 50,
            requiredEducationId = "edu_cc",
            energyCost = 22,
            description = "Salário competitivo em dólar ou grandes techs brasileiras."
        ),
        CareerJob(
            id = "job_medico",
            title = "Médico Especialista",
            area = "Saúde",
            baseMonthlySalary = 26_000L,
            minIntelligence = 86,
            minCharisma = 62,
            requiredEducationId = "edu_medicina",
            energyCost = 26,
            description = "Plantões e consultório particular com altíssima remuneração."
        ),
        CareerJob(
            id = "job_diretor",
            title = "Diretor Executivo (C-Level)",
            area = "Executivo",
            baseMonthlySalary = 38_000L,
            minIntelligence = 84,
            minCharisma = 85,
            requiredEducationId = "edu_mba",
            energyCost = 26,
            description = "Liderança máxima de multinacional com PLR milionária."
        ),
        CareerJob(
            id = "job_founder",
            title = "Empresário / Fundador de Startup",
            area = "Empreendedorismo",
            baseMonthlySalary = 55_000L,
            minIntelligence = 90,
            minCharisma = 88,
            requiredEducationId = "edu_mba",
            energyCost = 28,
            description = "Dono do próprio império digital com faturamento em escala nacional."
        )
    )

    val investments: List<InvestmentAsset> = listOf(
        InvestmentAsset(
            id = "inv_cdb",
            name = "CDB 110% do CDI",
            ticker = "Renda Fixa",
            annualMinReturnPct = 9.5,
            annualMaxReturnPct = 13.0,
            riskLabel = "Baixo Risco",
            description = "Liquidez diária e rendimento previsível acima da poupança."
        ),
        InvestmentAsset(
            id = "inv_fiis",
            name = "Fundos Imobiliários (FIIs)",
            ticker = "IFIX",
            annualMinReturnPct = 6.0,
            annualMaxReturnPct = 16.5,
            riskLabel = "Risco Moderado",
            description = "Dividendos mensais isentos de IR provenientes de galpões e shoppings."
        ),
        InvestmentAsset(
            id = "inv_acoes",
            name = "Ações Brasileiras (B3)",
            ticker = "IBOV",
            annualMinReturnPct = -12.0,
            annualMaxReturnPct = 32.0,
            riskLabel = "Risco Médio-Alto",
            description = "Oscila no curto prazo, mas multiplica patrimônio no longo prazo."
        ),
        InvestmentAsset(
            id = "inv_cripto",
            name = "Bitcoin & Criptoativos",
            ticker = "BTC/ETH",
            annualMinReturnPct = -35.0,
            annualMaxReturnPct = 78.0,
            riskLabel = "Altíssimo Risco",
            description = "Volatilidade extrema: pode dobrar seu capital ou derrubar metade."
        )
    )

    val assets: List<LifestyleAsset> = listOf(
        LifestyleAsset(
            id = "ast_moto",
            name = "Moto 160cc 0km",
            category = AssetCategory.VEHICLE,
            price = 18_000L,
            monthlyMaintenance = 280L,
            happinessBonus = 6,
            charismaBonus = 3,
            description = "Agilidade no trânsito e economia no dia a dia."
        ),
        LifestyleAsset(
            id = "ast_hatch",
            name = "Hatch Turbo Completo",
            category = AssetCategory.VEHICLE,
            price = 85_000L,
            monthlyMaintenance = 850L,
            happinessBonus = 10,
            charismaBonus = 8,
            description = "Conforto, ar-condicionado e viagens tranquilas de fim de semana."
        ),
        LifestyleAsset(
            id = "ast_esportivo",
            name = "Cupê Esportivo Alemão",
            category = AssetCategory.VEHICLE,
            price = 380_000L,
            monthlyMaintenance = 3_200L,
            happinessBonus = 18,
            charismaBonus = 20,
            description = "Chama atenção em qualquer avenida e eleva seu status social."
        ),
        LifestyleAsset(
            id = "ast_kitnet",
            name = "Studio Compacto no Centro",
            category = AssetCategory.PROPERTY,
            price = 210_000L,
            monthlyRentIncome = 1_650L,
            monthlyMaintenance = 420L,
            happinessBonus = 10,
            charismaBonus = 6,
            description = "Seu primeiro imóvel próprio — gera renda mensal se alugado."
        ),
        LifestyleAsset(
            id = "ast_apto",
            name = "Apartamento 3 Quartos Alto Padrão",
            category = AssetCategory.PROPERTY,
            price = 680_000L,
            monthlyRentIncome = 4_800L,
            monthlyMaintenance = 1_200L,
            happinessBonus = 16,
            charismaBonus = 14,
            description = "Varanda gourmet, lazer completo e ótima valorização."
        ),
        LifestyleAsset(
            id = "ast_casa_cond",
            name = "Casa em Condomínio Fechado",
            category = AssetCategory.PROPERTY,
            price = 1_650_000L,
            monthlyRentIncome = 11_500L,
            monthlyMaintenance = 2_800L,
            happinessBonus = 22,
            charismaBonus = 18,
            description = "Segurança 24h, piscina aquecida e espaço para toda a família."
        ),
        LifestyleAsset(
            id = "ast_cobertura",
            name = "Cobertura Duplex Vista Mar",
            category = AssetCategory.PROPERTY,
            price = 4_500_000L,
            monthlyRentIncome = 29_000L,
            monthlyMaintenance = 6_500L,
            happinessBonus = 28,
            charismaBonus = 26,
            description = "O ápice do luxo urbano brasileiro com renda passiva robusta."
        ),
        LifestyleAsset(
            id = "ast_relogio",
            name = "Relógio Suíço Colecionável",
            category = AssetCategory.LUXURY,
            price = 75_000L,
            monthlyMaintenance = 0L,
            happinessBonus = 8,
            charismaBonus = 15,
            description = "Símbolo de bom gosto em reuniões de negócios."
        ),
        LifestyleAsset(
            id = "ast_lancha",
            name = "Lancha 36 Pés em Angra",
            category = AssetCategory.LUXURY,
            price = 1_200_000L,
            monthlyMaintenance = 7_500L,
            happinessBonus = 24,
            charismaBonus = 24,
            description = "Finais de semana inesquecíveis no litoral com amigos e família."
        )
    )

    val dilemmas: List<LifeDilemma> = listOf(
        LifeDilemma(
            id = "dil_freela_site",
            category = "Oportunidade",
            title = "Bico no Fim de Semana",
            description = "Um comércio do bairro te chamou para organizar as redes sociais e o caixa no sábado e domingo por R$ 900.",
            leftOption = DilemmaOption(
                label = "Descansar",
                resultText = "Você priorizou o descanso, recuperou o fôlego e curtiu o fim de semana.",
                happinessDelta = 6,
                healthDelta = 4,
                energyDelta = 10
            ),
            rightOption = DilemmaOption(
                label = "Aceitar (R$ 900)",
                resultText = "Você ralou no fim de semana, ganhou R$ 900 e fez bons contatos locais!",
                cashDelta = 900L,
                intelligenceDelta = 2,
                charismaDelta = 3,
                energyDelta = -15
            )
        ),
        LifeDilemma(
            id = "dil_pix_amigo",
            category = "Amizade",
            title = "Pedido de Pix de Emergência",
            description = "Um amigo próximo pediu R$ 1.200 emprestado no Pix prometendo devolver no mês que vem.",
            leftOption = DilemmaOption(
                label = "Recusar com jeito",
                resultText = "Você explicou que está organizando suas finanças. Ele ficou chateado, mas seu bolso agradeceu.",
                charismaDelta = -2,
                intelligenceDelta = 3
            ),
            rightOption = DilemmaOption(
                label = "Fazer o Pix",
                resultText = "Você ajudou o amigo. Ele ficou super grato, mas o dinheiro nunca voltou inteiro.",
                cashDelta = -1_200L,
                charismaDelta = 6,
                happinessDelta = 4
            )
        ),
        LifeDilemma(
            id = "dil_curso_online",
            category = "Evolução",
            title = "Imersão Intensiva de Finanças",
            description = "Abriu uma turma relâmpago de fim de semana sobre investimentos e negociação por R$ 650.",
            leftOption = DilemmaOption(
                label = "Guardar dinheiro",
                resultText = "Você preferiu economizar e estudar por vídeos gratuitos.",
                intelligenceDelta = 2
            ),
            rightOption = DilemmaOption(
                label = "Participar (-R$ 650)",
                resultText = "Conteúdo pesado e networking de alto nível! Sua visão estratégica disparou.",
                cashDelta = -650L,
                intelligenceDelta = 7,
                charismaDelta = 4,
                energyDelta = -10
            )
        ),
        LifeDilemma(
            id = "dil_churrasco",
            category = "Social",
            title = "Churrasco da Firma",
            description = "Os colegas organizaram um churrasco de integração no sábado com presença de gestores.",
            leftOption = DilemmaOption(
                label = "Ficar em casa",
                resultText = "Você economizou e descansou bastante em casa.",
                healthDelta = 3,
                energyDelta = 12
            ),
            rightOption = DilemmaOption(
                label = "Ir e interagir",
                resultText = "Você contou boas histórias, se destacou e ficou super bem visto pelos chefes!",
                cashDelta = -220L,
                charismaDelta = 7,
                happinessDelta = 8,
                energyDelta = -10
            )
        ),
        LifeDilemma(
            id = "dil_saude_checkup",
            category = "Saúde",
            title = "Check-up Completo",
            description = "Faz tempo que você não faz exames de rotina. Uma clínica particular está com pacote promocional de R$ 480.",
            leftOption = DilemmaOption(
                label = "Deixar pra depois",
                resultText = "Você adiou os exames. O estresse acumulado acabou cobrando um pequeno preço.",
                healthDelta = -5
            ),
            rightOption = DilemmaOption(
                label = "Fazer exames",
                resultText = "Tudo ajustado! Você corrigiu vitaminas e se sente muito mais disposto.",
                cashDelta = -480L,
                healthDelta = 11,
                happinessDelta = 4
            )
        ),
        LifeDilemma(
            id = "dil_celular_novo",
            category = "Consumo",
            title = "Lançamento de Smartphone Top",
            description = "Saiu o celular do ano por R$ 5.400. Todo mundo no escritório está comentando.",
            leftOption = DilemmaOption(
                label = "Manter o atual",
                resultText = "Seu celular atual ainda dá conta do recado. Disciplina financeira em dia!",
                intelligenceDelta = 3,
                happinessDelta = -1
            ),
            rightOption = DilemmaOption(
                label = "Comprar à vista",
                resultText = "Câmera absurda e status lá em cima! Só doeu um pouco no extrato.",
                cashDelta = -5_400L,
                happinessDelta = 10,
                charismaDelta = 5
            )
        ),
        LifeDilemma(
            id = "dil_ideia_negocio",
            category = "Empreender",
            title = "Revenda de Importados",
            description = "Um conhecido achou um lote de eletrônicos para revender online. Precisa de R$ 2.500 para entrar.",
            leftOption = DilemmaOption(
                label = "Ficar fora",
                resultText = "Você evitou risco desnecessário e manteve seu caixa protegido.",
                intelligenceDelta = 2
            ),
            rightOption = DilemmaOption(
                label = "Entrar no lote",
                resultText = "As vendas explodiram em duas semanas! Você tirou R$ 4.200 de lucro limpo.",
                cashDelta = 4_200L,
                charismaDelta = 3,
                intelligenceDelta = 4,
                energyDelta = -15
            )
        ),
        LifeDilemma(
            id = "dil_viagem_feriado",
            category = "Lazer",
            title = "Bate-volta na Praia",
            description = "Feriado prolongado chegando e a galera fechou uma casa no litoral. Sua parte sai por R$ 1.100.",
            leftOption = DilemmaOption(
                label = "Ficar na cidade",
                resultText = "Você aproveitou a cidade vazia para ler e organizar a semana.",
                intelligenceDelta = 3,
                energyDelta = 8
            ),
            rightOption = DilemmaOption(
                label = "Partiu praia!",
                resultText = "Sol, mar e risadas! Você voltou com a mente renovada e muito mais feliz.",
                cashDelta = -1_100L,
                happinessDelta = 14,
                healthDelta = 5,
                charismaDelta = 4
            )
        ),
        LifeDilemma(
            id = "dil_palestra",
            category = "Carreira",
            title = "Convite para Palestrar",
            description = "Uma faculdade local te convidou para falar sobre sua trajetória para alunos. Não paga cachê, mas dá visibilidade.",
            leftOption = DilemmaOption(
                label = "Recusar",
                resultText = "Você preferiu focar nas suas tarefas habituais.",
                energyDelta = 5
            ),
            rightOption = DilemmaOption(
                label = "Subir no palco",
                resultText = "A plateia aplaudiu de pé! Seu LinkedIn bombou de conexões novas.",
                charismaDelta = 9,
                intelligenceDelta = 3,
                happinessDelta = 7,
                energyDelta = -12
            )
        ),
        LifeDilemma(
            id = "dil_imposto_restituicao",
            category = "Finanças",
            title = "Restituição do Imposto de Renda",
            description = "Caiu uma restituição inesperada de R$ 2.800 na sua conta! O que fazer com essa grana?",
            leftOption = DilemmaOption(
                label = "Torrar em compras",
                resultText = "Você renovou o guarda-roupa e jantou no melhor restaurante do bairro!",
                cashDelta = 400L,
                happinessDelta = 11,
                charismaDelta = 5
            ),
            rightOption = DilemmaOption(
                label = "Guardar no caixa",
                resultText = "Você manteve os R$ 2.800 intactos para fortalecer seus investimentos!",
                cashDelta = 2_800L,
                intelligenceDelta = 4,
                happinessDelta = 4
            )
        ),
        LifeDilemma(
            id = "dil_academia_plano",
            category = "Saúde",
            title = "Desafio 90 Dias na Academia",
            description = "Um personal montou um grupo focado em treino e alimentação saudável. Taxa de R$ 750.",
            leftOption = DilemmaOption(
                label = "Treinar sozinho",
                resultText = "Você fez caminhadas leves no parque sem gastar nada.",
                healthDelta = 4
            ),
            rightOption = DilemmaOption(
                label = "Topar desafio",
                resultText = "Resultado visível no espelho! Disposição, saúde e autoestima lá no alto.",
                cashDelta = -750L,
                healthDelta = 13,
                charismaDelta = 5,
                happinessDelta = 8,
                energyDelta = -10
            )
        ),
        LifeDilemma(
            id = "dil_processo_sorteio",
            category = "Imprevisto",
            title = "Manutenção Inesperada",
            description = "Um problema elétrico em casa exige troca do quadro de energia. Técnico simples cobra R$ 450; eletricista certificado cobra R$ 1.100.",
            leftOption = DilemmaOption(
                label = "Serviço simples",
                resultText = "Resolveu por enquanto por R$ 450, mas te deixou meio preocupado.",
                cashDelta = -450L,
                happinessDelta = -3
            ),
            rightOption = DilemmaOption(
                label = "Certificado",
                resultText = "Serviço impecável com garantia! Paz de espírito total em casa.",
                cashDelta = -1_100L,
                happinessDelta = 5,
                intelligenceDelta = 2
            )
        )
    )

    val femalePartnerNames = listOf(
        "Camila Rocha", "Juliana Mendes", "Beatriz Costa", "Larissa Almeida", "Mariana Ribeiro", "Fernanda Lima"
    )

    val malePartnerNames = listOf(
        "Rafael Oliveira", "Matheus Souza", "Gabriel Martins", "Thiago Barbosa", "Bruno Carvalho", "Felipe Nogueira"
    )

    val childNames = listOf(
        "Sofia", "Miguel", "Helena", "Arthur", "Alice", "Theo", "Laura", "Heitor"
    )

    fun jobById(id: String?): CareerJob? = jobs.firstOrNull { it.id == id }
    fun courseById(id: String): EducationCourse? = courses.firstOrNull { it.id == id }
    fun assetById(id: String): LifestyleAsset? = assets.firstOrNull { it.id == id }
    fun investmentById(id: String): InvestmentAsset? = investments.firstOrNull { it.id == id }
    fun dilemmaById(id: String): LifeDilemma = dilemmas.firstOrNull { it.id == id } ?: dilemmas.first()
}
