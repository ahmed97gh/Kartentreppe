package gui

import tools.aqua.bgw.core.BoardGameApplication
import service.*


/**
 * Repräsentiert die Hauptanwendung für das Kartentreppe-Spiel.
 * Die Anwendung initialisiert den [RootService] und verwaltet die verschiedenen Szenen.
 */

class StaircaseGameApplication : BoardGameApplication("Stair Case Game"), Refreshable {

    /**
     * Die RootService-Instanz. Wird verwendet, um Service-Methoden aufzurufen und auf die Entitätsschicht zuzugreifen.
     */

    private val rootService = RootService()
    private val gameScene = GameScene(rootService)
    private val mainMenuScene = MainMenuScene(rootService)
    private val startTurnScene = StartTurnScene(rootService)
    private val resultScene = ResultScene(rootService)
    private val logScene = LogScene(rootService)



    init{
      rootService.addRefreshables(this,
          gameScene,
          mainMenuScene,
          startTurnScene,
          resultScene,
          logScene
      )


        logScene.onBackClick = {
            this.showMenuScene(resultScene)
        }
        
        startTurnScene.onStartTurnClick = {
            this.hideMenuScene()
        }

        resultScene.onLogClick = {
            this.showMenuScene(logScene)
        }

        resultScene.onRestartClick = {
            this.hideMenuScene()
            // Restart game with same players
            val p1Name = rootService.currentGame?.player1?.name ?: "Player 1"
            val p2Name = rootService.currentGame?.player2?.name ?: "Player 2"
            rootService.gameService.startGame(listOf(p1Name, p2Name))
        }

        this.showGameScene(gameScene)
        this.showMenuScene(mainMenuScene,0)

    }
    override fun refreshAfterGameStart(){
        this.hideMenuScene()
        this.showGameScene(gameScene)

    }
   override  fun refreshAfterTurnStart(){
        this.showMenuScene(startTurnScene)
    }

    override fun refreshAfterGameEnd() {
        this.showMenuScene(resultScene)
    }


}
