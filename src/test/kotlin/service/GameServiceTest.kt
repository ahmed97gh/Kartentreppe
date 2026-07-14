package service
import kotlin.test.*
import entity.*



/**
 * Testklasse für [GameService].
 */
class GameServiceTest {


    /**
     * Testet den Start eines Spiels und die korrekte Initialisierung.
     */
    @Test
    fun startGameTest() {
        val rootService = RootService()
        val gameService = GameService(rootService)

        gameService.startGame(listOf("Player1","Player2"))
        
        val game = rootService.currentGame!!
        assertEquals("Player1", game.player1.name)
        assertEquals("Player2", game.player2.name)
        assertEquals(0, game.currentPlayer)
        
        // Prüfe Treppe (15 Karten)
        assertEquals(5, game.stairCase.size)
        assertEquals(15, game.stairCase.sumOf { it.size })
        
        // Prüfe Hände (je 5 Karten)
        assertEquals(5, game.player1.hand.size)
        assertEquals(5, game.player2.hand.size)
        
        // Prüfe Nachziehstapel (52 - 15 - 10 = 27)
        assertEquals(27, game.drawStack.size)
        
        assertTrue(game.dumpStack.isEmpty())
        assertTrue(game.gameHistory.isEmpty())
    }


    /**
     * Testet die Protokollierung von Spielaktionen.
     */
    @Test
    fun getLogTest(){
        val rootService = RootService()
        val gameService = GameService(rootService)

        rootService.currentGame = CardStaircaseGame(Player("Alice"), Player("Bob"))
        val game = rootService.currentGame!!


        val cardA = Card(CardSuit.HEARTS, CardValue.SEVEN)
        val cardB = Card(CardSuit.HEARTS, CardValue.TWO)

        game.gameHistory += PlayerAction(0, Action.DRAW)
        game.gameHistory += PlayerAction(1, Action.DISCARD, playedCard = cardA)
        game.gameHistory += PlayerAction(0, Action.COMBINE, playedCard = cardA, targetCard = cardB)


        val log = gameService.getLog()


        // letzte Aktion muss Combine sein
        assertTrue(log.last().contains("kombiniert"))

    }



    /**
     * Testet das Austeilen der Karten und den Aufbau des Spielfelds.
     */
    @Test
    fun dealCardAndConstructPlayfieldTest() {
        val rootService = RootService()
        val gameService = GameService(rootService)

        // startGame ruft intern constructPlayfield und dealCards auf
        gameService.startGame(listOf("Player1", "Player2"))
        val game = rootService.currentGame!!

        assertTrue(game.dumpStack.isEmpty())

        assertEquals(listOf(5, 4, 3, 2, 1), game.stairCase.map { it.size })
        assertEquals(15, game.stairCase.sumOf { it.size })

        assertEquals(5, game.player1.hand.size)
        assertEquals(5, game.player2.hand.size)

        assertEquals(27, game.drawStack.size)
    }

    /**
     * Testet das Beenden des Spiels.
     */
    @Test
    fun endGameTest(){
     val rootService = RootService()
     val gameService = GameService(rootService)

     rootService.currentGame = CardStaircaseGame(Player("Alice"),Player("Bob"))
     gameService.endGame()
     assertNotNull(rootService.currentGame)
    }

}