package service

import org.junit.jupiter.api.assertDoesNotThrow
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * Eine einfache Testklasse, um einen grundlegenden Unit-Test zu demonstrieren.
 */
class ExampleTest {

    /**
     * Dieser Service wird in der [setUp]-Funktion initialisiert, daher ist es eine late-initialized Eigenschaft.
     */
    private lateinit var rootService: RootService

    /**
     * Initialisiert den Service, um die Testumgebung einzurichten. Diese Funktion wird vor jedem Test ausgeführt.
     */
    @BeforeTest
    fun setUp() {
        rootService = RootService()
    }

    /**
     * Ein einfacher Test, um zu prüfen, ob der [RootService] initialisiert ist.
     */
    @Test
    fun testIfSetUpWorked() {
        assertDoesNotThrow("The root service should be initialized.") { rootService }
    }
}