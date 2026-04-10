package com.example.tfg_hija.utils;

import android.util.Patterns;

/**
 * CLASE DE UTILIDAD PARA VALIDACIONES
 * Separa la lógica de negocio de la interfaz gráfica.
 */
public class ValidationUtils {

    // Constructor privado para evitar que se instancie (es una clase estática)
    private ValidationUtils() {}

    /**
     * Comprobamos el formato del correo usando el patrón nativo y optimizado de Android.
     */
    public static boolean isValidEmail(CharSequence target) {
        return (target != null && Patterns.EMAIL_ADDRESS.matcher(target).matches());
    }

    /**
     * Validamos las reglas de seguridad de la contraseña.
     */
    public static String getPasswordError(String password) {
        if (password == null || password.trim().isEmpty()) {
            return "La contraseña no puede estar vacía";
        }
        if (password.length() < 8) {
            return "Mínimo 8 caracteres";
        }

        // Correcto, no hay error
        return null;
    }
}