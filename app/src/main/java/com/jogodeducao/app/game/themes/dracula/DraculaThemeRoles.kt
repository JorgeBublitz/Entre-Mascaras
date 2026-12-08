package com.jogodeducao.app.game.themes.dracula

import com.jogodeducao.app.game.shared.models.ActionTiming
import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.shared.models.RoleDefinition
import com.jogodeducao.app.game.themes.ThemeContract

/**
 * Tema oficial do MVP: Vila próxima ao Castelo do Drácula.
 * Contém 28 classes organizadas nos 4 times (Vampiros, Vila, Assassinos e Especiais),
 * com descrições simples e diretas para leitura rápida no celular.
 */
object DraculaTheme : ThemeContract {
    override val id: String = "vila-castelo-dracula"
    override val displayName: String = "Noite Carmesim: Drácula"

    /** Teto máximo de Vampiros na partida (1 Drácula + até 2 Crias de Sangue). */
    const val MAX_VAMPIRES = 3

    // ==================== TIME 1: VAMPIROS ====================

    val dracula = RoleDefinition(
        id = "dracula",
        name = "Drácula",
        faction = Faction.VAMPIROS,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 30,
        canTargetSelf = false,
        canRepeatTargetConsecutively = true,
        summary = "Você é o chefe dos vampiros. Toda noite escolhe alguém para matar (ou 1x pode transformar em vampiro).",
        ruleNotes = "Máximo de 1 por partida. À noite, você e os outros vampiros escolhem quem matar. " +
            "Uma vez por partida, se houver menos de 3 vampiros no jogo, você pode ligar a opção de transformar o alvo em Cria de Sangue em vez de matá-lo."
    )

    val criaDeSangue = RoleDefinition(
        id = "cria_de_sangue",
        name = "Cria de Sangue",
        faction = Faction.VAMPIROS,
        maxPerMatch = 2,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 30,
        canTargetSelf = false,
        canRepeatTargetConsecutively = true,
        summary = "Você é aliado do Drácula. Toda noite vota em quem os vampiros vão matar.",
        ruleNotes = "Até 2 por partida. Você sabe quem são os outros vampiros. " +
            "De dia, finja ser da vila para não ser descoberto. Se o Drácula morrer, você continua matando à noite."
    )

    // ==================== TIME 2: ASSASSINOS (INDEPENDENTES) ====================

    val ceifador = RoleDefinition(
        id = "ceifador",
        name = "Ceifador da Foice",
        faction = Faction.ASSASSINOS,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 28,
        canTargetSelf = false,
        canRepeatTargetConsecutively = false,
        summary = "Você joga sozinho e vence se for o último vivo. Toda noite mata alguém (ignora o Alquimista).",
        ruleNotes = "Não é aliado dos vampiros! Toda noite você escolhe 1 pessoa para matar (não pode escolher a mesma duas noites seguidas). " +
            "Seu ataque atravessa a proteção do Alquimista, mas pode ser bloqueado por Ilusionista, Bruxa ou Guardião do Relógio."
    )

    val licantropo = RoleDefinition(
        id = "licantropo",
        name = "Fera da Lua Rubra",
        faction = Faction.ASSASSINOS,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 32,
        canTargetSelf = false,
        canRepeatTargetConsecutively = true,
        summary = "Você joga sozinho e vence se for o último vivo. Toda noite mata alguém e sobrevive ao 1º golpe fatal.",
        ruleNotes = "Não é aliado dos vampiros! Sua Pele Espessa absorve o primeiro ataque letal (dos Vampiros, Água Consagrada ou Poção da Morte)."
    )

    // ==================== TIME 3: VILA ====================

    val sineiro = RoleDefinition(
        id = "sineiro",
        name = "Sineiro da Catedral",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_LIMITADO,
        maxUses = 2,
        nightPriority = 5,
        canTargetSelf = false,
        canRepeatTargetConsecutively = false,
        summary = "2x por partida, impede na hora que um jogador use qualquer poder naquela mesma noite.",
        ruleNotes = "Age antes de todos à noite (prioridade máxima). Quem você silenciar perde a ação desta noite."
    )

    val alquimista = RoleDefinition(
        id = "alquimista",
        name = "Alquimista",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 10,
        canTargetSelf = true,
        canRepeatTargetConsecutively = false,
        summary = "Toda noite você protege 1 pessoa contra ataques dos vampiros e cura veneno da Peste (não pode repetir seguida).",
        ruleNotes = "Pode proteger você mesmo ou outro jogador. Salva contra ataques/conversões dos Vampiros e limpa veneno da Peste."
    )

    val ilusionista = RoleDefinition(
        id = "ilusionista",
        name = "Ilusionista",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        maxUses = null,
        nightPriority = 15,
        canTargetSelf = true,
        canRepeatTargetConsecutively = false,
        summary = "Toda noite cria um Escudo Ilusório em 1 pessoa. 1x por partida, pode usar o Espelho Ilusório que reflete o ataque no agressor!",
        ruleNotes = "Escudo Ilusório protege contra ataques toda noite (sem repetir seguido). O Espelho Ilusório (1 uso) protege e faz o atacante morrer no lugar."
    )

    val cacadorDeReliquias = RoleDefinition(
        id = "cacador_reliquias",
        name = "Caçador de Relíquias",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_LIMITADO,
        maxUses = 1,
        nightPriority = 25,
        canTargetSelf = false,
        canRepeatTargetConsecutively = false,
        summary = "Uma vez por partida, testa um suspeito: se ele for Vampiro ou Assassino, ele morre. Se errar, você morre!",
        ruleNotes = "Uso único na partida (pode pular para guardar). Use apenas quando tiver certeza, pois se acertar alguém da Vila ou Especial, você morre no lugar."
    )

    val cacadorDeVampiros = RoleDefinition(
        id = "cacador_vampiros",
        name = "Caçador de Vampiros",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_LIMITADO,
        maxUses = 2,
        nightPriority = 26,
        canTargetSelf = false,
        canRepeatTargetConsecutively = false,
        summary = "Você tem 2 estacas. Pode matar qualquer pessoa (mesmo protegida), mas todos descobrem quem você é.",
        ruleNotes = "Tem 2 estacas na partida (máximo 1 por noite). Mata qualquer alvo escolhido, ignorando Alquimista e Ilusionista. " +
            "Sempre que usar uma estaca, a vila descobre sua identidade ao amanhecer."
    )

    val bruxaDoGrimorio = RoleDefinition(
        id = "bruxa_grimorio",
        name = "Bruxa do Grimório",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_LIMITADO,
        maxUses = 2,
        nightPriority = 35,
        canTargetSelf = false,
        canRepeatTargetConsecutively = true,
        summary = "Você tem 1 Poção da Vida (salva todos dos ataques dos Vampiros na noite) e 1 Poção da Morte (mata 1 pessoa).",
        ruleNotes = "A Poção da Vida salva TODAS as vítimas atacadas pelos Vampiros nesta noite (não salva contra Assassinos). " +
            "A Poção da Morte permite escolher 1 pessoa para eliminar. Cada poção só pode ser usada 1 vez na partida."
    )

    val guardiaoDoRelogio = RoleDefinition(
        id = "guardiao_relogio",
        name = "Guardião do Relógio",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_LIMITADO,
        maxUses = 1,
        nightPriority = 40,
        canTargetSelf = true,
        canRepeatTargetConsecutively = false,
        summary = "Uma vez por partida, escolha 1 pessoa para voltar o tempo e impedir a morte ou transformação dela nesta noite.",
        ruleNotes = "Uso único na partida. Você escolhe qual jogador proteger com a reversão do tempo: se ele for morto ou transformado hoje, o golpe é anulado."
    )

    val vultoDasMascaras = RoleDefinition(
        id = "vulto_mascaras",
        name = "Vulto das Máscaras",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 48,
        canTargetSelf = false,
        canRepeatTargetConsecutively = true,
        summary = "Você é da Vila e aparece como aliado para Vampiros ou Assassinos (sem saber qual!). A cada 2 noites vê a classe de alguém.",
        ruleNotes = "Mímico único da Vila: os vilões te veem na lista de aliados (com fogo amigo ativado nos Vampiros), mas nem você nem eles sabem quem é infiltrado. Nos turnos pares (Noite 2, 4, 6...) investiga 1 pessoa."
    )

    val vingador = RoleDefinition(
        id = "vingador",
        name = "Vingador",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 55,
        canTargetSelf = false,
        canRepeatTargetConsecutively = true,
        summary = "Toda noite você marca 1 pessoa. Se você morrer, essa pessoa morre junto com você!",
        ruleNotes = "Você escolhe um alvo de vingança toda noite (pode trocar ou manter). Se você for morto à noite ou eliminado na votação do dia, a última pessoa marcada cai junto."
    )

    val anfitriaoDaCasa = RoleDefinition(
        id = "anfitriao_casa",
        name = "Morador da Casa",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 20,
        canTargetSelf = false,
        canRepeatTargetConsecutively = true,
        summary = "Toda noite alguém bate à sua porta. Se aceitar um Vampiro, você morre; se aceitar um não-vampiro, fica seguro na casa!",
        ruleNotes = "Vampiros só entram se forem convidados! Se você aceitar a entrada e o visitante for Vampiro, você morre. Se não for Vampiro, você fica protegido contra qualquer ataque nesta noite. Se recusar, nada acontece."
    )

    val forjadorDeAlmas = RoleDefinition(
        id = "forjador_almas",
        name = "Forjador de Almas",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_LIMITADO,
        maxUses = 1,
        nightPriority = 45,
        canTargetSelf = false,
        canRepeatTargetConsecutively = false,
        summary = "Uma vez por partida, escolhe um jogador morto para descobrir qual time matou ele.",
        ruleNotes = "Só pode ser usado depois que alguém já morreu. Mostra na hora para você se a pessoa morreu pelos Vampiros, Assassinos ou Vila."
    )

    val oraculoDaLua = RoleDefinition(
        id = "oraculo_lua",
        name = "Oráculo da Lua",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 50,
        canTargetSelf = false,
        canRepeatTargetConsecutively = true,
        summary = "Toda noite você escolhe 1 pessoa e descobre na hora qual é a classe dela.",
        ruleNotes = "Age toda noite. Só você vê a resposta na tela; durante o dia, decida se conta para o grupo ou se esconde a informação."
    )

    val campones = RoleDefinition(
        id = "campones",
        name = "Camponês da Vila",
        faction = Faction.VILA,
        maxPerMatch = null,
        timing = ActionTiming.PASSIVO,
        nightPriority = 99,
        summary = "Você não tem poder à noite. De dia, converse com todos e vote em quem acha suspeito.",
        ruleNotes = "Preste atenção em quem se contradiz na discussão e ajude a vila a eliminar Vampiros e Assassinos."
    )

    // ==================== TIME 4: ESPECIAIS ====================

    val arautoDaLoucura = RoleDefinition(
        id = "arauto_loucura",
        name = "Arauto da Loucura",
        faction = Faction.ESPECIAIS,
        maxPerMatch = 1,
        timing = ActionTiming.PASSIVO,
        nightPriority = 99,
        summary = "Você vence sozinho se convencer a vila a votar em você e te eliminar durante o dia!",
        ruleNotes = "Não age à noite. Finja ser suspeito (mas sem exagero!) para ser eliminado na votação do dia e ganhar a partida na hora."
    )

    val condessaCarmilla = RoleDefinition(
        id = "condessa_carmilla",
        name = "Condessa Carmilla",
        faction = Faction.VAMPIROS,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 22,
        summary = "À noite, hipnotiza 1 pessoa e escolhe se ela perde o voto do dia atual ou o poder da próxima noite.",
        ruleNotes = "Você decide o efeito da hipnose: anular o voto do dia atual ou bloquear a ação noturna da próxima noite."
    )

    val gargulaDePedra = RoleDefinition(
        id = "gargula_pedra",
        name = "Gárgula de Pedra",
        faction = Faction.VAMPIROS,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 18,
        summary = "Protege 1 aliado vampiro contra Assassinos e Bruxa. Se for Água Benta, ambos morrem!",
        ruleNotes = "Não protege contra linchamento no dia; se o Sacerdote usar Água Benta no protegido, a Gárgula e o Vampiro morrem."
    )

    val alquimistaDaPeste = RoleDefinition(
        id = "alquimista_peste",
        name = "Alquimista da Peste",
        faction = Faction.ASSASSINOS,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 31,
        summary = "Envenena 1 jogador à noite. O veneno faz efeito e mata a vítima apenas na noite seguinte.",
        ruleNotes = "Morte retardada em 1 rodada; só pode ser evitada se o Guardião do Relógio proteger a vítima na noite em que ela iria morrer."
    )

    val carrascoSombrio = RoleDefinition(
        id = "carrasco_sombrio",
        name = "Carrasco Sombrio",
        faction = Faction.ASSASSINOS,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 29,
        summary = "Ataca a cada 2 noites perfurando escudos (Alquimista, Ilusionista e Morador), e o Guardião do Relógio não pode reverter o golpe!",
        ruleNotes = "Descansa nas noites pares e executa nas noites ímpares com decapitação irreversível."
    )

    val incendiarioDaCripta = RoleDefinition(
        id = "incendiario_cripta",
        name = "Incendiário da Cripta",
        faction = Faction.ESPECIAIS,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 34,
        summary = "Escolhe entre encharcar 1 jogador com óleo ou ateiar fogo para eliminar todos os marcados de uma vez.",
        ruleNotes = "Você vence sozinho se for o último sobrevivente da vila."
    )

    val cacadorDeRecompensas = RoleDefinition(
        id = "cacador_recompensas",
        name = "Caçador de Recompensas",
        faction = Faction.ESPECIAIS,
        maxPerMatch = 1,
        timing = ActionTiming.PASSIVO,
        nightPriority = 99,
        summary = "Começa com um alvo secreto da Vila. Se a vila linchar esse alvo de dia, você vence na hora!",
        ruleNotes = "Se o seu alvo morrer à noite, você perde o contrato e vira Camponês da Vila."
    )

    val ladraoDeTumulos = RoleDefinition(
        id = "ladrao_tumulos",
        name = "Ladrão de Túmulos",
        faction = Faction.ESPECIAIS,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_LIMITADO,
        maxUses = 1,
        nightPriority = 50,
        summary = "Na 1ª noite, escolhe 1 jogador vivo. Quando ele morrer, você assume a classe e o time dele.",
        ruleNotes = "Após herdar a classe do alvo morto, você passa a jogar normalmente pelo novo time."
    )

    val burgomestre = RoleDefinition(
        id = "burgomestre",
        name = "Burgomestre",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.PASSIVO,
        nightPriority = 99,
        summary = "Líder da vila: durante a votação do dia, o seu voto vale por 2 votos.",
        ruleNotes = "Não age à noite. Use o peso duplo do seu voto para desempatar ou condenar suspeitos."
    )

    val sacerdoteDaCapela = RoleDefinition(
        id = "sacerdote_capela",
        name = "Sacerdote da Capela",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_LIMITADO,
        maxUses = 2,
        nightPriority = 27,
        canTargetSelf = true,
        summary = "2x por partida, abençoa 1 pessoa: limpa veneno/óleo, impede conversão e bloqueia Vampiros na próxima noite!",
        ruleNotes = "Diferente do Caçador de Relíquias, o Sacerdote não mata: ele purifica venenos da Peste, remove óleo do Incendiário, bloqueia conversões e atordoa Vampiros."
    )

    val mediumDoCemiterio = RoleDefinition(
        id = "medium_cemiterio",
        name = "Médium do Cemitério",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_LIMITADO,
        maxUses = 1,
        nightPriority = 45,
        summary = "Após 2 noites passadas (Noite 3+), pode usar seu único ritual para RESSUSCITAR 1 jogador morto de volta à partida!",
        ruleNotes = "Só fica disponível em noites ímpares a partir da 3ª noite e quando houver pelo menos um jogador morto."
    )

    val detetiveDaCripta = RoleDefinition(
        id = "detetive_cripta",
        name = "Detetive da Cripta",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 52,
        canTargetSelf = false,
        canRepeatTargetConsecutively = true,
        summary = "Toda noite escolhe 2 jogadores vivos e descobre na hora se eles pertencem ao mesmo time ou a times diferentes.",
        ruleNotes = "Compara as duas pessoas escolhidas (Vila, Vampiros, Assassinos ou Especiais) sem revelar a classe exata."
    )

    val adivinhoSombrio = RoleDefinition(
        id = "adivinho_sombrio",
        name = "Adivinho Sombrio",
        faction = Faction.ASSASSINOS,
        maxPerMatch = 1,
        timing = ActionTiming.PASSIVO,
        maxUses = 2,
        nightPriority = 29,
        canTargetSelf = false,
        canRepeatTargetConsecutively = true,
        summary = "2x por partida, durante a votação, aposta a classe exata de 1 jogador: se acertar, o alvo morre na votação; se errar, você morre na hora entregando sua identidade!",
        ruleNotes = "Joga pelos Assassinos. Na votação, puna quem revelar a classe na discussão — mas se errar o palpite, seu tiro entrega você na hora."
    )

    val escudeiroLeal = RoleDefinition(
        id = "escudeiro_leal",
        name = "Escudeiro Leal",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_TODA_NOITE,
        nightPriority = 12,
        canTargetSelf = false,
        canRepeatTargetConsecutively = false,
        summary = "Toda noite escolta 1 jogador. Se o protegido sofrer qualquer ataque fatal, você morre no lugar dele!",
        ruleNotes = "Salva o alvo contra Vampiros, Assassinos e Poção da Morte sacrificando a própria vida."
    )

    val martirDoSino = RoleDefinition(
        id = "martir_sino",
        name = "Diva da Ópera",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.PASSIVO,
        nightPriority = 99,
        summary = "Celebridade da vila: se você morrer à noite, o eco da sua voz pode soar na hora ou nas noites seguintes, revelando qual time te matou!",
        ruleNotes = "Não age à noite. Ao morrer de madrugada, o alarme da sua morte pode ecoar no amanhecer imediato ou atrasar 1–2 rodadas, pegando os assassinos de surpresa."
    )

    val morte = RoleDefinition(
        id = "morte",
        name = "Morte",
        faction = Faction.VAMPIROS,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_LIMITADO,
        maxUses = 1,
        nightPriority = 50,
        canTargetSelf = false,
        canRepeatTargetConsecutively = true,
        summary = "Pós-morte (Vampiros): sorteada para um jogador morto. Acorda 1 única vez à noite para ceifar 1 jogador vivo e some da lista de ressurreição!",
        ruleNotes = "Não é sorteada no início da partida. Se houver quem possa reviver na partida, um morto pode receber esta classe à noite, independente da sua classe anterior."
    )

    val anjo = RoleDefinition(
        id = "anjo",
        name = "Anjo",
        faction = Faction.VILA,
        maxPerMatch = 1,
        timing = ActionTiming.NOTURNO_LIMITADO,
        maxUses = 2,
        nightPriority = 11,
        canTargetSelf = false,
        canRepeatTargetConsecutively = false,
        summary = "Pós-morte (Vila): sorteada para um jogador morto. Ganha 2 bênçãos noturnas para proteger 1 jogador vivo por noite e some da lista de ressurreição!",
        ruleNotes = "Não é sorteada no início da partida. Se houver quem possa reviver na partida, um morto pode receber esta classe à noite, independente da sua classe anterior."
    )

    val renascido = RoleDefinition(
        id = "renascido",
        name = "Renascido",
        faction = Faction.ESPECIAIS,
        maxPerMatch = 1,
        timing = ActionTiming.PASSIVO,
        nightPriority = 99,
        summary = "Pós-morte (Especial): sorteada para um jogador morto. Se for trazido de volta à vida pelo Médium do Cemitério, você vence na hora!",
        ruleNotes = "Não é sorteada no início da partida. Diferente das outras classes pós-morte, continua elegível na lista do Médium para poder vencer ao ressuscitar."
    )

    val morto = RoleDefinition(
        id = "morto",
        name = "Morto",
        faction = Faction.ESPECIAIS,
        maxPerMatch = null,
        timing = ActionTiming.PASSIVO,
        nightPriority = 99,
        summary = "Pós-morte (Neutro): você partiu desta vida, não faz nada à noite e não pode ser ressuscitado. Serve para confundir os vivos!",
        ruleNotes = "Não é sorteada no início da partida. Ao receber esta classe no além, você desaparece da lista do Médium para que ninguém saiba se você virou Morte, Anjo ou apenas Morto."
    )

    val postMortemRoles: List<RoleDefinition> = listOf(morte, anjo, renascido, morto)
    val postMortemRoleIds: Set<String> = postMortemRoles.map { it.id }.toSet()
    val nonRevivablePostMortemRoleIds: Set<String> = setOf(morte.id, anjo.id, morto.id)

    val allRoles: List<RoleDefinition> = listOf(
        dracula,
        criaDeSangue,
        condessaCarmilla,
        gargulaDePedra,
        ceifador,
        licantropo,
        alquimistaDaPeste,
        carrascoSombrio,
        adivinhoSombrio,
        sineiro,
        alquimista,
        ilusionista,
        escudeiroLeal,
        cacadorDeReliquias,
        cacadorDeVampiros,
        bruxaDoGrimorio,
        guardiaoDoRelogio,
        forjadorDeAlmas,
        vultoDasMascaras,
        detetiveDaCripta,
        vingador,
        anfitriaoDaCasa,
        martirDoSino,
        oraculoDaLua,
        burgomestre,
        sacerdoteDaCapela,
        mediumDoCemiterio,
        campones,
        arautoDaLoucura,
        incendiarioDaCripta,
        cacadorDeRecompensas,
        ladraoDeTumulos
    )
}
