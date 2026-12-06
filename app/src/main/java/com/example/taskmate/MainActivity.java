package com.example.taskmate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerFilter;
    ListView listViewTasks;
    Button btnAddTask, btnPlanning;
    ImageButton btnMenu;

    TextView txtTotal, txtPending, txtCompleted, txtProgress;
    ProgressBar progressTasks;

    public static final ArrayList<Task> tasks = new ArrayList<>();

    ArrayList<Task> filteredTasks = new ArrayList<>();
    ArrayList<String> taskNames = new ArrayList<>();

    ArrayAdapter<String> taskAdapter;

    private static boolean initialized = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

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

        spinnerFilter = findViewById(R.id.spinnerFilter);
        listViewTasks = findViewById(R.id.listViewTasks);
        btnAddTask = findViewById(R.id.btnAddTask);
        btnPlanning = findViewById(R.id.btnPlanning);
        btnMenu = findViewById(R.id.btnMenu);

        txtTotal = findViewById(R.id.txtTotal);
        txtPending = findViewById(R.id.txtPending);
        txtCompleted = findViewById(R.id.txtCompleted);
        txtProgress = findViewById(R.id.txtProgress);
        progressTasks = findViewById(R.id.progressTasks);

        if (!initialized) {

            addDemoTasks();

            initialized = true;
        }

        String[] filters = {
                "Toutes les tâches",
                "En cours",
                "Terminées"
        };

        ArrayAdapter<String> filterAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        filters
                );

        filterAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerFilter.setAdapter(filterAdapter);

        taskAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                taskNames
        );

        listViewTasks.setAdapter(taskAdapter);

        spinnerFilter.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        filterTasks(position);
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                }
        );

        btnAddTask.setOnClickListener(v -> openAddTask());

        btnPlanning.setOnClickListener(v -> openPlanning());

        btnMenu.setOnClickListener(v -> showOptionsMenu(v));

        listViewTasks.setOnItemClickListener(
                (parent, view, position, id) -> {

                    if (position < filteredTasks.size()) {

                        Task task = filteredTasks.get(position);

                        openTaskDetails(task);
                    }
                }
        );

        listViewTasks.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    if (position < filteredTasks.size()) {

                        Task task = filteredTasks.get(position);

                        showTaskMenu(view, task);
                    }

                    return true;
                }
        );

        filterTasks(0);
    }

    private void addDemoTasks() {

        SimpleDateFormat sdf = new SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.FRANCE
        );

        Calendar calendar = Calendar.getInstance();

        String today = sdf.format(calendar.getTime());

        calendar.add(Calendar.DAY_OF_YEAR, 1);

        String tomorrow = sdf.format(calendar.getTime());

        Task task1 = new Task(
                "Réviser le cours NoSQL",
                "Réviser les concepts et préparer les exercices.",
                "NoSQL",
                today,
                "18:00",
                "Haute"
        );

        Task task2 = new Task(
                "Préparer le TP Android",
                "Finaliser les interfaces de TaskMate.",
                "Développement mobile",
                today,
                "20:00",
                "Moyenne"
        );

        Task task3 = new Task(
                "Exercices Oracle",
                "Terminer les exercices de base de données.",
                "Oracle",
                tomorrow,
                "10:00",
                "Basse"
        );

        Task task4 = new Task(
                "Révision Linux",
                "Réviser les commandes principales.",
                "Linux",
                today,
                "09:00",
                "Moyenne"
        );

        Task task5 = new Task(
                "Préparer le cours de réseaux",
                "Relire les notes du dernier cours.",
                "Réseaux",
                today,
                "14:00",
                "Basse"
        );

        task3.setCompleted(true);
        task4.setCompleted(true);
        task5.setCompleted(true);

        tasks.add(task1);
        tasks.add(task2);
        tasks.add(task3);
        tasks.add(task4);
        tasks.add(task5);
    }

    private void filterTasks(int filterPosition) {

        filteredTasks.clear();

        taskNames.clear();

        for (Task task : tasks) {

            if (filterPosition == 0
                    || (filterPosition == 1 && !task.isCompleted())
                    || (filterPosition == 2 && task.isCompleted())) {

                filteredTasks.add(task);

                String status = task.isCompleted()
                        ? "✓"
                        : "○";

                String priorityIcon;

                if ("Haute".equalsIgnoreCase(task.getPriority())) {

                    priorityIcon = "🔴";

                } else if ("Moyenne".equalsIgnoreCase(
                        task.getPriority())) {

                    priorityIcon = "🟠";

                } else {

                    priorityIcon = "🟢";
                }

                String information =
                        status + "  " + task.getTitle()
                                + "\n"
                                + task.getSubject()
                                + "  •  " + task.getDate()
                                + "\n"
                                + priorityIcon
                                + " " + task.getPriority()
                                + "  •  " + task.getTime();

                taskNames.add(information);
            }
        }

        taskAdapter.notifyDataSetChanged();

        updateStatistics();
    }

    private void updateStatistics() {

        int total = tasks.size();

        int completed = 0;

        for (Task task : tasks) {

            if (task.isCompleted()) {

                completed++;
            }
        }

        int pending = total - completed;

        int progress = total == 0
                ? 0
                : (int) ((completed * 100.0) / total);

        txtTotal.setText(String.valueOf(total));

        txtPending.setText(String.valueOf(pending));

        txtCompleted.setText(String.valueOf(completed));

        progressTasks.setProgress(progress);

        txtProgress.setText(
                progress + " % des tâches terminées"
        );
    }

    private void openAddTask() {

        Intent intent = new Intent(
                MainActivity.this,
                AddTaskActivity.class
        );

        startActivityForResult(intent, 1);
    }

    private void openPlanning() {

        Intent intent = new Intent(
                MainActivity.this,
                PlanningActivity.class
        );

        startActivity(intent);
    }

    private void openTaskDetails(Task task) {

        Intent intent = new Intent(
                MainActivity.this,
                TaskDetailActivity.class
        );

        intent.putExtra(
                "taskIndex",
                tasks.indexOf(task)
        );

        startActivity(intent);
    }

    private void openEditTask(Task task) {

        Intent intent = new Intent(
                MainActivity.this,
                EditTaskActivity.class
        );

        intent.putExtra(
                "taskIndex",
                tasks.indexOf(task)
        );

        startActivity(intent);
    }

    private void showOptionsMenu(View view) {

        PopupMenu menu = new PopupMenu(this, view);

        menu.getMenu().add("Mon planning");

        menu.getMenu().add("Nouvelle tâche");

        menu.getMenu().add("À propos");

        menu.setOnMenuItemClickListener(item -> {

            String option = item.getTitle().toString();

            switch (option) {

                case "Mon planning":

                    openPlanning();

                    return true;

                case "Nouvelle tâche":

                    openAddTask();

                    return true;

                case "À propos":

                    showAbout();

                    return true;

                default:

                    return false;
            }
        });

        menu.show();
    }

    private void showTaskMenu(View view, Task task) {

        PopupMenu menu = new PopupMenu(this, view);

        menu.getMenu().add("Consulter");

        menu.getMenu().add("Modifier");

        menu.getMenu().add(
                task.isCompleted()
                        ? "Remettre en cours"
                        : "Marquer comme terminée"
        );

        menu.getMenu().add("Supprimer");

        menu.setOnMenuItemClickListener(item -> {

            String option = item.getTitle().toString();

            switch (option) {

                case "Consulter":

                    openTaskDetails(task);

                    return true;

                case "Modifier":

                    openEditTask(task);

                    return true;

                case "Marquer comme terminée":

                    task.setCompleted(true);

                    filterTasks(
                            spinnerFilter.getSelectedItemPosition()
                    );

                    Toast.makeText(
                            this,
                            "Bravo ! Tâche terminée",
                            Toast.LENGTH_SHORT
                    ).show();

                    return true;

                case "Remettre en cours":

                    task.setCompleted(false);

                    filterTasks(
                            spinnerFilter.getSelectedItemPosition()
                    );

                    return true;

                case "Supprimer":

                    confirmDelete(task);

                    return true;

                default:

                    return false;
            }
        });

        menu.show();
    }

    private void confirmDelete(Task task) {

        new AlertDialog.Builder(this)
                .setTitle("Supprimer la tâche")
                .setMessage(
                        "Voulez-vous vraiment supprimer "
                                + "cette tâche ?"
                )
                .setPositiveButton(
                        "Supprimer", (dialog, which) -> {

                            tasks.remove(task);

                            filterTasks(
                                    spinnerFilter.getSelectedItemPosition()
                            );

                            Toast.makeText(
                                    this,
                                    "Tâche supprimée avec succès",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                )
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void showAbout() {

        new AlertDialog.Builder(this)
                .setTitle("À propos de TaskMate")
                .setMessage(
                        "TaskMate — Version 1.0\n\n"
                                + "Votre assistant d'organisation étudiante.\n\n"
                                + "Organisez vos tâches, planifiez votre "
                                + "semaine et suivez votre progression.\n\n"
                                + "Projet académique réalisé en équipe "
                                + "par quatre étudiants ingénieurs.\n\n"
                                + "Technologies : Java, XML et Android Studio."
                )
                .setPositiveButton("Fermer", null)
                .show();
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (taskAdapter != null) {

            filterTasks(
                    spinnerFilter.getSelectedItemPosition()
            );
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(
                requestCode,
                resultCode,
                data
        );

        if (requestCode == 1
                && resultCode == RESULT_OK
                && data != null) {

            Task task = new Task(
                    data.getStringExtra("title"),
                    data.getStringExtra("description"),
                    data.getStringExtra("subject"),
                    data.getStringExtra("date"),
                    data.getStringExtra("time"),
                    data.getStringExtra("priority")
            );

            tasks.add(task);

            spinnerFilter.setSelection(0);

            filterTasks(0);

            Toast.makeText(
                    this,
                    "Tâche ajoutée avec succès",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}