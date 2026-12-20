package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.GameMode
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SilkscreenFontFamily
import com.example.viewmodel.SnakeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnakeAppScreen(
    viewModel: SnakeViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showRestartConfirmDialog by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                viewModel.onAppBackgrounded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 2.dp)
                    ) {
                        Text(
                            text = "RETRO SNAKE",
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            fontFamily = RubikFontFamily,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (uiState.gameMode == GameMode.INFINITE) Color(0xFF22C55E).copy(alpha = 0.16f)
                                    else Color(0xFF38BDF8).copy(alpha = 0.16f)
                                )
                                .border(
                                    1.dp,
                                    if (uiState.gameMode == GameMode.INFINITE) Color(0xFF22C55E) else Color(0xFF38BDF8),
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = uiState.gameMode.shortBadge,
                                color = if (uiState.gameMode == GameMode.INFINITE) Color(0xFF22C55E) else Color(0xFF38BDF8),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = SilkscreenFontFamily
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showRestartConfirmDialog = true },
                        modifier = Modifier.testTag("action_restart")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Restart",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier.testTag("action_settings")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F1217),
                    titleContentColor = Color(0xFFF1F5F9)
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF0C0E12))
        ) {
            if (uiState.isFullScreenMode) {
                // Fullscreen Arcade Layout
                FullScreenSnakeLayout(
                    uiState = uiState,
                    viewModel = viewModel
                )
            } else {
                // Handheld Phone Layout matching user's screenshot
                PhonekyHandheldLayout(
                    uiState = uiState,
                    viewModel = viewModel,
                    onOpenRestart = { showRestartConfirmDialog = true },
                    onOpenSettings = { showSettingsDialog = true }
                )
            }
        }
    }

    if (showSettingsDialog) {
        SettingsDialog(
            currentMode = uiState.gameMode,
            currentSpeed = uiState.speed,
            currentTheme = uiState.theme,
            isSoundEnabled = uiState.isSoundEnabled,
            isVibrationEnabled = uiState.isVibrationEnabled,
            isFullScreenMode = uiState.isFullScreenMode,
            stats = uiState.stats,
            onModeChange = { viewModel.setGameMode(it) },
            onSpeedChange = { viewModel.setSpeed(it) },
            onThemeChange = { viewModel.setTheme(it) },
            onToggleSound = { viewModel.toggleSound() },
            onToggleVibration = { viewModel.toggleVibration() },
            onToggleFullScreen = { viewModel.toggleFullScreen() },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (uiState.isGameOver) {
        GameOverDialog(
            stats = uiState.stats,
            theme = uiState.theme,
            onRestart = { viewModel.restartGame() },
            onOpenSettings = { showSettingsDialog = true },
            onDismiss = { }
        )
    }

    if (showRestartConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showRestartConfirmDialog = false },
            title = {
                Text(
                    text = "RESTART?",
                    fontWeight = FontWeight.Black,
                    fontFamily = RubikFontFamily
                )
            },
            text = {
                Text(
                    text = "Reset current score and start a new game?",
                    fontFamily = RubikFontFamily,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.restartGame()
                        showRestartConfirmDialog = false
                    },
                    modifier = Modifier.testTag("confirm_restart")
                ) {
                    Text(
                        text = "RESTART",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Black,
                        fontFamily = RubikFontFamily
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestartConfirmDialog = false }) {
                    Text(
                        text = "CANCEL",
                        fontWeight = FontWeight.Bold,
                        fontFamily = RubikFontFamily
                    )
                }
            }
        )
    }
}

/**
 * Handheld Layout matching the user's screenshot
 */
@Composable
private fun PhonekyHandheldLayout(
    uiState: com.example.viewmodel.SnakeUiState,
    viewModel: SnakeViewModel,
    onOpenRestart: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PhonekyHandheldFrame(
            theme = uiState.theme,
            isPaused = uiState.isPaused,
            isVibrationEnabled = uiState.isVibrationEnabled,
            onDirection = { viewModel.onDirectionInput(it) },
            onTogglePause = { viewModel.togglePause() },
            onLeftSoftKey = onOpenSettings,
            onRightSoftKey = onOpenRestart,
            modifier = Modifier.fillMaxWidth()
        ) {
            NokiaLcdDisplay(
                snake = uiState.snake,
                direction = uiState.currentDirection,
                regularFood = uiState.regularFood,
                bonusFood = uiState.bonusFood,
                gridWidth = viewModel.gridWidth,
                gridHeight = viewModel.gridHeight,
                theme = uiState.theme,
                score = uiState.stats.currentScore,
                highScore = uiState.stats.highScore,
                length = uiState.stats.currentLength,
                isPaused = uiState.isPaused,
                isGameOver = uiState.isGameOver,
                gameMode = uiState.gameMode,
                phaseEffectActive = uiState.phaseEffectActive,
                wrapEffectActive = uiState.wrapEffectActive,
                milestoneMessage = uiState.milestoneMessage,
                onSwipeDirection = { viewModel.onDirectionInput(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.30f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

/**
 * Clean Fullscreen Arcade Layout
 */
@Composable
private fun FullScreenSnakeLayout(
    uiState: com.example.viewmodel.SnakeUiState,
    viewModel: SnakeViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .border(2.dp, uiState.theme.pixelColor, RoundedCornerShape(14.dp))
        ) {
            NokiaLcdDisplay(
                snake = uiState.snake,
                direction = uiState.currentDirection,
                regularFood = uiState.regularFood,
                bonusFood = uiState.bonusFood,
                gridWidth = viewModel.gridWidth,
                gridHeight = viewModel.gridHeight,
                theme = uiState.theme,
                score = uiState.stats.currentScore,
                highScore = uiState.stats.highScore,
                length = uiState.stats.currentLength,
                isPaused = uiState.isPaused,
                isGameOver = uiState.isGameOver,
                gameMode = uiState.gameMode,
                phaseEffectActive = uiState.phaseEffectActive,
                wrapEffectActive = uiState.wrapEffectActive,
                milestoneMessage = uiState.milestoneMessage,
                onSwipeDirection = { viewModel.onDirectionInput(it) },
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            RetroDPad(
                theme = uiState.theme,
                isPaused = uiState.isPaused,
                isVibrationEnabled = uiState.isVibrationEnabled,
                onDirection = { viewModel.onDirectionInput(it) },
                onTogglePause = { viewModel.togglePause() },
                modifier = Modifier.testTag("arcade_dpad")
            )
        }
    }
}
