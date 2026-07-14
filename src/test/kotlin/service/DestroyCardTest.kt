package service
import entity.*
import kotlin.test.*
/**
* Diese Klasse ist eine Testklasse für die Methode DestroyCard.
 * In dieser Methode zerstört der Spieler eine Karte von der Treppe.
*/


class DestroyCardTest {

    /**
     * [DestroyCardTest]
     * Testet das Zerstören einer Karte.
     */
    @Test
    fun destroyCardTest(){
        val rootService = RootService()
        val game = CardStaircaseGame(Player("Player1"), Player("Player2"))
        rootService.currentGame= game

        val player = game.player1
        val card = Card(CardSuit.HEARTS, CardValue.THREE)

        game.stairCase += mutableListOf(mutableListOf(card))
        
        // Gib dem Spieler Punkte, um Zerstören zu erlauben (min 5 Punkte)
        player.gainedStack.add(Card(CardSuit.CLUBS, CardValue.TEN))
        
        rootService.playerActionService.destroyCard(card)
        assertFalse(game.stairCase.flatten().contains(card))
        assertTrue(game.dumpStack.contains(card))




    }

}
