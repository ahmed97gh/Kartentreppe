package service

import org.junit.jupiter.api.Assertions.assertTrue
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * Diese Klasse testet die Funktionalität der [AbstractRefreshingService]-Klasse.
 */
class AbstractRefreshingServiceTest {

    /**
     * Dieses Refreshable wird in der [setUp]-Funktion initialisiert, daher ist es eine late-initialized Eigenschaft.
     */
    private lateinit var testRefreshable: Refreshable

    /**
     * Dieser abstractRefreshingService wird in der [setUp]-Funktion initialisiert,
     * daher ist es eine late-initialized Eigenschaft.
     */
    private lateinit var abstractRefreshingService: AbstractRefreshingService

    /**
     * Initialisiert den Service, um die Testumgebung einzurichten. Diese Funktion wird vor jedem Test ausgeführt.
     */
    @BeforeTest
    fun setUp() {
        testRefreshable = object : Refreshable {}
        abstractRefreshingService = object : AbstractRefreshingService() {}
        abstractRefreshingService.addRefreshable(testRefreshable)
    }

    /**
     * Testet, ob das Refreshable benachrichtigt wird und das richtige ist.
     */
    @Test
    fun testIfRefreshableIsNotified() {
        var refreshWasCalled = false
        var isTestRefreshable = false

        /**
         * Diese Funktion wird verwendet, um zu testen,
         * ob die Refresh-Methode auf dem Test-Refreshable aufgerufen wurde.
         */
        fun Refreshable.refreshForTesting() {
            refreshWasCalled = true
            isTestRefreshable = this === testRefreshable
        }

        abstractRefreshingService.onAllRefreshables { this.refreshForTesting() }

        assertTrue(refreshWasCalled, "The refresh method should have been called.")
        assertTrue(isTestRefreshable, "The refresh method should have been called on the test refreshable.")
    }
}
