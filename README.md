# 🎓 CodeNest

**CodeNest** es una plataforma educativa interactiva nativa para Android, diseñada específicamente para profesores y estudiantes de ciclos técnicos (como DAM). Su objetivo es superar la rigidez de los LMS tradicionales (tipo Moodle) y el "ruido" de los foros genéricos, combinando guías de estudio estructuradas, debates en tiempo real y mecánicas de gamificación.

## 🚀 Propuesta de Valor y Funcionalidades
* **Gamificación Integrada:** Sistema de retención de usuarios mediante cálculo de rachas de inicio de sesión (streaks), niveles dinámicos y asignación de insignias por participación.
* **Control de Roles (RBAC):** Gestión estricta de permisos entre perfiles creadores (Docentes) y perfiles consumidores (Alumnos), simulado mediante un Sandbox seguro.
* **Arquitectura Offline-First (MVP):** Diseñada para garantizar el acceso ininterrumpido. Utiliza una base de datos local centralizada para asegurar que alumnos y profesores puedan consultar el contenido sin latencia ni dependencia de red.

## 🏗️ Arquitectura y Patrones de Diseño
El código fuente ha sido estructurado siguiendo principios **SOLID** y **Clean Code**:
* **Patrón Multi-View Type:** Implementado en adaptadores heterogéneos (`FriendsAdapter`) para renderizar distintas interfaces (amigos vs. solicitudes) en un único `RecyclerView` de forma eficiente, evitando la duplicidad de listas.
* **Patrón Observer / Callbacks:** Desacoplamiento total entre las vistas (Fragments) y la lógica de negocio de los adaptadores.
* **Inyección Dinámica de Vistas:** Renderizado contextual del perfil (`ProfileFragment`), que reutiliza y mapea componentes XML estandarizados (`item_feed.xml`) en tiempo de ejecución para mostrar la trazabilidad del usuario.
* **Clases de Utilidad (Principio DRY):** Centralización de la lógica condicional y formateo en clases estáticas puras (`ValidationUtils`, `AvatarUtils`).

## 🛡️ Seguridad y Aseguramiento de Calidad (QA)
* **Validación Reactiva de Datos:** Uso de expresiones regulares nativas (`Patterns.EMAIL_ADDRESS`) y auditoría estricta de credenciales antes de cualquier transacción en memoria.
* **Protección de Sesión:** Aislamiento del payload de usuario mediante la API nativa `SharedPreferences` (`MODE_PRIVATE`), previniendo la escalada de privilegios a nivel de kernel de Linux.
* **Automated Unit Testing:** Batería de pruebas funcionales implementadas con **JUnit** (ej. `FeedItemTest`, `ValidationUtilsTest`, `TagTest`) para garantizar la mutación correcta de estados (Likes, Favoritos) y la validación robusta de contraseñas.

## 💻 Stack Tecnológico
* **Lenguaje:** Java (POO)
* **Entorno & Build System:** Android Studio | Gradle (Kotlin DSL)
* **Persistencia Core:** SQLite a través de la capa de abstracción **Room Database** (Patrón DAO).
* **UI/UX:** Componentes de Material Design (Bottom Navigation, Cards, Fragments) bloqueados en orientación vertical para mantener la integridad estructural.
* **SDK:** Optimizado para Android 7.0 (API 24) hasta API 36.

## 🛠️ Instalación y Uso (Entorno de Desarrollo)
Dado que el proyecto opera con una arquitectura de persistencia local (MVP), es completamente funcional tras su compilación:
1. Clona este repositorio: `git clone https://github.com/hpbdev/CodeNest.git`
2. Abre la carpeta del proyecto en **Android Studio**.
3. Sincroniza las dependencias con Gradle.
4. Compila y ejecuta en un emulador o dispositivo físico Android.

*Nota: Puedes testear el control de roles utilizando las credenciales de demo integradas (`admin@gmail.com` o `alumno@gmail.com`).*