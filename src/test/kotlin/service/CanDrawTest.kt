package service
import entity.*
import kotlin.test.*

/**
 * Diese Klasse testet die Methode canDraw.
 * Die Methode canDraw überprüft, ob der Spieler eine Karte nachziehen kann.
 */

class CanDrawTest {

    /**
     * [canDrawTest]Testet, ob der Spieler ziehen kann.
     */
    @Test
    fun canDrawTest() {
        val rootService = RootService()
        val game = CardStaircaseGame(Player("Player1"), Player("Player2"))
        rootService.currentGame = game
        val player = game.player1

        val playerActionService = PlayerActionService(rootService)

        // Access private method via reflection
        val canDrawMethod = PlayerActionService::class.java.getDeclaredMethod("canDraw")
        canDrawMethod.isAccessible = true

        // Fall 1: Hand < 5 -> kann ziehen
        player.hand.clear()
        player.hand += Card(CardSuit.CLUBS, CardValue.THREE)
        assertTrue(canDrawMethod.invoke(playerActionService) as Boolean)

        // Fall 2: Hand = 5 -> kann nicht ziehen
        player.hand += Card(CardSuit.HEARTS, CardValue.FOUR)
        player.hand += Card(CardSuit.SPADES, CardValue.FIVE)
        player.hand += Card(CardSuit.DIAMONDS, CardValue.SIX)
        player.hand += Card(CardSuit.CLUBS, CardValue.ACE)
        assertEquals(5, player.hand.size)
        assertFalse(canDrawMethod.invoke(playerActionService) as Boolean)
    }
}