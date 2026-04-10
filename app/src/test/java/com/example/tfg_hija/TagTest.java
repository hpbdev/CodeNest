package com.example.tfg_hija;

import org.junit.Test;
import static org.junit.Assert.*;
import com.example.tfg_hija.models.Tag;

public class TagTest {

    @Test
    public void alSeleccionarEtiqueta_CambiaSuEstado() {
        Tag etiqueta = new Tag("Python", false);

        assertEquals("El nombre debe ser Python", "Python", etiqueta.getName());
        assertFalse("Debería empezar deseleccionada", etiqueta.isSelected());

        etiqueta.setSelected(true);
        assertTrue("La etiqueta debería estar seleccionada ahora", etiqueta.isSelected());
    }
}