package com.midotheeng.ankh;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.os.Build;
import android.view.accessibility.AccessibilityEvent;

/**
 * Only job: lock the screen when you double-tap the Ankh home screen.
 * Android allows a normal app to lock the phone (keeping fingerprint/face unlock working)
 * only through an accessibility service. It reads nothing and does no work in the background.
 */
public class LockService extends AccessibilityService {

    private static LockService instance;

    @Override
    protected void onServiceConnected() {
        instance = this;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        instance = null;
        return super.onUnbind(intent);
    }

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
