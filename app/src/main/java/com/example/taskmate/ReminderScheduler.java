package com.example.taskmate;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public class ReminderScheduler {

    private static final String WORK_NAME =
            "taskmate_auto_reminders";

    private static SharedPreferences getPreferences(
            Context context) {

        return context.getSharedPreferences(
                "taskmate_reminders",
                Context.MODE_PRIVATE
        );
    }

    public static boolean isEnabled(Context context) {

        return getPreferences(context)
                .getBoolean("enabled", false);
    }

    // Activer les rappels automatiques
    public static void enable(Context context) {

        getPreferences(context)
                .edit()
                .putBoolean("enabled", true)
                .apply();

        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(
                        ReminderWorker.class,
                        15,
                        TimeUnit.MINUTES
                ).build();

        WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                        WORK_NAME,
                        ExistingPeriodicWorkPolicy.KEEP,
                        request
                );
    }

    // Désactiver les rappels automatiques
    public static void disable(Context context) {

        getPreferences(context)
                .edit()
                .putBoolean("enabled", false)
                .apply();

        WorkManager.getInstance(context)
                .cancelUniqueWork(WORK_NAME);

        NotificationManagerCompat manager =
                NotificationManagerCompat.from(context);

        manager.cancel(201);
        manager.cancel(202);
        manager.cancel(203);
    }

    private static boolean notificationsAllowed(
            Context context) {

        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED) {

            return false;
        }

        return NotificationManagerCompat.from(context)
                .areNotificationsEnabled();
    }

    // Interface des paramètres des rappels
    public static void showSettings(Activity activity) {

        boolean enabled = isEnabled(activity);

        String status = enabled
                ? "Activés"
                : "Désactivés";

        String message =
                "État : " + status + "\n\n"
                        + "📅 Rappel des tâches du jour\n\n"
                        + "⏰ Rappel avant les échéances\n\n"
                        + "🔴 Détection des tâches en retard\n\n"
                        + "Vérification périodique en arrière-plan.";

        if (!notificationsAllowed(activity)) {

            message += "\n\nLes notifications sont bloquées "
                    + "dans les paramètres Android.";
        }

        new AlertDialog.Builder(activity)
                .setTitle("Rappels automatiques")
                .setMessage(message)

                .setPositiveButton(
                        enabled ? "Désactiver" : "Activer",
                        (dialog, which) -> {

                            if (enabled) {

                                disable(activity);

                                Toast.makeText(
                                        activity,
                                        "Rappels désactivés",
                                        Toast.LENGTH_SHORT
                                ).show();

                            } else {

                                if (!notificationsAllowed(activity)) {

                                    Toast.makeText(
                                            activity,
                                            "Autorisez les notifications, "
                                                    + "puis revenez activer les rappels.",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    Intent intent = new Intent(
                                            Settings.ACTION_APP_NOTIFICATION_SETTINGS
                                    );

                                    intent.putExtra(
                                            Settings.EXTRA_APP_PACKAGE,
                                            activity.getPackageName()
                                    );

                                    activity.startActivity(intent);

                                    return;
                                }

                                enable(activity);

                                Toast.makeText(
                                        activity,
                                        "Rappels activés",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                )

                .setNegativeButton("Fermer", null)
                .show();
    }
}