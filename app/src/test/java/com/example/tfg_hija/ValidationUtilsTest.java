package com.example.tfg_hija;

import org.junit.Test;
import static org.junit.Assert.*;
import com.example.tfg_hija.utils.ValidationUtils;

public class ValidationUtilsTest {

    @Test
    public void password_Valid_ReturnsNull() {
        // Test con una contraseña que cumple los requisitos de producción
        String result = ValidationUtils.getPasswordError("EduDam2026.");
        assertNull("La contraseña debería ser válida", result);
    }

    @Test
    public void password_TooShort_ReturnsError() {
        // Test de límite inferior (Edge Case)
        String result = ValidationUtils.getPasswordError("123");
        assertEquals("Mínimo 8 caracteres", result);
    }
}