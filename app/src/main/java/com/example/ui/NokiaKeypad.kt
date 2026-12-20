package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Direction
import com.example.model.GameTheme
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SilkscreenFontFamily

@Composable
fun NokiaKeypad(
    theme: GameTheme,
    isPaused: Boolean,
    isVibrationEnabled: Boolean,
    onDirection: (Direction) -> Unit,
    onTogglePause: () -> Unit,
    onReset: () -> Unit,
    onSpeedCycle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    fun triggerHaptic(type: HapticFeedbackType) {
        if (isVibrationEnabled) {
            haptic.performHapticFeedback(type)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- 1. Nokia 3310 Navi™ Section ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Soft Key (SPEED cycle)
            NokiaSoftKey(
                label = "SPEED",
                theme = theme,
                onClick = {
                    triggerHaptic(HapticFeedbackType.LongPress)
                    onSpeedCycle()
                },
                modifier = Modifier.testTag("key_speed")
            )

            // Iconic Big Central Navi-Key (Pause/Resume)
            NokiaNaviKey(
                isPaused = isPaused,
                theme = theme,
                onClick = {
                    triggerHaptic(HapticFeedbackType.LongPress)
                    onTogglePause()
                },
                modifier = Modifier.testTag("key_navi")
            )

            // Right Soft Key (RESTART)
            NokiaSoftKey(
                label = "RESTART",
                theme = theme,
                onClick = {
                    triggerHaptic(HapticFeedbackType.LongPress)
                    onReset()
                },
                modifier = Modifier.testTag("key_restart")
            )
        }

        // --- 2. Numeric & Directional Grid (2=UP, 4=LEFT, 6=RIGHT, 8=DOWN) ---
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Row 1: [ 1 ]  [ 2: ▲ UP ]  [ 3 ]
            Row(
                modifier = Modifier.fillMaxWidth(0.92f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                NokiaNumberKey(number = "1", sub = "", theme = theme, onClick = {})
                NokiaNumberKey(
                    number = "2",
                    sub = "▲ UP",
                    isDirection = true,
                    theme = theme,
                    onClick = {
                        triggerHaptic(HapticFeedbackType.TextHandleMove)
                        onDirection(Direction.UP)
                    },
                    modifier = Modifier.testTag("key_up")
                )
                NokiaNumberKey(number = "3", sub = "DEF", theme = theme, onClick = {})
            }

            // Row 2: [ 4: ◀ LEFT ]  [ 5: PAUSE ]  [ 6: ▶ RIGHT ]
            Row(
                modifier = Modifier.fillMaxWidth(0.92f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                NokiaNumberKey(
                    number = "4",
                    sub = "◀ LEFT",
                    isDirection = true,
                    theme = theme,
                    onClick = {
                        triggerHaptic(HapticFeedbackType.TextHandleMove)
                        onDirection(Direction.LEFT)
                    },
                    modifier = Modifier.testTag("key_left")
                )
                NokiaNumberKey(
                    number = "5",
                    sub = if (isPaused) "PLAY" else "PAUSE",
                    isDirection = false,
                    theme = theme,
                    onClick = {
                        triggerHaptic(HapticFeedbackType.LongPress)
                        onTogglePause()
                    },
                    modifier = Modifier.testTag("key_pause_5")
                )
                NokiaNumberKey(
                    number = "6",
                    sub = "▶ RIGHT",
                    isDirection = true,
                    theme = theme,
                    onClick = {
                        triggerHaptic(HapticFeedbackType.TextHandleMove)
                        onDirection(Direction.RIGHT)
                    },
                    modifier = Modifier.testTag("key_right")
                )
            }

            // Row 3: [ 7 ]  [ 8: ▼ DOWN ]  [ 9 ]
            Row(
                modifier = Modifier.fillMaxWidth(0.92f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                NokiaNumberKey(number = "7", sub = "PQRS", theme = theme, onClick = {})
                NokiaNumberKey(
                    number = "8",
                    sub = "▼ DOWN",
                    isDirection = true,
                    theme = theme,
                    onClick = {
                        triggerHaptic(HapticFeedbackType.TextHandleMove)
                        onDirection(Direction.DOWN)
                    },
                    modifier = Modifier.testTag("key_down")
                )
                NokiaNumberKey(number = "9", sub = "WXYZ", theme = theme, onClick = {})
            }

            // Row 4: [ * ]  [ 0: RESET ]  [ # ]
            Row(
                modifier = Modifier.fillMaxWidth(0.92f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                NokiaNumberKey(number = "*", sub = "+", theme = theme, onClick = {})
                NokiaNumberKey(
                    number = "0",
                    sub = "RESET",
                    theme = theme,
                    onClick = {
                        triggerHaptic(HapticFeedbackType.LongPress)
                        onReset()
                    }
                )
                NokiaNumberKey(number = "#", sub = "∞", theme = theme, onClick = {})
            }
        }
    }
}

@Composable
private fun NokiaNumberKey(
    number: String,
    sub: String,
    theme: GameTheme,
    isDirection: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.92f else 1.0f, label = "key_scale")

    val bgGradient = if (isDirection) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFE2E8F0),
                Color(0xFFCBD5E1),
                Color(0xFF94A3B8)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF1F5F9),
                Color(0xFFE2E8F0),
                Color(0xFFCBD5E1)
            )
        )
    }

    Box(
        modifier = modifier
            .width(82.dp)
            .height(44.dp)
            .scale(scale)
            .shadow(if (isPressed) 1.dp else 3.dp, shape = RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(bgGradient)
            .border(
                width = 1.dp,
                color = if (isDirection) Color(0xFF64748B) else Color(0xFF94A3B8),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = number,
                color = if (isDirection) Color(0xFF0F172A) else Color(0xFF334155),
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                fontFamily = RubikFontFamily
            )
            if (sub.isNotEmpty()) {
                Text(
                    text = sub,
                    color = if (isDirection) Color(0xFF0284C7) else Color(0xFF64748B),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = SilkscreenFontFamily,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
private fun NokiaNaviKey(
    isPaused: Boolean,
    theme: GameTheme,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.92f else 1.0f, label = "navi_scale")

    Box(
        modifier = modifier
            .width(110.dp)
            .height(46.dp)
            .scale(scale)
            .shadow(if (isPressed) 1.dp else 4.dp, shape = RoundedCornerShape(23.dp))
            .clip(RoundedCornerShape(23.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF38BDF8),
                        Color(0xFF0284C7),
                        Color(0xFF0369A1)
                    )
                )
            )
            .border(1.5.dp, Color(0xFF7DD3FC), RoundedCornerShape(23.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                contentDescription = if (isPaused) "Resume" else "Pause",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isPaused) "PLAY" else "PAUSE",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                fontFamily = RubikFontFamily
            )
        }
    }
}

@Composable
private fun NokiaSoftKey(
    label: String,
    theme: GameTheme,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.92f else 1.0f, label = "soft_scale")

    Box(
        modifier = modifier
            .width(76.dp)
            .height(34.dp)
            .scale(scale)
            .shadow(if (isPressed) 1.dp else 2.dp, shape = RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFF8FAFC),
                        Color(0xFFE2E8F0),
                        Color(0xFFCBD5E1)
                    )
                )
            )
            .border(1.dp, Color(0xFF94A3B8), RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color(0xFF1E293B),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = RubikFontFamily
        )
    }
}
