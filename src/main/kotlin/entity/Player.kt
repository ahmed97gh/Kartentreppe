package entity

/**
 * Diese Klasse repräsentiert einen Spieler.
 * Ein Spieler-Objekt hat [name], [hand] und [gainedStack].
 * **name**: der Name des Spielers.
 * **hand** die aktuellen karten die ein Spieler hat(5 Karten)
 * **gainedStack** : die Karten, die der Spieler in seiner letzten Aktion kombiniert erhalten hat.
 * Die Klasse stellt außerdem eine Methode bereit, um die in der letzten Aktion erzielten Punkte zu berechnen.
 *
 * @property name name der spieler.
 * @property hand Liste der aktuellen Handkarten.
 * @property gainedStack Liste der karten, die in der letzte aktion gewonnen wurden.
 *
 */

data class Player  (
    val name: String,
    var hand: MutableList<Card> = mutableListOf(),
    var gainedStack: MutableList<Card> = mutableListOf()
    )
