package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Direction
import com.example.model.FoodItem
import com.example.model.FoodType
import com.example.model.GameMode
import com.example.model.GameSpeed
import com.example.model.GameStats
import com.example.model.GameTheme
import com.example.model.Position
import com.example.sound.RetroSoundPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

data class SnakeUiState(
    val snake: List<Position> = listOf(
        Position(9, 9),
        Position(8, 9),
        Position(7, 9),
        Position(6, 9),
        Position(5, 9)
    ),
    val currentDirection: Direction = Direction.RIGHT,
    val regularFood: Position = Position(16, 9),
    val bonusFood: FoodItem? = null,
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    val gameMode: GameMode = GameMode.INFINITE,
    val stats: GameStats = GameStats(),
    val speed: GameSpeed = GameSpeed.NORMAL,
    val theme: GameTheme = GameTheme.PHONEKY_DARK,
    val isSoundEnabled: Boolean = true,
    val isVibrationEnabled: Boolean = true,
    val isFullScreenMode: Boolean = false, // Phoneky Handheld mode matching user screenshot
    val phaseEffectActive: Boolean = false,
    val wrapEffectActive: Boolean = false,
    val milestoneMessage: String? = null
)

class SnakeViewModel(application: Application) : AndroidViewModel(application) {

    // 24x18 grid ensures chunky, bold, easily visible snake and realistic apple
    val gridWidth = 24
    val gridHeight = 18

    private val prefs = application.getSharedPreferences("retro_snake_prefs_v4", Context.MODE_PRIVATE)
    val soundPlayer = RetroSoundPlayer()

    private val initialTheme: GameTheme = try {
        val themeName = prefs.getString("theme", GameTheme.PHONEKY_DARK.name) ?: GameTheme.PHONEKY_DARK.name
        GameTheme.valueOf(themeName)
    } catch (_: Exception) {
        GameTheme.PHONEKY_DARK
    }

    private val initialSpeed: GameSpeed = try {
        val speedName = prefs.getString("speed", GameSpeed.NORMAL.name) ?: GameSpeed.NORMAL.name
        GameSpeed.valueOf(speedName)
    } catch (_: Exception) {
        GameSpeed.NORMAL
    }

    private val initialMode: GameMode = try {
        val modeName = prefs.getString("game_mode", GameMode.INFINITE.name) ?: GameMode.INFINITE.name
        GameMode.valueOf(modeName)
    } catch (_: Exception) {
        GameMode.INFINITE
    }

    private val _uiState = MutableStateFlow(
        SnakeUiState(
            theme = initialTheme,
            speed = initialSpeed,
            gameMode = initialMode,
            isSoundEnabled = prefs.getBoolean("sound_enabled", true),
            isVibrationEnabled = prefs.getBoolean("vibration_enabled", true),
            isFullScreenMode = prefs.getBoolean("fullscreen_mode", false),
            stats = GameStats(
                highScore = prefs.getInt("high_score", 0),
                maxLength = prefs.getInt("max_length", 5),
                gamesPlayed = prefs.getInt("games_played", 0),
                totalApplesAllTime = prefs.getInt("total_apples_all_time", 0)
            )
        )
    )
    val uiState: StateFlow<SnakeUiState> = _uiState.asStateFlow()

    private var gameLoopJob: Job? = null
    private val pendingDirections = ArrayDeque<Direction>()
    private var pendingGrowth = 0
    private var bonusSpawnCounter = 0
    private var milestoneTimerJob: Job? = null
    private var lastRestartTimestamp = 0L

    init {
        soundPlayer.isMuted = !_uiState.value.isSoundEnabled
        startGameLoop()
    }

    private fun startGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            var secondTick = 0
            while (isActive) {
                val delayTime = _uiState.value.speed.delayMs
                delay(delayTime)

                if (!_uiState.value.isPaused && !_uiState.value.isGameOver) {
                    tick()
                    secondTick += delayTime.toInt()
                    if (secondTick >= 1000) {
                        secondTick -= 1000
                        _uiState.update { current ->
                            current.copy(
                                stats = current.stats.copy(
                                    totalSeconds = current.stats.totalSeconds + 1
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    private fun tick() {
        _uiState.update { state ->
            if (state.isGameOver || state.isPaused) return@update state

            var nextDir = state.currentDirection
            while (pendingDirections.isNotEmpty()) {
                val candidate = pendingDirections.removeFirst()
                if (!candidate.isOpposite(nextDir)) {
                    nextDir = candidate
                    break
                }
            }

            val head = state.snake.first()
            val dx = when (nextDir) {
                Direction.UP -> 0
                Direction.DOWN -> 0
                Direction.LEFT -> -1
                Direction.RIGHT -> 1
            }
            val dy = when (nextDir) {
                Direction.UP -> -1
                Direction.DOWN -> 1
                Direction.LEFT -> 0
                Direction.RIGHT -> 0
            }

            var nextX = head.x + dx
            var nextY = head.y + dy
            var didWrap = false

            if (state.gameMode == GameMode.CLASSIC) {
                if (nextX < 0 || nextX >= gridWidth || nextY < 0 || nextY >= gridHeight) {
                    soundPlayer.playGameOver()
                    val newGamesPlayed = state.stats.gamesPlayed + 1
                    saveGamesPlayed(newGamesPlayed)
                    return@update state.copy(
                        isGameOver = true,
                        stats = state.stats.copy(gamesPlayed = newGamesPlayed)
                    )
                }
            } else {
                if (nextX < 0) {
                    nextX = gridWidth - 1
                    didWrap = true
                } else if (nextX >= gridWidth) {
                    nextX = 0
                    didWrap = true
                }

                if (nextY < 0) {
                    nextY = gridHeight - 1
                    didWrap = true
                } else if (nextY >= gridHeight) {
                    nextY = 0
                    didWrap = true
                }

                if (didWrap) {
                    soundPlayer.playWrapPortal()
                }
            }

            val newHead = Position(nextX, nextY)
            val bodyToCheck = if (pendingGrowth > 0) state.snake else state.snake.dropLast(1)
            val hitsSelf = bodyToCheck.contains(newHead)

            if (hitsSelf) {
                if (state.gameMode == GameMode.CLASSIC) {
                    soundPlayer.playGameOver()
                    val newGamesPlayed = state.stats.gamesPlayed + 1
                    saveGamesPlayed(newGamesPlayed)
                    return@update state.copy(
                        isGameOver = true,
                        stats = state.stats.copy(gamesPlayed = newGamesPlayed)
                    )
                } else {
                    soundPlayer.playPhaseThrough()
                }
            }

            val newSnake = mutableListOf(newHead)
            if (pendingGrowth > 0) {
                newSnake.addAll(state.snake)
                pendingGrowth--
            } else {
                newSnake.addAll(state.snake.dropLast(1))
            }

            var updatedStats = state.stats.copy(
                currentLength = newSnake.size,
                maxLength = maxOf(state.stats.maxLength, newSnake.size),
                wallsCrossed = if (didWrap) state.stats.wallsCrossed + 1 else state.stats.wallsCrossed,
                selfPhases = if (hitsSelf) state.stats.selfPhases + 1 else state.stats.selfPhases
            )

            var regularFoodPos = state.regularFood
            var updatedBonus = state.bonusFood

            if (newHead == regularFoodPos) {
                pendingGrowth += FoodType.APPLE.growSegments
                val newScore = updatedStats.currentScore + FoodType.APPLE.points
                val newHigh = maxOf(newScore, updatedStats.highScore)
                val newTotalApples = updatedStats.totalApplesAllTime + 1

                updatedStats = updatedStats.copy(
                    currentScore = newScore,
                    highScore = newHigh,
                    applesEaten = updatedStats.applesEaten + 1,
                    totalApplesAllTime = newTotalApples
                )
                saveHighScore(newHigh, updatedStats.maxLength, newTotalApples)
                soundPlayer.playEat()

                checkMilestone(newSnake.size)

                regularFoodPos = generateEmptyPosition(newSnake, updatedBonus?.position)

                bonusSpawnCounter++
                if (bonusSpawnCounter >= 6 && updatedBonus == null) {
                    bonusSpawnCounter = 0
                    val bonusPos = generateEmptyPosition(newSnake, regularFoodPos)
                    updatedBonus = FoodItem(bonusPos, FoodType.BONUS_BUG, ticksRemaining = 120)
                }
            }

            if (updatedBonus != null && newHead == updatedBonus.position) {
                pendingGrowth += FoodType.BONUS_BUG.growSegments
                val newScore = updatedStats.currentScore + FoodType.BONUS_BUG.points
                val newHigh = maxOf(newScore, updatedStats.highScore)
                updatedStats = updatedStats.copy(
                    currentScore = newScore,
                    highScore = newHigh,
                    bugsEaten = updatedStats.bugsEaten + 1
                )
                saveHighScore(newHigh, updatedStats.maxLength, updatedStats.totalApplesAllTime)
                soundPlayer.playBonusEat()
                updatedBonus = null
            } else if (updatedBonus != null) {
                val remaining = updatedBonus.ticksRemaining - 1
                updatedBonus = if (remaining <= 0) null else updatedBonus.copy(ticksRemaining = remaining)
            }

            state.copy(
                snake = newSnake,
                currentDirection = nextDir,
                regularFood = regularFoodPos,
                bonusFood = updatedBonus,
                stats = updatedStats,
                phaseEffectActive = hitsSelf,
                wrapEffectActive = didWrap
            )
        }
    }

    private fun checkMilestone(length: Int) {
        val message = when (length) {
            15 -> "15 SEGMENTS"
            30 -> "30: VIPER"
            60 -> "60: PYTHON"
            100 -> "100: DRAGON"
            else -> null
        }
        if (message != null) {
            soundPlayer.playMilestone()
            milestoneTimerJob?.cancel()
            milestoneTimerJob = viewModelScope.launch {
                _uiState.update { it.copy(milestoneMessage = message) }
                delay(2200)
                _uiState.update { it.copy(milestoneMessage = null) }
            }
        }
    }

    private fun generateEmptyPosition(snake: List<Position>, otherOccupied: Position?): Position {
        val occupied = snake.toHashSet()
        if (otherOccupied != null) occupied.add(otherOccupied)

        val freeCells = ArrayList<Position>((gridWidth * gridHeight) - occupied.size)
        for (x in 0 until gridWidth) {
            for (y in 0 until gridHeight) {
                val p = Position(x, y)
                if (!occupied.contains(p)) {
                    freeCells.add(p)
                }
            }
        }

        return if (freeCells.isNotEmpty()) {
            freeCells[Random.nextInt(freeCells.size)]
        } else {
            Position(Random.nextInt(gridWidth), Random.nextInt(gridHeight))
        }
    }

    fun onDirectionInput(newDirection: Direction) {
        if (_uiState.value.isGameOver || _uiState.value.isPaused) return

        val lastTarget = pendingDirections.lastOrNull() ?: _uiState.value.currentDirection
        if (!newDirection.isOpposite(lastTarget) && newDirection != lastTarget) {
            if (pendingDirections.size < 2) {
                pendingDirections.add(newDirection)
                soundPlayer.playTurn()
            }
        }
    }

    fun togglePause() {
        if (_uiState.value.isGameOver) return
        _uiState.update { it.copy(isPaused = !it.isPaused) }
        soundPlayer.playTurn()
    }

    fun toggleSound() {
        val newSound = !_uiState.value.isSoundEnabled
        soundPlayer.isMuted = !newSound
        prefs.edit().putBoolean("sound_enabled", newSound).apply()
        _uiState.update { it.copy(isSoundEnabled = newSound) }
    }

    fun toggleVibration() {
        val newVib = !_uiState.value.isVibrationEnabled
        prefs.edit().putBoolean("vibration_enabled", newVib).apply()
        _uiState.update { it.copy(isVibrationEnabled = newVib) }
    }

    fun toggleFullScreen() {
        val newMode = !_uiState.value.isFullScreenMode
        prefs.edit().putBoolean("fullscreen_mode", newMode).apply()
        _uiState.update { it.copy(isFullScreenMode = newMode) }
        soundPlayer.playTurn()
    }

    fun setGameMode(mode: GameMode) {
        prefs.edit().putString("game_mode", mode.name).apply()
        _uiState.update { it.copy(gameMode = mode) }
        soundPlayer.playTurn()
    }

    fun setSpeed(speed: GameSpeed) {
        prefs.edit().putString("speed", speed.name).apply()
        _uiState.update { it.copy(speed = speed) }
        soundPlayer.playTurn()
    }

    fun setTheme(theme: GameTheme) {
        prefs.edit().putString("theme", theme.name).apply()
        _uiState.update { it.copy(theme = theme) }
        soundPlayer.playTurn()
    }

    fun restartGame() {
        val now = System.currentTimeMillis()
        if (now - lastRestartTimestamp < 300) return
        lastRestartTimestamp = now

        pendingDirections.clear()
        pendingGrowth = 0
        bonusSpawnCounter = 0

        val initialSnake = listOf(
            Position(9, 9),
            Position(8, 9),
            Position(7, 9),
            Position(6, 9),
            Position(5, 9)
        )
        val initialFood = Position(16, 9)

        _uiState.update { current ->
            current.copy(
                snake = initialSnake,
                currentDirection = Direction.RIGHT,
                regularFood = initialFood,
                bonusFood = null,
                isPaused = false,
                isGameOver = false,
                stats = current.stats.copy(
                    currentScore = 0,
                    currentLength = 5,
                    applesEaten = 0,
                    bugsEaten = 0,
                    wallsCrossed = 0,
                    selfPhases = 0,
                    totalSeconds = 0L
                ),
                phaseEffectActive = false,
                wrapEffectActive = false,
                milestoneMessage = null
            )
        }
        soundPlayer.playTurn()
    }

    fun onAppBackgrounded() {
        if (!_uiState.value.isGameOver) {
            _uiState.update { it.copy(isPaused = true) }
        }
    }

    private fun saveHighScore(score: Int, length: Int, totalApples: Int) {
        prefs.edit()
            .putInt("high_score", score)
            .putInt("max_length", length)
            .putInt("total_apples_all_time", totalApples)
            .apply()
    }

    private fun saveGamesPlayed(gamesPlayed: Int) {
        prefs.edit()
            .putInt("games_played", gamesPlayed)
            .apply()
    }
}
