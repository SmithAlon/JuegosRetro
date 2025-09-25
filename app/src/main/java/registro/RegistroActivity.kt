package com.example.juegosretro3000.registro

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.TextView
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import android.media.MediaPlayer
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.juegosretro3000.R

class RegistroActivity : AppCompatActivity() {
    private var mediaPlayer: MediaPlayer? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)
        // Start background music
        mediaPlayer = MediaPlayer.create(this, R.raw.registromusic)
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()

        // Animación de entrada del CardView
        val cardRegistro = findViewById<CardView>(R.id.cardRegistro)
        cardRegistro.alpha = 0f
        cardRegistro.translationY = 60f
        cardRegistro.post {
            val anim = AnimationUtils.loadAnimation(this, R.anim.anim_fade_in_up)
            cardRegistro.startAnimation(anim)
            cardRegistro.alpha = 1f
            cardRegistro.translationY = 0f
        }

        val etNuevoUsuario = findViewById<EditText>(R.id.etNuevoUsuario)
        val etNuevoCorreo = findViewById<EditText>(R.id.etNuevoCorreo)
        val etNuevaContrasena = findViewById<EditText>(R.id.etNuevaContrasena)
        val btnRegistrarUsuario = findViewById<Button>(R.id.btnRegistrarUsuario)
        val ivTogglePasswordRegistro = findViewById<ImageView>(R.id.ivTogglePasswordRegistro)

        // Mostrar/ocultar contraseña
        var passwordVisible = false
        ivTogglePasswordRegistro.setOnClickListener {
            passwordVisible = !passwordVisible
            if (passwordVisible) {
                etNuevaContrasena.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivTogglePasswordRegistro.setImageResource(R.drawable.ic_visibility)
            } else {
                etNuevaContrasena.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivTogglePasswordRegistro.setImageResource(R.drawable.ic_visibility_off)
            }
            etNuevaContrasena.setSelection(etNuevaContrasena.text.length)
        }

        btnRegistrarUsuario.setOnClickListener {
            val bounce = AnimationUtils.loadAnimation(this, R.anim.anim_bounce)
            btnRegistrarUsuario.startAnimation(bounce)

            val usuario = etNuevoUsuario.text.toString()
            val correo = etNuevoCorreo.text.toString()
            val contrasena = etNuevaContrasena.text.toString()

            // Guardar el usuario en el array del singleton
            UsuarioManager.usuarios.add(
                Usuario(
                    usuario = usuario,
                    correo = correo,
                    contrasena = contrasena
                )
            )
            // Guardar usuarios de forma persistente
            UsuarioManager.guardarUsuarios(this)

            // Mostrar pop-up de bienvenida y espera
            mostrarPopupBienvenida(usuario)
        }
    }

    private fun mostrarPopupBienvenida(usuario: String) {
        val mensaje = "¡Hola $usuario!\n\nBienvenido a Juegos Retro 3000.\nGracias por registrarte. Esperamos que disfrutes de nuestros juegos."
        val dialogView = layoutInflater.inflate(R.layout.dialog_bienvenida, null)

        val tvTitulo = dialogView.findViewById<TextView>(R.id.tvBienvenidaTitulo)
        val tvMensaje = dialogView.findViewById<TextView>(R.id.tvBienvenidaMensaje)

        tvTitulo.text = "¡Bienvenido!"
        tvMensaje.text = mensaje

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialog.show()

        Handler(Looper.getMainLooper()).postDelayed({
            if (dialog.isShowing) dialog.dismiss()
            Toast.makeText(this, "¡Registrado correctamente!", Toast.LENGTH_SHORT).show()
            finish()
        }, 2500)
    }
    override fun onPause() {
        super.onPause()
        // Pausar la música al ir a segundo plano
        mediaPlayer?.pause()
    }

    override fun onResume() {
        super.onResume()
        // Reanudar la música al volver a primer plano
        mediaPlayer?.let {
            try {
                if (!it.isPlaying) {
                    it.start()
                }
            } catch (_: Exception) {}
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Liberar el MediaPlayer al destruir la actividad
        mediaPlayer?.release()
        mediaPlayer = null
    }
}