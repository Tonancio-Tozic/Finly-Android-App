package com.example.finly.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("FinlyPrefs", Context.MODE_PRIVATE)

    fun saveUserId(uid: String) {
        prefs.edit().putString("user_id", uid).apply()
    }

    fun getUserId(): String? {
        return prefs.getString("user_id", null)
    }

    fun saveUserName(name: String) {
        prefs.edit().putString("user_name", name).apply()
    }

    fun getUserName(): String {
        return prefs.getString("user_name", "Usuario") ?: "Usuario"
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}