package com.jogodeducao.app.game.engine

/**
 * Contrato base do motor determinístico local.
 * Separa as regras genéricas de partida (fases, turnos, votação, vitória)
 * dos dados narrativos e visuais fornecidos por cada tema.
 */
interface EngineContract {
    val minimumPlayers: Int
        get() = 5
}
