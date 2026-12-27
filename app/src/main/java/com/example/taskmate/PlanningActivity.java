package com.example.taskmate;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

public class PlanningActivity extends AppCompatActivity {

    Spinner spinnerDay;
    ListView listViewPlanning;

    TextView txtRemainingTasks, txtSelectedDay;

    Button btnBackHome;

    TextView[] dayViews;

    private TaskDatabase database;

    ArrayList<Task> dailyTasks = new ArrayList<>();

    ArrayList<String> taskNames = new ArrayList<>();

    ArrayAdapter<String> taskAdapter;

    String[] days = {
            "Lundi",
            "Mardi",
            "Mercredi",
            "Jeudi",
            "Vendredi",
            "Samedi",
            "Dimanche"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_planning);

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

        spinnerDay = findViewById(R.id.spinnerDay);

        listViewPlanning = findViewById(R.id.listViewPlanning);

        txtRemainingTasks = findViewById(
                R.id.txtRemainingTasks
        );

        txtSelectedDay = findViewById(
                R.id.txtSelectedDay
        );

        btnBackHome = findViewById(R.id.btnBackHome);

        dayViews = new TextView[]{
                findViewById(R.id.dayMonday),
                findViewById(R.id.dayTuesday),
                findViewById(R.id.dayWednesday),
                findViewById(R.id.dayThursday),
                findViewById(R.id.dayFriday),
                findViewById(R.id.daySaturday),
                findViewById(R.id.daySunday)
        };

        ArrayAdapter<String> dayAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                days
        );

        dayAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerDay.setAdapter(dayAdapter);

        taskAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                taskNames
        );

        listViewPlanning.setAdapter(taskAdapter);

        spinnerDay.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        displayTasks(position);
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                }
        );

        for (int i = 0; i < dayViews.length; i++) {

            final int position = i;

            dayViews[i].setOnClickListener(v -> {

                spinnerDay.setSelection(position);

                displayTasks(position);
            });
        }

        // Ouverture du détail avec l'identifiant SQLite

        listViewPlanning.setOnItemClickListener(
                (parent, view, position, id) -> {

                    if (position < 0
                            || position >= dailyTasks.size()) {

                        return;
                    }

                    Task task = dailyTasks.get(position);

                    Intent intent = new Intent(
                            PlanningActivity.this,
                            TaskDetailActivity.class
                    );

                    intent.putExtra(
                            "taskId",
                            task.getId()
                    );

                    startActivity(intent);
                }
        );

        btnBackHome.setOnClickListener(v -> finish());

        Calendar calendar = Calendar.getInstance();

        int currentDay =
                calendar.get(Calendar.DAY_OF_WEEK);

        int selectedPosition = (currentDay + 5) % 7;

        spinnerDay.setSelection(selectedPosition);

        displayTasks(selectedPosition);
    }

    // Récupération des tâches du jour depuis SQLite

    private void displayTasks(int selectedPosition) {

        if (selectedPosition < 0
                || selectedPosition >= days.length) {

            return;
        }

        dailyTasks.clear();

        taskNames.clear();

        Calendar selectedDate = Calendar.getInstance();

        int currentPosition =
                (selectedDate.get(Calendar.DAY_OF_WEEK) + 5) % 7;

        selectedDate.add(
                Calendar.DAY_OF_YEAR,
                selectedPosition - currentPosition
        );

        SimpleDateFormat sdf = new SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.FRANCE
        );

        sdf.setLenient(false);

        String targetDate = sdf.format(
                selectedDate.getTime()
        );

        // Lecture directe de la base de données

        ArrayList<Task> allTasks = database.getAllTasks();

        for (Task task : allTasks) {

            try {

                Date date = sdf.parse(task.getDate());

                if (date != null
                        && targetDate.equals(sdf.format(date))) {

                    dailyTasks.add(task);
                }

            } catch (Exception ignored) {
            }
        }

        // Classement chronologique des tâches

        Collections.sort(
                dailyTasks,
                (task1, task2) ->
                        Integer.compare(
                                getTimeInMinutes(task1.getTime()),
                                getTimeInMinutes(task2.getTime())
                        )
        );

        int remaining = 0;

        for (Task task : dailyTasks) {

            if (!task.isCompleted()) {

                remaining++;
            }

            String status = task.isCompleted()
                    ? "✓ Terminée"
                    : "○ En cours";

            String priorityIcon;

            if ("Haute".equalsIgnoreCase(
                    task.getPriority())) {

                priorityIcon = "🔴";

            } else if ("Moyenne".equalsIgnoreCase(
                    task.getPriority())) {

                priorityIcon = "🟠";

            } else {

                priorityIcon = "🟢";
            }

            String information =
                    task.getTime()
                            + "  •  " + task.getTitle()
                            + "\n"
                            + task.getSubject()
                            + "\n"
                            + priorityIcon + " "
                            + task.getPriority()
                            + "  •  " + status;

            taskNames.add(information);
        }

        if (dailyTasks.isEmpty()) {

            taskNames.add(
                    "Aucune tâche prévue pour cette journée."
            );
        }

        txtRemainingTasks.setText(
                String.format(
                        Locale.FRANCE,
                        "%02d",
                        remaining
                )
        );

        txtSelectedDay.setText(
                days[selectedPosition] + " - " + targetDate
        );

        highlightDay(selectedPosition);

        taskAdapter.notifyDataSetChanged();
    }

    private int getTimeInMinutes(String time) {

        try {

            String[] parts = time.split(":");

            int hours = Integer.parseInt(parts[0]);

            int minutes = Integer.parseInt(parts[1]);

            if (hours >= 0 && hours < 24
                    && minutes >= 0 && minutes < 60) {

                return hours * 60 + minutes;
            }

        } catch (Exception ignored) {
        }

        return Integer.MAX_VALUE;
    }

    // Mise en évidence du jour sélectionné

    private void highlightDay(int selectedPosition) {

        for (int i = 0; i < dayViews.length; i++) {

            if (i == selectedPosition) {

                dayViews[i].setBackgroundTintList(
                        ColorStateList.valueOf(
                                Color.parseColor("#6854BA")
                        )
                );

                dayViews[i].setTextColor(Color.WHITE);

            } else {

                dayViews[i].setBackgroundTintList(
                        ColorStateList.valueOf(Color.WHITE)
                );

                dayViews[i].setTextColor(
                        Color.parseColor("#252339")
                );
            }
        }
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (taskAdapter != null && spinnerDay != null) {

            displayTasks(
                    spinnerDay.getSelectedItemPosition()
            );
        }
    }

    @Override
    protected void onDestroy() {

        if (database != null) {

            database.close();
        }

        super.onDestroy();
    }
}