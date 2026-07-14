package gui

import tools.aqua.bgw.core.Color
import tools.aqua.bgw.util.Font
import service.Refreshable
import service.RootService
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.core.Alignment


/**
 * Die Hauptszene ([gui.GameScene]) des Spiels, die das Spielfeld, die Karten und die Interaktionselemente anzeigt.
 * Sie implementiert [Refreshable], um auf Änderungen im Spielzustand zu reagieren.
 */

class GameScene(
    private val rootService: RootService
) : BoardGameScene(1920, 1080, background = ImageVisual("10081437.png")), Refreshable {

    private val stack = mutableListOf<CardView>()
    private val currentHand = mutableListOf<CardView>()
    private val otherHand = mutableListOf<CardView>()
    private val dumpStack = mutableListOf<CardView>()
    private val p1GainedStackView = mutableListOf<CardView>()
    private val p2GainedStackView = mutableListOf<CardView>()

    // Visual representation of the staircase (5 rows)
    private val stairsViews = MutableList(5) { mutableListOf<CardView>() }

    private var handSelectedCard: CardView? = null
    private var handSelectedCardIndex: Int? = null

    private var stairsSelectedCard: CardView? = null
    private var stairsSelectedRow: Int? = null

    // Labels for scores
    private val p1Label = Label(
        width = 300, height = 50, posX = 50, posY = 880,
        text = "Player 1: 0", font = Font(30, color = Color.WHITE, family = "Josefin Sans")
    )

    private val p2Label = Label(
        width = 300, height = 50, posX = 50, posY = 50,
        text = "Player 2: 0", font = Font(30, color = Color.WHITE, family = "Josefin Sans")
    )

    /**
     * Button zum Abwerfen einer Handkarte.
     * Ist nur aktiv, wenn der Spieler am Zug ist und eine Karte ausgewählt hat.
     */
    private val discardButton = Button(
        text = "Discard",
        width = 214, height = 71, posX = 1681, posY = 880,
        font = Font(25, color = Color.BLACK, family = "Josefin Sans"),
        visual = ColorVisual.TRANSPARENT,
        alignment = Alignment.CENTER
    ).apply {
        isDisabled = true
        onMouseClicked = {
            val selectedIndex = handSelectedCardIndex
            if (handSelectedCard != null && selectedIndex != null) {
                val game = rootService.currentGame
                if (game != null) {
                    val card = (if (game.currentPlayer == 0) game.player1.hand else game.player2.hand)[selectedIndex]
                    rootService.playerActionService.discardCard(card)
                }
            }
        }
    }

    /**
     * Button zum Ziehen einer Karte vom Nachziehstapel.
     * Ist nur aktiv, wenn der Spieler weniger als 5 Karten auf der Hand hat.
     */
    private val drawButton = Button(
        text = "Draw",
        width = 214, height = 71, posX = 1432, posY = 880,
        font = Font(25, color = Color.BLACK, family = "Josefin Sans"),
        visual = ColorVisual.TRANSPARENT,
        alignment = Alignment.CENTER
    ).apply {
        isDisabled = true
        onMouseClicked = {
            rootService.playerActionService.drawCard()
        }
    }

    /**
     * Button zum Zerstören einer Karte in der Treppe.
     * Erfordert mindestens 5 Punkte und eine ausgewählte Treppenkarte.
     */
    private val destroyButton = Button(
        text = "Destroy",
        width = 214, height = 71, posX = 1432, posY = 980,
        font = Font(25, color = Color.BLACK, family = "Josefin Sans"),
        visual = ColorVisual.TRANSPARENT,
        alignment = Alignment.CENTER
    ).apply {
        isDisabled = true
        onMouseClicked = {
            val selectedRow = stairsSelectedRow
            if (stairsSelectedCard != null && selectedRow != null) {
                val game = rootService.currentGame
                if (game != null) {
                    val row = game.stairCase[selectedRow]
                    val card = row.getOrNull(0)
                    if (card != null) {
                        rootService.playerActionService.destroyCard(card)
                    }
                }
            }
        }
    }
    /**
     * Button zum Kombinieren einer Handkarte mit einer Treppenkarte.
     * Erfordert die Auswahl einer Handkarte und einer passenden Treppenkarte.
     */
    private val combineButton = Button(
        text = "Combine",
        width = 214, height = 71, posX = 1681, posY = 980,
        font = Font(25, color = Color.BLACK, family = "Josefin Sans"),
        visual = ColorVisual.TRANSPARENT,
        alignment = Alignment.CENTER
    ).apply {
        isDisabled = true
        onMouseClicked = {
            val selectedRow = stairsSelectedRow
            val selectedHandIndex = handSelectedCardIndex
            if (combineCheck(selectedRow, selectedHandIndex)) {
                val game = rootService.currentGame
                if (game != null && selectedRow != null && selectedHandIndex != null) {
                    val stairCard = game.stairCase[selectedRow].getOrNull(0)
                    val handCard = (if (game.currentPlayer == 0)
                        game.player1.hand else game.player2.hand)[selectedHandIndex]

                    if (stairCard != null) {
                        rootService.playerActionService.combineCard(stairCard, handCard)
                    }
                }
            }
        }
    }



    private val logLabel1 = Label(
        width = 800, height = 50, posX = 1250, posY = 50,
        text = "", font = Font(20, color = Color.WHITE, family = "Josefin Sans"),
        alignment = Alignment.CENTER_LEFT
    )
    private val logLabel2 = Label(
        width = 800, height = 50, posX = 1250, posY = 100,
        text = "", font = Font(20, color = Color.WHITE, family = "Josefin Sans"),
        alignment = Alignment.CENTER_LEFT
    )
    private val logLabel3 = Label(
        width = 800, height = 50, posX = 1250, posY = 150,
        text = "", font = Font(20, color = Color.WHITE, family = "Josefin Sans"),
        alignment = Alignment.CENTER_LEFT
    )


    init {
        addComponents(discardButton,
            destroyButton,
            drawButton,
            combineButton,
            logLabel1,
            logLabel2,
            logLabel3,
            p1Label,
            p2Label)
    }

    /**
     * Aktualisiert die gesamte Szene nach Spielstart.
     * Setzt alle Ansichten zurück und zeigt den initialen Spielzustand.
     */
    override fun refreshAfterGameStart() {
        updateScore()
        updateLog()
        updateStackView()
        updateStaircaseView()
        updateHandView()
        updateDumpView()
        updateGainedStackView()
        updateButtons()    }

    /**
     * Aktualisiert die Ansicht nach dem Ziehen einer Karte.
     * Aktualisiert Stapel, Handkarten und Log.
     */
    override fun refreshAfterDraw() {
        updateStackView()
        updateDumpView()
        updateHandView()
        updateLog()
        updateButtons()
    }

    /**
     * Aktualisiert die Ansicht nach einer Kombination.
     * Aktualisiert Treppe, Hand, gewonnenen Stapel, Punkte und Log.
     */
    override fun refreshAfterCombine() {
        updateStaircaseView()
        updateHandView()
        updateGainedStackView()
        updateScore()
        updateLog()
        updateButtons()
    }

    /**
     * Aktualisiert die Ansicht nach dem Zerstören einer Karte.
     * Aktualisiert Treppe, Ablagestapel und Log.
     */
    override fun refreshAfterDestroy() {
        updateStaircaseView()
        updateDumpView()
        updateLog()
        updateButtons()
    }

    /**
     * Aktualisiert die Ansicht nach dem Abwerfen einer Karte.
     * Aktualisiert Hand, Ablagestapel und Log.
     */
    override fun refreshAfterDiscard() {
        updateHandView()
        updateDumpView()
        updateLog()
        updateButtons()
    }

    /**
     * Aktualisiert die Ansicht zu Beginn eines neuen Zuges.
     * Aktualisiert Handkarten, Punkte und Buttons.
     */
    override fun refreshAfterTurnStart() {
        updateHandView()
        updateScore()
        updateLog()
        updateButtons()
    }

    /**
     * Aktualisiert die Ansicht am Ende eines Zuges.
     * Deaktiviert hauptsächlich die Interaktionselemente.
     */
    override fun refreshAfterTurnEnd() {
        updateButtons()
    }


    /**
     * Aktualisiert die Punkteanzeige für beide Spieler.
     */
    private fun updateScore() {
        val game = rootService.currentGame ?: return
        p1Label.text = "${game.player1.name}: ${game.getPlayerPoints(game.player1)}"
        p2Label.text = "${game.player2.name}: ${game.getPlayerPoints(game.player2)}"
    }

    /**
     * Aktualisiert die Log-Anzeige mit den letzten 3 Aktionen.
     */
    private fun updateLog() {
        val logs = rootService.gameService.getLog()
        val recentLogs = logs.takeLast(3)

        logLabel1.text = recentLogs.getOrNull(0) ?: ""
        logLabel2.text = recentLogs.getOrNull(1) ?: ""
        logLabel3.text = recentLogs.getOrNull(2) ?: ""
    }

    /**
     * Aktualisiert die Darstellung des Nachziehstapels.
     */
    private fun updateStackView() {
        stack.forEach { removeComponents(it) }
        stack.clear()

        val game = rootService.currentGame!!

        game.drawStack.forEachIndexed { i, card ->
            val view = CardView(
                posX = 1650, posY = 450 - i * 2, // Nach rechts verschoben
                front = CardImageLoader().frontImageFor(card.suit, card.value),
                back = CardImageLoader().backImage
            ).apply {
                resize(130, 195)
                showBack()
            }
            stack.add(view)
            addComponents(view)
        }
    }

    /**
     * Aktualisiert die Darstellung der Kartentreppe.
     * Zeichnet alle 5 Reihen der Treppe neu.
     */
    private fun updateStaircaseView() {
        stairsViews.forEach { list ->
            list.forEach { removeComponents(it) }
            list.clear()
        }

        val game = rootService.currentGame!!
        // Koordinaten für die 5 Stapel (Indizes 0..4 entsprechen Reihen 4..0 aufgrund der Logik unten)
        // 5 Spalten. Abstand 150px. Zentriert.
        val stairCoords = listOf(
            Pair(595, 550), // Reihe 4 (5 Karten) - Ganz links
            Pair(745, 550), // Reihe 3 (4 Karten)
            Pair(895, 550), // Reihe 2 (3 Karten)
            Pair(1045, 550), // Reihe 1 (2 Karten)
            Pair(1195, 550)  // Reihe 0 (1 Karte) - Ganz rechts
        )

        game.stairCase.forEachIndexed { rowIndex, rowCards ->
            val coords = stairCoords.getOrElse(4 - rowIndex) { Pair(0, 0) }



            for (i in rowCards.indices.reversed()) {
                val card = rowCards[i]
                val view = CardView(
                    posX = coords.first,
                    posY = coords.second - i * 40, // Vertikaler Versatz
                    front = CardImageLoader().frontImageFor(card.suit, card.value),
                    back = CardImageLoader().backImage
                ).apply {
                    resize(130, 195)
                }

                if (i == 0) {
                    view.showFront()
                    view.onMouseClicked = {
                        handleStairCardClick(view, rowIndex)
                    }
                } else {
                    view.showBack()
                }

                stairsViews[rowIndex].add(view)
                addComponents(view)
            }
        }
    }

    /**
     * Aktualisiert die Darstellung der Handkarten beider Spieler.
     * Zeigt die Karten des aktuellen Spielers offen und die des Gegners verdeckt an.
     */
    private fun updateHandView() {
        currentHand.forEach { removeComponents(it) }
        currentHand.clear()
        otherHand.forEach { removeComponents(it) }
        otherHand.clear()

        val game = rootService.currentGame!!
        val currentPlayerHand = if (game.currentPlayer == 0) game.player1.hand else game.player2.hand
        val otherPlayerHand = if (game.currentPlayer == 0) game.player2.hand else game.player1.hand

        currentPlayerHand.forEachIndexed { i, card ->
            val view = CardView(
                posX = 695 + i * 100, posY = 835, // Zentriert, Abstand 100
                front = CardImageLoader().frontImageFor(card.suit, card.value),
                back = CardImageLoader().backImage
            ).apply {
                resize(130, 195)
                showFront()
                onMouseClicked = {
                    handleHandCardClick(this, i)
                }
            }
            currentHand.add(view)
            addComponents(view)
        }

        otherPlayerHand.forEachIndexed { i, card ->
            val view = CardView(
                posX = 695 + i * 100, posY = 6,
                front = CardImageLoader().frontImageFor(card.suit, card.value),
                back = CardImageLoader().backImage
            ).apply {
                resize(130, 195)
                showBack()
            }
            otherHand.add(view)
            addComponents(view)
        }
    }

    /**
     * Aktualisiert die Darstellung des Ablagestapels.
     */
    private fun updateDumpView() {
        dumpStack.forEach { removeComponents(it) }
        dumpStack.clear()
        val game = rootService.currentGame!!

        game.dumpStack.forEach { card ->
            val view = CardView(
                posX = 1450, posY = 450, // Nach rechts verschoben
                front = CardImageLoader().frontImageFor(card.suit, card.value),
                back = CardImageLoader().backImage
            ).apply {
                resize(130, 195)
                showFront()
            }
            dumpStack.add(view)
            addComponents(view)
        }
    }

    /**
     * Aktualisiert die Darstellung der gewonnenen Kartenstapel beider Spieler.
     */
    private fun updateGainedStackView() {
        p1GainedStackView.forEach { removeComponents(it) }
        p1GainedStackView.clear()
        p2GainedStackView.forEach { removeComponents(it) }
        p2GainedStackView.clear()

        val game = rootService.currentGame!!

        game.player1.gainedStack.forEachIndexed { i, card ->
            val view = CardView(
                posX = 450, posY = 835 - i * 1, // Unten Links
                front = CardImageLoader().frontImageFor(card.suit, card.value),
                back = CardImageLoader().backImage
            ).apply {
                resize(130, 195)
                showBack()
            }
            p1GainedStackView.add(view)
            addComponents(view)
        }

        game.player2.gainedStack.forEachIndexed { i, card ->
            val view = CardView(
                posX = 450, posY = 20 + i * 1, // Oben Links
                front = CardImageLoader().frontImageFor(card.suit, card.value),
                back = CardImageLoader().backImage
            ).apply {
                resize(130, 195)
                showBack()
            }
            p2GainedStackView.add(view)
            addComponents(view)
        }
    }

    /**
     * Behandelt Klicks auf Handkarten.
     * Wählt die angeklickte Karte aus oder hebt die Auswahl auf.
     */
    private fun handleHandCardClick(view: CardView, index: Int) {
        if (view.scale == 1.3) {
            view.scale = 1.0
            handSelectedCard = null
            handSelectedCardIndex = null
        } else {
            currentHand.forEach { it.scale = 1.0 }
            view.scale = 1.3
            handSelectedCard = view
            handSelectedCardIndex = index
        }
        updateButtons()
    }

    /**
     * Behandelt Klicks auf Karten in der Treppe.
     * Wählt die angeklickte Karte aus oder hebt die Auswahl auf.
     */
    private fun handleStairCardClick(view: CardView, rowIndex: Int) {
        if (view.scale == 1.3) {
            view.scale = 1.0
            stairsSelectedCard = null
            stairsSelectedRow = null
        } else {
            stairsViews.forEach { row -> row.forEach { it.scale = 1.0 } }
            view.scale = 1.3
            stairsSelectedCard = view
            stairsSelectedRow = rowIndex
        }
        updateButtons()
    }

    /**
     * Aktualisiert den Aktivierungszustand der Buttons basierend auf dem aktuellen Spielzustand
     * und den getroffenen Auswahlen.
     */
    private fun updateButtons() {
        val game = rootService.currentGame ?: return
        val player = if (game.currentPlayer == 0) game.player1 else game.player2
        val handSize = player.hand.size

        val isTurnStart = handSize >= 5

        drawButton.isDisabled = isTurnStart

        combineButton.isDisabled = !isTurnStart || handSelectedCard == null || stairsSelectedCard == null
        discardButton.isDisabled = !isTurnStart || handSelectedCard == null

        val canDestroy = game.getPlayerPoints(player) >= 5
        destroyButton.isDisabled = !isTurnStart || stairsSelectedCard == null || !canDestroy
    }

    private fun combineCheck(selectedRow: Int?, selectedHandIndex: Int?): Boolean =
        stairsSelectedCard != null && handSelectedCard != null &&
                selectedRow != null && selectedHandIndex != null

}
