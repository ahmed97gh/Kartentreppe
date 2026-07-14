package entity
import kotlin.test.*


/**
 * Diese Tests prüfen, ob Aktionen von Spielern korrekt erstellt und gespeichert werden,
 * sowohl Aktionen ohne Karte (z. B. DRAW) oder komplexe Aktionen (z. B. DESTROY).
 * Durch diese Tests wird sichergestellt, dass die Klasse `PlayerAction` die erwarteten Datenstrukturen bereitstellt.
 */

class PlayerActionTest {
    /**
     * Aktion ist nur mit einer Karte möglich z.B. DRAW.
     */
    @Test
    fun AktionOhneKarte(){
        val a = PlayerAction(playerID = 0, action = Action.DRAW)
        assertEquals(0,a.playerID )
        assertEquals(Action.DRAW, a.action)
        assertNull(a.playedCard)
        assertNull(a.targetCard)
    }
    /**
     * Aktion mit 2 Karten möglich.
     */
    @Test
    fun aktion(){
        val played = Card(CardSuit.CLUBS, CardValue.JACK)
        val target = Card(CardSuit.HEARTS, CardValue.TEN)
        val a= PlayerAction(
            playerID = 1,
            action = Action.DESTROY,
            playedCard = played,
            targetCard = target
        )
        assertEquals(1,a.playerID )
        assertEquals(Action.DESTROY, a.action)
        assertEquals(played,a.playedCard)
        assertEquals(target,a.targetCard)
    }
}