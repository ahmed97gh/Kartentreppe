package entity
import kotlin.test.*

/**
 * Die Klasse testet, ob die Methode [Card.getPoints] korrekte Punktwerte für jede Karte liefert
 * und ob Karten mit gleicher Farbe (Suit) und gleichem Wert (Value) als gleich erkannt werden.
 *
 */

class CardTest {
    /**
     * Testet, ob die Karten die richtigen Punkte liefern.
     *
     */
    @Test
    fun valueTest(){
        val ass =Card(CardSuit.HEARTS, CardValue.ACE)
        val king =Card(CardSuit.DIAMONDS, CardValue.KING)
        val three =Card(CardSuit.SPADES, CardValue.THREE)
        val queen =Card(CardSuit.CLUBS, CardValue.QUEEN)
        assertEquals(1,ass.getPoints())
        assertEquals(20,king.getPoints())
        assertEquals(3,three.getPoints())
        assertEquals(15,queen.getPoints())
    }

    /**
     * Testet, ob Karten mit gleicher Farbe und gleichem Wert als gleich erkannt werden.
     */
    @Test
    fun suitTest(){

        val c1 = Card(CardSuit.HEARTS, CardValue.ACE)
        val c2 = Card(CardSuit.HEARTS, CardValue.ACE)
        assertEquals(c1,c2)
    }
}