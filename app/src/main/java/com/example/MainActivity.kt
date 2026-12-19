package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.GameScreen
import com.example.ui.GameViewModel
import com.example.ui.ScreenRoute
import com.example.ui.StorefrontScene
import com.example.ui.theme.SweetHopTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SweetHopTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                when (uiState.route) {
                    ScreenRoute.StorefrontOrder -> StorefrontScene(
                        isDeliveryAct = false,
                        order = uiState.currentOrder,
                        selectedLevelIndex = uiState.currentLevelIndex,
                        selectedCharacter = uiState.selectedCharacter,
                        deliveredFrosting = uiState.deliveredFrosting,
                        deliveredToppings = uiState.deliveredToppings,
                        deliveredBakeStage = uiState.deliveredBakeStage,
                        starsCollected = uiState.starsCollected,
                        totalStars = uiState.totalStars,
                        isMuted = uiState.isMuted,
                        onSelectCharacter = viewModel::selectCharacter,
                        onSelectLevel = viewModel::selectLevel,
                        onChuteAnimationFinished = viewModel::enterFactoryFromChute,
                        onCustomerWaveSound = viewModel.soundManager::playCustomerWave,
                        onChuteDropSound = viewModel.soundManager::playChuteDrop,
                        onPipeWhooshSound = viewModel.soundManager::playPipeWhoosh,
                        onCoinClinkSound = viewModel.soundManager::playCoinClink,
                        onChaChingSound = viewModel.soundManager::playChaChing,
                        onReceiptZipSound = viewModel.soundManager::playReceiptZip,
                        onToggleMute = viewModel::toggleMute,
                        onReplayOrder = viewModel::replayCurrentOrder,
                        onNextCustomer = viewModel::nextCustomer
                    )
                    ScreenRoute.FactoryPlay -> GameScreen(
                        uiState = uiState,
                        engine = viewModel.engine,
                        onHome = viewModel::returnToStorefrontOrder,
                        onRespawn = viewModel::respawnCharacter,
                        onToggleMute = viewModel::toggleMute
                    )
                    ScreenRoute.StorefrontDelivery -> StorefrontScene(
                        isDeliveryAct = true,
                        order = uiState.currentOrder,
                        selectedLevelIndex = uiState.currentLevelIndex,
                        selectedCharacter = uiState.selectedCharacter,
                        deliveredFrosting = uiState.deliveredFrosting,
                        deliveredToppings = uiState.deliveredToppings,
                        deliveredBakeStage = uiState.deliveredBakeStage,
                        starsCollected = uiState.starsCollected,
                        totalStars = uiState.totalStars,
                        isMuted = uiState.isMuted,
                        onSelectCharacter = viewModel::selectCharacter,
                        onSelectLevel = viewModel::selectLevel,
                        onChuteAnimationFinished = viewModel::enterFactoryFromChute,
                        onCustomerWaveSound = viewModel.soundManager::playCustomerWave,
                        onChuteDropSound = viewModel.soundManager::playChuteDrop,
                        onPipeWhooshSound = viewModel.soundManager::playPipeWhoosh,
                        onCoinClinkSound = viewModel.soundManager::playCoinClink,
                        onChaChingSound = viewModel.soundManager::playChaChing,
                        onReceiptZipSound = viewModel.soundManager::playReceiptZip,
                        onToggleMute = viewModel::toggleMute,
                        onReplayOrder = viewModel::replayCurrentOrder,
                        onNextCustomer = viewModel::nextCustomer
                    )
                }
            }
        }
    }
}
