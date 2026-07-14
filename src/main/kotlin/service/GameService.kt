package service
import entity.*

/**
 * GameService verwaltet den grundlegenden Ablauf des Spiels „Kartentreppe“.
 *
 * Verantwortlichkeiten:
 * - Erzeugt und initialisiert ein neues Spiel mit zwei Spielern.
 * - Baut die Kartentreppe anhand des vorhandenen drawStack auf.
 * - Teilt beiden Spielern die Starthand (je 5 Karten) aus.
 * - Erzeugt lesbare Textprotokolle der Spieleraktionen.
 * - Beendet ein laufendes Spiel und informiert die Benutzeroberfläche.
 *
 * Dieser Service enthält ausschließlich Spielfeld- und Initialisierungslogik.
 * Die eigentlichen Spieleraktionen wie Ziehen, Kombinieren oder Abwerfen
 * werden im PlayerActionService ausgeführt.
 */

class GameService(private val rootService: RootService): AbstractRefreshingService()
{

    /**
     * Startet ein neues Spiel mit zwei Spielernamen, initialisiert den Spielzustand,
     * baut das Spielfeld auf und informiert die UI.
     */
    fun startGame (playerNames:List<String>)
    {



        val player1= Player(playerNames[0])
        val player2= Player(playerNames[1])

        val newGame = CardStaircaseGame(player1, player2).apply{
            currentPlayer = 0
            hasStairCaseChanged = false
            stairCase.clear()
            drawStack.clear()
            dumpStack.clear()
            gameHistory.clear()

        }
        newGame.player1.hand.clear()
        newGame.player2.hand.clear()
        rootService.currentGame= newGame
        for(suit in CardSuit.entries){
            for(value in CardValue.entries){
            newGame.drawStack.add(Card(suit, value))
        }
            newGame.drawStack.shuffle()
}
        constructPlayfield()

        onAllRefreshables { refreshAfterGameStart() }
    }
    /**
     * Baut die Treppe aus dem vorhandenen drawStack (15 Karten) auf
     * und teilt anschließend die Starthände aus.
     */
    private fun constructPlayfield(){
        val game = rootService.currentGame ?: throw IllegalStateException("Kein Spiel aktiv.")
        if(game.drawStack.size != 52 ){
            throw IllegalStateException("Drawstack muss 52 Karten erhalten")
        }
        for (ligneSize in 5 downTo  1)
        {
            val ligne = MutableList(ligneSize){
                game.drawStack.removeLast()
            }
            game.stairCase += ligne

        }
        dealCards()
        }

    /**
     * Teilt beiden Spielern je fünf Karten vom Nachziehstapel aus.
     */
  private  fun dealCards()
    {
     val game = rootService.currentGame ?: throw IllegalStateException("Kein Spiel aktiv.")

     repeat(5){
         game.player1.hand.add(game.drawStack.removeLast())
     }
        repeat(5){
            game.player2.hand.add(game.drawStack.removeLast())
        }
    }
    /** Gibt alle Aktionen des Spiels zurück. */
    fun getLog() : MutableList<String>{
        val game = rootService.currentGame
            ?: throw IllegalStateException("Kein Spiel aktiv.")
        val logList = mutableListOf<String>()
        for(act in game.gameHistory){
            val playerName = if (act.playerID == 0) game.player1.name else game.player2.name
            val text = when (act.action) {
                Action.DRAW    -> "[$playerName]: hat eine Karte gezogen."
                Action.DISCARD -> "[$playerName]: hat ${act.playedCard?.value}${act.playedCard?.suit} abgeworfen."
                Action.COMBINE -> "[$playerName]: hat ${act.playedCard?.value}${act.playedCard?.suit} mit" +
                        " ${act.targetCard?.value}${act.targetCard?.suit}" +
                        " aus der Position ${act.position} kombiniert."
                Action.DESTROY -> "[$playerName]: hat ${act.targetCard}${act.targetCard?.suit} " +
                        "aus der Position ${act.position} zerstört."
            }
                logList += text
        }
        return logList
    }


    /**
    * Beendet das laufende Spiel und informiert die UI.
    */

    fun endGame(){
        val game = rootService.currentGame ?: throw IllegalStateException("Kein Spiel aktiv.")
       onAllRefreshables { refreshAfterGameEnd() }
    }
}