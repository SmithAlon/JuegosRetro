package com.example.juegosretro3000.snake

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Point
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

class SnakeGameView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    interface GameOverListener {
        fun onGameOver(score: Int)
        fun onScoreChanged(score: Int)
        fun onGameStateChanged(state: GameState) // Nueva callback para cambios de estado
    }

    // Enum para manejar mejor los estados del juego
    enum class GameState {
        READY,      // Listo para empezar
        RUNNING,    // Juego en marcha
        PAUSED,     // Juego pausado
        GAME_OVER   // Juego terminado
    }

    var gameOverListener: GameOverListener? = null

    // Ajustar el tamaño de celda y grid para que coincida con el contenedor
    private var cellSize = 0
    private var gridWidth = 0
    private var gridHeight = 0

    private var snake = mutableListOf<Point>()
    private var direction = Direction.RIGHT
    private var nextDirection = Direction.RIGHT
    private var food = Point(5, 5)
    private var score = 0

    // Reemplazar múltiples booleanos con un único estado
    private var gameState = GameState.READY
    private var gameOverHandled = false

    private val handler = Handler(Looper.getMainLooper())
    private var updateDelay = 200L
    private val gameRunnable = object : Runnable {
        override fun run() {
            if (gameState == GameState.RUNNING) {
                update()
                handler.postDelayed(this, updateDelay)
            }
        }
    }

    private val snakePaint = Paint().apply {
        color = Color.rgb(53, 92, 58)
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val snakeHeadPaint = Paint().apply {
        color = Color.rgb(40, 70, 45)
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val foodPaint = Paint().apply {
        color = Color.rgb(255, 243, 0)
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val bgPaint = Paint().apply {
        color = Color.rgb(138, 172, 91)
        style = Paint.Style.FILL
    }
    private val gridPaint = Paint().apply {
        color = Color.argb(30, 0, 0, 0)
        strokeWidth = 1f
        style = Paint.Style.STROKE
    }
    private val textPaint = Paint().apply {
        color = Color.rgb(53, 92, 58)
        textSize = 64f
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
    private val gameOverBgPaint = Paint().apply {
        color = Color.argb(200, 194, 194, 163)
        style = Paint.Style.FILL
    }

    enum class Direction { UP, DOWN, LEFT, RIGHT }

    init {
        isFocusable = true
        isFocusableInTouchMode = true
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // Calcular el tamaño de celda basado en el tamaño real del view
        // Usar 17 celdas para un área de juego cuadrada
        val gridSize = 17
        cellSize = minOf(w, h) / gridSize
        gridWidth = w / cellSize
        gridHeight = h / cellSize

        // Reiniciar el juego con las nuevas dimensiones
        startGame()
    }

    fun startGame() {
        handler.removeCallbacksAndMessages(null)

        // Inicializar la serpiente en el centro del área de juego
        if (gridWidth > 0 && gridHeight > 0) {
            snake = mutableListOf(Point(gridWidth / 2, gridHeight / 2))
            food = generateRandomFood()
        }

        direction = Direction.RIGHT
        nextDirection = Direction.RIGHT
        score = 0
        gameOverHandled = false
        updateDelay = 200L

        // Establecer estado inicial y notificar
        setGameState(GameState.READY)

        gameOverListener?.onScoreChanged(score)
        invalidate()
    }

    private fun setGameState(newState: GameState) {
        if (gameState != newState) {
            gameState = newState
            gameOverListener?.onGameStateChanged(newState)
        }
    }

    fun setDirectionAndStart(newDirection: Direction) {
        if (gameState == GameState.GAME_OVER) return

        // Si el juego está pausado, no cambiar dirección pero permitir iniciar
        if (gameState == GameState.PAUSED) return

        // Verificar que no sea dirección opuesta
        val isValidDirection = when (direction) {
            Direction.UP -> newDirection != Direction.DOWN
            Direction.DOWN -> newDirection != Direction.UP
            Direction.LEFT -> newDirection != Direction.RIGHT
            Direction.RIGHT -> newDirection != Direction.LEFT
        }

        if (isValidDirection) {
            nextDirection = newDirection

            // Iniciar el juego si no ha empezado
            if (gameState == GameState.READY) {
                setGameState(GameState.RUNNING)
                handler.removeCallbacksAndMessages(null)
                handler.post(gameRunnable)
            }
        }
    }

    fun togglePause() {
        when (gameState) {
            GameState.RUNNING -> {
                setGameState(GameState.PAUSED)
                handler.removeCallbacksAndMessages(null)
            }
            GameState.PAUSED -> {
                setGameState(GameState.RUNNING)
                handler.post(gameRunnable)
            }
            else -> {
                // No hacer nada si el juego no está corriendo o pausado
            }
        }
        invalidate()
    }

    private fun update() {
        if (gameState != GameState.RUNNING) return

        // Actualizar dirección
        direction = nextDirection

        // Calcular nueva posición de la cabeza
        val currentHead = snake.first()
        val newHead = when (direction) {
            Direction.UP -> Point(currentHead.x, currentHead.y - 1)
            Direction.DOWN -> Point(currentHead.x, currentHead.y + 1)
            Direction.LEFT -> Point(currentHead.x - 1, currentHead.y)
            Direction.RIGHT -> Point(currentHead.x + 1, currentHead.y)
        }

        // Verificar colisión con paredes
        if (newHead.x < 0 || newHead.x >= gridWidth ||
            newHead.y < 0 || newHead.y >= gridHeight) {
            endGame()
            return
        }

        // Verificar colisión con el propio cuerpo
        if (snake.any { it.x == newHead.x && it.y == newHead.y }) {
            endGame()
            return
        }

        // Mover la serpiente
        snake.add(0, newHead)

        // Verificar si come comida
        if (newHead.x == food.x && newHead.y == food.y) {
            score += 10
            food = generateRandomFood()
            gameOverListener?.onScoreChanged(score)

            // Aumentar velocidad cada 50 puntos
            if (score % 50 == 0 && updateDelay > 100) {
                updateDelay -= 10
            }
        } else {
            // Si no come, quitar la cola
            snake.removeAt(snake.lastIndex)
        }

        invalidate()
    }

    private fun endGame() {
        if (gameOverHandled) return

        gameOverHandled = true
        setGameState(GameState.GAME_OVER)
        handler.removeCallbacksAndMessages(null)
        gameOverListener?.onGameOver(score)
        invalidate()
    }

    private fun generateRandomFood(): Point {
        if (gridWidth <= 0 || gridHeight <= 0) {
            return Point(0, 0)
        }

        var newFood: Point
        var attempts = 0
        val maxAttempts = gridWidth * gridHeight

        do {
            newFood = Point(Random.nextInt(gridWidth), Random.nextInt(gridHeight))
            attempts++

            // Evitar bucle infinito si la serpiente llena todo el tablero
            if (attempts > maxAttempts) {
                endGame()
                return Point(0, 0)
            }
        } while (snake.any { it.x == newFood.x && it.y == newFood.y })

        return newFood
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            if (gameState == GameState.GAME_OVER) {
                startGame()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (cellSize == 0) return

        // Dibujar fondo
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Dibujar cuadrícula (opcional, para debug)
        for (i in 0..gridWidth) {
            val x = i * cellSize.toFloat()
            canvas.drawLine(x, 0f, x, height.toFloat(), gridPaint)
        }
        for (j in 0..gridHeight) {
            val y = j * cellSize.toFloat()
            canvas.drawLine(0f, y, width.toFloat(), y, gridPaint)
        }

        // Dibujar serpiente
        snake.forEachIndexed { index, segment ->
            val paint = if (index == 0) snakeHeadPaint else snakePaint
            val left = segment.x * cellSize.toFloat()
            val top = segment.y * cellSize.toFloat()
            val right = left + cellSize.toFloat()
            val bottom = top + cellSize.toFloat()

            // Dibujar con un pequeño margen para ver la cuadrícula
            canvas.drawRect(
                left + 1,
                top + 1,
                right - 1,
                bottom - 1,
                paint
            )
        }

        // Dibujar comida
        val foodCenterX = food.x * cellSize.toFloat() + cellSize / 2f
        val foodCenterY = food.y * cellSize.toFloat() + cellSize / 2f
        canvas.drawCircle(
            foodCenterX,
            foodCenterY,
            cellSize / 2f * 0.7f,
            foodPaint
        )

        // Dibujar PAUSED si está pausado
        if (gameState == GameState.PAUSED) {
            val centerX = width / 2f
            val centerY = height / 2f
            canvas.drawText("PAUSED", centerX, centerY, textPaint)
        }

        // Dibujar GAME OVER
        if (gameState == GameState.GAME_OVER) {
            val centerX = width / 2f
            val centerY = height / 2f
            val rectWidth = width * 0.9f
            val rectHeight = height * 0.4f

            canvas.drawRoundRect(
                centerX - rectWidth / 2,
                centerY - rectHeight / 2,
                centerX + rectWidth / 2,
                centerY + rectHeight / 2,
                32f, 32f,
                gameOverBgPaint
            )

            canvas.drawText("GAME OVER", centerX, centerY - 20f, textPaint)

            val scorePaint = Paint().apply {
                color = Color.rgb(53, 92, 58)
                textSize = 48f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            canvas.drawText("Score: $score", centerX, centerY + 40f, scorePaint)

            val tapPaint = Paint().apply {
                color = Color.rgb(53, 92, 58)
                textSize = 36f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            canvas.drawText("Tap to restart", centerX, centerY + 100f, tapPaint)
        }
    }

    // Métodos de conveniencia para la Activity
    fun getCurrentScore(): Int = score
    fun isPaused(): Boolean = gameState == GameState.PAUSED
    fun isGameOver(): Boolean = gameState == GameState.GAME_OVER
    fun isRunning(): Boolean = gameState == GameState.RUNNING
    fun getGameState(): GameState = gameState

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        handler.removeCallbacksAndMessages(null)
    }
}