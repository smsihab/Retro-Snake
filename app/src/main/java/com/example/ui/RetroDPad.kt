package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.Direction
import com.example.model.GameTheme

@Composable
fun RetroDPad(
    theme: GameTheme,
    isPaused: Boolean,
    isVibrationEnabled: Boolean,
    onDirection: (Direction) -> Unit,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    fun triggerHaptic(type: HapticFeedbackType) {
        if (isVibrationEnabled) {
            haptic.performHapticFeedback(type)
        }
    }

    Box(
        modifier = modifier.size(200.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer D-Pad Base Ring
        Box(
            modifier = Modifier
                .size(196.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF334155),
                            Color(0xFF1E293B),
                            Color(0xFF0F172A)
                        )
                    )
                )
                .border(2.dp, Color(0xFF475569), CircleShape)
        )

        // UP Button
        DPadArrowButton(
            icon = Icons.Default.KeyboardArrowUp,
            direction = Direction.UP,
            onClick = {
                triggerHaptic(HapticFeedbackType.TextHandleMove)
                onDirection(Direction.UP)
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 8.dp)
                .testTag("dpad_up")
        )

        // DOWN Button
        DPadArrowButton(
            icon = Icons.Default.KeyboardArrowDown,
            direction = Direction.DOWN,
            onClick = {
                triggerHaptic(HapticFeedbackType.TextHandleMove)
                onDirection(Direction.DOWN)
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-8).dp)
                .testTag("dpad_down")
        )

        // LEFT Button
        DPadArrowButton(
            icon = Icons.Default.KeyboardArrowLeft,
            direction = Direction.LEFT,
            onClick = {
                triggerHaptic(HapticFeedbackType.TextHandleMove)
                onDirection(Direction.LEFT)
            },
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 8.dp)
                .testTag("dpad_left")
        )

        // RIGHT Button
        DPadArrowButton(
            icon = Icons.Default.KeyboardArrowRight,
            direction = Direction.RIGHT,
            onClick = {
                triggerHaptic(HapticFeedbackType.TextHandleMove)
                onDirection(Direction.RIGHT)
            },
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-8).dp)
                .testTag("dpad_right")
        )

        // CENTER PAUSE / RESUME BUTTON
        val centerInteractionSource = remember { MutableInteractionSource() }
        val isCenterPressed by centerInteractionSource.collectIsPressedAsState()
        val centerScale by animateFloatAsState(if (isCenterPressed) 0.88f else 1.0f, label = "center_scale")

        Box(
            modifier = Modifier
                .size(62.dp)
                .scale(centerScale)
                .shadow(if (isCenterPressed) 2.dp else 5.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    if (isPaused) {
                        Brush.verticalGradient(listOf(Color(0xFF22C55E), Color(0xFF16A34A)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF0369A1)))
                    }
                )
                .border(2.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                .clickable(
                    interactionSource = centerInteractionSource,
                    indication = null,
                    onClick = {
                        triggerHaptic(HapticFeedbackType.LongPress)
                        onTogglePause()
                    }
                )
                .testTag("dpad_center_pause"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                contentDescription = if (isPaused) "Resume" else "Pause",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun DPadArrowButton(
    icon: ImageVector,
    direction: Direction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.88f else 1.0f, label = "dpad_scale")

    Box(
        modifier = modifier
            .size(54.dp)
            .scale(scale)
            .shadow(if (isPressed) 1.dp else 3.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(if (isPressed) Color(0xFF334155) else Color(0xFF1E293B))
            .border(1.dp, Color(0xFF64748B), RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = direction.name,
            tint = Color(0xFFF8FAFC),
            modifier = Modifier.size(30.dp)
        )
    }
}
