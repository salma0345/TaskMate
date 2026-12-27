package com.example.taskmate;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PomodoroManager {

    private static final long FOCUS_TIME = 25 * 60 * 1000L;
    private static final long BREAK_TIME = 5 * 60 * 1000L;

    private final Activity activity;
    private final SharedPreferences preferences;

    private CountDownTimer timer;

    private long remainingTime = FOCUS_TIME;
    private long totalTime = FOCUS_TIME;
    private long endTime;

    private boolean isRunning = false;
    private boolean isFocusMode = true;

    private TextView txtTimer;
    private TextView txtMode;
    private TextView txtStatus;
    private TextView txtSessions;

    private Button btnStart;
    private CircularProgressIndicator progress;

    public PomodoroManager(Activity activity) {
        this.activity = activity;

        preferences = activity.getSharedPreferences(
                "pomodoro_stats",
                Activity.MODE_PRIVATE
        );
    }

    public void show() {

        View view = activity.getLayoutInflater()
                .inflate(R.layout.dialog_pomodoro, null);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(view)
                .create();

        txtTimer = view.findViewById(R.id.txtTimer);
        txtMode = view.findViewById(R.id.txtPomodoroMode);
        txtStatus = view.findViewById(R.id.txtTimerStatus);
        txtSessions = view.findViewById(R.id.txtSessionsCompleted);

        progress = view.findViewById(R.id.progressPomodoro);

        btnStart = view.findViewById(R.id.btnStartTimer);

        Button btnFocus = view.findViewById(R.id.btnFocusMode);
        Button btnBreak = view.findViewById(R.id.btnBreakMode);
        Button btnReset = view.findViewById(R.id.btnResetTimer);
        Button btnClose = view.findViewById(R.id.btnClosePomodoro);

        btnFocus.setOnClickListener(v -> {
            if (!isFocusMode) {
                changeMode(true);
            }
        });

        btnBreak.setOnClickListener(v -> {
            if (isFocusMode) {
                changeMode(false);
            }
        });

        btnStart.setOnClickListener(v -> {
            if (isRunning) {
                pauseTimer();
            } else {
                startTimer();
            }
        });

        btnReset.setOnClickListener(v -> resetTimer());

        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.setOnDismissListener(d -> pauseTimer());

        updateDisplay();

        dialog.show();
    }

    private void startTimer() {

        isRunning = true;

        endTime = SystemClock.elapsedRealtime()
                + remainingTime;

        timer = new CountDownTimer(remainingTime, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {
                remainingTime = millisUntilFinished;
                updateDisplay();
            }

            @Override
            public void onFinish() {

                isRunning = false;
                timer = null;

                if (isFocusMode) {

                    int sessions = getCompletedSessions();

                    preferences.edit()
                            .putInt(getTodayKey(), sessions + 1)
                            .apply();

                    changeMode(false);

                    txtStatus.setText(
                            "Bravo ! Prenez une pause."
                    );

                } else {

                    changeMode(true);

                    txtStatus.setText(
                            "Pause terminée. Prêt à reprendre ?"
                    );
                }
            }

        }.start();

        updateDisplay();
    }

    private void pauseTimer() {

        if (isRunning) {

            remainingTime = Math.max(
                    0,
                    endTime - SystemClock.elapsedRealtime()
            );
        }

        if (timer != null) {
            timer.cancel();
            timer = null;
        }

        isRunning = false;

        updateDisplay();
    }

    private void resetTimer() {

        if (timer != null) {
            timer.cancel();
            timer = null;
        }

        isRunning = false;
        remainingTime = totalTime;

        updateDisplay();
    }

    private void changeMode(boolean focusMode) {

        if (timer != null) {
            timer.cancel();
            timer = null;
        }

        isRunning = false;
        isFocusMode = focusMode;

        totalTime = focusMode ? FOCUS_TIME : BREAK_TIME;
        remainingTime = totalTime;

        updateDisplay();
    }

    private String getTodayKey() {

        return "sessions_" + new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
        ).format(new Date());
    }

    private int getCompletedSessions() {
        return preferences.getInt(getTodayKey(), 0);
    }

    private void updateDisplay() {

        if (txtTimer == null) {
            return;
        }

        long seconds = (remainingTime + 999) / 1000;

        long minutes = seconds / 60;
        long remainingSeconds = seconds % 60;

        txtTimer.setText(
                String.format(
                        Locale.US,
                        "%02d:%02d",
                        minutes,
                        remainingSeconds
                )
        );

        txtMode.setText(
                isFocusMode ? "CONCENTRATION" : "PAUSE"
        );

        int percentage = (int) (
                remainingTime * 100 / totalTime
        );

        progress.setProgress(percentage);

        txtSessions.setText(
                String.valueOf(getCompletedSessions())
        );

        btnStart.setText(
                isRunning ? "Pause" :
                        remainingTime < totalTime
                                ? "Reprendre" : "Démarrer"
        );

        if (isRunning) {

            txtStatus.setText(
                    isFocusMode
                            ? "Restez concentré !"
                            : "Profitez de votre pause."
            );

        } else if (remainingTime < totalTime) {

            txtStatus.setText("Minuteur en pause");

        } else {

            txtStatus.setText("Prêt à commencer");
        }
    }
}