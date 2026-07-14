package entity

/**
 * Die Klasse repräsentiert eine einzelne Spielaktion, die im Spiel ausgeführt wurde.
 * eine Instanz dieser Klasse beschreibt wer ([playerID]) gespielt, welche Art von Aktion ([action]) gespielt wurde
 * und welche Karten ([playedCard],[targetCard]) dabei beteiligt waren.
 *
 *
 * @property playerID Eindeutige ID des Spielers, der die Aktion ausgeführt hat.
 * @property action die Art der ausgeführten Aktion (DISCARD,...)
 * @property playedCard Die Karte aus der Spielerhand(kann null sein)
 * @property targetCard die Karte in der treppe, auf die die Aktion Zielt (kann null sein)
 */

data class PlayerAction (
    val playerID : Int,
    var action : Action,
    val playedCard: Card? = null,
    val targetCard: Card? = null,
    val revealedCard: Card? = null,
    val position : Pair<Int,Int>? = null
    )