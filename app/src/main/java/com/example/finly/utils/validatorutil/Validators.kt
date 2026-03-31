package com.example.finly.utils.validatorutil

import android.util.Patterns

/**
 * Extension function para validar emails.
 */
fun String.isValidEmail(): Boolean {
    return this.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

/**
 * Validación de contraseña básica.
 */
fun String.isValidPassword(): Boolean {
    return this.length >= 6
}
