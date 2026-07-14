package service
import entity.*

/**
 * Service-Klasse für Spieleraktionen im Kartenspiel „Kartentreppe“.
 *
 * Diese Klasse kapselt die Spiellogik für die vier Hauptaktionen eines Spielers:
 * - Kombinieren einer Handkarte mit einer Karte aus der Treppe ([combineCard])
 * - Ziehen einer Karte vom Nachziehstapel ([drawCard])
 * - Abwerfen einer Handkarte ([discardCard])
 * - Zerstören einer offenen Treppenkarte ([destroyCard])
 *
 * Außerdem stellt sie Prüfmethoden bereit, um zu ermitteln, ob Aktionen
 * grundsätzlich möglich sind: [canCombine], [canDiscard], [canDestroy].
 *
 * Hinweise:
 * - Der Servicestatus wird nicht persistiert; der aktuelle Spielzustand wird
 *   immer über [currentGame] aus dem [RootService] bezogen.
 * - UI-Refreshes werden über die Basisklasse [AbstractRefreshingService] ausgelöst.
 */

class PlayerActionService
    (private val rootService : RootService) : AbstractRefreshingService() {

    /** Prüft, ob der Spieler mindestens eine gültige Kartenkombination ausführen kann. */


    fun canCombine (player: Player): Boolean
    {

        val game = currentGame()

        if (player.hand.any { handCard -> game.stairCase.flatten().any {
                    fieldCard -> cardsMatch(handCard, fieldCard) } })
        {
            return true
        }
        return ((game.gameHistory.last().playerID != game.currentPlayer )||
                (game.gameHistory.last().action== Action.DESTROY))

    }

    /** Kombiniert Hand- und Treppenkarte, entfernt beide und protokolliert die Aktion. */

    fun combineCard(fieldCard: Card, handCard: Card)
    {
        val game = currentGame()
        val player = currentPlayer(game)

        if(!canCombine(player))
        {
            throw IllegalStateException("Spieler Kann nicht kombinieren.")
        }
        
        val (ligne, column) = findCardPosition(game,fieldCard)
            ?: throw IllegalStateException("Carte ist nicht in der Treppe")
        
        if (cardsMatch(fieldCard,handCard))

        {
            player.hand.remove(handCard)
            game.stairCase[ligne].removeAt(column)
            player.gainedStack += handCard
            player.gainedStack += fieldCard
            game.hasStairCaseChanged = true

            game.gameHistory += PlayerAction(
                playerID = game.currentPlayer,
                action = Action.COMBINE,
                playedCard = handCard,
                targetCard = fieldCard,
                position = Pair(ligne,column)
            )
            onAllRefreshables { refreshAfterCombine() }
            
            if(game.stairCase.all{it.isEmpty()}) {
                rootService.gameService.endGame()
            }
        }
    }

    /** Prüft, ob der aktuelle Spieler eine Karte ziehen darf. */

    private fun canDraw(): Boolean
    {

        val game = currentGame()
        val p = currentPlayer(game)
        // Erlaube Ziehen, wenn Hand < 5
        return p.hand.size < 5
    }

    /** Zieht eine Karte für den aktuellen Spieler und wechselt anschließend den Zug. */

    fun drawCard() {
        val game = currentGame()
        val player = currentPlayer(game)
        
        // Nachfüllen, wenn leer
        if (game.drawStack.isEmpty()) {
            if (game.dumpStack.isNotEmpty()) {
                // Mische Ablagestapel in Nachziehstapel
                game.drawStack.addAll(game.dumpStack)
                game.dumpStack.clear()
                game.drawStack.shuffle()
                game.hasStairCaseChanged = false
            } else {
                // Spielende: Nachziehstapel UND Ablagestapel leer
                rootService.gameService.endGame()
                return
            }
        }
        
        if (!game.hasStairCaseChanged && game.drawStack.isEmpty() && game.dumpStack.isEmpty()) {
             rootService.gameService.endGame()
             return
        }

        val drawn = game.drawStack.removeAt(game.drawStack.lastIndex)
        player.hand += drawn
        game.gameHistory += PlayerAction(
            playerID = game.currentPlayer,
            action = Action.DRAW,
            playedCard = null,
            targetCard = drawn,
            position = Pair(0,0)
        )
        onAllRefreshables { refreshAfterDraw() }
        onAllRefreshables { refreshAfterTurnEnd() }

        switchPlayer(game)
        onAllRefreshables { refreshAfterTurnStart() }

    }

    /** Prüft, ob der Spieler mindestens eine Karte abwerfen kann. */

    fun canDiscard(player: Player): Boolean {
        return player.hand.isNotEmpty()
    }

    /** Wirft eine Karte ab, legt sie auf den Ablagestapel und zieht danach automatisch eine Karte. */


    fun discardCard(card: Card)
    {

        val game = currentGame()
        val player = currentPlayer(game)
        if(!canDiscard(player)) throw IllegalStateException("Discard nicht erlaubt")

        game.dumpStack += card
        player.hand.remove(card)
        game.gameHistory += PlayerAction(
            playerID = game.currentPlayer,
            action = Action.DISCARD,
            playedCard = card,
            targetCard = null,
            position = Pair(0,0)
        )
        onAllRefreshables { refreshAfterDiscard() }

    }

    /** Prüft, ob der Spieler eine offene Treppenkarte zerstören darf. */

    fun canDestroy(player: Player): Boolean{
        val game = currentGame()
        // Muss die erste Aktion des Zuges sein (oder nach dem Zug des Gegners)
        val isFirstAction = game.gameHistory.isEmpty() || game.gameHistory.last().playerID != game.currentPlayer
        
        return game.getPlayerPoints(player)>=5 && game.stairCase.isNotEmpty() && isFirstAction
    }

    /** Entfernt eine Treppenkarte, legt sie auf den Ablagestapel und protokolliert die Aktion. */

    fun destroyCard(card: Card){
        val game = currentGame()
        val player = currentPlayer(game)

        check(canDestroy(player)){"Destroy ist nicht erlaubt"}
        val (ligne, column ) = findCardPosition(game,card)
            ?: throw IllegalStateException("Karte ist nicht in der Treppe")

        game.stairCase[ligne].removeAt(column)
        
        game.dumpStack += card
        game.hasStairCaseChanged = true
        game.gameHistory += PlayerAction(
            playerID = game.currentPlayer,
            action = Action.DESTROY,
            playedCard = null,
            targetCard = card,
            position = Pair(ligne,column)
        )
        
        if(game.stairCase.all{it.isEmpty()}) {
            rootService.gameService.endGame()
        }
        
        onAllRefreshables { refreshAfterDestroy() }
    }

    /**
     * Liefert den aktuell aktiven Spielzustand.
     *
     */
    private fun currentGame(): CardStaircaseGame =
        rootService.currentGame ?: throw IllegalStateException("Game is Null")

    /**
     * Liefert den aktuell am Zug befindlichen Spieler.
     *
     */

    private fun currentPlayer(game: CardStaircaseGame): Player =
        if(game.currentPlayer ==0)game.player1 else game.player2

    /**
     * wechselt der aktuellen Spieler
     */

    private fun switchPlayer (game : CardStaircaseGame) {
        game.currentPlayer =1-game.currentPlayer
    }

    /**
     * Sucht die Position einer Karte in der Treppe.
     */
    private fun findCardPosition(game: CardStaircaseGame, card: Card): Pair<Int, Int>?
    {

        for (ligne in game.stairCase.indices)
            for (column in game.stairCase[ligne].indices) {
                if (game.stairCase[ligne][column] == card) return ligne to column
            }
        return null
    }

    /** Prüft, ob zwei Karten kombinierbar sind (gleicher Wert oder gleiche Farbe). */

    private fun cardsMatch(a:Card, b:Card):Boolean = (a.value==b.value ||a.suit == b.suit)

}