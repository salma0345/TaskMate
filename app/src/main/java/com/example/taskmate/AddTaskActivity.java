package com.example.taskmate;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    EditText edtTitle, edtDescription;
    Spinner spinnerSubject;
    Button btnDate, btnTime, btnSaveTask;
    RadioGroup radioGroupPriority;

    String selectedDate = "";
    String selectedTime = "";

    public static final String[] SUBJECTS = {
            "Java",
            "Android",
            "Développement mobile",
            "Base de données",
            "NoSQL",
            "Oracle",
            "Réseaux",
            "Linux",
            "Cybersécurité",
            "C#",
            "Intelligence artificielle",
            "Analyse des données",
            "Recherche opérationnelle",
            "Communication",
            "Autre"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        edtTitle = findViewById(R.id.edtTitle);
        edtDescription = findViewById(R.id.edtDescription);
        spinnerSubject = findViewById(R.id.spinnerSubject);
        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);
        btnSaveTask = findViewById(R.id.btnSaveTask);
        radioGroupPriority = findViewById(R.id.radioGroupPriority);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                SUBJECTS
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerSubject.setAdapter(adapter);

        if (savedInstanceState != null) {

            selectedDate = savedInstanceState.getString(
                    "selectedDate", ""
            );

            selectedTime = savedInstanceState.getString(
                    "selectedTime", ""
            );

            if (!selectedDate.isEmpty()) {
                btnDate.setText(selectedDate);
            }

            if (!selectedTime.isEmpty()) {
                btnTime.setText(selectedTime);
            }
        }

        btnDate.setOnClickListener(v -> chooseDate());

        btnTime.setOnClickListener(v -> chooseTime());

        btnSaveTask.setOnClickListener(v -> saveTask());
    }

    private void chooseDate() {

        Calendar calendar = Calendar.getInstance();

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

                    btnDate.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePicker.show();
    }

    private void chooseTime() {

        Calendar calendar = Calendar.getInstance();

        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, hour, minute) -> {

                    selectedTime = String.format(
                            Locale.FRANCE,
                            "%02d:%02d",
                            hour,
                            minute
                    );

                    btnTime.setText(selectedTime);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );

        timePicker.show();
    }

    private void saveTask() {

        String title = edtTitle.getText().toString().trim();

        String description = edtDescription
                .getText().toString().trim();

        String subject = spinnerSubject
                .getSelectedItem().toString();

        if (title.isEmpty()) {

            edtTitle.setError("Le titre est obligatoire");

            edtTitle.requestFocus();

            return;
        }

        if (selectedDate.isEmpty()) {

            Toast.makeText(
                    this,
                    "Veuillez choisir une date",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (selectedTime.isEmpty()) {

            Toast.makeText(
                    this,
                    "Veuillez choisir une heure",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int selectedId =
                radioGroupPriority.getCheckedRadioButtonId();

        String priority = "Moyenne";

        if (selectedId == R.id.radioLow) {

            priority = "Basse";

        } else if (selectedId == R.id.radioHigh) {

            priority = "Haute";
        }

        Intent result = new Intent();

        result.putExtra("title", title);
        result.putExtra("description", description);
        result.putExtra("subject", subject);
        result.putExtra("date", selectedDate);
        result.putExtra("time", selectedTime);
        result.putExtra("priority", priority);

        setResult(RESULT_OK, result);

        finish();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putString("selectedDate", selectedDate);

        outState.putString("selectedTime", selectedTime);

        super.onSaveInstanceState(outState);
    }
}