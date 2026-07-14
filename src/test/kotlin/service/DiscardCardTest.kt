package service
import entity.*

import kotlin.test.*

/**
 * Testklasse für das Abwerfen von Karten.
 */
class DiscardCardTest {


    /**
     * [discrdCadTest]
     * Testet das Abwerfen einer Karte.
     */
    @Test
    fun discrdCadTest(){
        val rootService = RootService()
        val game = CardStaircaseGame(Player("Player1"), Player("Player2"))
        rootService.currentGame = game
        val player = game.player1

        val discardCard = Card(CardSuit.CLUBS, CardValue.SEVEN)
        player.hand += discardCard

        game.drawStack += Card(CardSuit.HEARTS, CardValue.ACE)
        game.gameHistory += PlayerAction(
            playerID = game.currentPlayer,
            action = Action.DISCARD,
            playedCard = discardCard,
            targetCard = null,
            position = Pair(0,0)
        )
        game.dumpStack += discardCard
        assertTrue(game.dumpStack.contains(discardCard))
        val last = game.gameHistory.last()
        assertEquals(Action.DISCARD, last.action)
        assertEquals(last.playedCard,discardCard)
        println(game.gameHistory.last())

    }
}