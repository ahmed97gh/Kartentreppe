# Kartentreppe

Ein strategisches Kartenspiel für zwei Spieler, gespielt mit einem klassischen 52er-Kartendeck. Ziel ist es, durch geschicktes Kombinieren, Abwerfen und gelegentliches Zerstören von Karten möglichst viele Punkte zu sammeln.

Das Projekt entstand im Rahmen des Softwarepraktikums (SoPra) der TU Dortmund und nutzt das **BoardGameWork (BGW)** Framework für die grafische Oberfläche.

## Spielidee

Zu Beginn wird aus dem Kartenstapel eine **Treppe** aufgebaut: fünf Reihen mit absteigender Kartenanzahl (5, 4, 3, 2, 1). Jeder Spieler erhält eine Starthand von fünf Karten. Reihum führt jeder Spieler eine Aktion aus:

- **Kombinieren:** Eine Handkarte mit einer offenen Treppenkarte gleicher Farbe oder gleichen Werts zusammenlegen. Beide Karten wandern in den eigenen Gewinnstapel.
- **Abwerfen:** Eine Handkarte auf den Ablagestapel legen und automatisch eine neue Karte nachziehen.
- **Zerstören:** Eine offene Treppenkarte aus dem Spiel entfernen — kostet 5 Punkte und ist nur als erste Aktion im Zug möglich, sofern der Spieler mindestens 5 Punkte besitzt.
- **Ziehen:** Eine Karte vom Nachziehstapel aufnehmen, wenn die Hand weniger als fünf Karten enthält.

Das Spiel endet, sobald die Treppe vollständig abgebaut ist oder sowohl Nachzieh- als auch Ablagestapel erschöpft sind. Die Punktzahl ergibt sich aus der Summe der Kartenwerte im Gewinnstapel, abzüglich Strafpunkten für zerstörte Karten.

| Kartenwert | 2–10 | Bube | Dame | König | Ass |
|---|---|---|---|---|---|
| Punkte | Zahlenwert | 10 | 15 | 20 | 1 |

## Technologie

- **Kotlin** (JVM 11)
- **[BoardGameWork (BGW)](https://tools.aqua.de/bgw/)** für Spiellogik-Anbindung und GUI (`bgw-gui`, `bgw-net-common`, `bgw-net-client`)
- **Gradle** (Kotlin DSL) als Build-System
- **JUnit 5** für Tests
- **Detekt** für statische Codeanalyse

## Projektstruktur

```
src/main/kotlin
├── entity/    # Datenmodell: Card, Player, CardStaircaseGame, PlayerAction, ...
├── service/   # Spiellogik: GameService (Initialisierung), PlayerActionService (Spielzüge)
└── gui/       # BGW-Szenen: MainMenu, Game, StartTurn, Result, Log

src/test/kotlin
├── entity/    # Tests für Datenmodell und Punkteberechnung
└── service/   # Tests für Spielaktionen (Draw, Discard, Combine, Destroy)
```

## Architektur

Die Anwendung folgt einer klaren Trennung zwischen Datenmodell (`entity`), Spiellogik (`service`) und Darstellung (`gui`):

- **`CardStaircaseGame`** ist der reine Datencontainer für den Spielzustand (Spieler, Treppe, Stapel, Historie) — enthält keine Spiellogik.
- **`GameService`** kümmert sich um Aufbau und Beendigung eines Spiels.
- **`PlayerActionService`** implementiert die vier Spielaktionen sowie die zugehörigen Regelprüfungen (`canCombine`, `canDiscard`, `canDestroy`).
- Über `AbstractRefreshingService` und das `Refreshable`-Interface wird die GUI nach jeder Aktion automatisch aktualisiert (Observer-Pattern, wie im BGW-Framework vorgesehen).

## Bauen & Ausführen

```bash
./gradlew build       # Projekt bauen
./gradlew run          # Anwendung starten
./gradlew test          # Tests ausführen
./gradlew detekt        # Statische Codeanalyse
```

## Autor

Ahmed — TU Dortmund, SoPra Einzelprojekt
