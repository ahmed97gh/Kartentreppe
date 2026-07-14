package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.ListView
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.util.Font

/**
 * Szene([gui.LogScene]) zur Anzeige des Spielprotokolls.
 * Zeigt eine Liste der vergangenen Aktionen an und ermöglicht die Rückkehr zum vorherigen Bildschirm.
 */

class LogScene(
    private val rootService: RootService
) : MenuScene(1920, 1080, background = ColorVisual(255, 255, 255, 200)), Refreshable {

    private val logList = ListView<String>(
        posX = 560, posY = 200,
        width = 800, height = 600,
        font = Font(size = 20, family = "Josefin Sans")
    )

    private val backButton = Button(
        width = 200, height = 50, posX = 860, posY = 850,
        text = "Back",
        font = Font(size = 20, family = "Josefin Sans"),
        visual = ColorVisual(139, 69, 19)
    ).apply {
        onMouseClicked = { onBackClick() }
    }

    var onBackClick: () -> Unit = {}

    init {
        addComponents(logList, backButton)
        opacity = 0.9
    }

    override fun refreshAfterGameEnd() {
        // Populate log when scene is shown (usually at end)
        val logs = rootService.gameService.getLog()
        logList.items.clear()
        logList.items.addAll(logs)
    }
}