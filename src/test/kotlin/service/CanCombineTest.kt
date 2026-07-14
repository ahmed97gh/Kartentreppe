package service
import entity.*
import kotlin.test.*

/**
 * Diese Klasse ist eine Testklasse für die Methode canCombine.
 * Die Methode canCombine überprüft, ob der Spieler zwei Karten zusammen kombinieren kann.
 */

class CanCombineTest {

    /**
     * [canCombineTest]Testet, ob der Spieler kombinieren kann.
     */

    @Test
    fun canCombineTest() {
        val rootService = RootService()
        val game = CardStaircaseGame(Player("Player1"), Player("Player2"))
        rootService.currentGame = game
        val playerActionService = PlayerActionService(rootService)

        val fieldCard =  Card(CardSuit.HEARTS, CardValue.SEVEN)
        val handCard = Card (CardSuit.CLUBS, CardValue.SEVEN)

        game.stairCase += mutableListOf(mutableListOf(fieldCard))
        game.player1.hand += handCard

        assertTrue(playerActionService.canCombine(game.player1))
    }
}