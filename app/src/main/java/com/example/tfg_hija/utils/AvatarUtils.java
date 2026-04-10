package com.example.tfg_hija.utils;

import com.example.tfg_hija.R;

/**
 * CLASE DE UTILIDAD (Utility Class)
 * Centralizamos la lógica de asignación de avatares en un solo lugar.
 * Si en el futuro añadimos un nuevo usuario a la app, solo modificamos este archivo,
 * evitando buscar por todos los Adapters.
 */
public class AvatarUtils {

    // El constructor privado evita que esta clase sea instanciada (no queremos crear objetos de ella)
    private AvatarUtils() {
        throw new UnsupportedOperationException("Esta es una clase de utilidad y no puede ser instanciada");
    }

    /**
     * Devuelve el ID del recurso (R.drawable...) correspondiente al nombre de usuario.
     */
    public static int getAvatarResource(String userName) {
        if (userName == null) return R.drawable.avatar_alumno;

        switch (userName) {
            case "Profe María":
                return R.drawable.avatar_maria;
            case "Juan Pérez":
                return R.drawable.avatar_alumno;
            case "Alumno Curioso":
                return R.drawable.avatar_alumno1;
            case "Profesor Admin":
            case "Soporte TIC":
                return R.drawable.avatar_profe;
            default:
                return R.drawable.avatar_alumno; // Fallback por seguridad
        }
    }
}