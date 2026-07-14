package service

/**
 * This interface provides a mechanism for the service layer classes to communicate
 * (usually to the GUI classes) that certain changes have been made to the entity
 * layer, so that the user interface can be updated accordingly.
 *
 * Default (empty) implementations are provided for all methods, so that implementing
 * GUI classes only need to react to events relevant to them.
 *
 * @see AbstractRefreshingService
 */
interface Refreshable{

    /**
     * Wird aufgerufen, wenn ein neues Spiel gestartet wurde.
     * Initialisiert das Spielfeld und die Anzeigen
     */
    fun refreshAfterGameStart(){}

    /**
     * Wird aufgerufen, wenn das Spiel beendet ist.
     * Zeigt das Endergebnis an.
     */
    fun refreshAfterGameEnd(){}

    /**
     * Wird aufgerufen, wenn ein neuer Zug beginnt.
     * Aktualisiert die Anzeigen für den aktuellen Spieler.
     */
    fun refreshAfterTurnStart(){}

    /**
     * Wird aufgerufen, wenn ein Zug beendet ist.
     * Bereitet die UI auf den nächsten Spieler vor.
     */
    fun refreshAfterTurnEnd(){}

    /**
     * Wird aufgerufen, nachdem eine Karte gezogen wurde.
     * Aktualisiert Handkarten und Nachziehstapel.
     */
    fun refreshAfterDraw(){}

    /**
     * Wird aufgerufen, nachdem Karten kombiniert wurden.
     * Aktualisiert Treppe, Hand und Punktestand.
     */
    fun refreshAfterCombine(){}

    /**
     * Wird aufgerufen, nachdem eine Karte zerstört wurde.
     * Aktualisiert die Treppe und den Ablagestapel.
     */
    fun refreshAfterDestroy(){}

    /**
     * Wird aufgerufen, nachdem eine Karte abgeworfen wurde.
     * Aktualisiert Hand und Ablagestapel.
     */
    fun refreshAfterDiscard(){}


}