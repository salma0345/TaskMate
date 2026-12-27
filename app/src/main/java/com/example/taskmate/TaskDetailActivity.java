package com.example.taskmate;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TaskDetailActivity extends AppCompatActivity {

    TextView txtTaskTitle, txtTaskDescription;
    TextView txtTaskSubject, txtTaskDate, txtTaskTime;
    TextView txtTaskPriority, txtTaskStatus;

    CheckBox checkCompleted;

    Button btnEditTask, btnDeleteTask;

    private TaskDatabase database;

    private long taskId = -1;

    private Task task;

    private boolean displaying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_task_detail);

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

        txtTaskTitle = findViewById(R.id.txtTaskTitle);
        txtTaskDescription = findViewById(R.id.txtTaskDescription);
        txtTaskSubject = findViewById(R.id.txtTaskSubject);
        txtTaskDate = findViewById(R.id.txtTaskDate);
        txtTaskTime = findViewById(R.id.txtTaskTime);
        txtTaskPriority = findViewById(R.id.txtTaskPriority);
        txtTaskStatus = findViewById(R.id.txtTaskStatus);

        checkCompleted = findViewById(R.id.checkCompleted);

        btnEditTask = findViewById(R.id.btnEditTask);

        btnDeleteTask = findViewById(R.id.btnDeleteTask);

        taskId = getIntent().getLongExtra("taskId", -1);

        // Compatibilité avec la navigation du planning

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

        displayTask();

        checkCompleted.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    if (displaying || task == null) {

                        return;
                    }

                    boolean oldStatus = task.isCompleted();

                    task.setCompleted(isChecked);

                    try {

                        if (database.updateTask(task)) {

                            refreshMainTasks();

                            updateStatus();

                            Toast.makeText(
                                    this,
                                    isChecked
                                            ? "Bravo ! Tâche terminée"
                                            : "Tâche remise en cours",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            task.setCompleted(oldStatus);

                            displayTask();

                            Toast.makeText(
                                    this,
                                    "Impossible de modifier la tâche",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                    } catch (Exception e) {

                        task.setCompleted(oldStatus);

                        displayTask();

                        Toast.makeText(
                                this,
                                "Erreur de sauvegarde",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        btnEditTask.setOnClickListener(v -> {

            Intent intent = new Intent(
                    TaskDetailActivity.this,
                    EditTaskActivity.class
            );

            intent.putExtra("taskId", taskId);

            startActivity(intent);
        });

        btnDeleteTask.setOnClickListener(
                v -> confirmDelete()
        );
    }

    // Recherche par identifiant SQLite

    private Task findTask() {

        for (Task item : database.getAllTasks()) {

            if (item.getId() == taskId) {

                return item;
            }
        }

        return null;
    }

    private void refreshMainTasks() {

        MainActivity.tasks.clear();

        MainActivity.tasks.addAll(
                database.getAllTasks()
        );
    }

    private void displayTask() {

        displaying = true;

        txtTaskTitle.setText(task.getTitle());
        txtTaskSubject.setText(task.getSubject());
        txtTaskDate.setText(task.getDate());
        txtTaskTime.setText(task.getTime());

        String description = task.getDescription();

        if (description == null
                || description.trim().isEmpty()) {

            txtTaskDescription.setText(
                    "Aucune description renseignée."
            );

        } else {

            txtTaskDescription.setText(description);
        }

        txtTaskPriority.setText(
                "Priorité : " + task.getPriority()
        );

        checkCompleted.setChecked(task.isCompleted());

        updatePriority();

        updateStatus();

        displaying = false;
    }

    private void updatePriority() {

        String priority = task.getPriority();

        if ("Haute".equalsIgnoreCase(priority)) {

            txtTaskPriority.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#FBE1E1")
                    )
            );

            txtTaskPriority.setTextColor(
                    Color.parseColor("#B84545")
            );

        } else if ("Moyenne".equalsIgnoreCase(priority)) {

            txtTaskPriority.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#FFF0D9")
                    )
            );

            txtTaskPriority.setTextColor(
                    Color.parseColor("#A87525")
            );

        } else {

            txtTaskPriority.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#DFF3E8")
                    )
            );

            txtTaskPriority.setTextColor(
                    Color.parseColor("#32805D")
            );
        }
    }

    private void updateStatus() {

        if (task.isCompleted()) {

            txtTaskStatus.setText("Terminée");

            txtTaskStatus.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#DFF3E8")
                    )
            );

            txtTaskStatus.setTextColor(
                    Color.parseColor("#32805D")
            );

        } else {

            txtTaskStatus.setText("En cours");

            txtTaskStatus.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#FFF0D9")
                    )
            );

            txtTaskStatus.setTextColor(
                    Color.parseColor("#A87525")
            );
        }
    }

    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Supprimer la tâche")
                .setMessage(
                        "Voulez-vous vraiment supprimer cette tâche ?"
                )
                .setPositiveButton(
                        "Supprimer", (dialog, which) -> {

                            try {

                                if (database.deleteTask(taskId)) {

                                    refreshMainTasks();

                                    Toast.makeText(
                                            this,
                                            "Tâche supprimée avec succès",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    finish();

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

    @Override
    protected void onResume() {

        super.onResume();

        if (database != null && taskId != -1) {

            task = findTask();

            if (task != null) {

                displayTask();

            } else {

                finish();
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