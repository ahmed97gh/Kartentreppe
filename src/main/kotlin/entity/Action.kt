package entity

/**
 * Die Klasse Aktion beschreibt, welche Art von Zug ein Spieler ausführen kann.

 */
enum class Action {
    /** DRAW: Der spieler zieht eine Karte. */
    DRAW ,
    /** DESTROY: Der Spieler zerstört eine offene Karte in der Kartentreppe. Diese Aktion Kostet der Spieler 5 Punkte.
     * DESTROY kann nur gemacht werden, wenn der Spieler mindestens 5 Punkte besitzt.
     * */
    DESTROY ,
    /**  */
    COMBINE,
    /** DISCARD: Der Spieler wirft eine Handkarte ab. Die Karte wird auf den Ablagestapel gelegt.
     * Nach deem Abwerfen zieht der spieler automatisch die oberste Karte der Nachziehstapels nach.
     * */
    DISCARD

}