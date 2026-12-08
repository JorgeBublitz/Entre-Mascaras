package com.jogodeducao.app.game.shared.models

/**
 * Define quando e com que frequência a habilidade de uma classe pode ser usada.
 */
enum class ActionTiming {
    /** Não age à noite; atua na discussão/votação diurna ou por gatilho (ex.: ao morrer/ser votado). */
    PASSIVO,

    /** Pode executar sua ação em todas as fases noturnas enquanto estiver vivo. */
    NOTURNO_TODA_NOITE,

    /** Possui quantidade limitada de usos na partida (controlado por maxUses). */
    NOTURNO_LIMITADO
}
