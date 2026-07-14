package service
import entity.*
import kotlin.test.*

/**
 * Diese Klasse überprüft, ob ein Spieler eine Karte zerstören kann.
 *
 */

class CanDestroyTest {

    /**
     * [canDestroyTest]
     * Testet, ob der Spieler zerstören kann.
     */
    @Test
    fun canDestroyTest(){
    val rootService = RootService()

    val game = CardStaircaseGame(Player("Player1"), Player("Player2"))
    rootService.currentGame= game
    val player = game.player1
    val player2 = game.player2

    val card = Card(CardSuit.DIAMONDS, CardValue.KING)
    val cardpl= Card(CardSuit.DIAMONDS, CardValue.THREE)

    player.gainedStack.add(card)
    player2.gainedStack.add(cardpl)


    val card1 = Card(CardSuit.DIAMONDS, CardValue.ACE)
    val card2 = Card (CardSuit.DIAMONDS, CardValue.JACK)
    val card3 = Card(CardSuit.DIAMONDS, CardValue.SEVEN)

    repeat(5) {
        game.stairCase.add(mutableListOf())
    }
    game.stairCase[0].add(card1)
    game.stairCase[1].addAll(listOf(card2, card3))
    game.stairCase[2].add(card3)
    println(game.getPlayerPoints(player))
        println(game.getPlayerPoints(player2))

    assertEquals(rootService.playerActionService.canDestroy(player), true)
    assertEquals(rootService.playerActionService.canDestroy(player2), false)

}
}