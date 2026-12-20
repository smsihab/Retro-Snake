package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.Direction
import com.example.model.GameMode
import com.example.model.GameSpeed
import com.example.model.Position
import com.example.viewmodel.SnakeViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Retro Snake", appName)
    }

    @Test
    fun `direction opposite logic prevents instant reverse`() {
        assertTrue(Direction.UP.isOpposite(Direction.DOWN))
        assertTrue(Direction.DOWN.isOpposite(Direction.UP))
        assertTrue(Direction.LEFT.isOpposite(Direction.RIGHT))
        assertTrue(Direction.RIGHT.isOpposite(Direction.LEFT))
        assertFalse(Direction.UP.isOpposite(Direction.LEFT))
        assertFalse(Direction.DOWN.isOpposite(Direction.RIGHT))
    }

    @Test
    fun `snake initial state starts with 5 segments and right direction`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = SnakeViewModel(app)
        val state = viewModel.uiState.value

        assertEquals(5, state.snake.size)
        assertEquals(Direction.RIGHT, state.currentDirection)
        assertFalse(state.isPaused)
        assertFalse(state.isGameOver)
    }

    @Test
    fun `toggle pause toggles paused state reliably`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = SnakeViewModel(app)
        assertFalse(viewModel.uiState.value.isPaused)

        viewModel.togglePause()
        assertTrue(viewModel.uiState.value.isPaused)

        viewModel.togglePause()
        assertFalse(viewModel.uiState.value.isPaused)
    }

    @Test
    fun `mode change persists properly`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = SnakeViewModel(app)

        viewModel.setGameMode(GameMode.CLASSIC)
        assertEquals(GameMode.CLASSIC, viewModel.uiState.value.gameMode)

        viewModel.setGameMode(GameMode.INFINITE)
        assertEquals(GameMode.INFINITE, viewModel.uiState.value.gameMode)
    }

    @Test
    fun `speed change sets correct game speed`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = SnakeViewModel(app)

        viewModel.setSpeed(GameSpeed.TURBO)
        assertEquals(GameSpeed.TURBO, viewModel.uiState.value.speed)
    }
}
