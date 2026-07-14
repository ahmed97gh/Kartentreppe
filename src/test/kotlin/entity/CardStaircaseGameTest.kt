package entity
import kotlin.test.*

/**
 * Diese Klasse überprüft den korrekten Anfangszustand eines neu erstellten Spiels sowie das Basisauswahlverhalten beim
 * Befüllen der Stapel (Draw/Staircase/Dump)
 * und das Kontrollieren der Aktionen in der Spielhistorie.
 */

class CardStaircaseGameTest {

    /**
     * Die Methode verifiziert den Initialzustand eines neuen Spiels.
     * Spieler 1 beginnt, und alle Stapel sind leer.
     *
     */

    @Test
    fun StartGameTest() {
    val p1= Player("Player1")
    val p2 = Player("Player2")
    val  game = CardStaircaseGame(p1,p2)

        assertEquals(0, game.currentPlayer)
        assertFalse(game.hasStairCaseChanged)

        assertTrue(game.stairCase.isEmpty())
        assertTrue(game.drawStack.isEmpty())
        assertTrue(game.dumpStack.isEmpty())
        assertTrue(game.gameHistory.isEmpty())

    }
    /**
     * Überprüfung, ob man Karten zu den Stapeln und die Aktionen zur Historie hinzufügen kann.
     */
    @Test
    fun gameHistoryTest(){
        val p1= Player("Player1")
        val p2= Player("Player2")
        val game = CardStaircaseGame(p1,p2)
        val card1 = Card(CardSuit.SPADES, CardValue.ACE)

        game.drawStack.add(card1)
        game.gameHistory += PlayerAction(playerID = 0, action = Action.DRAW, playedCard = card1)

        assertEquals(1,game.drawStack.size)
        assertEquals(0,game.stairCase.size)
        assertEquals(1,game.gameHistory.size)

    }
}