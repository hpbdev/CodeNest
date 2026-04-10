package com.example.tfg_hija.database;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.example.tfg_hija.models.FeedItem;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

/**
 * CLASE PRINCIPAL DE LA BASE DE DATOS (ROOM)
 * Anotamos la clase con @Database para definir las entidades (tablas) y la versión.
 * exportSchema = false evita advertencias en tiempo de compilación para este TFG.
 */
@Database(entities = {FeedItem.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    // Exponemos el DAO (Data Access Object) para poder hacer consultas
    public abstract FeedDao feedDao();

    // PATRÓN SINGLETON
    // Usamos 'volatile' para asegurar que los hilos vean la misma instancia actualizada.
    // Esto garantiza que solo exista UNA conexión a la base de datos en toda la aplicación,
    // ahorrando memoria y evitando bloqueos (database locks).
    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            // synchronized evita que dos hilos creen la instancia al mismo tiempo
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "edudam_database")
                            .fallbackToDestructiveMigration() // Si cambiamos la versión, borra los datos en lugar de crashear


                            // allowMainThreadQueries() bloquea el hilo de la interfaz gráfica.
                            // En un entorno de producción esto congelaría la app.
                            // Se utiliza aquí estrictamente para facilitar la demostración fluida del TFG.
                            .allowMainThreadQueries()

                            // Callback para inyectar datos falsos la primera vez que se instala la app
                            .addCallback(new RoomDatabase.Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);

                                    // HILOS SECUNDARIOS
                                    // La inserción inicial es pesada, así que la mandamos a un hilo de fondo (background thread)
                                    // para no entorpecer la carga inicial de la aplicación.
                                    Executors.newSingleThreadExecutor().execute(() -> {
                                        AppDatabase database = getInstance(context);
                                        database.feedDao().insertAll(getInitialData());
                                    });
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Genera los datos simulados que poblarán la base de datos la primera vez.
     */
    private static List<FeedItem> getInitialData() {
        List<FeedItem> list = new ArrayList<>();

        // --- PUBLICACIONES DEL PROFESOR ADMIN (Usuario Principal) ---
        list.add(new FeedItem(FeedItem.TYPE_GUIDE, "Buenas prácticas en Java",
                "El principio DRY (Don't Repeat Yourself) es la base de un código mantenible...",
                "Java", 50, 200, "Profesor Admin"));

        list.add(new FeedItem(FeedItem.TYPE_DISCUSSION, "Duda con Room Database",
                "¿Alguien sabe cómo forzar a que se borre la base de datos al cambiar la versión?",
                "Base de Datos", 2, 8, "Profesor Admin"));

        // --- PUBLICACIONES DE COMPAÑEROS Y PROFESORES ---
        list.add(new FeedItem(FeedItem.TYPE_GUIDE, "Introducción a Docker",
                "Docker ha revolucionado el despliegue de software...",
                "Docker", 25, 100, "Profe María"));

        list.add(new FeedItem(FeedItem.TYPE_DISCUSSION, "Examen de Programación",
                "¿Entra la herencia y el polimorfismo en el examen del viernes?",
                "Examen", 5, 30, "Juan Pérez"));

        list.add(new FeedItem(FeedItem.TYPE_GUIDE, "Diseño UI/UX",
                "La experiencia de usuario no es solo estética, es funcionalidad...",
                "Diseño", 88, 350, "David Gómez"));

        list.add(new FeedItem(FeedItem.TYPE_GUIDE, "Mi primera guía de Android",
                "Tras semanas de estudio, por fin entiendo el ciclo de vida de los Fragments...",
                "Android", 15, 42, "Alumno Curioso"));

        return list;
    }
}