package com.midotheeng.ankh;

import android.accessibilityservice.AccessibilityService;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.os.Build;
import android.view.accessibility.AccessibilityEvent;

/**
 * Locks the screen when you double-tap the Ankh home screen, and shows the Ankh lock screen
 * when the screen turns on (accessibility services may open a screen from the background,
 * so no extra always-running service is needed).
 * Android allows a normal app to lock the phone (keeping fingerprint/face unlock working)
 * only through an accessibility service. It reads nothing and does no work in the background.
 */
public class LockService extends AccessibilityService {

    private static LockService instance;

    private final BroadcastReceiver screenOn = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { showLockScreen(); }
    };

    @Override
    protected void onServiceConnected() {
        instance = this;
        registerReceiver(screenOn, new IntentFilter(Intent.ACTION_SCREEN_ON));
    }

    @Override
    public boolean onUnbind(Intent intent) {
        instance = null;
        try { unregisterReceiver(screenOn); } catch (Exception ignored) { }
        return super.onUnbind(intent);
    }

    private void showLockScreen() {
        if (!getSharedPreferences("launcher", MODE_PRIVATE).getBoolean("lockscreen", true)) return;
        AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
        if (am != null && (am.getMode() == AudioManager.MODE_IN_CALL
                || am.getMode() == AudioManager.MODE_IN_COMMUNICATION)) return;   // not during calls
        try {
            startActivity(new Intent(this, LockActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION
                            | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS));
        } catch (Exception ignored) { }
    }

    static boolean isRunning() { return instance != null; }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) { }

    @Override
    public void onInterrupt() { }

    /** @return true if the screen was locked; false if the service isn't switched on yet. */
    static boolean lockScreen() {
        if (instance == null || Build.VERSION.SDK_INT < 28) return false;
        return instance.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
    }
}
