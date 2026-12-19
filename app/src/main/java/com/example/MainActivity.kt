package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.rememberSpriteAtlas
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
                val spriteAtlas = rememberSpriteAtlas()
                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current

                // Pause / resume BGM cleanly with Activity lifecycle
                DisposableEffect(lifecycleOwner, viewModel) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE -> viewModel.bgmManager.onPause()
                            Lifecycle.Event.ON_RESUME -> viewModel.bgmManager.onResume()
                            Lifecycle.Event.ON_DESTROY -> viewModel.bgmManager.release()
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                // Smoothly crossfade per-level looping MP3 background music
                val activeTrack = when (uiState.route) {
                    ScreenRoute.StorefrontOrder, ScreenRoute.StorefrontDelivery -> "bgm_bakery.mp3"
                    ScreenRoute.FactoryPlay -> viewModel.bgmManager.trackForLevelIndex(uiState.currentLevelIndex)
                }
                LaunchedEffect(activeTrack) {
                    viewModel.bgmManager.playTrack(context, activeTrack)
                }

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
                        spriteAtlas = spriteAtlas,
                        onSelectCharacter = viewModel::selectCharacter,
                        onSelectLevel = viewModel::selectLevel,
                        onChuteAnimationFinished = viewModel::enterFactoryFromChute,
                        onCustomerWaveSound = viewModel.soundManager::playCustomerWave,
                        onChuteDropSound = viewModel.soundManager::playChuteDrop,
                        onPipeWhooshSound = viewModel.soundManager::playPipeWhoosh,
                        onCoinClinkSound = viewModel.soundManager::playCoinClink,
                        onChaChingSound = viewModel.soundManager::playChaChing,
                        onReceiptZipSound = viewModel.soundManager::playReceiptZip,
                        onEatBiteSound = viewModel.soundManager::playEatBite,
                        onYummyGiggleSound = viewModel.soundManager::playYummyGiggle,
                        onToggleMute = viewModel::toggleMute,
                        onReplayOrder = viewModel::replayCurrentOrder,
                        onNextCustomer = viewModel::nextCustomer
                    )
                    ScreenRoute.FactoryPlay -> GameScreen(
                        uiState = uiState,
                        engine = viewModel.engine,
                        spriteAtlas = spriteAtlas,
                        onHome = viewModel::returnToStorefrontOrder,
                        onRestart = viewModel::restartLevel,
                        onHelp = viewModel::triggerHelpOrRescue,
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
                        spriteAtlas = spriteAtlas,
                        onSelectCharacter = viewModel::selectCharacter,
                        onSelectLevel = viewModel::selectLevel,
                        onChuteAnimationFinished = viewModel::enterFactoryFromChute,
                        onCustomerWaveSound = viewModel.soundManager::playCustomerWave,
                        onChuteDropSound = viewModel.soundManager::playChuteDrop,
                        onPipeWhooshSound = viewModel.soundManager::playPipeWhoosh,
                        onCoinClinkSound = viewModel.soundManager::playCoinClink,
                        onChaChingSound = viewModel.soundManager::playChaChing,
                        onReceiptZipSound = viewModel.soundManager::playReceiptZip,
                        onEatBiteSound = viewModel.soundManager::playEatBite,
                        onYummyGiggleSound = viewModel.soundManager::playYummyGiggle,
                        onToggleMute = viewModel::toggleMute,
                        onReplayOrder = viewModel::replayCurrentOrder,
                        onNextCustomer = viewModel::nextCustomer
                    )
                }
            }
        }
    }
}
