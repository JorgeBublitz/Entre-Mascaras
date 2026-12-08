package com.jogodeducao.app.game.shared.models

/**
 * Os 4 times possíveis de uma partida.
 * Cada time possui sua própria condição de vitória e dinâmica de jogo.
 */
enum class Faction(val displayName: String) {
    /** Clã noturno do castelo (Drácula e Crias de Sangue). */
    VAMPIROS("Vampiros"),

    /** Moradores e caçadores que buscam eliminar Vampiros e Assassinos. */
    VILA("Vila"),

    /** Ameaças letais independentes dos Vampiros, focadas em eliminar todos os demais. */
    ASSASSINOS("Assassinos"),

    /** Papéis com condição de vitória própria e exclusiva (ex.: Arauto da Loucura). */
    ESPECIAIS("Especiais")
}
