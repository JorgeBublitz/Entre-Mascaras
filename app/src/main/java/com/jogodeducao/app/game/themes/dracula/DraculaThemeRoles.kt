package com.jogodeducao.app.game.themes.dracula

import com.jogodeducao.app.game.shared.models.ActionTiming
import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.shared.models.RoleDefinition
import com.jogodeducao.app.game.themes.ThemeContract

/**
 * Tema oficial do MVP: Vila próxima ao Castelo do Drácula.
 * Contém 32 classes iniciais + 4 classes pós-morte organizadas nos 4 times.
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
        summary = "Senhor dos Vampiros. A cada noite, conduz o ataque do clã para eliminar um alvo — ou converte uma vítima em Cria de Sangue.",
        ruleNotes = "Máximo de 1 por partida. A conversão em Cria de Sangue é aleatória por partida (0 ou 1 uso) e respeita o limite máximo de 3 Vampiros."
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
        summary = "Servo fiel do Drácula. Participa da caçada noturna votando no próximo alvo do clã.",
        ruleNotes = "Até 2 por partida. Conhece os demais Vampiros desde o início. Caso o Drácula seja eliminado, você assume a execução dos ataques noturnos."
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
        summary = "Assassino solitário cuja lâmina ignora a proteção do Alquimista. Vence como último sobrevivente.",
        ruleNotes = "Vitória individual (não é aliado dos Vampiros). Ataca todas as noites sem repetir alvo seguido; ignora o Alquimista, mas é barrado por Ilusionista, Escudeiro Leal, Bruxa ou Guardião do Relógio."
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
        summary = "Predador solitário com pele blindada que resiste ao primeiro ataque letal. Vence como último sobrevivente.",
        ruleNotes = "Vitória individual (não é aliado dos Vampiros). Sua Armadura Natural absorve automaticamente o primeiro golpe fatal (ataque dos Vampiros, Água Consagrada ou Poção da Morte)."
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
        summary = "2x por partida, silencia um jogador antes que ele aja, anulando qualquer habilidade dele naquela noite.",
        ruleNotes = "Age com prioridade máxima (antes de todos). O alvo silenciado perde sua ação noturna na mesma noite sem saber quem o bloqueou."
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
        summary = "Guardião da Vila. Protege 1 jogador por noite contra Vampiros e purifica venenos letais.",
        ruleNotes = "Pode proteger a si mesmo, mas não pode repetir o mesmo alvo em noites seguidas. Salva contra ataques/conversões dos Vampiros e cura o veneno da Peste e a Marca da Morte."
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
        summary = "Ergue um Escudo Ilusório toda noite. 1x por partida, ativa o Espelho Ilusório para refletir o ataque no agressor.",
        ruleNotes = "O Escudo Ilusório bloqueia ataques todas as noites (sem repetir alvo seguido). O Espelho Ilusório (1 uso) reflete o golpe letal diretamente contra quem atacou o protegido."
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
        summary = "1x por partida, julga um suspeito com uma relíquia: se for Vampiro ou Assassino, ele cai; se for inocente, você morre.",
        ruleNotes = "Uso único na partida (pode pular para guardar). Ideal para o meio/fim de jogo quando houver forte convicção contra um suspeito."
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
        summary = "Possui 2 estacas perfurantes capazes de eliminar qualquer alvo, mas revela sua identidade à vila ao atacar.",
        ruleNotes = "Máximo de 1 estaca por noite. Ignora proteções do Alquimista e do Ilusionista. Sempre que dispara, seu nome é anunciado nas Crônicas do amanhecer."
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
        summary = "Domina 1 Poção da Vida (salva todas as vítimas dos Vampiros na noite) e 1 Poção da Morte (elimina 1 alvo).",
        ruleNotes = "Cada poção possui 1 uso único. A Poção da Vida anula todos os ataques dos Vampiros naquela madrugada (não bloqueia Assassinos). A Poção da Morte executa qualquer jogador vivo."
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
        summary = "1x por partida, retrocede o tempo de 1 jogador para reverter qualquer morte ou conversão sofrida naquela noite.",
        ruleNotes = "Uso único na partida. Se o alvo protegido for assassinado ou convertido pelos Vampiros nesta noite, o tempo é restaurado e o golpe é anulado."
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
        summary = "Infiltrado da Vila que surge como aliado na lista dos vilões. Nas noites pares, investiga a classe de 1 jogador.",
        ruleNotes = "Os Vampiros ou Assassinos o enxergam como aliado (ativando fogo amigo nos Vampiros), sem que ninguém saiba quem é o infiltrado. Age para investigar apenas nas noites pares (2ª, 4ª, 6ª...)."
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
        summary = "Marca 1 alvo todas as noites. Caso você seja eliminado de dia ou à noite, o alvo marcado morre junto.",
        ruleNotes = "Você pode manter ou trocar o alvo marcado a cada noite. Ao morrer por ataque noturno ou linchamento, sua última marcação é arrastada com você."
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
        summary = "Todas as noites, um visitante bate à sua porta: acolher um inocente garante abrigo; acolher Vampiro ou Assassino é fatal.",
        ruleNotes = "Se Vampiros ou Assassinos (exceto Carrasco Sombrio) tentarem atacá-lo à noite, eles batem diretamente à sua porta em vez do sorteio. Recusar bloqueia o ataque; aceitar é fatal. Apenas o Carrasco Sombrio ignora sua recusa."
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
        summary = "1x por partida, consulta o espírito de um jogador morto para revelar qual facção causou a morte dele.",
        ruleNotes = "Disponível apenas após a primeira morte na partida. Informa em segredo se a vítima foi eliminada pelos Vampiros, Assassinos ou pela própria Vila."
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
        summary = "Vidente da Vila. Todas as noites investiga 1 jogador vivo para revelar a classe exata dele.",
        ruleNotes = "A resposta é exibida apenas para você. Use a informação com cautela durante o debate para não virar alvo imediato dos vilões."
    )

    val campones = RoleDefinition(
        id = "campones",
        name = "Camponês da Vila",
        faction = Faction.VILA,
        maxPerMatch = null,
        timing = ActionTiming.PASSIVO,
        nightPriority = 99,
        summary = "Cidadão atento da Vila, sem habilidades noturnas. Sua força está na leitura social e no voto durante o dia.",
        ruleNotes = "Observe contradições, proteja os investigadores e ajude a Vila a identificar Vampiros e Assassinos."
    )

    // ==================== TIME 4: ESPECIAIS ====================

    val arautoDaLoucura = RoleDefinition(
        id = "arauto_loucura",
        name = "Arauto da Loucura",
        faction = Faction.ESPECIAIS,
        maxPerMatch = 1,
        timing = ActionTiming.PASSIVO,
        nightPriority = 99,
        summary = "Joga por conta própria e vence imediatamente se convencer a Vila a eliminá-lo na votação do dia.",
        ruleNotes = "Não possui ação noturna. Plante dúvidas na medida certa para atrair votos durante o dia sem parecer óbvio demais."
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
        summary = "Escolhe entre encharcar 1 jogador vivo com óleo ou atear fogo para incinerar todos os alvos marcados de uma só vez.",
        ruleNotes = "Você joga sozinho e vence se for o último sobrevivente da partida. O fogo ignora proteções comuns."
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
        summary = "2x por partida, durante a votação, arrisca adivinhar a classe exata de um jogador: se acertar, o alvo cai na hora; se errar, você morre exposto.",
        ruleNotes = "Aliado dos Assassinos. Não age à noite: durante a votação, toque em um suspeito e use o Disparo da Sombra para punir quem revelou sua função."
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
        summary = "Pós-morte (Vampiros): sorteada no além. Acorda 1x à noite para lançar a Sentença da Morte em 2 jogadores vivos!",
        ruleNotes = "1º alvo: morre na mesma noite (ignora proteções dos vivos e sela a alma contra o Médium; só o Anjo salva). 2º alvo: recebe a Marca da Morte e morre na noite seguinte se não for curado pelo Alquimista ou protegido pelo Anjo."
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
