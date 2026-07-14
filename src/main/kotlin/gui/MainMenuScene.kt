package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.TextField

import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

/**
 * [gui.MainMenuScene] Repräsentiert das Hauptmenü des Spiels.
 * Ermöglicht die Eingabe der Spielernamen und den Start eines neuen Spiels.
 */
class MainMenuScene(
    private val rootService: RootService
): MenuScene(1920,1080, background = ImageVisual(path = "MainMenu.png")), Refreshable{



    private val p1Input: TextField = TextField(
        width = 371, height = 98,
        posX = 804, posY = 325,
        font = Font(25, family = "Josefin Sans"),
        text = "Player 1"

    ).apply {
        visual = ColorVisual.TRANSPARENT

        onKeyPressed = {
            startButton.isDisabled = this.text.isBlank() || p2Input.text.isBlank()
        }

    }
    private val p2Input: TextField = TextField(
        width = 371, height = 98,
        posX = 804, posY = 495,
        font = Font(25, family = "Josefin Sans"),
        text = "Player 2"
    ).apply {
        visual = ColorVisual.TRANSPARENT
        onKeyPressed = {
            startButton.isDisabled = p1Input.text.isBlank() || this.text.isBlank()
        }
    }



    private val startButton = Button(
        width = 371, height = 98,
        posX = 804, posY = 802,

    ).apply {
        visual = ColorVisual.TRANSPARENT
        onMouseClicked = {
            rootService.gameService.startGame(
                listOf(p1Input.text.trim(), p2Input.text.trim()))

        }
    }
    init {
        opacity = 1.0
        addComponents(
            p1Input,
             p2Input,
            startButton
        )
    }


}

