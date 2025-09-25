package com.example.juegosretro3000.menu

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.example.juegosretro3000.BlackJack.BlackJackActivity
import com.example.juegosretro3000.Memorama.MemoramaActivity
import com.example.juegosretro3000.Tennis.TennisActivity
import com.example.juegosretro3000.Buscaminas.buscaminasActivity
import com.example.juegosretro3000.MainActivity
import com.example.juegosretro3000.R
import com.example.juegosretro3000.snake.snakeActivity
import com.example.juegosretro3000.sudoku.sudokuActivity

class MenuActivity : AppCompatActivity() {
    private var mediaPlayer: MediaPlayer? = null

    // Variable para guardar el usuario actual
    private var usuarioActual: String = "Invitado"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        // OBTIENE EL USUARIO DEL INTENT QUE VIENE DE MainActivity
        usuarioActual = intent.getStringExtra("usuario_actual") ?: "Invitado"

        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer.create(this, R.raw.menumusic)
            mediaPlayer?.isLooping = true
        }
        mediaPlayer?.start()
    }

    override fun onPause() {
        super.onPause()
        mediaPlayer?.pause()
    }

    private fun setupListeners() {
        findViewById<LinearLayout>(R.id.llBlackJack).setOnClickListener {
            val intent = Intent(this, BlackJackActivity::class.java)
            intent.putExtra("usuario_actual", usuarioActual)
            stopMusicAndStartActivity(intent)
        }
        findViewById<LinearLayout>(R.id.llBuscaminas).setOnClickListener {
            val intent = Intent(this, buscaminasActivity::class.java)
            intent.putExtra("usuario_actual", usuarioActual)
            startActivity(intent)
        }
        findViewById<LinearLayout>(R.id.llMemorama).setOnClickListener {
            val intent = Intent(this, MemoramaActivity::class.java)
            intent.putExtra("usuario_actual", usuarioActual)
            startActivity(intent)
        }
        findViewById<LinearLayout>(R.id.llSnake).setOnClickListener {
            val intent = Intent(this, snakeActivity::class.java)
            intent.putExtra("usuario_actual", usuarioActual)
            startActivity(intent)
        }
        findViewById<LinearLayout>(R.id.llSudoku).setOnClickListener {
            val intent = Intent(this, sudokuActivity::class.java)
            intent.putExtra("usuario_actual", usuarioActual)
            startActivity(intent)
        }
        findViewById<LinearLayout>(R.id.llTenis).setOnClickListener {
            val intent = Intent(this, TennisActivity::class.java)
            intent.putExtra("usuario_actual", usuarioActual)
            stopMusicAndStartActivity(intent)
        }
        findViewById<Button>(R.id.btnCerrarSesion).setOnClickListener {
            stopMusicAndStartActivity(Intent(this, MainActivity::class.java))
        }
    }

    private fun stopMusicAndStartActivity(intent: Intent) {
        mediaPlayer?.pause()
        startActivity(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}