package entity
import kotlin.test.*

/**
 *
 * Die Klasse stellt sicher, dass das Punktesystem korrekt mit einem leeren Stapel umgeht.
 */

class PlayerTest {

    /**
     * Testet die Initialisierung des Spielers.
     */
    @Test
    fun testInitialization() {
        val player = Player("TestPlayer")
        assertEquals("TestPlayer", player.name)
        assertTrue(player.hand.isEmpty())
        assertTrue(player.gainedStack.isEmpty())
    }

    /**
     * Testet das Hinzufügen von Karten zur Hand.
     */
    @Test
    fun handTest() {
        val player = Player("TestPlayer")
        val card = Card(CardSuit.HEARTS, CardValue.ACE)
        player.hand.add(card)
        assertEquals(1, player.hand.size)
        assertEquals(card, player.hand[0])
    }

    /**
     * Testet das Hinzufügen von Karten zum gainedStack.
     */
    @Test
    fun gainedStackTest() {
        val player = Player("TestPlayer")
        val card1 = Card(CardSuit.SPADES, CardValue.KING)
        val card2 = Card(CardSuit.CLUBS, CardValue.TEN)
        player.gainedStack.add(card1)
        player.gainedStack.add(card2)
        assertEquals(2, player.gainedStack.size)
        assertTrue(player.gainedStack.contains(card1))
        assertTrue(player.gainedStack.contains(card2))
    }

}