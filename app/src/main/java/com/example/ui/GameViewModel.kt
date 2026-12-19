package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.audio.BgmManager
import com.example.audio.SoundManager
import com.example.game.BakeStage
import com.example.game.CharacterType
import com.example.game.FrostingColor
import com.example.game.GameEngine
import com.example.game.LevelData
import com.example.game.OrderDef
import com.example.game.ToppingType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

sealed interface ScreenRoute {
    data object StorefrontOrder : ScreenRoute
    data object FactoryPlay : ScreenRoute
    data object StorefrontDelivery : ScreenRoute
}

data class GameUiState(
    val route: ScreenRoute = ScreenRoute.StorefrontOrder,
    val orderIndex: Int = 0,
    val currentOrder: OrderDef = LevelData.CustomerOrders.first(),
    val selectedCharacter: CharacterType = LevelData.CustomerOrders.first().character,
    val deliveredFrosting: FrostingColor = LevelData.CustomerOrders.first().frosting,
    val deliveredToppings: List<ToppingType> = listOf(LevelData.CustomerOrders.first().topping),
    val deliveredBakeStage: BakeStage = BakeStage.GOLDEN_BAKED,
    val currentLevelIndex: Int = LevelData.CustomerOrders.first().levelIndex,
    val starsCollected: Int = 0,
    val totalStars: Int = 3,
    val isMuted: Boolean = false
)

class GameViewModel : ViewModel() {
    val soundManager = SoundManager()
    val bgmManager = BgmManager()
    val engine = GameEngine(soundManager)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        engine.onStarsChangedCallback = { collected, total ->
            _uiState.update { it.copy(starsCollected = collected, totalStars = total) }
        }
        engine.onFactoryFinishedCallback = { collected, total, frosting, toppings, bakeStage ->
            _uiState.update {
                it.copy(
                    route = ScreenRoute.StorefrontDelivery,
                    starsCollected = collected,
                    totalStars = total,
                    deliveredFrosting = frosting,
                    deliveredToppings = if (toppings.isNotEmpty()) toppings else listOf(it.currentOrder.topping),
                    deliveredBakeStage = bakeStage
                )
            }
        }
    }

    fun selectCharacter(character: CharacterType) {
        soundManager.playUiTap()
        _uiState.update { it.copy(selectedCharacter = character) }
    }

    fun selectLevel(levelIndex: Int) {
        soundManager.playUiTap()
        val safeIdx = levelIndex.coerceIn(0, LevelData.Levels.lastIndex)
        _uiState.update { it.copy(currentLevelIndex = safeIdx) }
    }

    fun enterFactoryFromChute() {
        val state = _uiState.value
        val levelDef = LevelData.Levels[state.currentLevelIndex.coerceIn(0, LevelData.Levels.lastIndex)]
        engine.loadLevel(
            levelDef = levelDef,
            character = state.selectedCharacter,
            defaultFrosting = state.currentOrder.frosting
        )
        _uiState.update {
            it.copy(
                route = ScreenRoute.FactoryPlay,
                starsCollected = 0,
                totalStars = levelDef.stars.size
            )
        }
    }

    fun replayCurrentOrder() {
        soundManager.playUiTap()
        enterFactoryFromChute()
    }

    fun nextCustomer() {
        soundManager.playUiTap()
        val nextIdx = (_uiState.value.orderIndex + 1) % LevelData.CustomerOrders.size
        val nextOrder = LevelData.CustomerOrders[nextIdx]
        _uiState.update {
            it.copy(
                route = ScreenRoute.StorefrontOrder,
                orderIndex = nextIdx,
                currentOrder = nextOrder,
                selectedCharacter = nextOrder.character,
                deliveredFrosting = nextOrder.frosting,
                deliveredToppings = listOf(nextOrder.topping),
                currentLevelIndex = nextOrder.levelIndex,
                starsCollected = 0
            )
        }
    }

    fun returnToStorefrontOrder() {
        soundManager.playUiTap()
        _uiState.update { it.copy(route = ScreenRoute.StorefrontOrder) }
    }

    fun respawnCharacter() {
        engine.resetCharacterToCheckpoint(playSound = true)
    }

    fun restartLevel() {
        engine.restartLevelFromStart()
        _uiState.update { it.copy(starsCollected = 0) }
    }

    fun triggerHelpOrRescue() {
        engine.triggerSmartHelp()
    }

    fun toggleMute() {
        soundManager.toggleMute()
        val muted = soundManager.isMuted.value
        bgmManager.setMuted(muted)
        _uiState.update { it.copy(isMuted = muted) }
    }

    override fun onCleared() {
        bgmManager.release()
        soundManager.release()
        super.onCleared()
    }
}
