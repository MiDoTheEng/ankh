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

    /** Set when the AOD should stay away until you next wake the phone (pocket, power button, timeout). */
    static volatile boolean suppressAod;
    private boolean aodLaunching;
    private final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable startAod = this::startAod;

    private final BroadcastReceiver screenOn = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            if (Intent.ACTION_SCREEN_OFF.equals(i.getAction())) {
                if (AodActivity.showing) { suppressAod = true; return; }   // power pressed on the AOD: really off
                if (aodWanted()) { aodLaunching = true; handler.postDelayed(startAod, 450); }
                return;
            }
            // screen on
            handler.removeCallbacks(startAod);
            if (aodLaunching || AodActivity.showing) { aodLaunching = false; return; }   // that was the AOD itself
            suppressAod = false;
            showLockScreen();
        }
    };

    private boolean aodWanted() {
        String mode = getSharedPreferences("launcher", MODE_PRIVATE).getString("aod", "off");
        if ("off".equals(mode) || suppressAod) return false;
        AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
        if (am != null && (am.getMode() == AudioManager.MODE_IN_CALL
                || am.getMode() == AudioManager.MODE_IN_COMMUNICATION)) return false;
        Intent batt = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (batt != null) {
            int level = batt.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, 100);
            int scale = batt.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, 100);
            int status = batt.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, 0);
            boolean charging = status == android.os.BatteryManager.BATTERY_STATUS_CHARGING
                    || status == android.os.BatteryManager.BATTERY_STATUS_FULL;
            if (!charging && level * 100 / Math.max(1, scale) < 20) return false;   // save the last 20%
        }
        return true;
    }

    private void startAod() {
        if (!aodWanted()) { aodLaunching = false; return; }
        try {
            startActivity(new Intent(this, AodActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION
                            | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS));
        } catch (Exception e) { aodLaunching = false; }
    }

    @Override
    protected void onServiceConnected() {
        instance = this;
        IntentFilter f = new IntentFilter(Intent.ACTION_SCREEN_ON);
        f.addAction(Intent.ACTION_SCREEN_OFF);
        registerReceiver(screenOn, f);
    }

    @Override
    public boolean onUnbind(Intent intent) {
        instance = null;
        try { unregisterReceiver(screenOn); } catch (Exception ignored) { }
        return super.onUnbind(intent);
    }

    static boolean phoneLocked(Context c) {
        android.app.KeyguardManager km = (android.app.KeyguardManager) c.getSystemService(KEYGUARD_SERVICE);
        return km != null && km.isKeyguardLocked();
    }

    private void showLockScreen() {
        if (!getSharedPreferences("launcher", MODE_PRIVATE).getBoolean("lockscreen", true)) return;
        if (!phoneLocked(this)) return;            // already unlocked (fingerprint was faster)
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
