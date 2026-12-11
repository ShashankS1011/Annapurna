// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.app.Activity;
import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Locale;

/**
 * Manages stopwatch and countdown cooking timers with background AlarmManager notification fallback.
 */
public class CookingTimerController {

    public interface HostCallbacks {
        int getRecipeId();
        String getRecipeName();
        void onRequestNotificationPermissionIfNeeded();
        void onCountdownCompletedInForeground(String recipeName);
    }

    /**
     * Pure-Java timer state machine for reliable elapsedRealtime math and unit testing.
     */
    public static class TimerState {
        private long secondsElapsed = 0L;
        private long countdownRemainingSeconds = 0L;
        private boolean countdownMode = false;
        private boolean running = false;
        private long lastTickElapsedMs = 0L;

        public void start(long nowElapsedMs) {
            lastTickElapsedMs = nowElapsedMs;
            running = true;
        }

        public void pause() {
            running = false;
        }

        public void reset() {
            secondsElapsed = 0L;
            countdownRemainingSeconds = 0L;
            countdownMode = false;
            running = false;
            lastTickElapsedMs = 0L;
        }

        public void startCountdown(int minutes, long nowElapsedMs) {
            if (minutes <= 0) return;
            countdownMode = true;
            countdownRemainingSeconds = minutes * 60L;
            lastTickElapsedMs = nowElapsedMs;
            running = true;
        }

        /**
         * Advances timer by elapsed milliseconds since last tick.
         *
         * @return true if a countdown just reached 0 during this tick.
         */
        public boolean tick(long nowElapsedMs) {
            if (!running) return false;
            long deltaSec = (nowElapsedMs - lastTickElapsedMs) / 1000L;
            if (deltaSec <= 0L) {
                return false;
            }
            lastTickElapsedMs += deltaSec * 1000L;

            if (countdownMode) {
                countdownRemainingSeconds = Math.max(0L, countdownRemainingSeconds - deltaSec);
                if (countdownRemainingSeconds == 0L) {
                    running = false;
                    countdownMode = false;
                    return true;
                }
            } else {
                secondsElapsed += deltaSec;
            }
            return false;
        }

        public boolean isCountdownMode() {
            return countdownMode;
        }

        public boolean isRunning() {
            return running;
        }

        public long getSecondsElapsed() {
            return secondsElapsed;
        }

        public long getCountdownRemainingSeconds() {
            return countdownRemainingSeconds;
        }

        public static String formatMinutesSeconds(long totalSeconds) {
            long clamped = Math.max(0L, totalSeconds);
            long mins = clamped / 60L;
            long secs = clamped % 60L;
            return String.format(Locale.US, "%02d:%02d", mins, secs);
        }
    }

    private final Context appContext;
    private final TextView txtMainTimer;
    private final MaterialButton btnMainStart;
    private final TextView txtCookingTimer;
    private final MaterialButton btnCookingToggle;
    private final HostCallbacks callbacks;

    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private final TimerState state = new TimerState();

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (!state.isRunning()) return;
            boolean finished = state.tick(SystemClock.elapsedRealtime());
            renderTimerText();
            if (finished) {
                handleCountdownComplete();
                return;
            }
            timerHandler.postDelayed(this, 1000L);
        }
    };

    public CookingTimerController(
            Context context,
            TextView txtMainTimer,
            MaterialButton btnMainStart,
            TextView txtCookingTimer,
            MaterialButton btnCookingToggle,
            HostCallbacks callbacks
    ) {
        this.appContext = context.getApplicationContext();
        this.txtMainTimer = txtMainTimer;
        this.btnMainStart = btnMainStart;
        this.txtCookingTimer = txtCookingTimer;
        this.btnCookingToggle = btnCookingToggle;
        this.callbacks = callbacks;
    }

    public void toggleTimerRunning() {
        if (state.isRunning()) {
            pauseTimer();
        } else {
            startTimer();
        }
    }

    public void startTimer() {
        timerHandler.removeCallbacks(timerRunnable);
        long now = SystemClock.elapsedRealtime();
        state.start(now);
        if (state.isCountdownMode() && state.getCountdownRemainingSeconds() > 0L) {
            scheduleBackgroundAlert(now);
        }
        renderTimerText();
        timerHandler.postDelayed(timerRunnable, 1000L);
    }

    public void pauseTimer() {
        timerHandler.removeCallbacks(timerRunnable);
        state.pause();
        TimerAlertReceiver.cancelCountdownAlert(appContext);
        renderTimerText();
    }

    public void resetTimer() {
        timerHandler.removeCallbacks(timerRunnable);
        state.reset();
        TimerAlertReceiver.cancelCountdownAlert(appContext);
        renderTimerText();
    }

    public void startCountdownMinutes(int minutes) {
        if (minutes <= 0) return;
        timerHandler.removeCallbacks(timerRunnable);
        long now = SystemClock.elapsedRealtime();
        state.startCountdown(minutes, now);
        if (callbacks != null) {
            callbacks.onRequestNotificationPermissionIfNeeded();
        }
        scheduleBackgroundAlert(now);
        renderTimerText();
        timerHandler.postDelayed(timerRunnable, 1000L);
    }

    public void showCustomTimerDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint(R.string.hint_minutes);
        int pad = (int) (16 * activity.getResources().getDisplayMetrics().density);
        FrameLayout container = new FrameLayout(activity);
        container.setPadding(pad, pad / 2, pad, 0);
        container.addView(input);

        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.dialog_custom_timer_title)
                .setView(container)
                .setPositiveButton(R.string.action_set, (d, w) -> {
                    String raw = input.getText() != null ? input.getText().toString().trim() : "";
                    try {
                        int mins = Integer.parseInt(raw);
                        if (mins > 0 && mins <= 600) {
                            startCountdownMinutes(mins);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    public void onResume() {
        if (state.isRunning()) {
            timerHandler.removeCallbacks(timerRunnable);
            timerHandler.post(timerRunnable);
        }
    }

    public void renderTimerText() {
        String text;
        if (state.isCountdownMode()) {
            long mins = state.getCountdownRemainingSeconds() / 60L;
            long secs = state.getCountdownRemainingSeconds() % 60L;
            text = appContext.getString(R.string.timer_countdown_format, mins, secs);
        } else if (state.getSecondsElapsed() > 0L || state.isRunning()) {
            long mins = state.getSecondsElapsed() / 60L;
            long secs = state.getSecondsElapsed() % 60L;
            text = appContext.getString(R.string.timer_running_format, mins, secs);
        } else {
            text = appContext.getString(R.string.timer_initial);
        }
        txtMainTimer.setText(text);
        txtCookingTimer.setText(text);
        int toggleLabel = state.isRunning() ? R.string.action_pause : R.string.action_start;
        btnMainStart.setText(toggleLabel);
        btnCookingToggle.setText(toggleLabel);
    }

    public void destroy() {
        timerHandler.removeCallbacks(timerRunnable);
    }

    private void scheduleBackgroundAlert(long nowElapsedMs) {
        int recipeId = callbacks != null ? callbacks.getRecipeId() : -1;
        String recipeName = callbacks != null ? callbacks.getRecipeName() : appContext.getString(R.string.app_name);
        long triggerAtMs = nowElapsedMs + (state.getCountdownRemainingSeconds() * 1000L);
        TimerAlertReceiver.scheduleCountdownAlert(appContext, triggerAtMs, recipeId, recipeName);
    }

    private void handleCountdownComplete() {
        TimerAlertReceiver.cancelCountdownAlert(appContext);
        renderTimerText();

        try {
            ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_ALARM, 85);
            tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 800);
            timerHandler.postDelayed(tg::release, 900L);
        } catch (Exception ignored) {
        }

        if (callbacks != null) {
            String recipeName = callbacks.getRecipeName();
            if (recipeName == null || recipeName.trim().isEmpty()) {
                recipeName = appContext.getString(R.string.app_name);
            }
            callbacks.onCountdownCompletedInForeground(recipeName);
        }
    }
}
