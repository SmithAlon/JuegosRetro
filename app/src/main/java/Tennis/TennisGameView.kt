package com.example.juegosretro3000.Tennis

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.Toast

class TennisGameView(context: Context, attrs: AttributeSet) : View(context, attrs) {

    private var paused = false
    private var ballColor = Color.WHITE
    private var ballX = 100f
    private var ballY = 100f
    private var ballRadius = 20f
    private var ballVX = 8f
    private var ballVY = 8f
    private var playerScore = 0
    private var cpuScore = 0
    private var paddleX = 200f
    private var paddleWidth = 150f
    private var paddleHeight = 20f
    private var cpuPaddleX = 0f

    var playerName: String = "Invitado"

    var onScoreUpdate: ((Int, Int) -> Unit)? = null

    private val paint = Paint()

    private val gameLoop = object : Runnable {
        override fun run() {
            if (!paused) {
                updateGame()
                invalidate()
            }
            postDelayed(this, 16)
        }
    }

    init {
        post(gameLoop)
    }

    fun setPaused(p: Boolean) {
        paused = p
    }

    fun togglePause() {
        paused = !paused
    }

    fun restartGame() {
        playerScore = 0
        cpuScore = 0
        ballX = width.coerceAtLeast(1) / 2f
        ballY = height.coerceAtLeast(1) / 2f
        ballVX = 8f
        ballVY = 8f
        cpuPaddleX = (width - paddleWidth) / 2f
        onScoreUpdate?.invoke(playerScore, cpuScore)
        invalidate()
    }

    fun setBallColor(color: Int) {
        ballColor = color
        invalidate()
    }

    fun updatePlayerName(name: String?) {
        playerName = name ?: "Invitado"
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // NO se dibuja el marcador ni el nombre aquí
        paint.color = Color.BLUE
        canvas.drawRect(paddleX, height - 60f, paddleX + paddleWidth, height - 60f + paddleHeight, paint)
        paint.color = Color.BLUE
        canvas.drawRect(cpuPaddleX, 40f, cpuPaddleX + paddleWidth, 40f + paddleHeight, paint)
        paint.color = ballColor
        canvas.drawCircle(ballX, ballY, ballRadius, paint)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        ballX = w / 2f
        ballY = h / 2f
        paddleX = (w - paddleWidth) / 2f
        cpuPaddleX = (w - paddleWidth) / 2f
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!paused && event.action == MotionEvent.ACTION_MOVE) {
            paddleX = (event.x - paddleWidth / 2).coerceIn(0f, width - paddleWidth)
        }
        return true
    }

    private fun updateGame() {
        if (paused) return

        ballX += ballVX
        ballY += ballVY

        val cpuError = (20..80).random() * if ((0..1).random() == 0) -1 else 1
        val cpuTarget = (ballX - paddleWidth / 2) + cpuError
        cpuPaddleX += ((cpuTarget - cpuPaddleX) * 0.085f)
        cpuPaddleX = cpuPaddleX.coerceIn(0f, width - paddleWidth)

        if (ballX < ballRadius) {
            ballX = ballRadius
            ballVX *= -1
        }
        if (ballX > width - ballRadius) {
            ballX = width - ballRadius
            ballVX *= -1
        }
        if (ballY + ballRadius > height - 60f &&
            ballX in paddleX..(paddleX + paddleWidth)) {
            ballVY *= -1
            ballY = height - 60f - ballRadius
        }
        if (ballY - ballRadius < 40f + paddleHeight &&
            ballX in cpuPaddleX..(cpuPaddleX + paddleWidth)) {
            ballVY *= -1
            ballY = 40f + paddleHeight + ballRadius
        }

        var roundEnded = false
        if (ballY < 0) {
            playerScore++
            onScoreUpdate?.invoke(playerScore, cpuScore)
            roundEnded = true
        }
        if (ballY > height) {
            cpuScore++
            onScoreUpdate?.invoke(playerScore, cpuScore)
            roundEnded = true
        }

        if (playerScore >= 10 || cpuScore >= 10) {
            val winner = if (playerScore >= 10) playerName else "CPU"
            Toast.makeText(context, "¡$winner ha ganado la partida!", Toast.LENGTH_LONG).show()
            restartGame()
        } else if (roundEnded) {
            resetBall()
        }
    }

    private fun resetBall() {
        ballX = width / 2f
        ballY = height / 2f
        ballVX = if ((0..1).random() == 0) 8f else -8f
        ballVY = if ((0..1).random() == 0) 8f else -8f
        paddleX = (width - paddleWidth) / 2f
        cpuPaddleX = (width - paddleWidth) / 2f
    }
}