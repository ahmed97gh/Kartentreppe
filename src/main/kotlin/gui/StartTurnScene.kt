package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.core.Alignment

/**
 * Zwischenszene([gui.StartTurnScene]), die vor jedem Zug angezeigt wird (Hotseat-Modus).
 * Verhindert, dass der nächste Spieler die Karten des vorherigen Spielers sieht, bevor er bereit ist.
 */

class StartTurnScene(
    private val rootService: RootService
) : MenuScene(1920, 1080, background = ColorVisual(255, 255, 255, 200)), Refreshable {

    private val infoLabel = Label(
        width = 800, height = 100, posX = 560, posY = 400,
        text = "Next Player's Turn",
        font = Font(size = 40, family = "Josefin Sans"),
        alignment = Alignment.CENTER
    )

    private val startButton = Button(
        width = 300, height = 80, posX = 810, posY = 600,
        text = "Start Turn",
        font = Font(size = 25, family = "Josefin Sans"),
        visual = ColorVisual(139, 69, 19)
    ).apply {
        onMouseClicked = { onStartTurnClick() }
    }

    var onStartTurnClick: () -> Unit = {}

    init {
        addComponents(infoLabel, startButton)
        opacity = 0.9
    }
    
    override fun refreshAfterTurnStart() {
        val game = rootService.currentGame
        if (game != null) {
            val player = if (game.currentPlayer == 0) game.player1 else game.player2
            infoLabel.text = "${player.name}'s Turn"
        }
    }
}