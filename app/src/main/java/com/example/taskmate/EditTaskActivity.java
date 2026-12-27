package com.example.taskmate;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class EditTaskActivity extends AppCompatActivity {

    EditText edtEditTitle, edtEditDescription;

    Spinner spinnerEditSubject;

    Button btnEditDate, btnEditTime;
    Button btnUpdateTask, btnCancelEdit;

    RadioGroup radioGroupEditPriority;

    String selectedDate = "";
    String selectedTime = "";

    private TaskDatabase database;

    private long taskId = -1;

    private Task task;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_edit_task);

        database = new TaskDatabase(this);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        edtEditTitle = findViewById(R.id.edtEditTitle);

        edtEditDescription = findViewById(
                R.id.edtEditDescription
        );

        spinnerEditSubject = findViewById(
                R.id.spinnerEditSubject
        );

        btnEditDate = findViewById(R.id.btnEditDate);

        btnEditTime = findViewById(R.id.btnEditTime);

        btnUpdateTask = findViewById(R.id.btnUpdateTask);

        btnCancelEdit = findViewById(R.id.btnCancelEdit);

        radioGroupEditPriority = findViewById(
                R.id.radioGroupEditPriority
        );

        taskId = getIntent().getLongExtra("taskId", -1);

        if (taskId == -1) {

            int taskIndex = getIntent().getIntExtra(
                    "taskIndex", -1
            );

            if (taskIndex >= 0
                    && taskIndex < MainActivity.tasks.size()) {

                taskId = MainActivity.tasks
                        .get(taskIndex).getId();
            }
        }

        task = findTask();

        if (task == null) {

            Toast.makeText(
                    this,
                    "Tâche introuvable",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

            return;
        }

        ArrayList<String> subjects = new ArrayList<>();

        for (String subject : AddTaskActivity.SUBJECTS) {

            subjects.add(subject);
        }

        if (!subjects.contains(task.getSubject())) {

            subjects.add(task.getSubject());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                subjects
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerEditSubject.setAdapter(adapter);

        displayTask(adapter);

        if (savedInstanceState != null) {

            selectedDate = savedInstanceState.getString(
                    "selectedDate", selectedDate
            );

            selectedTime = savedInstanceState.getString(
                    "selectedTime", selectedTime
            );

            btnEditDate.setText(selectedDate);

            btnEditTime.setText(selectedTime);
        }

        btnEditDate.setOnClickListener(v -> chooseDate());

        btnEditTime.setOnClickListener(v -> chooseTime());

        btnUpdateTask.setOnClickListener(v -> updateTask());

        btnCancelEdit.setOnClickListener(v -> finish());
    }

    private Task findTask() {

        for (Task item : database.getAllTasks()) {

            if (item.getId() == taskId) {

                return item;
            }
        }

        return null;
    }

    private void displayTask(ArrayAdapter<String> adapter) {

        edtEditTitle.setText(task.getTitle());

        edtEditDescription.setText(task.getDescription());

        int subjectPosition = adapter.getPosition(
                task.getSubject()
        );

        if (subjectPosition >= 0) {

            spinnerEditSubject.setSelection(subjectPosition);
        }

        selectedDate = task.getDate();

        selectedTime = task.getTime();

        btnEditDate.setText(selectedDate);

        btnEditTime.setText(selectedTime);

        if ("Haute".equalsIgnoreCase(task.getPriority())) {

            radioGroupEditPriority.check(
                    R.id.radioEditHigh
            );

        } else if ("Basse".equalsIgnoreCase(
                task.getPriority())) {

            radioGroupEditPriority.check(
                    R.id.radioEditLow
            );

        } else {

            radioGroupEditPriority.check(
                    R.id.radioEditMedium
            );
        }
    }

    private void chooseDate() {

        Calendar calendar = Calendar.getInstance();

        try {

            String[] parts = selectedDate.split("/");

            calendar.set(
                    Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[1]) - 1,
                    Integer.parseInt(parts[0])
            );

        } catch (Exception ignored) {
        }

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    selectedDate = String.format(
                            Locale.FRANCE,
                            "%02d/%02d/%04d",
                            day,
                            month + 1,
                            year
                    );

                    btnEditDate.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePicker.show();
    }

    private void chooseTime() {

        Calendar calendar = Calendar.getInstance();

        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        int minute = calendar.get(Calendar.MINUTE);

        try {

            String[] parts = selectedTime.split(":");

            hour = Integer.parseInt(parts[0]);

            minute = Integer.parseInt(parts[1]);

        } catch (Exception ignored) {
        }

        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, selectedHour, selectedMinute) -> {

                    selectedTime = String.format(
                            Locale.FRANCE,
                            "%02d:%02d",
                            selectedHour,
                            selectedMinute
                    );

                    btnEditTime.setText(selectedTime);
                },
                hour,
                minute,
                true
        );

        timePicker.show();
    }

    private void updateTask() {

        String title = edtEditTitle
                .getText().toString().trim();

        String description = edtEditDescription
                .getText().toString().trim();

        String subject = spinnerEditSubject
                .getSelectedItem().toString();

        if (title.isEmpty()) {

            edtEditTitle.setError(
                    "Le titre est obligatoire"
            );

            edtEditTitle.requestFocus();

            return;
        }

        if (selectedDate == null
                || selectedTime == null
                || selectedDate.isEmpty()
                || selectedTime.isEmpty()) {

            Toast.makeText(
                    this,
                    "Veuillez choisir une date et une heure",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int selectedId = radioGroupEditPriority
                .getCheckedRadioButtonId();

        String priority = "Moyenne";

        if (selectedId == R.id.radioEditLow) {

            priority = "Basse";

        } else if (selectedId == R.id.radioEditHigh) {

            priority = "Haute";
        }

        // Création de la version modifiée

        Task updatedTask = new Task(
                title,
                description,
                subject,
                selectedDate,
                selectedTime,
                priority
        );

        updatedTask.setId(taskId);

        updatedTask.setCompleted(task.isCompleted());

        // Enregistrement dans SQLite

        try {

            if (database.updateTask(updatedTask)) {

                MainActivity.tasks.clear();

                MainActivity.tasks.addAll(
                        database.getAllTasks()
                );

                Toast.makeText(
                        this,
                        "Modifications enregistrées dans SQLite",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            } else {

                Toast.makeText(
                        this,
                        "Impossible de modifier la tâche",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Erreur de sauvegarde",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putString("selectedDate", selectedDate);

        outState.putString("selectedTime", selectedTime);

        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {

        if (database != null) {

            database.close();
        }

        super.onDestroy();
    }
}