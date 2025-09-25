package com.example.juegosretro3000.snake

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.media.MediaPlayer
import androidx.appcompat.app.AppCompatActivity
import com.example.juegosretro3000.R
import com.example.juegosretro3000.menu.MenuActivity

class snakeActivity : AppCompatActivity() {
    private lateinit var snakeGameView: SnakeGameView
    private lateinit var btnPause: Button
    private lateinit var scoreText: TextView
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_snake)

        val container = findViewById<android.widget.FrameLayout>(R.id.game_container)
        snakeGameView = SnakeGameView(this)
        container.addView(snakeGameView)

        btnPause = findViewById(R.id.btn_pause)
        scoreText = findViewById(R.id.score_text)

        // Configurar el listener del juego con el nuevo callback onGameStateChanged
        snakeGameView.gameOverListener = object : SnakeGameView.GameOverListener {
            override fun onGameOver(score: Int) {
                runOnUiThread {
                    // Ya no necesitamos ocultar el botón aquí,
                    // se manejará en onGameStateChanged
                    // Opcionalmente, puedes mostrar un diálogo o hacer algo más
                }
            }

            override fun onScoreChanged(score: Int) {
                runOnUiThread {
                    scoreText.text = "Score: $score"
                }
            }

            // NUEVO: Implementar el callback de cambio de estado
            override fun onGameStateChanged(state: SnakeGameView.GameState) {
                runOnUiThread {
                    when (state) {
                        SnakeGameView.GameState.READY -> {
                            // Juego listo pero no iniciado - ocultar botón de pausa
                            btnPause.visibility = View.GONE
                            btnPause.text = "Pause"
                            scoreText.text = "Score: 0"
                        }
                        SnakeGameView.GameState.RUNNING -> {
                            // Juego en marcha - mostrar botón de pausa
                            btnPause.visibility = View.VISIBLE
                            btnPause.text = "Pause"
                        }
                        SnakeGameView.GameState.PAUSED -> {
                            // Juego pausado - mantener botón visible con texto "Resume"
                            btnPause.visibility = View.VISIBLE
                            btnPause.text = "Resume"
                        }
                        SnakeGameView.GameState.GAME_OVER -> {
                            // Juego terminado - ocultar botón de pausa
                            btnPause.visibility = View.GONE
                        }
                    }
                }
            }
        }

        // Configurar el botón de pausa
        btnPause.setOnClickListener {
            snakeGameView.togglePause()
            // El cambio de texto del botón se manejará en onGameStateChanged
        }

        // Botones de dirección (sin detener el snake al soltar)
        setDirectionButtonTouch(findViewById(R.id.btn_up), SnakeGameView.Direction.UP)
        setDirectionButtonTouch(findViewById(R.id.btn_down), SnakeGameView.Direction.DOWN)
        setDirectionButtonTouch(findViewById(R.id.btn_left), SnakeGameView.Direction.LEFT)
        setDirectionButtonTouch(findViewById(R.id.btn_right), SnakeGameView.Direction.RIGHT)

        // Configurar música de fondo
        mediaPlayer = MediaPlayer.create(this, R.raw.snakemusic)
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()

        // Botón de salida
        findViewById<Button>(R.id.btn_exit).setOnClickListener {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            val intent = Intent(this, MenuActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        // Ocultar el botón de pausa inicialmente (el juego empieza en estado READY)
        btnPause.visibility = View.GONE
    }

    private fun setDirectionButtonTouch(btn: Button, dir: SnakeGameView.Direction) {
        btn.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                snakeGameView.setDirectionAndStart(dir)
                // Cuando se presiona un botón de dirección por primera vez,
                // el juego cambiará a RUNNING y se mostrará el botón de pausa
                // automáticamente a través de onGameStateChanged
            }
            true // No se detiene al soltar
        }
    }

    override fun onPause() {
        super.onPause()
        // Pausar el juego solo si está en marcha
        if (snakeGameView.getGameState() == SnakeGameView.GameState.RUNNING) {
            snakeGameView.togglePause()
        }
        // Pausar la música
        mediaPlayer?.pause()
    }

    override fun onResume() {
        super.onResume()
        // Reanudar la música si el juego no está en GAME_OVER
        if (snakeGameView.getGameState() != SnakeGameView.GameState.GAME_OVER) {
            mediaPlayer?.start()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onBackPressed() {
        // Opcional: Pausar el juego al presionar back si está corriendo
        if (snakeGameView.getGameState() == SnakeGameView.GameState.RUNNING) {
            snakeGameView.togglePause()
        } else {
            super.onBackPressed()
        }
    }
}