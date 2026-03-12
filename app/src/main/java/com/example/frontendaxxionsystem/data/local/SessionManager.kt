package com.example.frontendaxxionsystem.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object SessionManager {

        private const val PREFS_NAME = "seguridad_prefs"
        private lateinit var prefs: SharedPreferences

        fun init(context: Context) {
            prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }

        fun guardarToken(token: String) {
            prefs.edit { putString("jwt_token", token) }
        }

        fun obtenerToken(): String? {
            return prefs.getString("jwt_token", null)
        }

    fun limpiarSesion() {
        prefs.edit { remove("jwt_token") }
    }
}