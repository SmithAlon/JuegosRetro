package com.example.juegosretro3000

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.InputType
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import android.media.MediaPlayer
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.juegosretro3000.registro.RegistroActivity
import com.example.juegosretro3000.registro.UsuarioManager
import com.example.juegosretro3000.menu.MenuActivity

class MainActivity : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private val PICK_IMAGE_REQUEST = 1
    private val PERMISSION_REQUEST_GALLERY = 2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Start background music
        mediaPlayer = MediaPlayer.create(this, R.raw.loginmusic)
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()

        // Cargar usuarios persistente
        UsuarioManager.cargarUsuarios(this)

        val btnCambiarFoto = findViewById<Button>(R.id.btnCambiarFoto)
        val btnRegistro = findViewById<Button>(R.id.btnRegistro)
        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)
        val btnInvitado = findViewById<Button>(R.id.btnInvitado)
        val imageViewPerfil = findViewById<ImageView>(R.id.imageViewPerfil)
        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etContrasena = findViewById<EditText>(R.id.etContrasena)
        val ivTogglePassword = findViewById<ImageView>(R.id.ivTogglePassword)

        // SharedPreferences para recordar usuario
        val prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val usuarioRecordado = prefs.getString("usuario_actual", "")
        if (!usuarioRecordado.isNullOrEmpty()) {
            etUsuario.setText(usuarioRecordado)
            Toast.makeText(this, "Bienvenido de nuevo, $usuarioRecordado!", Toast.LENGTH_SHORT).show()
        }

        // Mostrar/ocultar contraseña
        var passwordVisible = false
        ivTogglePassword.setOnClickListener {
            passwordVisible = !passwordVisible
            if (passwordVisible) {
                etContrasena.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivTogglePassword.setImageResource(R.drawable.ic_visibility)
            } else {
                etContrasena.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivTogglePassword.setImageResource(R.drawable.ic_visibility_off)
            }
            etContrasena.setSelection(etContrasena.text.length)
        }

        btnCambiarFoto.setOnClickListener {
            if (!tienePermisoGaleria()) {
                pedirPermisoGaleria()
            } else {
                abrirGaleria()
            }
        }

        btnRegistro.setOnClickListener {
            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }

        btnIniciarSesion.setOnClickListener {
            val usuario = etUsuario.text.toString()
            val contrasena = etContrasena.text.toString()
            Log.d("MainActivity", "Usuario: $usuario, Contraseña: $contrasena")
            if (usuario.isNotEmpty() && contrasena.isNotEmpty()) {
                val usuarioEncontrado = UsuarioManager.usuarios.find {
                    it.usuario == usuario && it.contrasena == contrasena
                }
                Log.d("MainActivity", "Usuario encontrado: $usuarioEncontrado")
                if (usuarioEncontrado != null) {
                    prefs.edit().putString("usuario_actual", usuario).apply()
                    Toast.makeText(this, "¡Bienvenido $usuario!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MenuActivity::class.java)
                    // Detener la música SOLO al ir al menú
                    mediaPlayer?.stop()
                    mediaPlayer?.release()
                    mediaPlayer = null
                    // PASA EL USUARIO AL MENÚ
                    intent.putExtra("usuario_actual", usuario)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Ingresa usuario y contraseña", Toast.LENGTH_SHORT).show()
            }
        }

        btnInvitado.setOnClickListener {
            Toast.makeText(this, "Ingresaste como invitado", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MenuActivity::class.java)
            // Detener la música SOLO al ir al menú
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            // PASA "Invitado" AL MENÚ
            intent.putExtra("usuario_actual", "Invitado")
            startActivity(intent)
        }
    }

    private fun tienePermisoGaleria(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_MEDIA_IMAGES
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun pedirPermisoGaleria() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_MEDIA_IMAGES),
                PERMISSION_REQUEST_GALLERY
            )
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                PERMISSION_REQUEST_GALLERY
            )
        }
    }

    private fun abrirGaleria() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val imageViewPerfil = findViewById<ImageView>(R.id.imageViewPerfil)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            val imageUri: Uri? = data.data
            imageViewPerfil.setImageURI(imageUri)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_GALLERY) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                abrirGaleria()
            } else {
                Toast.makeText(this, "Permiso denegado para acceder a la galería", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        // Pausar la música al ir a segundo plano (si no está detenida por cambio de actividad)
        mediaPlayer?.pause()
    }

    override fun onResume() {
        super.onResume()
        // Reanudar la música al volver a primer plano (si no está detenida por cambio de actividad)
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
        // Solo liberar el MediaPlayer si aún existe (no lo liberamos al navegar a menú, solo si el usuario cierra la app desde login)
        mediaPlayer?.release()
        mediaPlayer = null
    }
}