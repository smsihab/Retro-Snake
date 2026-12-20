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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Direction
import com.example.model.GameTheme
import com.example.ui.theme.RubikFontFamily

@Composable
fun PhonekyHandheldFrame(
    theme: GameTheme,
    isPaused: Boolean,
    isVibrationEnabled: Boolean,
    onDirection: (Direction) -> Unit,
    onTogglePause: () -> Unit,
    onLeftSoftKey: () -> Unit,
    onRightSoftKey: () -> Unit,
    modifier: Modifier = Modifier,
    screenContent: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    fun triggerHaptic(type: HapticFeedbackType) {
        if (isVibrationEnabled) {
            haptic.performHapticFeedback(type)
        }
    }

    // Outer Charcoal Phone Chassis
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(36.dp))
            .clip(RoundedCornerShape(36.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF252A34),
                        Color(0xFF1C2028),
                        Color(0xFF14171E)
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFF475266),
                        Color(0xFF2B3240)
                    )
                ),
                shape = RoundedCornerShape(36.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Top Earpiece Grill (vertical barred capsule)
            Row(
                modifier = Modifier
                    .width(52.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF0B0D11)),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(8) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(4.dp)
                            .background(Color(0xFF2A303D))
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            // Iconic Nokia Brand Logo on top of phone
            Text(
                text = "NOKIA",
                color = Color(0xFFCBD5E1), // Metallic embossed silver
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                fontFamily = RubikFontFamily,
                letterSpacing = 4.sp,
                modifier = Modifier.testTag("nokia_brand_logo")
            )

            Spacer(modifier = Modifier.height(6.dp))

            // 2. Beveled Screen Window
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0F1217))
                    .border(2.dp, Color(0xFF2B3240), RoundedCornerShape(16.dp))
                    .padding(3.dp)
            ) {
                screenContent()
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Middle Controller Section (Left Soft Key, Circular D-Pad with Green OK, Right Soft Key)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Horizontal Soft Key (—)
                PillSoftKey(
                    label = "—",
                    onClick = {
                        triggerHaptic(HapticFeedbackType.LongPress)
                        onLeftSoftKey()
                    },
                    modifier = Modifier.testTag("key_soft_left")
                )

                // Circular D-Pad with Green OK Button in Center
                CircularPhonekyDPad(
                    isPaused = isPaused,
                    onDirection = {
                        triggerHaptic(HapticFeedbackType.TextHandleMove)
                        onDirection(it)
                    },
                    onCenterClick = {
                        triggerHaptic(HapticFeedbackType.LongPress)
                        onTogglePause()
                    }
                )

                // Right Horizontal Soft Key (—)
                PillSoftKey(
                    label = "—",
                    onClick = {
                        triggerHaptic(HapticFeedbackType.LongPress)
                        onRightSoftKey()
                    },
                    modifier = Modifier.testTag("key_soft_right")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Numeric 12-Key Pad (1, 2 ABC, 3 DEF ... matching screenshot)
            PhonekyKeypadGrid(
                onNumberClick = { num ->
                    when (num) {
                        "2" -> {
                            triggerHaptic(HapticFeedbackType.TextHandleMove)
                            onDirection(Direction.UP)
                        }
                        "4" -> {
                            triggerHaptic(HapticFeedbackType.TextHandleMove)
                            onDirection(Direction.LEFT)
                        }
                        "6" -> {
                            triggerHaptic(HapticFeedbackType.TextHandleMove)
                            onDirection(Direction.RIGHT)
                        }
                        "8" -> {
                            triggerHaptic(HapticFeedbackType.TextHandleMove)
                            onDirection(Direction.DOWN)
                        }
                        "5" -> {
                            triggerHaptic(HapticFeedbackType.LongPress)
                            onTogglePause()
                        }
                        "0" -> {
                            triggerHaptic(HapticFeedbackType.LongPress)
                            onRightSoftKey()
                        }
                        else -> {
                            triggerHaptic(HapticFeedbackType.TextHandleMove)
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

/**
 * Circular D-Pad matching user screenshot:
 * Outer dark disc with 4 arrow triangles + Emerald green circular OK button in the center
 */
@Composable
private fun CircularPhonekyDPad(
    isPaused: Boolean,
    onDirection: (Direction) -> Unit,
    onCenterClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(136.dp)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF333B4A),
                        Color(0xFF202530),
                        Color(0xFF171B24)
                    )
                )
            )
            .border(1.5.dp, Color(0xFF475266), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // UP Arrow
        ArrowTriangle(
            direction = Direction.UP,
            onClick = { onDirection(Direction.UP) },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 10.dp)
        )

        // DOWN Arrow
        ArrowTriangle(
            direction = Direction.DOWN,
            onClick = { onDirection(Direction.DOWN) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-10).dp)
        )

        // LEFT Arrow
        ArrowTriangle(
            direction = Direction.LEFT,
            onClick = { onDirection(Direction.LEFT) },
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 10.dp)
        )

        // RIGHT Arrow
        ArrowTriangle(
            direction = Direction.RIGHT,
            onClick = { onDirection(Direction.RIGHT) },
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-10).dp)
        )

        // Central Vibrant Green "OK" Button (Matches screenshot!)
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(if (isPressed) 0.88f else 1.0f, label = "ok_scale")

        Box(
            modifier = Modifier
                .size(54.dp)
                .scale(scale)
                .shadow(if (isPressed) 2.dp else 5.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF4ADE80), // Emerald bright highlight
                            Color(0xFF22C55E), // Vivid green
                            Color(0xFF15803D)  // Deep rich green
                        )
                    )
                )
                .border(1.5.dp, Color(0xFF86EFAC), CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onCenterClick
                )
                .testTag("dpad_ok_button"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isPaused) "PLAY" else "OK",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                fontFamily = RubikFontFamily
            )
        }
    }
}

@Composable
private fun ArrowTriangle(
    direction: Direction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val symbol = when (direction) {
        Direction.UP -> "▲"
        Direction.DOWN -> "▼"
        Direction.LEFT -> "◀"
        Direction.RIGHT -> "▶"
    }

    Box(
        modifier = modifier
            .size(36.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = Color(0xFFB4C0D4),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Horizontal Pill-shaped Soft Key (—)
 */
@Composable
private fun PillSoftKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.92f else 1.0f, label = "pill_scale")

    Box(
        modifier = modifier
            .width(66.dp)
            .height(34.dp)
            .scale(scale)
            .shadow(if (isPressed) 1.dp else 4.dp, RoundedCornerShape(17.dp))
            .clip(RoundedCornerShape(17.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF3B4454),
                        Color(0xFF282E3B),
                        Color(0xFF1F242E)
                    )
                )
            )
            .border(1.2.dp, Color(0xFF4C586E), RoundedCornerShape(17.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(22.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(1.5.dp))
                .background(Color(0xFFCBD5E1))
        )
    }
}

/**
 * 4x3 Numeric Keypad Grid matching screenshot with 3D embossed styling
 */
@Composable
private fun PhonekyKeypadGrid(
    onNumberClick: (String) -> Unit
) {
    val keys = listOf(
        listOf("1" to "", "2" to "ABC", "3" to "DEF"),
        listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
        listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
        listOf("*" to "+", "0" to "␣", "#" to "⇧")
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        keys.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(0.96f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { (num, sub) ->
                    PhonekyKey(
                        number = num,
                        sub = sub,
                        modifier = Modifier.weight(1f),
                        onClick = { onNumberClick(num) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PhonekyKey(
    number: String,
    sub: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.92f else 1.0f, label = "phoneky_key_scale")

    Box(
        modifier = modifier
            .height(44.dp)
            .scale(scale)
            .shadow(if (isPressed) 1.dp else 4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    if (isPressed) {
                        listOf(Color(0xFF222733), Color(0xFF191C24))
                    } else {
                        listOf(
                            Color(0xFF384152),
                            Color(0xFF29303D),
                            Color(0xFF1E232E)
                        )
                    }
                )
            )
            .border(
                1.dp,
                if (isPressed) Color(0xFF3B4454) else Color(0xFF4C576C),
                RoundedCornerShape(14.dp)
            )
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
            Text(
                text = number,
                color = Color(0xFFF1F5F9),
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                fontFamily = RubikFontFamily
            )
            if (sub.isNotEmpty()) {
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = sub,
                    color = Color(0xFF8E9BAE),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = RubikFontFamily,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}
