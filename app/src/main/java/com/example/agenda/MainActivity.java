package com.example.agenda;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Pantalla principal de la Agenda de Prioridades.
 * Muestra la lista de tareas, permite buscarlas, filtrarlas por prioridad
 * y crear, editar o eliminar tareas.
 */
public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskListener {

    /** Valor de filtro que muestra todas las tareas. Debe coincidir con DatabaseHelper.searchTasks(). */
    private static final String FILTER_ALL = "Todas";

    /** Valores de prioridad guardados en la base de datos (no cambiar sin migrar los datos). */
    private static final String[] PRIORITIES = {"Alta", "Media", "Baja"};

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerViewTasks;
    private TextView tvEmptyState;
    private SearchView searchView;
    private Spinner spinnerFilterPriority;
    private FloatingActionButton fabAddTask;
    private TaskAdapter taskAdapter;

    private String currentSearchQuery = "";
    private String currentPriorityFilter = FILTER_ALL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        bindViews();

        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        List<Task> initialTasks = dbHelper.getAllTasks();
        taskAdapter = new TaskAdapter(initialTasks, this);
        recyclerViewTasks.setAdapter(taskAdapter);

        setupFilterSpinner();
        setupSearchView();

        fabAddTask.setOnClickListener(v -> showTaskDialog(null));

        updateEmptyState(initialTasks);
    }

    /** Enlaza las vistas del layout con los campos de la clase. */
    private void bindViews() {
        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        searchView = findViewById(R.id.searchView);
        spinnerFilterPriority = findViewById(R.id.spinnerFilterPriority);
        fabAddTask = findViewById(R.id.fabAddTask);
    }

    // ---------------------------------------------------------------------
    // Filtros y búsqueda
    // ---------------------------------------------------------------------

    /** Configura el spinner que filtra la lista por prioridad. */
    private void setupFilterSpinner() {
        final String[] filterOptions = {FILTER_ALL, PRIORITIES[0], PRIORITIES[1], PRIORITIES[2]};
        spinnerFilterPriority.setAdapter(createSpinnerAdapter(filterOptions));

        spinnerFilterPriority.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentPriorityFilter = filterOptions[position];
                filterTasks();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Sin acción: se conserva el filtro actual.
            }
        });
    }

    /** Configura la búsqueda por texto; filtra mientras el usuario escribe. */
    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                currentSearchQuery = query;
                filterTasks();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentSearchQuery = newText;
                filterTasks();
                return true;
            }
        });
    }

    /** Consulta la base de datos con el texto y la prioridad actuales y refresca la lista. */
    private void filterTasks() {
        List<Task> filtered = dbHelper.searchTasks(currentSearchQuery, currentPriorityFilter);
        taskAdapter.updateTasks(filtered);
        updateEmptyState(filtered);
    }

    /** Muestra el mensaje de "sin tareas" cuando la lista está vacía. */
    private void updateEmptyState(List<Task> list) {
        boolean isEmpty = list.isEmpty();
        tvEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerViewTasks.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private ArrayAdapter<String> createSpinnerAdapter(String[] items) {
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    // ---------------------------------------------------------------------
    // Diálogo de crear / editar tarea
    // ---------------------------------------------------------------------

    /**
     * Muestra el diálogo para crear o editar una tarea.
     *
     * @param taskToEdit tarea a editar, o null para crear una nueva.
     */
    private void showTaskDialog(final Task taskToEdit) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_task, null);

        TextView tvDialogTitle = dialogView.findViewById(R.id.tvDialogTitle);
        final TextInputEditText etTitle = dialogView.findViewById(R.id.etTaskTitle);
        final TextInputEditText etDescription = dialogView.findViewById(R.id.etTaskDescription);
        final TextInputEditText etCategory = dialogView.findViewById(R.id.etTaskCategory);
        final Spinner spinnerPriority = dialogView.findViewById(R.id.spinnerPriority);
        final TextView tvSelectedDate = dialogView.findViewById(R.id.tvSelectedDate);
        Button btnSelectDate = dialogView.findViewById(R.id.btnSelectDate);

        spinnerPriority.setAdapter(createSpinnerAdapter(PRIORITIES));

        // Fecha elegida (arreglo de 1 elemento para poder modificarla dentro de lambdas).
        final String[] selectedDate = {""};

        if (taskToEdit != null) {
            tvDialogTitle.setText(R.string.dialog_edit_task);
            etTitle.setText(taskToEdit.getTitle());
            etDescription.setText(taskToEdit.getDescription());
            etCategory.setText(taskToEdit.getCategory());

            String dueDate = taskToEdit.getDueDate();
            if (dueDate != null && !dueDate.isEmpty()) {
                selectedDate[0] = dueDate;
                tvSelectedDate.setText(getString(R.string.label_due_date, dueDate));
            }
            selectPriority(spinnerPriority, taskToEdit.getPriority());
        } else {
            tvDialogTitle.setText(R.string.dialog_new_task);
        }

        btnSelectDate.setOnClickListener(v -> showDatePicker(selectedDate, tvSelectedDate));

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton(R.string.action_save, null) // Listener real se asigna abajo
                .setNegativeButton(R.string.action_cancel, null)
                .create();
        dialog.show();

        // Se asigna el listener DESPUÉS de show() para que el diálogo NO se cierre
        // automáticamente cuando la validación falla (así el usuario no pierde lo escrito).
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String title = textOf(etTitle);
            if (title.isEmpty()) {
                etTitle.setError(getString(R.string.error_title_required));
                etTitle.requestFocus();
                return;
            }

            String description = textOf(etDescription);
            String category = textOf(etCategory);
            String priority = spinnerPriority.getSelectedItem().toString();

            saveTask(taskToEdit, title, description, selectedDate[0], priority, category);
            dialog.dismiss();
        });
    }

    /** Crea una tarea nueva o actualiza la existente, y refresca la lista. */
    private void saveTask(Task taskToEdit, String title, String description,
                          String dueDate, String priority, String category) {
        if (taskToEdit == null) {
            dbHelper.insertTask(new Task(title, description, dueDate, priority, category, 0));
            Toast.makeText(this, R.string.msg_task_created, Toast.LENGTH_SHORT).show();
        } else {
            taskToEdit.setTitle(title);
            taskToEdit.setDescription(description);
            taskToEdit.setCategory(category);
            taskToEdit.setPriority(priority);
            taskToEdit.setDueDate(dueDate);
            dbHelper.updateTask(taskToEdit);
            Toast.makeText(this, R.string.msg_task_updated, Toast.LENGTH_SHORT).show();
        }
        filterTasks();
    }

    /** Abre el selector de fecha y guarda el resultado con formato yyyy-MM-dd. */
    private void showDatePicker(String[] selectedDate, TextView target) {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            selectedDate[0] = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
            target.setText(getString(R.string.label_due_date, selectedDate[0]));
        }, calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    /** Selecciona en el spinner la prioridad indicada, si existe. */
    private void selectPriority(Spinner spinner, String priority) {
        for (int i = 0; i < PRIORITIES.length; i++) {
            if (PRIORITIES[i].equals(priority)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    /** Devuelve el texto de un campo sin espacios sobrantes, nunca null. */
    private String textOf(TextInputEditText field) {
        return field.getText() != null ? field.getText().toString().trim() : "";
    }

    // ---------------------------------------------------------------------
    // Eventos del adaptador (TaskAdapter.OnTaskListener)
    // ---------------------------------------------------------------------

    @Override
    public void onTaskClick(Task task) {
        showTaskDialog(task);
    }

    @Override
    public void onDeleteClick(Task task) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_message)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    dbHelper.deleteTask(task.getId());
                    filterTasks();
                    Toast.makeText(this, R.string.msg_task_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    @Override
    public void onStatusChanged(Task task, boolean isCompleted) {
        // El adaptador ya actualizó el estado en el objeto Task; solo se persiste.
        dbHelper.updateTask(task);
    }
}