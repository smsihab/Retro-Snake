package com.example.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Direction
import com.example.model.FoodItem
import com.example.model.GameMode
import com.example.model.GameTheme
import com.example.model.Position
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SilkscreenFontFamily
import kotlin.math.abs

@Composable
fun NokiaLcdDisplay(
    snake: List<Position>,
    direction: Direction,
    regularFood: Position,
    bonusFood: FoodItem?,
    gridWidth: Int,
    gridHeight: Int,
    theme: GameTheme,
    score: Int,
    highScore: Int,
    length: Int,
    isPaused: Boolean,
    isGameOver: Boolean,
    gameMode: GameMode,
    phaseEffectActive: Boolean,
    wrapEffectActive: Boolean,
    milestoneMessage: String?,
    onSwipeDirection: (Direction) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nokia_lcd")

    // Blinking animation
    val blinkAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 350),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blink"
    )

    // Tongue flicking animation
    val tongueAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 240),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tongue"
    )

    // Apple realistic breathing/shine animation
    val applePulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "apple_pulse"
    )

    var totalDragX by remember { mutableFloatStateOf(0f) }
    var totalDragY by remember { mutableFloatStateOf(0f) }
    val dragThreshold = 26f

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(theme.lcdBackground)
            .testTag("nokia_lcd_display")
            .pointerInput(isGameOver, isPaused) {
                if (isGameOver || isPaused) return@pointerInput
                detectDragGestures(
                    onDragStart = {
                        totalDragX = 0f
                        totalDragY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        totalDragX += dragAmount.x
                        totalDragY += dragAmount.y

                        if (abs(totalDragX) > dragThreshold || abs(totalDragY) > dragThreshold) {
                            if (abs(totalDragX) > abs(totalDragY)) {
                                if (totalDragX > 0) onSwipeDirection(Direction.RIGHT)
                                else onSwipeDirection(Direction.LEFT)
                            } else {
                                if (totalDragY > 0) onSwipeDirection(Direction.DOWN)
                                else onSwipeDirection(Direction.UP)
                            }
                            totalDragX = 0f
                            totalDragY = 0f
                        }
                    }
                )
            }
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Retro Top Status Bar
            NokiaStatusBar(
                theme = theme,
                score = score,
                length = length,
                gameMode = gameMode,
                milestone = milestoneMessage
            )

            Spacer(modifier = Modifier.height(3.dp))

            // Main Playing Field
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("snake_canvas")
                ) {
                    val canvasW = size.width
                    val canvasH = size.height

                    // Strict isotropic square cell size (never stretched vertically!)
                    val cellSize = minOf(canvasW / gridWidth, canvasH / gridHeight)
                    val boardW = cellSize * gridWidth
                    val boardH = cellSize * gridHeight

                    val startX = (canvasW - boardW) / 2f
                    val startY = (canvasH - boardH) / 2f

                    // 1. High-Density Retro LCD Grid Matrix Background
                    drawRetroLcdGrid(
                        startX = startX,
                        startY = startY,
                        gridWidth = gridWidth,
                        gridHeight = gridHeight,
                        cellSize = cellSize,
                        gridColor = theme.gridLineColor
                    )

                    // 2. Crisp Outer Border
                    drawRoundRect(
                        color = theme.pixelColor.copy(alpha = 0.8f),
                        topLeft = Offset(startX, startY),
                        size = Size(boardW, boardH),
                        cornerRadius = CornerRadius(4f, 4f),
                        style = Stroke(width = 2f)
                    )

                    // Portal wrap flash effect
                    if (wrapEffectActive) {
                        drawRoundRect(
                            color = theme.pixelColor.copy(alpha = 0.5f),
                            topLeft = Offset(startX + 1f, startY + 1f),
                            size = Size(boardW - 2f, boardH - 2f),
                            cornerRadius = CornerRadius(4f, 4f),
                            style = Stroke(width = 4f)
                        )
                    }

                    // 3. Realistic Delicious Juicy Red Apple
                    drawRealisticApple(
                        pos = regularFood,
                        startX = startX,
                        startY = startY,
                        cellSize = cellSize,
                        pulseScale = applePulse
                    )

                    // 4. Bonus Bug (Animated cricket/insect)
                    if (bonusFood != null) {
                        val isUrgent = bonusFood.ticksRemaining < 40
                        val alpha = if (isUrgent) blinkAlpha else 1.0f
                        drawBonusBug(
                            pos = bonusFood.position,
                            startX = startX,
                            startY = startY,
                            cellSize = cellSize,
                            color = theme.pixelColor.copy(alpha = alpha),
                            legWiggle = tongueAnim
                        )
                    }

                    // 5. Chunky Bold Snake Body
                    val snakeBody = snake.drop(1)
                    snakeBody.forEachIndexed { index, segment ->
                        val alpha = if (phaseEffectActive) 0.65f else 1.0f
                        val isTail = (index == snakeBody.lastIndex)
                        drawChunkySnakeSegment(
                            segment = segment,
                            startX = startX,
                            startY = startY,
                            cellSize = cellSize,
                            color = theme.pixelColor.copy(alpha = alpha),
                            isTail = isTail
                        )
                    }

                    // 6. Chunky Snake Head with cute eyes and animated tongue
                    if (snake.isNotEmpty()) {
                        drawChunkySnakeHead(
                            head = snake.first(),
                            direction = direction,
                            startX = startX,
                            startY = startY,
                            cellSize = cellSize,
                            color = theme.pixelColor,
                            phaseActive = phaseEffectActive,
                            tongueProgress = tongueAnim
                        )
                    }
                }

                // Pause Banner
                if (isPaused && !isGameOver) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .clip(RoundedCornerShape(6.dp))
                            .background(theme.lcdBackground.copy(alpha = 0.92f))
                            .border(1.5.dp, theme.pixelColor, RoundedCornerShape(6.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "[ PAUSED ]",
                            color = theme.pixelColor,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = SilkscreenFontFamily,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }

                // Game Over Banner
                if (isGameOver) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .clip(RoundedCornerShape(6.dp))
                            .background(theme.lcdBackground.copy(alpha = 0.95f))
                            .border(2.dp, theme.pixelColor, RoundedCornerShape(6.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "[ GAME OVER ]",
                            color = theme.pixelColor.copy(alpha = blinkAlpha),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = SilkscreenFontFamily,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NokiaStatusBar(
    theme: GameTheme,
    score: Int,
    length: Int,
    gameMode: GameMode,
    milestone: String?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Signal Bars
        Canvas(modifier = Modifier.width(16.dp).height(10.dp)) {
            val barW = 2.2f
            for (i in 0..3) {
                val barH = (i + 1) * 2.2f
                drawRect(
                    color = theme.pixelColor,
                    topLeft = Offset(i * (barW + 1.2f), size.height - barH),
                    size = Size(barW, barH)
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Center Score / Milestone
        Text(
            text = milestone ?: "SCORE:${score.toString().padStart(5, '0')}  LEN:$length",
            color = theme.pixelColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = SilkscreenFontFamily,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(6.dp))

        // Mode Badge
        Text(
            text = gameMode.shortBadge,
            color = theme.pixelColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = SilkscreenFontFamily
        )

        Spacer(modifier = Modifier.width(5.dp))

        // Battery Icon
        Canvas(modifier = Modifier.width(15.dp).height(9.dp)) {
            drawRect(
                color = theme.pixelColor,
                topLeft = Offset(0f, 1f),
                size = Size(size.width - 2.5f, size.height - 2f),
                style = Stroke(width = 1f)
            )
            drawRect(
                color = theme.pixelColor,
                topLeft = Offset(size.width - 2f, 2.5f),
                size = Size(1.5f, 4f)
            )
            drawRect(
                color = theme.pixelColor,
                topLeft = Offset(2f, 2.5f),
                size = Size(size.width - 6f, size.height - 5f)
            )
        }
    }
}

/**
 * High-performance, crisp retro LCD grid matrix with intersection dots
 */
private fun DrawScope.drawRetroLcdGrid(
    startX: Float,
    startY: Float,
    gridWidth: Int,
    gridHeight: Int,
    cellSize: Float,
    gridColor: Color
) {
    val boardW = cellSize * gridWidth
    val boardH = cellSize * gridHeight
    val strokeWidth = 0.75f
    val lineAlphaColor = gridColor.copy(alpha = 0.35f)

    // Hairline grid lines (instant 44 drawLine calls total)
    for (x in 0..gridWidth) {
        val px = startX + x * cellSize
        drawLine(
            color = lineAlphaColor,
            start = Offset(px, startY),
            end = Offset(px, startY + boardH),
            strokeWidth = strokeWidth
        )
    }
    for (y in 0..gridHeight) {
        val py = startY + y * cellSize
        drawLine(
            color = lineAlphaColor,
            start = Offset(startX, py),
            end = Offset(startX + boardW, py),
            strokeWidth = strokeWidth
        )
    }

    // Intersection tactile dots at cell corners
    val dotColor = gridColor.copy(alpha = 0.65f)
    val dotRadius = 0.85f
    for (x in 0..gridWidth) {
        val px = startX + x * cellSize
        for (y in 0..gridHeight) {
            val py = startY + y * cellSize
            drawCircle(
                color = dotColor,
                radius = dotRadius,
                center = Offset(px, py)
            )
        }
    }
}

/**
 * Realistic juicy red apple with 3D specular shine, wooden stem, and vibrant green leaf
 */
private fun DrawScope.drawRealisticApple(
    pos: Position,
    startX: Float,
    startY: Float,
    cellSize: Float,
    pulseScale: Float
) {
    val cx = startX + (pos.x + 0.5f) * cellSize
    val cy = startY + (pos.y + 0.5f) * cellSize
    val r = (cellSize * 0.44f) * pulseScale

    // 1. Apple Body (Juicy Red 3D Radial Gradient)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFF4D4D), // Juicy bright red
                Color(0xFFE11D48), // Deep ruby
                Color(0xFF9F1239)  // Dark shadow crimson
            ),
            center = Offset(cx - r * 0.25f, cy - r * 0.25f),
            radius = r * 1.3f
        ),
        radius = r,
        center = Offset(cx, cy + r * 0.08f)
    )

    // 2. Specular Light Arc (Glossy 3D shine)
    drawCircle(
        color = Color.White.copy(alpha = 0.55f),
        radius = r * 0.28f,
        center = Offset(cx - r * 0.35f, cy - r * 0.25f)
    )

    // 3. Wooden Curved Stem
    val stemPath = Path().apply {
        moveTo(cx, cy - r * 0.75f)
        quadraticBezierTo(cx + r * 0.2f, cy - r * 1.25f, cx + r * 0.35f, cy - r * 1.4f)
    }
    drawPath(
        path = stemPath,
        color = Color(0xFF78350F),
        style = Stroke(width = maxOf(1.8f, cellSize * 0.12f))
    )

    // 4. Vibrant Green Leaf
    val leafPath = Path().apply {
        moveTo(cx + r * 0.12f, cy - r * 1.0f)
        quadraticBezierTo(cx + r * 0.85f, cy - r * 1.35f, cx + r * 0.9f, cy - r * 0.85f)
        quadraticBezierTo(cx + r * 0.45f, cy - r * 0.75f, cx + r * 0.12f, cy - r * 1.0f)
    }
    drawPath(
        path = leafPath,
        color = Color(0xFF22C55E)
    )
    drawPath(
        path = leafPath,
        color = Color(0xFF15803D),
        style = Stroke(width = 0.8f)
    )
}

/**
 * Animated bonus insect/cricket
 */
private fun DrawScope.drawBonusBug(
    pos: Position,
    startX: Float,
    startY: Float,
    cellSize: Float,
    color: Color,
    legWiggle: Float
) {
    val left = startX + pos.x * cellSize
    val top = startY + pos.y * cellSize

    // Golden beetle body
    drawRoundRect(
        color = Color(0xFFFBBF24),
        topLeft = Offset(left + cellSize * 0.2f, top + cellSize * 0.2f),
        size = Size(cellSize * 0.6f, cellSize * 0.6f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Antennae
    val antOffset = if (legWiggle > 0.5f) 0.08f else 0f
    drawLine(Color(0xFFF59E0B), Offset(left + cellSize * 0.3f, top + cellSize * 0.2f), Offset(left + cellSize * 0.1f, top - cellSize * 0.15f + antOffset), 1.6f)
    drawLine(Color(0xFFF59E0B), Offset(left + cellSize * 0.7f, top + cellSize * 0.2f), Offset(left + cellSize * 0.9f, top - cellSize * 0.15f - antOffset), 1.6f)

    // Legs
    val legY = if (legWiggle > 0.5f) 0.08f else (-0.08f)
    drawLine(Color(0xFFD97706), Offset(left, top + cellSize * (0.3f + legY)), Offset(left + cellSize, top + cellSize * (0.3f - legY)), 1.5f)
    drawLine(Color(0xFFD97706), Offset(left, top + cellSize * (0.7f - legY)), Offset(left + cellSize, top + cellSize * (0.7f + legY)), 1.5f)
}

/**
 * Chunky, bold snake body segment with smooth rounded corners
 */
private fun DrawScope.drawChunkySnakeSegment(
    segment: Position,
    startX: Float,
    startY: Float,
    cellSize: Float,
    color: Color,
    isTail: Boolean
) {
    val left = startX + segment.x * cellSize
    val top = startY + segment.y * cellSize

    if (isTail) {
        val pad = cellSize * 0.18f
        drawRoundRect(
            color = color,
            topLeft = Offset(left + pad, top + pad),
            size = Size(cellSize - pad * 2, cellSize - pad * 2),
            cornerRadius = CornerRadius(cellSize * 0.25f, cellSize * 0.25f)
        )
    } else {
        val pad = 1f
        drawRoundRect(
            color = color,
            topLeft = Offset(left + pad, top + pad),
            size = Size(cellSize - pad * 2, cellSize - pad * 2),
            cornerRadius = CornerRadius(cellSize * 0.22f, cellSize * 0.22f)
        )
        // Embossed bevel highlight
        drawRoundRect(
            color = Color.White.copy(alpha = 0.22f),
            topLeft = Offset(left + pad + 1f, top + pad + 1f),
            size = Size(cellSize - pad * 2 - 2f, cellSize * 0.35f),
            cornerRadius = CornerRadius(cellSize * 0.15f, cellSize * 0.15f)
        )
    }
}

/**
 * Chunky Snake Head with directed dual eyes and animated flicking tongue
 */
private fun DrawScope.drawChunkySnakeHead(
    head: Position,
    direction: Direction,
    startX: Float,
    startY: Float,
    cellSize: Float,
    color: Color,
    phaseActive: Boolean,
    tongueProgress: Float
) {
    val left = startX + head.x * cellSize
    val top = startY + head.y * cellSize
    val pad = 0.5f
    val headSize = cellSize - pad * 2

    // Main Head Block
    drawRoundRect(
        color = if (phaseActive) color.copy(alpha = 0.75f) else color,
        topLeft = Offset(left + pad, top + pad),
        size = Size(headSize, headSize),
        cornerRadius = CornerRadius(headSize * 0.3f, headSize * 0.3f)
    )

    // Animated Flicking Forked Tongue
    val tongueLen = cellSize * 0.7f * tongueProgress
    val tongueColor = Color(0xFFEF4444) // Red tongue
    val tongueThick = maxOf(1.8f, cellSize * 0.16f)

    when (direction) {
        Direction.UP -> {
            drawLine(tongueColor, Offset(left + cellSize * 0.5f, top), Offset(left + cellSize * 0.5f, top - tongueLen), tongueThick)
        }
        Direction.DOWN -> {
            drawLine(tongueColor, Offset(left + cellSize * 0.5f, top + cellSize), Offset(left + cellSize * 0.5f, top + cellSize + tongueLen), tongueThick)
        }
        Direction.LEFT -> {
            drawLine(tongueColor, Offset(left, top + cellSize * 0.5f), Offset(left - tongueLen, top + cellSize * 0.5f), tongueThick)
        }
        Direction.RIGHT -> {
            drawLine(tongueColor, Offset(left + cellSize, top + cellSize * 0.5f), Offset(left + cellSize + tongueLen, top + cellSize * 0.5f), tongueThick)
        }
    }

    // Directed Eyes
    val eyeWhite = Color.White
    val pupil = Color(0xFF0F172A)
    val eyeR = headSize * 0.18f
    val pupilR = eyeR * 0.55f

    when (direction) {
        Direction.UP -> {
            drawCircle(eyeWhite, eyeR, Offset(left + headSize * 0.3f, top + headSize * 0.28f))
            drawCircle(eyeWhite, eyeR, Offset(left + headSize * 0.7f, top + headSize * 0.28f))
            drawCircle(pupil, pupilR, Offset(left + headSize * 0.3f, top + headSize * 0.22f))
            drawCircle(pupil, pupilR, Offset(left + headSize * 0.7f, top + headSize * 0.22f))
        }
        Direction.DOWN -> {
            drawCircle(eyeWhite, eyeR, Offset(left + headSize * 0.3f, top + headSize * 0.72f))
            drawCircle(eyeWhite, eyeR, Offset(left + headSize * 0.7f, top + headSize * 0.72f))
            drawCircle(pupil, pupilR, Offset(left + headSize * 0.3f, top + headSize * 0.78f))
            drawCircle(pupil, pupilR, Offset(left + headSize * 0.7f, top + headSize * 0.78f))
        }
        Direction.LEFT -> {
            drawCircle(eyeWhite, eyeR, Offset(left + headSize * 0.28f, top + headSize * 0.3f))
            drawCircle(eyeWhite, eyeR, Offset(left + headSize * 0.28f, top + headSize * 0.7f))
            drawCircle(pupil, pupilR, Offset(left + headSize * 0.22f, top + headSize * 0.3f))
            drawCircle(pupil, pupilR, Offset(left + headSize * 0.22f, top + headSize * 0.7f))
        }
        Direction.RIGHT -> {
            drawCircle(eyeWhite, eyeR, Offset(left + headSize * 0.72f, top + headSize * 0.3f))
            drawCircle(eyeWhite, eyeR, Offset(left + headSize * 0.72f, top + headSize * 0.7f))
            drawCircle(pupil, pupilR, Offset(left + headSize * 0.78f, top + headSize * 0.3f))
            drawCircle(pupil, pupilR, Offset(left + headSize * 0.78f, top + headSize * 0.7f))
        }
    }
}
