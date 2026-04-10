package com.example.tfg_hija;

import org.junit.Test;
import static org.junit.Assert.*;
import com.example.tfg_hija.models.FeedItem;

public class FeedItemTest {

    @Test
    public void creacionItem_DatosGuardadosCorrectamente() {
        String titulo = "Cómo aprender Java";
        String autor = "Profesor Admin";
        int likesIniciales = 10;

        // COHERENCIA: Constructor sin el parámetro de imagen
        FeedItem item = new FeedItem(FeedItem.TYPE_GUIDE,titulo,
                "Contenido de prueba...",
                "Python",
                likesIniciales,
                100,
                autor
        );

        assertEquals("El título no coincide", titulo, item.getTitle());
        assertEquals("El autor no coincide", autor, item.getAuthor());
        assertEquals("Los likes iniciales fallan", likesIniciales, item.getLikes());
    }

    @Test
    public void meGusta_cambioEstado() {
        // Constructor mínimo para test
        FeedItem item = new FeedItem(1, "Test", "", "General", 0, 0, "Autor");

        item.setLiked(true);
        assertTrue("El item debería estar marcado como 'Me gusta'", item.isLiked());

        item.setLiked(false);
        assertFalse("El item NO debería tener 'Me gusta'", item.isLiked());
    }

    @Test
    public void alGuardarFavorito_ElEstadoSeMantiene() {
        FeedItem item = new FeedItem(1, "Test", "", "General", 0, 0, "Autor");
        item.setSaved(true);
        assertTrue("El item debería aparecer como guardado", item.isSaved());
    }
}