# Plan de Implementación: Agenda de Prioridades y Tareas (Java + XML + SQLite)

Aplicación móvil desarrollada en **Java** utilizando **XML Views** y **SQLite nativo (`SQLiteOpenHelper`)**, diseñada para cumplir con los criterios de la rúbrica de evaluación (Arquitectura, Calidad de Código, Funcionalidad, UI/UX, e Impacto Social).

## Resumen del Proyecto
La aplicación **Agenda++** permite a los usuarios organizar, priorizar y gestionar sus tareas diarias de manera eficiente. Incluye:
- **Base de Datos SQLite Nativa**: Almacenamiento local estructurado mediante `SQLiteOpenHelper`.
- **Gestión Completa de Tareas (CRUD)**: Crear, leer, actualizar, eliminar y marcar tareas como completadas.
- **Sistema de Prioridades y Categorías**: Clasificación por prioridad (Alta, Media, Baja) con códigos de color visuales y filtros.
- **Búsqueda y Filtrado**: Búsqueda rápida por texto y filtrado por nivel de prioridad o estado.
- **Interfaz Moderna en XML**: Uso de Material Components (`RecyclerView`, `CardView`, `FloatingActionButton`, `TextInputLayout`, `MaterialToolbar`).

---

## Estructura de Cambios Propuestos

### 1. Capa de Modelos y Base de Datos (SQLite)
- **[NEW]** [Task.java](file:///C:/Users/jekac/AndroidStudioProjects/Agenda/app/src/main/java/com/example/agenda/Task.java): Modelo de datos de la tarea (`id`, `title`, `description`, `dueDate`, `priority`, `category`, `isCompleted`).
- **[NEW]** [DatabaseHelper.java](file:///C:/Users/jekac/AndroidStudioProjects/Agenda/app/src/main/java/com/example/agenda/DatabaseHelper.java): Clase de SQLite nativa (`SQLiteOpenHelper`) que gestiona la tabla `tasks` y operaciones CRUD (`insertTask`, `getAllTasks`, `updateTask`, `deleteTask`, `searchTasks`, `filterByPriority`).

### 2. Capa de Adaptadores y Vistas (XML & Java)
- **[NEW]** [res/layout/item_task.xml](file:///C:/Users/jekac/AndroidStudioProjects/Agenda/app/src/main/res/layout/item_task.xml): Diseño de cada elemento de la lista (CardView con indicador de prioridad, checkbox de completado, título, fecha y categoría).
- **[NEW]** [res/layout/dialog_task.xml](file:///C:/Users/jekac/AndroidStudioProjects/Agenda/app/src/main/res/layout/dialog_task.xml): Formulario emergente (AlertDialog) para agregar y editar tareas (Campos de texto, Spinner de prioridad, selector de fecha).
- **[NEW]** [TaskAdapter.java](file:///C:/Users/jekac/AndroidStudioProjects/Agenda/app/src/main/java/com/example/agenda/TaskAdapter.java): `RecyclerView.Adapter` para enlazar las tareas con la interfaz y gestionar clics en editar, eliminar y cambiar estado.

### 3. Pantalla Principal y Filtrado
- **[MODIFY]** [res/layout/activity_main.xml](file:///C:/Users/jekac/AndroidStudioProjects/Agenda/app/src/main/res/layout/activity_main.xml): Layout principal con barra de búsqueda (`SearchView`), selector de filtro de prioridad (`Spinner`), `RecyclerView` para la lista de tareas, estado vacío (`TextView`) y botón flotante (`FloatingActionButton`).
- **[MODIFY]** [MainActivity.java](file:///C:/Users/jekac/AndroidStudioProjects/Agenda/app/src/main/java/com/example/agenda/MainActivity.java): Controlador principal de la actividad. Gestiona la carga de datos desde SQLite, filtrado por búsqueda y prioridad, diálogos de alta/edición, y eventos de usuario.

### 4. Recursos y Documentación
- **[MODIFY]** [res/values/strings.xml](file:///C:/Users/jekac/AndroidStudioProjects/Agenda/app/src/main/res/values/strings.xml): Textos y etiquetas en español.
- **[NEW]** [README.md](file:///C:/Users/jekac/AndroidStudioProjects/Agenda/README.md): Documentación técnica del proyecto, justificación del problema, manual de usuario y guía de cumplimiento de la rúbrica.

---

## Plan de Verificación

### Pruebas Automatizadas
- Ejecución de pruebas unitarias y de instrumentación con Gradle (`app:assembleDebug`, `app:testDebugUnitTest`).

### Pruebas Manuales
1. **Alta de Tarea**: Agregar una nueva tarea con prioridad Alta y fecha límite. Verificar que aparezca en la lista con color rojo distintivo.
2. **Edición y Completado**: Marcar una tarea como completada (tachado visual) y editar su descripción.
3. **Filtros y Búsqueda**: Filtrar por prioridad "Alta" y buscar por texto.
4. **Persistencia SQLite**: Cerrar la app por completo, reabrirla y verificar que las tareas sigan almacenadas.
