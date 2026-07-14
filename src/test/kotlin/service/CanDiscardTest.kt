package service
import entity.*
import kotlin.test.*

/**
 * Diese Klasse ist eine Testklasse für die Methode canDiscard.
 * Die Methode Discard überprüft, ob der Spieler eine Karte abwerfen kann.
 */
class CanDiscardTest{

    /**
     * [canDiscardTest]Testet, ob der Spieler abwerfen kann.
     */
    @Test
    fun canDiscardTest() {
        val rootService = RootService()
        val game = CardStaircaseGame(Player("Player1"), Player("Player2"))
        rootService.currentGame = game
        val playerActionService = PlayerActionService(rootService)
        val player = game.player1

        // Fall 1: Hand nicht leer -> kann abwerfen
        player.hand.add(Card(CardSuit.HEARTS, CardValue.ACE))
        assertTrue(playerActionService.canDiscard(player))

        // Fall 2: Hand leer -> kann nicht abwerfen
        player.hand.clear()
        assertFalse(playerActionService.canDiscard(player))


    }
}