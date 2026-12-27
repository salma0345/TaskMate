package com.example.taskmate;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.text.ParsePosition;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskNotificationManager {

    private static final String CHANNEL_ID = "taskmate_reminders";

    private final Activity activity;

    public TaskNotificationManager(Activity activity) {

        this.activity = activity;

        createNotificationChannel();
    }

    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Rappels TaskMate",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription(
                    "Notifications concernant les tâches et les échéances."
            );

            NotificationManager manager =
                    activity.getSystemService(NotificationManager.class);

            if (manager != null) {

                manager.createNotificationChannel(channel);
            }
        }
    }

    private long getDeadline(Task task) {

        SimpleDateFormat format = new SimpleDateFormat(
                "d/M/yyyy H:mm",
                Locale.FRANCE
        );

        format.setLenient(false);

        String value = task.getDate()
                + " "
                + task.getTime();

        ParsePosition position = new ParsePosition(0);

        Date date = format.parse(value, position);

        if (date == null
                || position.getIndex() != value.length()) {

            return Long.MAX_VALUE;
        }

        return date.getTime();
    }

    public boolean sendSummary(List<Task> tasks) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED) {

            return false;
        }

        NotificationManagerCompat manager =
                NotificationManagerCompat.from(activity);

        if (!manager.areNotificationsEnabled()) {

            return false;
        }

        int remaining = 0;
        int urgent = 0;
        int overdue = 0;
        int today = 0;

        long now = System.currentTimeMillis();

        long oneDay = 24 * 60 * 60 * 1000L;

        Calendar calendar = Calendar.getInstance();

        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        long startToday = calendar.getTimeInMillis();

        calendar.add(Calendar.DAY_OF_YEAR, 1);

        long startTomorrow = calendar.getTimeInMillis();

        for (Task task : tasks) {

            if (!task.isCompleted()) {

                remaining++;

                long deadline = getDeadline(task);

                if (deadline < now) {

                    overdue++;

                } else if (deadline - now <= oneDay) {

                    urgent++;
                }

                if (deadline >= startToday
                        && deadline < startTomorrow) {

                    today++;
                }
            }
        }

        String title;
        String message;

        if (remaining == 0) {

            title = "Bravo !";

            message = "Vous avez terminé toutes vos tâches.";

        } else if (overdue > 0) {

            title = "Attention aux tâches en retard";

            message = "Vous avez " + overdue
                    + " tâche(s) en retard.";

        } else if (urgent > 0) {

            title = "Échéances proches";

            message = "Vous avez " + urgent
                    + " tâche(s) à terminer dans les prochaines 24 heures.";

        } else {

            title = "Votre planning TaskMate";

            message = "Vous avez " + today
                    + " tâche(s) pour aujourd'hui.";
        }

        String details = message
                + "\n\nTâches restantes : " + remaining
                + "\nTâches du jour : " + today
                + "\nÉchéances proches : " + urgent
                + "\nTâches en retard : " + overdue;

        Intent intent = new Intent(
                activity,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        PendingIntent pendingIntent = PendingIntent.getActivity(
                activity,
                100,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        activity,
                        CHANNEL_ID
                )
                        .setSmallIcon(
                                android.R.drawable.ic_dialog_info
                        )
                        .setColor(0xFF6854BA)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(details)
                        )
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

        try {

            manager.notify(100, builder.build());

            return true;

        } catch (SecurityException exception) {

            return false;
        }
    }
}