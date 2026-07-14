package service
import entity.*
import kotlin.test.*

/**
 * Diese Klasse ist eine Testklasse für die Methode DrawCard.
 * Die Methode DrawCard zieht eine Karte.
 */


class DrawCardTest {
    /**
     * [drawCardTest]
     * Testet das Ziehen einer Karte.
     */
    @Test
    fun drawCardTest() {
        val rootService = RootService()
        val game = CardStaircaseGame(Player("Player1"), Player("Player2"))
        rootService.currentGame = game
        val playerActionService = PlayerActionService(rootService)
        val player = game.player1

        game.currentPlayer = 0

        player.hand += Card(CardSuit.HEARTS, CardValue.THREE)
        player.hand += Card(CardSuit.SPADES, CardValue.FOUR)
        player.hand += Card(CardSuit.CLUBS, CardValue.FIVE)
        player.hand += Card(CardSuit.DIAMONDS, CardValue.SIX)

        val topCard = Card(CardSuit.HEARTS, CardValue.ACE)
        game.drawStack += topCard

        playerActionService.drawCard()

        assertTrue(player.hand.contains(topCard))
        assertEquals(1, game.currentPlayer)
        assertEquals(Action.DRAW, game.gameHistory.last().action)
    }
    /**
     * [cardRefillTest]
     *
     * Testet das Nachfüllen des Nachziehstapels aus dem Ablagestapel.
     */

    @Test
    fun cardRefillTest() {
        val rootService = RootService()
        val game = CardStaircaseGame(Player("Player1"), Player("Player2"))
        rootService.currentGame = game
        val playerActionService = PlayerActionService(rootService)
        val player = game.player1

        game.drawStack.clear()
        val discardCard = Card(CardSuit.HEARTS, CardValue.ACE)
        game.dumpStack.add(discardCard)
        game.hasStairCaseChanged = true

        playerActionService.drawCard()

        // Dump stack should be empty
        assertTrue(game.dumpStack.isEmpty())
        // Player hand should have the card
        assertTrue(player.hand.contains(discardCard))
        assertFalse(game.hasStairCaseChanged)
    }

    /**
     * [drawEndGameTest]
     * Testet das Spielende, wenn beide Stapel leer sind.
     */
    @Test
    fun drawEndGameTest() {
        val rootService = RootService()
        val game = CardStaircaseGame(Player("Player1"), Player("Player2"))
        rootService.currentGame = game
        val playerActionService = PlayerActionService(rootService)

        game.drawStack.clear()
        game.dumpStack.clear()
        game.hasStairCaseChanged = false

        var gameEnded = false
        rootService.addRefreshable(object : Refreshable {
            override fun refreshAfterGameEnd() {
                gameEnded = true
            }
        })

        playerActionService.drawCard()

        assertTrue(gameEnded)
    }
}