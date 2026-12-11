# Agenda de Prioridades y Tareas (Agenda++)

Aplicación móvil desarrollada en **Java** con **XML Views** y **SQLite nativo (`SQLiteOpenHelper`)** para la gestión inteligente de prioridades y tareas personales o profesionales.

---

## 1. Definición y Justificación del Problema (Criterio 4 de la Rúbrica)
En el entorno académico y profesional actual, las personas enfrentan una sobrecarga diaria de actividades, lo que genera desorganización, estrés y pérdida de tiempo. La falta de un sistema estructurado de priorización impide enfocar los esfuerzos en las tareas de mayor impacto. **Agenda++** resuelve este problema ofreciendo una herramienta móvil ligera, local, rápida e intuitiva que permite clasificar tareas por niveles de prioridad (**Alta, Media, Baja**), categorías y fechas límite, garantizando que el usuario gestione su tiempo de manera óptima sin dependencia de conexión a internet.

---

## 2. Arquitectura y Diseño del Sistema (Criterio 1 de la Rúbrica)
El proyecto implementa una arquitectura limpia basada en **MVC / Patrón Adaptador-Controlador**:
- **Capa de Datos (`DatabaseHelper.java`)**: Extiende `SQLiteOpenHelper` para gestionar la persistencia local en base de datos SQLite con consultas optimizadas y ordenamiento por prioridad y fecha.
- **Capa de Modelo (`Task.java`)**: Objeto de transferencia de datos (POJO) que encapsula las propiedades de cada tarea (`id`, `title`, `description`, `dueDate`, `priority`, `category`, `isCompleted`).
- **Capa de Vista y Adaptador (`MainActivity.java`, `TaskAdapter.java`, layouts XML)**: Gestiona la interfaz de usuario mediante `RecyclerView`, formularios en `AlertDialog` y filtros en tiempo real.

---

## 3. Características Funcionales
1. **CRUD Completo de Tareas**: Agregar, editar, eliminar y marcar tareas como completadas.
2. **Prioridades con Código de Color**:
   - 🔴 **Alta**: Prioridad crítica (Rojo).
   - 🟠 **Media**: Prioridad moderada (Naranja).
   - 🟢 **Baja**: Prioridad menor (Verde).
3. **Búsqueda Instantánea**: Filtrado en tiempo real por texto (título, descripción, categoría).
4. **Filtro por Prioridad**: Selector superior para ver únicamente tareas de Alta, Media o Baja prioridad.
5. **Persistencia Local SQLite**: Los datos se almacenan de forma segura en el dispositivo.

---

## 4. Manual de Instalación y Uso
1. **Requisitos**: Android Studio Iguana / Koala / Jellyfish o superior, SDK mínimo 24, SDK objetivo 37.
2. **Instalación**: Clonar el repositorio o abrir la carpeta en Android Studio, sincronizar con Gradle y ejecutar en un emulador o dispositivo físico Android.
3. **Uso**:
   - Pulse el botón flotante `+` para crear una nueva tarea.
   - Rellene el título, descripción, categoría, prioridad y fecha límite.
   - Marque el checkbox de una tarea para completarla (se mostrará tachada).
   - Utilice la barra de búsqueda o el selector de prioridad superior para filtrar tareas.
