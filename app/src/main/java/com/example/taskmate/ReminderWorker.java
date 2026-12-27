package com.example.taskmate;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.text.SimpleDateFormat;
import java.text.ParsePosition;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ReminderWorker extends Worker {

    private static final String CHANNEL_ID =
            "taskmate_auto_reminders";

    private static final long ONE_DAY =
            24 * 60 * 60 * 1000L;

    private final Context context;
    private final SharedPreferences preferences;

    public ReminderWorker(
            @NonNull Context context,
            @NonNull WorkerParameters params) {

        super(context, params);

        this.context = context.getApplicationContext();

        preferences = this.context.getSharedPreferences(
                "taskmate_reminders",
                Context.MODE_PRIVATE
        );
    }

    @NonNull
    @Override
    public Result doWork() {

        if (!preferences.getBoolean("enabled", false)) {
            return Result.success();
        }

        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED) {

            return Result.success();
        }

        if (!NotificationManagerCompat.from(context)
                .areNotificationsEnabled()) {

            return Result.success();
        }

        TaskDatabase database = new TaskDatabase(context);

        try {

            ArrayList<Task> tasks = database.getAllTasks();

            checkTasks(tasks);

            return Result.success();

        } catch (RuntimeException e) {

            return Result.retry();

        } finally {

            database.close();
        }
    }

    private void checkTasks(ArrayList<Task> tasks) {

        long now = System.currentTimeMillis();

        Calendar calendar = Calendar.getInstance();

        SimpleDateFormat dayFormat =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.FRANCE
                );

        String today = dayFormat.format(new Date(now));

        ArrayList<Task> dailyTasks = new ArrayList<>();
        ArrayList<Task> urgentTasks = new ArrayList<>();
        ArrayList<Task> overdueTasks = new ArrayList<>();

        for (Task task : tasks) {

            if (task.isCompleted()) {
                continue;
            }

            long deadline = getDeadline(task);

            if (deadline == -1) {
                continue;
            }

            String taskDay =
                    dayFormat.format(new Date(deadline));

            // Tâches prévues aujourd'hui
            if (taskDay.equals(today)) {
                dailyTasks.add(task);
            }

            // Tâches dont l'échéance est dépassée
            if (deadline < now) {

                String key = "overdue_" + task.getId();

                if (preferences.getLong(key, -1)
                        != deadline) {

                    overdueTasks.add(task);
                }

                // Échéances dans les prochaines 24 heures
            } else if (deadline - now <= ONE_DAY) {

                String key = "urgent_" + task.getId();

                if (preferences.getLong(key, -1)
                        != deadline) {

                    urgentTasks.add(task);
                }
            }
        }

        // Rappel quotidien à partir de 8 heures
        if (!dailyTasks.isEmpty()
                && calendar.get(Calendar.HOUR_OF_DAY) >= 8
                && !today.equals(
                preferences.getString("last_daily", "")
        )) {

            if (sendNotification(
                    201,
                    "Votre programme du jour",
                    "Vous avez " + dailyTasks.size()
                            + " tâche(s) prévues aujourd'hui.",
                    dailyTasks
            )) {

                preferences.edit()
                        .putString("last_daily", today)
                        .apply();
            }
        }

        // Notification des échéances proches
        if (!urgentTasks.isEmpty()) {

            if (sendNotification(
                    202,
                    "Échéances proches",
                    urgentTasks.size()
                            + " tâche(s) à terminer dans les 24 h.",
                    urgentTasks
            )) {

                rememberNotifications(
                        urgentTasks,
                        "urgent_"
                );
            }
        }

        // Notification des tâches en retard
        if (!overdueTasks.isEmpty()) {

            if (sendNotification(
                    203,
                    "Tâches en retard",
                    overdueTasks.size()
                            + " tâche(s) ont dépassé leur échéance.",
                    overdueTasks
            )) {

                rememberNotifications(
                        overdueTasks,
                        "overdue_"
                );
            }
        }
    }

    private long getDeadline(Task task) {

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "d/M/yyyy H:mm",
                        Locale.FRANCE
                );

        format.setLenient(false);

        String value = task.getDate()
                + " " + task.getTime();

        ParsePosition position = new ParsePosition(0);

        Date date = format.parse(value, position);

        if (date == null
                || position.getIndex() != value.length()) {

            return -1;
        }

        return date.getTime();
    }

    // Éviter les notifications répétitives
    private void rememberNotifications(
            ArrayList<Task> tasks,
            String prefix) {

        SharedPreferences.Editor editor =
                preferences.edit();

        for (Task task : tasks) {

            editor.putLong(
                    prefix + task.getId(),
                    getDeadline(task)
            );
        }

        editor.apply();
    }

    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Rappels automatiques",
                            NotificationManager.IMPORTANCE_DEFAULT
                    );

            channel.setDescription(
                    "Rappels des tâches et des échéances TaskMate"
            );

            NotificationManager manager =
                    context.getSystemService(
                            NotificationManager.class
                    );

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private boolean sendNotification(
            int id,
            String title,
            String message,
            ArrayList<Task> tasks) {

        if (isStopped()
                || !preferences.getBoolean("enabled", false)) {

            return false;
        }

        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED) {

            return false;
        }

        createNotificationChannel();

        NotificationManagerCompat manager =
                NotificationManagerCompat.from(context);

        if (!manager.areNotificationsEnabled()) {
            return false;
        }

        if (Build.VERSION.SDK_INT >= 26) {

            NotificationManager systemManager =
                    context.getSystemService(
                            NotificationManager.class
                    );

            if (systemManager != null) {

                NotificationChannel channel =
                        systemManager.getNotificationChannel(
                                CHANNEL_ID
                        );

                if (channel != null
                        && channel.getImportance()
                        == NotificationManager.IMPORTANCE_NONE) {

                    return false;
                }
            }
        }

        Intent intent = new Intent(
                context,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        context,
                        id,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        StringBuilder details =
                new StringBuilder(message);

        details.append("\n\n");

        int limit = Math.min(tasks.size(), 5);

        for (int i = 0; i < limit; i++) {

            details.append("• ")
                    .append(tasks.get(i).getTitle())
                    .append("\n");
        }

        if (tasks.size() > limit) {

            details.append("Et ")
                    .append(tasks.size() - limit)
                    .append(" autre(s) tâche(s).");
        }

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID
                )
                        .setSmallIcon(
                                android.R.drawable.ic_dialog_info
                        )
                        .setContentTitle(title)
                        .setContentText(message)
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(details.toString())
                        )
                        .setPriority(
                                NotificationCompat.PRIORITY_DEFAULT
                        )
                        .setColor(0xFF6750A4)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

        manager.notify(id, builder.build());

        return true;
    }
}