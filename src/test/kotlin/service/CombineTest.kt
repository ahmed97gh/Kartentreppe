package service
import kotlin.test.*
import entity.*

/**
 * Diese Klasse ist eine Testklasse für die Methode Combine.
 */
class CombineTest {


    /**
     * [CombineTest]
     * Testet das Kombinieren von Karten.
     */
    @Test
    fun combineCardTest() {
        val rootService = RootService()
        val game = CardStaircaseGame(Player("Player1"), Player("Player2"))
        val player = game.player1
        rootService.currentGame = game

        val fieldCard = Card(CardSuit.HEARTS, CardValue.SEVEN)
        game.stairCase += mutableListOf(mutableListOf(fieldCard))
        val handCard = Card(CardSuit.CLUBS, CardValue.SEVEN)
        player.hand += handCard

        rootService.playerActionService.combineCard(fieldCard, handCard)

        assertTrue(game.stairCase[0].isEmpty())
        assertTrue(player.gainedStack.contains(handCard))
        assertTrue(player.gainedStack.contains(fieldCard))
        assertEquals(Action.COMBINE, game.gameHistory.last().action)
    }
}