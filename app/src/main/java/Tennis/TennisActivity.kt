package com.example.juegosretro3000.Tennis

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.juegosretro3000.R
import com.example.juegosretro3000.menu.MenuActivity
import android.media.MediaPlayer

class TennisActivity : AppCompatActivity() {

    private lateinit var tvScore: TextView
    private lateinit var btnPause: Button
    private lateinit var btnRestart: Button
    private lateinit var btnSalir: Button
    private lateinit var spinnerBallColor: Spinner
    private lateinit var spinnerBg: Spinner
    private lateinit var gameView: TennisGameView
    private lateinit var tvCountdown: TextView

    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tennis)

        tvCountdown = findViewById(R.id.tvCountdown)
        tvScore = findViewById(R.id.tvScore)
        btnPause = findViewById(R.id.btnPause)
        btnRestart = findViewById(R.id.btnRestart)
        btnSalir = findViewById(R.id.btnSalir)
        spinnerBallColor = findViewById(R.id.spinnerBallColor)
        spinnerBg = findViewById(R.id.spinnerBg)
        gameView = findViewById(R.id.gameView)

        val usuarioActual = intent.getStringExtra("usuario_actual") ?: "Invitado"

        gameView.updatePlayerName(usuarioActual)
        gameView.onScoreUpdate = { player, cpu ->
            tvScore.text = "$usuarioActual: $player  CPU: $cpu"
        }

        mediaPlayer = MediaPlayer.create(this, R.raw.tenismusic)
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()

        btnPause.setOnClickListener {
            gameView.togglePause()
        }

        btnRestart.setOnClickListener {
            startCountdownThenStartGame()
        }

        btnSalir.setOnClickListener {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            val intent = Intent(this, MenuActivity::class.java)
            intent.putExtra("usuario_actual", usuarioActual)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        spinnerBallColor.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                val color = when (position) {
                    0 -> Color.BLACK
                    1 -> Color.RED
                    2 -> Color.BLUE
                    3 -> Color.GREEN
                    4 -> Color.YELLOW
                    else -> Color.BLACK
                }
                gameView.setBallColor(color)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        spinnerBg.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                val bgRes = when (position) {
                    0 -> R.drawable.bg_default
                    1 -> R.drawable.bg1
                    2 -> R.drawable.bg2
                    3 -> R.drawable.bg3
                    else -> R.drawable.bg_default
                }
                gameView.setBackgroundResource(bgRes)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        // Inicia la cuenta regresiva antes de que empiece la partida
        startCountdownThenStartGame()
    }

    private fun startCountdownThenStartGame() {
        // Pausar el juego antes de la cuenta regresiva
        gameView.setPaused(true)
        tvCountdown.visibility = View.VISIBLE
        val countdownNumbers = listOf("3", "2", "1", "¡A jugar!")
        var index = 0

        val handler = Handler(mainLooper)
        fun showNext() {
            tvCountdown.text = countdownNumbers[index]
            index++
            if (index < countdownNumbers.size) {
                handler.postDelayed({ showNext() }, 900)
            } else {
                tvCountdown.visibility = View.GONE
                gameView.restartGame()
                gameView.setPaused(false)
            }
        }
        showNext()
    }

    override fun onPause() {
        super.onPause()
        mediaPlayer?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}