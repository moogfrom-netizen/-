package com.example.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.MatrixEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private enum class SnakeDir { UP, DOWN, LEFT, RIGHT }

@Composable
fun CyberSnakeGame(
    bestScore: Int,
    rootBoostEnabled: Boolean,
    onScoreUpdated: (Int) -> Unit
) {
    val gridSize = 14
    var snake by remember { mutableStateOf(listOf(7 to 7, 6 to 7, 5 to 7)) }
    var dir by remember { mutableStateOf(SnakeDir.RIGHT) }
    var food by remember { mutableStateOf(10 to 7) }
    var score by remember { mutableIntStateOf(0) }
    var isGameOver by remember { mutableStateOf(false) }

    fun resetGame() {
        snake = listOf(7 to 7, 6 to 7, 5 to 7)
        dir = SnakeDir.RIGHT
        food = Random.nextInt(gridSize) to Random.nextInt(gridSize)
        score = 0
        isGameOver = false
    }

    LaunchedEffect(isGameOver) {
        while (!isGameOver) {
            delay(if (rootBoostEnabled) 145L else 180L)
            val head = snake.first()
            val next = when (dir) {
                SnakeDir.UP -> head.first to (head.second - 1 + gridSize) % gridSize
                SnakeDir.DOWN -> head.first to (head.second + 1) % gridSize
                SnakeDir.LEFT -> (head.first - 1 + gridSize) % gridSize to head.second
                SnakeDir.RIGHT -> (head.first + 1) % gridSize to head.second
            }
            if (snake.contains(next)) {
                isGameOver = true
                onScoreUpdated(score)
            } else {
                val ate = next == food
                val updated = listOf(next) + if (ate) snake else snake.dropLast(1)
                snake = updated
                if (ate) {
                    val points = if (rootBoostEnabled) 20 else 10
                    score += points
                    onScoreUpdated(score)
                    var candidate = Random.nextInt(gridSize) to Random.nextInt(gridSize)
                    while (updated.contains(candidate)) {
                        candidate = Random.nextInt(gridSize) to Random.nextInt(gridSize)
                    }
                    food = candidate
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "คะแนน: $score",
                style = MaterialTheme.typography.labelMedium,
                color = MatrixEmerald
            )
            if (rootBoostEnabled) {
                Text(
                    text = "ROOT MOD 2X",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberBoost
                )
            }
            Text(
                text = "สูงสุด: ${maxOf(bestScore, score)}",
                style = MaterialTheme.typography.labelMedium,
                color = ElectricCyan
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, MatrixEmerald.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                .background(Color(0xFF050A12))
                .pointerInput(dir, isGameOver) {
                    var totalDrag = Offset.Zero
                    detectDragGestures(
                        onDragStart = { totalDrag = Offset.Zero },
                        onDrag = { _, dragAmount -> totalDrag += dragAmount },
                        onDragEnd = {
                            if (abs(totalDrag.x) > abs(totalDrag.y)) {
                                if (totalDrag.x > 20f && dir != SnakeDir.LEFT) dir = SnakeDir.RIGHT
                                else if (totalDrag.x < -20f && dir != SnakeDir.RIGHT) dir = SnakeDir.LEFT
                            } else {
                                if (totalDrag.y > 20f && dir != SnakeDir.UP) dir = SnakeDir.DOWN
                                else if (totalDrag.y < -20f && dir != SnakeDir.DOWN) dir = SnakeDir.UP
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val cellW = size.width / gridSize
                val cellH = size.height / gridSize
                for (i in 1 until gridSize) {
                    drawLine(
                        color = Color(0xFF102033),
                        start = Offset(i * cellW, 0f),
                        end = Offset(i * cellW, size.height),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = Color(0xFF102033),
                        start = Offset(0f, i * cellH),
                        end = Offset(size.width, i * cellH),
                        strokeWidth = 1f
                    )
                }

                // Draw food
                drawCircle(
                    color = AmberBoost,
                    radius = minOf(cellW, cellH) * 0.36f,
                    center = Offset((food.first + 0.5f) * cellW, (food.second + 0.5f) * cellH)
                )

                // Draw snake
                snake.forEachIndexed { idx, segment ->
                    val segColor = if (idx == 0) MatrixEmerald else ElectricCyan.copy(alpha = 0.85f)
                    drawRoundRect(
                        color = segColor,
                        topLeft = Offset(segment.first * cellW + 2f, segment.second * cellH + 2f),
                        size = Size(cellW - 4f, cellH - 4f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }

            if (isGameOver) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianBg.copy(alpha = 0.92f))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "จบเกม!",
                        style = MaterialTheme.typography.titleLarge,
                        color = CoralAlert
                    )
                    Text(
                        text = "ได้ $score คะแนน",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { resetGame() },
                        colors = ButtonDefaults.buttonColors(containerColor = MatrixEmerald),
                        modifier = Modifier.testTag("snake_restart_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("เล่นอีกครั้ง", color = ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Accessible D-Pad controls
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            FilledTonalIconButton(
                onClick = { if (dir != SnakeDir.DOWN) dir = SnakeDir.UP },
                colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = ElevatedCard)
            ) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "ขึ้น", tint = MatrixEmerald)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                FilledTonalIconButton(
                    onClick = { if (dir != SnakeDir.RIGHT) dir = SnakeDir.LEFT },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = ElevatedCard)
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "ซ้าย", tint = MatrixEmerald)
                }
                FilledTonalIconButton(
                    onClick = { if (dir != SnakeDir.UP) dir = SnakeDir.DOWN },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = ElevatedCard)
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "ลง", tint = MatrixEmerald)
                }
                FilledTonalIconButton(
                    onClick = { if (dir != SnakeDir.LEFT) dir = SnakeDir.RIGHT },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = ElevatedCard)
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "ขวา", tint = MatrixEmerald)
                }
            }
        }
    }
}

private data class BrickItem(val row: Int, val col: Int, val alive: Boolean, val color: Color)

@Composable
fun NeonBrickGame(
    bestScore: Int,
    rootBoostEnabled: Boolean,
    onScoreUpdated: (Int) -> Unit
) {
    var paddleX by remember { mutableFloatStateOf(0.5f) }
    var ballX by remember { mutableFloatStateOf(0.5f) }
    var ballY by remember { mutableFloatStateOf(0.75f) }
    var velX by remember { mutableFloatStateOf(0.014f) }
    var velY by remember { mutableFloatStateOf(-0.016f) }
    var score by remember { mutableIntStateOf(0) }
    var isGameOver by remember { mutableStateOf(false) }

    val bricks = remember {
        mutableStateListOf<BrickItem>().apply {
            val colors = listOf(CoralAlert, AmberBoost, ElectricCyan, MatrixEmerald)
            for (r in 0 until 4) {
                for (c in 0 until 5) {
                    add(BrickItem(r, c, true, colors[r]))
                }
            }
        }
    }

    fun resetGame() {
        paddleX = 0.5f
        ballX = 0.5f
        ballY = 0.75f
        velX = 0.014f
        velY = -0.016f
        score = 0
        isGameOver = false
        bricks.clear()
        val colors = listOf(CoralAlert, AmberBoost, ElectricCyan, MatrixEmerald)
        for (r in 0 until 4) {
            for (c in 0 until 5) {
                bricks.add(BrickItem(r, c, true, colors[r]))
            }
        }
    }

    LaunchedEffect(isGameOver) {
        while (!isGameOver) {
            delay(16L)
            var nx = ballX + velX
            var ny = ballY + velY
            if (nx <= 0.03f || nx >= 0.97f) {
                velX = -velX
                nx = nx.coerceIn(0.03f, 0.97f)
            }
            if (ny <= 0.03f) {
                velY = -velY
                ny = 0.03f
            }

            // Paddle collision
            val paddleHalf = if (rootBoostEnabled) 0.17f else 0.13f
            if (ny >= 0.86f && ny <= 0.91f && abs(nx - paddleX) <= paddleHalf && velY > 0f) {
                velY = -abs(velY)
                velX = ((nx - paddleX) / paddleHalf) * 0.022f
            }

            // Brick collision
            for (i in bricks.indices) {
                val b = bricks[i]
                if (!b.alive) continue
                val left = b.col * 0.19f + 0.03f
                val right = left + 0.17f
                val top = b.row * 0.07f + 0.07f
                val bottom = top + 0.05f
                if (nx in left..right && ny in top..bottom) {
                    bricks[i] = b.copy(alive = false)
                    velY = -velY
                    score += if (rootBoostEnabled) 30 else 15
                    onScoreUpdated(score)
                    break
                }
            }

            if (bricks.none { it.alive }) {
                val colors = listOf(CoralAlert, AmberBoost, ElectricCyan, MatrixEmerald)
                for (r in 0 until 4) {
                    for (c in 0 until 5) {
                        bricks.add(BrickItem(r, c, true, colors[r]))
                    }
                }
            }

            if (ny > 0.98f) {
                isGameOver = true
                onScoreUpdated(score)
            } else {
                ballX = nx
                ballY = ny
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("คะแนน: $score", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
            Text("ลากนิ้วเพื่อเลื่อนแท่น", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text("สูงสุด: ${maxOf(bestScore, score)}", style = MaterialTheme.typography.labelMedium, color = MatrixEmerald)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, ElectricCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                .background(Color(0xFF050A12))
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        paddleX = (paddleX + dragAmount / size.width).coerceIn(0.14f, 0.86f)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                bricks.forEach { b ->
                    if (b.alive) {
                        val left = (b.col * 0.19f + 0.03f) * size.width
                        val top = (b.row * 0.07f + 0.07f) * size.height
                        drawRoundRect(
                            color = b.color,
                            topLeft = Offset(left, top),
                            size = Size(0.17f * size.width, 0.05f * size.height),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                    }
                }
                val paddleHalf = (if (rootBoostEnabled) 0.17f else 0.13f) * size.width
                drawRoundRect(
                    color = MatrixEmerald,
                    topLeft = Offset(paddleX * size.width - paddleHalf, 0.88f * size.height),
                    size = Size(paddleHalf * 2f, 16f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawCircle(
                    color = Color.White,
                    radius = 12f,
                    center = Offset(ballX * size.width, ballY * size.height)
                )
            }

            if (isGameOver) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianBg.copy(alpha = 0.92f))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("บอลตกแล้ว!", style = MaterialTheme.typography.titleLarge, color = CoralAlert)
                    Text("ได้ $score คะแนน", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { resetGame() },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
                    ) {
                        Text("เริ่มใหม่", color = ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class SpaceObstacle(val x: Float, val y: Float, val isBonus: Boolean)

@Composable
fun SpaceDodgeGame(
    bestScore: Int,
    rootShieldEnabled: Boolean,
    onScoreUpdated: (Int) -> Unit
) {
    var shipX by remember { mutableFloatStateOf(0.5f) }
    var score by remember { mutableIntStateOf(0) }
    var shieldCharges by remember { mutableIntStateOf(if (rootShieldEnabled) 1 else 0) }
    var isGameOver by remember { mutableStateOf(false) }
    val objects = remember { mutableStateListOf<SpaceObstacle>() }

    fun resetGame() {
        shipX = 0.5f
        score = 0
        shieldCharges = if (rootShieldEnabled) 1 else 0
        isGameOver = false
        objects.clear()
    }

    LaunchedEffect(isGameOver) {
        var tick = 0
        while (!isGameOver) {
            delay(24L)
            tick++
            if (tick % 14 == 0) {
                objects.add(
                    SpaceObstacle(
                        x = Random.nextFloat().coerceIn(0.08f, 0.92f),
                        y = -0.05f,
                        isBonus = Random.nextInt(5) == 0
                    )
                )
            }
            val updated = mutableListOf<SpaceObstacle>()
            for (obj in objects) {
                val ny = obj.y + 0.018f
                val hit = ny in 0.80f..0.90f && abs(obj.x - shipX) < 0.08f
                if (hit) {
                    if (obj.isBonus) {
                        score += 50
                        onScoreUpdated(score)
                    } else if (shieldCharges > 0) {
                        shieldCharges--
                    } else {
                        isGameOver = true
                        onScoreUpdated(score)
                    }
                } else if (ny < 1.05f) {
                    updated.add(obj.copy(y = ny))
                }
            }
            objects.clear()
            objects.addAll(updated)
            if (tick % 10 == 0 && !isGameOver) {
                score += 5
                onScoreUpdated(score)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("คะแนน: $score", style = MaterialTheme.typography.labelMedium, color = AmberBoost)
            if (shieldCharges > 0) {
                Text("SHIELD x$shieldCharges", style = MaterialTheme.typography.labelSmall, color = MatrixEmerald)
            }
            Text("สูงสุด: ${maxOf(bestScore, score)}", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, AmberBoost.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                .background(Color(0xFF040711))
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        shipX = (shipX + dragAmount / size.width).coerceIn(0.08f, 0.92f)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                objects.forEach { obj ->
                    drawCircle(
                        color = if (obj.isBonus) MatrixEmerald else CoralAlert,
                        radius = if (obj.isBonus) 14f else 18f,
                        center = Offset(obj.x * size.width, obj.y * size.height)
                    )
                }
                val cx = shipX * size.width
                val cy = 0.85f * size.height
                if (shieldCharges > 0) {
                    drawCircle(
                        color = MatrixEmerald.copy(alpha = 0.5f),
                        radius = 34f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 4f)
                    )
                }
                drawRoundRect(
                    color = ElectricCyan,
                    topLeft = Offset(cx - 22f, cy - 16f),
                    size = Size(44f, 32f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }

            if (isGameOver) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianBg.copy(alpha = 0.92f))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("ยานชนอุกกาบาต!", style = MaterialTheme.typography.titleLarge, color = CoralAlert)
                    Text("ได้ $score คะแนน", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { resetGame() },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberBoost)
                    ) {
                        Text("บินอีกครั้ง", color = ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
