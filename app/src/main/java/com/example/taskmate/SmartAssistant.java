package com.example.taskmate;

import android.app.Activity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import java.text.SimpleDateFormat;
import java.text.ParsePosition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SmartAssistant {

    private final Activity activity;
    private final List<Task> tasks;
    private final PomodoroManager pomodoroManager;

    private static final long DAY = 24 * 60 * 60 * 1000L;

    public SmartAssistant(
            Activity activity,
            List<Task> tasks,
            PomodoroManager pomodoroManager) {

        this.activity = activity;
        this.tasks = tasks;
        this.pomodoroManager = pomodoroManager;
    }

    public void show() {

        View view = activity.getLayoutInflater()
                .inflate(R.layout.dialog_smart_assistant, null);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(view)
                .create();

        TextView txtRemaining =
                view.findViewById(R.id.txtAiRemaining);

        TextView txtUrgent =
                view.findViewById(R.id.txtAiUrgent);

        TextView txtOverdue =
                view.findViewById(R.id.txtAiOverdue);

        RadioGroup radioDuration =
                view.findViewById(R.id.radioGroupDuration);

        RadioGroup radioStrategy =
                view.findViewById(R.id.radioGroupStrategy);

        Button btnGenerate =
                view.findViewById(R.id.btnGeneratePlan);

        Button btnClose =
                view.findViewById(R.id.btnCloseAssistant);

        Button btnStartFocus =
                view.findViewById(R.id.btnStartAiFocus);

        LinearLayout layoutResult =
                view.findViewById(R.id.layoutAiResult);

        TextView txtRecommendation =
                view.findViewById(R.id.txtAiRecommendation);

        TextView txtProgram =
                view.findViewById(R.id.txtAiProgram);

        long now = System.currentTimeMillis();

        ArrayList<Task> remainingTasks = getRemainingTasks();

        int urgent = 0;
        int overdue = 0;

        // Analyse des tâches non terminées

        for (Task task : remainingTasks) {

            long deadline = getDeadline(task);

            if (deadline < now) {

                overdue++;

            } else if (deadline - now <= DAY) {

                urgent++;
            }
        }

        txtRemaining.setText(
                String.valueOf(remainingTasks.size())
        );

        txtUrgent.setText(String.valueOf(urgent));

        txtOverdue.setText(String.valueOf(overdue));

        // Génération du programme personnalisé

        btnGenerate.setOnClickListener(v -> {

            int duration = getDuration(radioDuration);

            int strategy = radioStrategy.getCheckedRadioButtonId();

            ArrayList<Task> sortedTasks = getRemainingTasks();

            long currentTime = System.currentTimeMillis();

            sortTasks(sortedTasks, strategy, currentTime);

            layoutResult.setVisibility(View.VISIBLE);

            if (sortedTasks.isEmpty()) {

                txtRecommendation.setText(
                        "Bravo ! Vous avez terminé toutes vos tâches."
                );

                txtProgram.setText(
                        "Aucune tâche à planifier pour le moment. "
                                + "Profitez de votre temps libre."
                );

                btnStartFocus.setVisibility(View.GONE);

            } else {

                btnStartFocus.setVisibility(View.VISIBLE);

                Task firstTask = sortedTasks.get(0);

                txtRecommendation.setText(
                        createRecommendation(
                                firstTask,
                                currentTime,
                                strategy
                        )
                );

                txtProgram.setText(
                        generateProgram(sortedTasks, duration)
                );
            }

            view.post(() ->
                    ((ScrollView) view).fullScroll(View.FOCUS_DOWN)
            );
        });

        radioDuration.setOnCheckedChangeListener(
                (group, checkedId) ->
                        layoutResult.setVisibility(View.GONE)
        );

        radioStrategy.setOnCheckedChangeListener(
                (group, checkedId) ->
                        layoutResult.setVisibility(View.GONE)
        );

        // Connexion avec le mode concentration

        btnStartFocus.setOnClickListener(v -> {

            dialog.dismiss();

            pomodoroManager.show();
        });

        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private ArrayList<Task> getRemainingTasks() {

        ArrayList<Task> remaining = new ArrayList<>();

        for (Task task : tasks) {

            if (!task.isCompleted()) {

                remaining.add(task);
            }
        }

        return remaining;
    }

    private int getDuration(RadioGroup radioGroup) {

        int selected = radioGroup.getCheckedRadioButtonId();

        if (selected == R.id.radio30Minutes) {

            return 30;

        } else if (selected == R.id.radio120Minutes) {

            return 120;
        }

        return 60;
    }

    private long getDeadline(Task task) {

        SimpleDateFormat format = new SimpleDateFormat(
                "d/M/yyyy H:mm",
                Locale.FRANCE
        );

        format.setLenient(false);

        String value = task.getDate() + " " + task.getTime();

        ParsePosition position = new ParsePosition(0);

        Date date = format.parse(value, position);

        if (date == null || position.getIndex() != value.length()) {

            return Long.MAX_VALUE;
        }

        return date.getTime();
    }

    private int getPriorityScore(Task task) {

        if ("Haute".equalsIgnoreCase(task.getPriority())) {

            return 3;

        } else if ("Moyenne".equalsIgnoreCase(task.getPriority())) {

            return 2;
        }

        return 1;
    }

    // Calcul du score de recommandation

    private int calculateScore(Task task, long now) {

        int score = getPriorityScore(task) * 20;

        long deadline = getDeadline(task);

        if (deadline == Long.MAX_VALUE) {

            return score;
        }

        long difference = deadline - now;

        if (difference < 0) {

            score += 100;

        } else if (difference <= DAY) {

            score += 60;

        } else if (difference <= 3 * DAY) {

            score += 30;

        } else if (difference <= 7 * DAY) {

            score += 10;
        }

        return score;
    }

    private void sortTasks(
            ArrayList<Task> taskList,
            int strategy,
            long now) {

        Collections.sort(taskList, (task1, task2) -> {

            int comparison;

            if (strategy == R.id.radioDeadline) {

                comparison = Long.compare(
                        getDeadline(task1),
                        getDeadline(task2)
                );

                if (comparison != 0) {

                    return comparison;
                }

                return Integer.compare(
                        getPriorityScore(task2),
                        getPriorityScore(task1)
                );

            } else if (strategy == R.id.radioPriority) {

                comparison = Integer.compare(
                        getPriorityScore(task2),
                        getPriorityScore(task1)
                );

            } else {

                comparison = Integer.compare(
                        calculateScore(task2, now),
                        calculateScore(task1, now)
                );
            }

            if (comparison != 0) {

                return comparison;
            }

            return Long.compare(
                    getDeadline(task1),
                    getDeadline(task2)
            );
        });
    }

    private String createRecommendation(
            Task task,
            long now,
            int strategy) {

        String reason;

        long deadline = getDeadline(task);

        if (deadline < now) {

            reason = "Cette tâche est en retard.";

        } else if (strategy == R.id.radioPriority) {

            reason = "Cette tâche fait partie des priorités "
                    + "les plus élevées.";

        } else if (deadline - now <= DAY) {

            reason = "Son échéance approche.";

        } else if (strategy == R.id.radioDeadline
                && deadline != Long.MAX_VALUE) {

            reason = "Son échéance est la plus proche.";

        } else {

            reason = "Elle est recommandée selon votre stratégie.";
        }

        return "✦ Tâche recommandée :\n"
                + task.getTitle()
                + "\n\n"
                + reason
                + "\nPriorité : "
                + task.getPriority();
    }

    private String generateProgram(
            ArrayList<Task> sortedTasks,
            int availableMinutes) {

        int maxSessions = availableMinutes / 30;

        int sessions = Math.min(
                maxSessions,
                sortedTasks.size()
        );

        StringBuilder program = new StringBuilder();

        program.append("📚 Votre planning de révision\n\n");

        for (int i = 0; i < sessions; i++) {

            Task task = sortedTasks.get(i);

            program.append("SESSION ")
                    .append(i + 1)
                    .append("\n");

            program.append(task.getTitle())
                    .append("\n");

            program.append("Matière : ")
                    .append(task.getSubject())
                    .append("\n");

            program.append("Priorité : ")
                    .append(task.getPriority())
                    .append("\n");

            program.append("Échéance : ")
                    .append(task.getDate())
                    .append(" à ")
                    .append(task.getTime())
                    .append("\n");

            program.append("⏱ Concentration : 25 min\n");

            program.append("☕ Pause : 5 min\n");

            program.append("\n");
        }

        int workMinutes = sessions * 25;
        int breakMinutes = sessions * 5;

        int unusedMinutes =
                availableMinutes - workMinutes - breakMinutes;

        program.append("━━━━━━━━━━━━━━\n\n");

        program.append("RÉSUMÉ DU PROGRAMME\n\n");

        program.append("Sessions : ")
                .append(sessions)
                .append("\n");

        program.append("Concentration : ")
                .append(workMinutes)
                .append(" min\n");

        program.append("Pauses : ")
                .append(breakMinutes)
                .append(" min\n");

        program.append("Durée totale : ")
                .append(workMinutes + breakMinutes)
                .append(" min\n");

        if (unusedMinutes > 0) {

            program.append("Temps non planifié : ")
                    .append(unusedMinutes)
                    .append(" min\n");
        }

        if (sortedTasks.size() > sessions) {

            program.append("\nTâches à planifier plus tard : ")
                    .append(sortedTasks.size() - sessions)
                    .append("\n");
        }

        program.append("\nBon courage pour vos révisions ! 💜");

        return program.toString();
    }
}