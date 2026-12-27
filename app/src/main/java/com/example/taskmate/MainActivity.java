package com.example.taskmate;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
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
import androidx.core.content.ContextCompat;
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

    private TaskDatabase database;

    private PomodoroManager pomodoroManager;
    private SmartAssistant smartAssistant;
    private TaskNotificationManager notificationManager;

    private static final int NOTIFICATION_PERMISSION = 200;

    public static final ArrayList<Task> tasks = new ArrayList<>();

    ArrayList<Task> filteredTasks = new ArrayList<>();
    ArrayList<String> taskNames = new ArrayList<>();

    ArrayAdapter<String> taskAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

        database = new TaskDatabase(this);

        initializeDatabase();

        loadTasks();

        pomodoroManager = new PomodoroManager(this);

        smartAssistant = new SmartAssistant(
                this,
                tasks,
                pomodoroManager
        );

        notificationManager =
                new TaskNotificationManager(this);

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

    // Initialisation des tâches de démonstration une seule fois

    private void initializeDatabase() {

        SharedPreferences preferences =
                getSharedPreferences(
                        "taskmate_settings",
                        MODE_PRIVATE
                );

        boolean seeded = preferences.getBoolean(
                "database_initialized",
                false
        );

        if (!seeded) {

            if (database.getAllTasks().isEmpty()) {

                SQLiteDatabase db =
                        database.getWritableDatabase();

                db.beginTransaction();

                try {

                    addDemoTasks();

                    db.setTransactionSuccessful();

                } finally {

                    db.endTransaction();
                }
            }

            preferences.edit()
                    .putBoolean(
                            "database_initialized",
                            true
                    )
                    .apply();
        }
    }

    // Chargement des tâches depuis SQLite

    private void loadTasks() {

        tasks.clear();

        tasks.addAll(database.getAllTasks());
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

        database.addTask(task1);
        database.addTask(task2);
        database.addTask(task3);
        database.addTask(task4);
        database.addTask(task5);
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

        intent.putExtra(
                "taskId",
                task.getId()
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

        intent.putExtra(
                "taskId",
                task.getId()
        );

        startActivity(intent);
    }

    // Menu principal

    private void showOptionsMenu(View view) {

        PopupMenu menu = new PopupMenu(this, view);

        menu.getMenu().add("Mon planning");

        menu.getMenu().add("Nouvelle tâche");

        menu.getMenu().add("Mode concentration");

        menu.getMenu().add("Smart Assistant");

        menu.getMenu().add("Notifications et rappels");

        menu.getMenu().add("Rappels automatiques");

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

                case "Mode concentration":

                    pomodoroManager.show();

                    return true;

                case "Smart Assistant":

                    smartAssistant.show();

                    return true;

                case "Notifications et rappels":

                    requestNotifications();

                    return true;

                case "Rappels automatiques":

                    ReminderScheduler.showSettings(
                            MainActivity.this
                    );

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

    private void requestNotifications() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{
                            Manifest.permission.POST_NOTIFICATIONS
                    },
                    NOTIFICATION_PERMISSION
            );

        } else {

            sendTaskNotification();
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == NOTIFICATION_PERMISSION) {

            if (grantResults.length > 0
                    && grantResults[0]
                    == PackageManager.PERMISSION_GRANTED) {

                sendTaskNotification();

            } else {

                Toast.makeText(
                        this,
                        "Autorisez les notifications dans les paramètres.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    private void sendTaskNotification() {

        boolean sent =
                notificationManager.sendSummary(tasks);

        if (sent) {

            Toast.makeText(
                    this,
                    "Résumé de vos tâches envoyé",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Les notifications sont désactivées.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Menu contextuel des tâches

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

                    changeTaskStatus(task, true);

                    return true;

                case "Remettre en cours":

                    changeTaskStatus(task, false);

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

    // Enregistrement du changement d'état dans SQLite

    private void changeTaskStatus(
            Task task,
            boolean completed) {

        boolean oldStatus = task.isCompleted();

        task.setCompleted(completed);

        try {

            if (database.updateTask(task)) {

                filterTasks(
                        spinnerFilter.getSelectedItemPosition()
                );

                Toast.makeText(
                        this,
                        completed
                                ? "Bravo ! Tâche terminée"
                                : "Tâche remise en cours",
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                task.setCompleted(oldStatus);

                Toast.makeText(
                        this,
                        "Impossible de modifier la tâche",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } catch (Exception e) {

            task.setCompleted(oldStatus);

            Toast.makeText(
                    this,
                    "Erreur de sauvegarde",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Suppression définitive dans SQLite

    private void confirmDelete(Task task) {

        new AlertDialog.Builder(this)
                .setTitle("Supprimer la tâche")
                .setMessage(
                        "Voulez-vous vraiment supprimer "
                                + "cette tâche ?"
                )
                .setPositiveButton(
                        "Supprimer", (dialog, which) -> {

                            try {

                                if (database.deleteTask(task.getId())) {

                                    tasks.remove(task);

                                    filterTasks(
                                            spinnerFilter.getSelectedItemPosition()
                                    );

                                    Toast.makeText(
                                            this,
                                            "Tâche supprimée avec succès",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                } else {

                                    Toast.makeText(
                                            this,
                                            "Impossible de supprimer la tâche",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }

                            } catch (Exception e) {

                                Toast.makeText(
                                        this,
                                        "Erreur de suppression",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                )
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void showAbout() {

        new AlertDialog.Builder(this)
                .setTitle("À propos de TaskMate")
                .setMessage(
                        "TaskMate — Student Task Planner\n\n"

                                + "Votre assistant d'organisation étudiante.\n\n"

                                + "Fonctionnalités :\n"
                                + "• Gestion des tâches\n"
                                + "• Planning étudiant\n"
                                + "• Suivi de progression\n"
                                + "• Mode concentration Pomodoro\n"
                                + "• Smart Assistant\n"
                                + "• Notifications des tâches\n"
                                + "• Rappels automatiques\n"
                                + "• Stockage local SQLite\n\n"

                                + "Équipe du projet :\n"
                                + "• El Firdoussi Salma\n"
                                + "• Chahrour Douae\n"
                                + "• Bendahou Oumaima\n"
                                + "• Ait Benlahcen Majdouline\n\n"

                                + "Technologies : Java, XML, SQLite, "
                                + "WorkManager et Android Studio."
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

    // Réception et enregistrement d'une nouvelle tâche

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

            try {

                database.addTask(task);

                tasks.add(task);

                spinnerFilter.setSelection(0);

                filterTasks(0);

                Toast.makeText(
                        this,
                        "Tâche enregistrée dans SQLite",
                        Toast.LENGTH_SHORT
                ).show();

            } catch (Exception e) {

                Toast.makeText(
                        this,
                        "Erreur d'enregistrement",
                        Toast.LENGTH_SHORT
                ).show();
            }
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