package com.example.juegosretro3000.registro

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object UsuarioManager {
    var usuarios = ArrayList<Usuario>()

    fun guardarUsuarios(context: Context) {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val json = Gson().toJson(usuarios)
        editor.putString("usuarios_lista", json)
        editor.apply()
    }

    fun cargarUsuarios(context: Context) {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val json = prefs.getString("usuarios_lista", "[]")
        val type = object : TypeToken<ArrayList<Usuario>>() {}.type
        usuarios = Gson().fromJson(json, type)
    }
}

data class Usuario(
    val usuario: String,
    val correo: String,
    val contrasena: String
)