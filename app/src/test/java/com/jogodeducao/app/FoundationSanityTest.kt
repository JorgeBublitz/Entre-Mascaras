package com.jogodeducao.app

import com.jogodeducao.app.game.engine.EngineContract
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Teste unitário inicial para validar o ambiente JUnit e os contratos base.
 */
class FoundationSanityTest {
    @Test
    fun `motor exige no minimo 5 jogadores conforme especificacao`() {
        val engine = object : EngineContract {}
        assertEquals(5, engine.minimumPlayers)
    }
}
