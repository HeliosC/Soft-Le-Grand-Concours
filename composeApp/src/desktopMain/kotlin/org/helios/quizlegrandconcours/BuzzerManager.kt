package org.helios.quizlegrandconcours

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import okhttp3.WebSocket
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.util.Buzzer
import org.helios.quizlegrandconcours.util.NewBuzzData
import org.helios.quizlegrandconcours.util.RemoveAllBuzzData
import org.helios.quizlegrandconcours.util.RemoveBuzzData
import org.helios.quizlegrandconcours.viewmodel.feature.IBuzzerRound
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.set
import kotlin.math.min

class BuzzerManager(
    val getPlayerData: () -> Map<Int, PlayerInfoAPI>,
    val getCurrentInterface: () -> IBuzzerRound?,
    val hasBuzzersRemaining: (Int) -> Boolean,
    val updateCurrentBuzzerState: (id: Int, buzzCount: Int) -> Unit,
    val updatePreviousBuzzerState: (previousBuzz:  List<Int>) -> Unit,
    val onNewBuzz: (playerId: Int) -> Unit,
    val onRemoveBuzz: (playerId: Int) -> Unit,
    val onRemoveAllBuzz: () -> Unit
) {
    //val playerBuzzerWebsiteId = mutableStateMapOf<String, String>() //Playername in app, Id from buzzer site
    //val playerBuzzerOrder = mutableStateListOf<Int>()
    //var playerBuzzerCurrentPosition by mutableStateOf(0)

    init {
        initWS()
    }

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    val playerBuzzerCurrentID: Int?
        get() = state.value.playerBuzzerOrder.getOrNull(state.value.playerBuzzerCurrentPosition)

    private var buzzerWS: WebSocket? = null

    fun initWS() {
        buzzerWS?.cancel()

        buzzerWS = Buzzer.initWebSocket { buzzEvent ->
            when (buzzEvent) {
                is NewBuzzData -> {
                    //playerBuzzerId[buzzEvent.user] = buzzEvent.name
                    buzzEvent.user?.let {
                        _state.update { state -> state.copy(
                            playerBuzzerWebsiteId = state.playerBuzzerWebsiteId.toMutableMap().also { it[buzzEvent.name] = buzzEvent.user }
                        ) }
                        //playerBuzzerWebsiteId[buzzEvent.name] = buzzEvent.user
                    }


                    val player = buzzEvent.name
                    val id = getPlayerData().entries.firstOrNull { it.value.nickname.equals(player, ignoreCase = true) }?.key

                    if (id == null) return@initWebSocket


                    if(hasBuzzersRemaining(id)) {
                        _state.update { state -> state.copy(
                            playerBuzzerOrder = state.playerBuzzerOrder.toMutableList().also { it.add(id) }
                        ) }
                    }

                    updateStates()
                    onNewBuzz(id)

                    /*if (desksState[id].hasBuzzersRemaining(roundState.roundData.legacyState, tieBreakData.value, id)) {
                        playerBuzzerOrder.add(id)
                    }*/
                }

                RemoveAllBuzzData -> {
                    clearBuzzStatesByAdmin()
                    onRemoveAllBuzz()
                }

                is RemoveBuzzData -> {
                    //val player = playerBuzzerId.getOrDefault(buzzEvent.user, "")
                    val player = state.value.playerBuzzerWebsiteId.entries.find { it.value == buzzEvent.user }?.key
                    val id = getPlayerData().entries.indexOfFirst { it.value.nickname.equals(player, ignoreCase = true) }
                    if (id != -1) {
                        updateStates()
                        onRemoveBuzz(id)
                        //desksState[id] = DeskState.IDLE
                    }
                }
            }
        }
    }

    private fun clearBuzzersByAdmin() {
        _state.update { state -> state.copy(
            playerBuzzerOrder = state.playerBuzzerOrder.toMutableList().also { it.removeAll(state.playerBuzzerOrder) },
            playerBuzzerCurrentPosition = 0

        ) }
        clearBuzzStatesByAdmin()
    }

    private fun clearBuzzStatesByAdmin() {
        getCurrentInterface()?.onClearBuzzers()

        /*roundState.updateDeskState { desksState ->
            desksState.toMutableMap().also { it.forEach { (id, state) ->
                if (state.isInABuzzingOrientedState()) {
                    it[id] = DeskState.IDLE //TODO - ok ??
                }
            }}
        }*/
    }

    private fun updateStates() {
        playerBuzzerCurrentID?.let { id ->
            val buzzCount = state.value.playerBuzzerOrder.subList(0, state.value.playerBuzzerCurrentPosition + 1).count { it == id }
            updateCurrentBuzzerState(id, buzzCount)
        }

        if (state.value.playerBuzzerCurrentPosition >= 0) {
            val previousBuzz = state.value.playerBuzzerOrder
                .subList(0, min(state.value.playerBuzzerCurrentPosition, state.value.playerBuzzerOrder.size))
                .filter { it != playerBuzzerCurrentID } //player is not currently buzzing

            updatePreviousBuzzerState(previousBuzz)
        }
    }

    /*fun updateCurrentBuzzerState(id: Int, buzzCount: Int) {

    }

    fun updatePreviousBuzzerState(previousBuzz: List<Int>) {

    }*/


    fun nextBuzzer() {
        getCurrentInterface()?.onNextBuzzer()
        /*if (roundState.roundData.legacyState == RoundGameState.FINAL && playerBuzzerOrder.count { it == getPlayerBuzzerCurrentID() } < FinalConst.MAX_BUZZER_PER_PLAYER) {
            //val playerBuzzId = playerBuzzerId.entries.find { it.value == players[playerBuzzerCurrent].nickname }?.key


            /*val playerNickname = playersData[getPlayerBuzzerCurrentID() ?: -1]?.nickname
            val playerBuzzId = playerBuzzerWebsiteId.firstNotNullOfOrNull { (name, wsID) -> wsID.takeIf { name.equals(playerNickname,true) } }
            buzzerWS?.send("42[\"deletebuzz\",{\"id\":\"$playerBuzzId\",\"room\":\"heliosquiz\"}]")*/
            this.clearCurrentBuzzer()


            //buzzerWS.send("42[\"remove_buzz\",{\"user\":\"$playerBuzzId\"}]")
            //clearBuzzerByAdmin(playerBuzzerCurrent)
        }*/


        //clearBuzzStatesByAdmin() TODO: c'est ok de remove ??
        //playerBuzzerCurrentPosition++
        _state.update { it.copy(
            playerBuzzerCurrentPosition = it.playerBuzzerCurrentPosition + 1
        ) }
        updateStates()
    }

    fun previousBuzzer() {
        clearBuzzStatesByAdmin()
        if (state.value.playerBuzzerCurrentPosition > 0) {
            _state.update { it.copy(
                playerBuzzerCurrentPosition = it.playerBuzzerCurrentPosition - 1
            ) }
        }
        updateStates()
    }

    fun clearCurrentBuzzer() {
        val playerNickname = getPlayerData()[playerBuzzerCurrentID ?: -1]?.nickname
        val playerBuzzId = state.value.playerBuzzerWebsiteId.firstNotNullOfOrNull { (name, wsID) -> wsID.takeIf { name.equals(playerNickname,true) } }

        buzzerWS?.send("42[\"deletebuzz\",{\"id\":\"$playerBuzzId\",\"room\":\"heliosquiz\"}]")
    }

    fun clearBuzzers() {
        buzzerWS?.send("42[\"allcleared\",{\"room\":\"heliosquiz\"}]")
        clearBuzzersByAdmin()
    }

    fun resetWS() {
        initWS()
    }

    data class State(
        val playerBuzzerWebsiteId: Map<String, String> = mapOf(), //Playername in app, Id from buzzer site
        val playerBuzzerOrder: List<Int> = listOf(),
        var playerBuzzerCurrentPosition: Int = 0
    )
}
