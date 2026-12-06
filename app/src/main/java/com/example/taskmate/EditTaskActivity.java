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

    int taskIndex;
    Task task;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_edit_task);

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

        taskIndex = getIntent().getIntExtra(
                "taskIndex", -1
        );

        if (taskIndex < 0
                || taskIndex >= MainActivity.tasks.size()) {

            Toast.makeText(
                    this,
                    "Tâche introuvable",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        task = MainActivity.tasks.get(taskIndex);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                AddTaskActivity.SUBJECTS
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

        } else if ("Basse".equalsIgnoreCase(task.getPriority())) {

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

        if (selectedDate.isEmpty()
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

        task.setTitle(title);

        task.setDescription(description);

        task.setSubject(subject);

        task.setDate(selectedDate);

        task.setTime(selectedTime);

        task.setPriority(priority);

        Toast.makeText(
                this,
                "Tâche modifiée avec succès",
                Toast.LENGTH_SHORT
        ).show();

        finish();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putString("selectedDate", selectedDate);

        outState.putString("selectedTime", selectedTime);

        super.onSaveInstanceState(outState);
    }
}