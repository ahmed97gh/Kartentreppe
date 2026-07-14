package entity

/**
 * Klasse **Card**
 * Repräsentiert  eine einzelne Karte im Spiel.
 * Eine Karte besteht aus einer Farbe [CardSuit] und einem Wert [CardValue].
 * Über die Funktion [getPoints] Kann der Punktewert dieser karte bestimmt werden.
 *
 * @property suit die Spielfarbe der Karte (Herz, Pik,…)
 * @property value der Wert der Karte (Ass,2,..,könig)
 */

 data class Card (
    val suit:CardSuit,
    val value:CardValue
 )
 {
     /**
      * Die Function [getPoints] gibt den Punktewert der Karte zurück, abhängig von ihrem [CardValue]
      */

     fun getPoints() : Int =
         when (value)
         {
             CardValue.ACE ->1
             CardValue.TWO ->2
             CardValue.THREE ->3
             CardValue.FOUR ->4
             CardValue.FIVE ->5
             CardValue.SIX ->6
             CardValue.SEVEN ->7
             CardValue.EIGHT ->8
             CardValue.NINE ->9
             CardValue.TEN ->10
             CardValue.JACK ->10
             CardValue.QUEEN ->15
             CardValue.KING ->20
         }

 }

