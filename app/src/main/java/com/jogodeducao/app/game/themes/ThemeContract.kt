package com.jogodeducao.app.game.themes

/**
 * Contrato base para definição de um universo temático.
 * No MVP haverá apenas um tema fixo; a interface garante o desacoplamento
 * para expansão futura sem acoplar regras do motor a textos/assets.
 */
interface ThemeContract {
    val id: String
    val displayName: String
}
