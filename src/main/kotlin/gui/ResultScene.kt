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
 * Szene zur Anzeige des Spielergebnisses nach Spielende.
 * Zeigt den Gewinner, die Punkte und die gesammelten Karten an und bietet Optionen zum Neustart oder Beenden.
 */

class ResultScene(
    private val rootService: RootService
) : MenuScene(1920, 1080, background = ColorVisual(255, 255, 255, 200)), Refreshable {
    private val p1CardViews = mutableListOf<Label>()
    private val p2CardViews = mutableListOf<Label>()

    private val resultLabel = Label(
        width = 800, height = 100, posX = 560, posY = 100,
        text = "Game Over",
        font = Font(size = 50, family = "Josefin Sans"),
        alignment = Alignment.CENTER
    )

    private val p1ScoreLabel = Label(
        width = 400, height = 50, posX = 300, posY = 200,
        text = "",
        font = Font(size = 30, family = "Josefin Sans"),
        alignment = Alignment.CENTER
    )

    private val p2ScoreLabel = Label(
        width = 400, height = 50, posX = 1220, posY = 200,
        text = "",
        font = Font(size = 30, family = "Josefin Sans"),
        alignment = Alignment.CENTER
    )

    private val logButton = Button(
        width = 300, height = 80, posX = 810, posY = 550,
        text = "Show Log",
        font = Font(size = 25, family = "Josefin Sans"),
        visual = ColorVisual(139, 69, 19)
    ).apply {
        onMouseClicked = { onLogClick() }
    }

    private val restartButton = Button(
        width = 300, height = 80, posX = 810, posY = 650,
        text = "Restart",
        font = Font(size = 25, family = "Josefin Sans"),
        visual = ColorVisual(139, 69, 19)
    ).apply {
        onMouseClicked = { onRestartClick() }
    }

    private val exitButton = Button(
        width = 300, height = 80, posX = 810, posY = 750,
        text = "Quit",
        font = Font(size = 25, family = "Josefin Sans"),
        visual = ColorVisual(139, 69, 19)
    ).apply {
        onMouseClicked = { System.exit(0) }
    }

    var onLogClick: () -> Unit = {}
    var onRestartClick: () -> Unit = {}

    init {
        addComponents(resultLabel, p1ScoreLabel, p2ScoreLabel, logButton, restartButton, exitButton)
        opacity = 0.9
    }

    override fun refreshAfterGameEnd() {
        val game = rootService.currentGame
        if (game != null) {
            val p1 = game.player1
            val p2 = game.player2
            val p1Score = game.getPlayerPoints(p1)
            val p2Score = game.getPlayerPoints(p2)

            val winner = when {
                p1Score > p2Score -> "${p1.name} wins!"
                p2Score > p1Score -> "${p2.name} wins!"
                else -> "It's a Draw!"
            }

            resultLabel.text = winner
            p1ScoreLabel.text = "${p1.name}: $p1Score"
            p2ScoreLabel.text = "${p2.name}: $p2Score"

            // Clear old cards
            p1CardViews.forEach { removeComponents(it) }
            p1CardViews.clear()
            p2CardViews.forEach { removeComponents(it) }
            p2CardViews.clear()

            // Display P1 Cards
            game.player1.gainedStack.forEachIndexed { i, card ->
                val pairIndex = i / 2
                val cardInPairIndex = i % 2
                val view = Label(
                    posX = 300 + cardInPairIndex * 70,
                    posY = 300 + pairIndex * 100,
                    width = 60, height = 90,
                    visual = CardImageLoader().frontImageFor(card.suit, card.value)
                )
                p1CardViews.add(view)
                addComponents(view)
            }

            // Display P2 Cards
            game.player2.gainedStack.forEachIndexed { i, card ->
                val pairIndex = i / 2
                val cardInPairIndex = i % 2
                val view = Label(
                    posX = 1220 + cardInPairIndex * 70,
                    posY = 300 + pairIndex * 100,
                    width = 60, height = 90,
                    visual = CardImageLoader().frontImageFor(card.suit, card.value)
                )
                p2CardViews.add(view)
                addComponents(view)
            }
        }
    }
}