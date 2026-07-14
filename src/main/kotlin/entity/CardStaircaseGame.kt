package entity


/**
 * Die Klasse repräsentiert den vollständigen Spielzustand.
 * Die Datenklasse enthält alle relevanten Informationen über das laufende Spiel: Spieler, Kartentreppe, der Nachzieh-
 * und Ablagestapel. Die dient als Datencontainer (enthält keine Spiellogik)
 *
 * @property player1 Der erste Spieler.
 * @property player2 Der zweite Spieler.
 * @property currentPlayer index den aktuellen Spieler.
 * @property hasStairCaseChanged Kennzeichnet, ob die Treppe seit dem letzten Zug verändert hat.
 * @property stairCase Die aktuelle Kartentreppe
 * @property drawStack Der Nachziehstapel.
 * @property dumpStack Der Ablagestapel.
 * @property gameHistory Liste alle bisherigen Aktionen des Spiels.
 *
 */
data class CardStaircaseGame(

    val player1: Player,
    val player2: Player
) {
    var currentPlayer: Int = 0
    var hasStairCaseChanged: Boolean = false

    val stairCase: MutableList<MutableList<Card>> = mutableListOf()
    val drawStack: MutableList<Card> = mutableListOf()
    val dumpStack: MutableList<Card> = mutableListOf()
    val gameHistory: MutableList<PlayerAction> = mutableListOf()


    /**
     *[getPlayerPoints] Berechnet die aktuellen Punkte eines Spielers.
     * Punkte ergeben sich aus der Summe der Kartenwerte im gewonnenen Stapel
     * abzüglich Strafpunkten für zerstörte Karten.
     */

    fun getPlayerPoints(player: Player): Int {
        var points = 0
        points += player.gainedStack.sumOf { card ->
            card.getPoints()
        }
        val targetPlayerID = if (player == player1) 0 else 1
        for(act in gameHistory){
           if((act.action == Action.DESTROY) && (act.playerID == targetPlayerID)) {
            points -=5
           }
        }
        return points
    }
}


