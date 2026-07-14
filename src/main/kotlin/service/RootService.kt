package service
import entity.*


/**
 * Root service
 *
 * @constructor Create empty Root service
 */
class RootService {

    var currentGame: CardStaircaseGame? = null

    val gameService = GameService(this)
    val playerActionService= PlayerActionService(this)

    /**
     * [addRefreshable]
     *
     *
     * @param newRefreshable
     */
    fun addRefreshable(newRefreshable: Refreshable){
        gameService.addRefreshable(newRefreshable)
        playerActionService.addRefreshable(newRefreshable)
    }

    /**
     * [addRefreshables]
     *
     * @param refreshable
     */
    fun addRefreshables(vararg refreshable : Refreshable){
        refreshable.forEach { addRefreshable(it) }
    }




}