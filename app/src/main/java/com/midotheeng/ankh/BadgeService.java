package com.midotheeng.ankh;

import android.app.Notification;
import android.content.ComponentName;
import android.content.Context;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import java.util.HashMap;
import java.util.Map;

/**
 * Counts unread notifications per app so the Ankh home screen can show a number on each icon.
 * Only counts; never reads the text. Runs only when Android delivers a notification change.
 */
public class BadgeService extends NotificationListenerService {

    /** package -> count. Touched only on the main thread. */
    static final Map<String, Integer> counts = new HashMap<>();
    /** Set by the home screen while it's visible. */
    static Runnable onChange;

    @Override
    public void onListenerConnected() { recount(); }

    @Override
    public void onListenerDisconnected() {
        counts.clear();
        if (onChange != null) onChange.run();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) { recount(); }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) { recount(); }

    private void recount() {
        StatusBarNotification[] active;
        try {
            active = getActiveNotifications();
        } catch (Exception e) {
            return;
        }
        Map<String, Integer> m = new HashMap<>();
        if (active != null) {
            for (StatusBarNotification sbn : active) {
                Notification n = sbn.getNotification();
                if (n == null) continue;
                // skip music players, downloads, "running" notices and group headers
                if ((n.flags & Notification.FLAG_ONGOING_EVENT) != 0) continue;
                if ((n.flags & Notification.FLAG_FOREGROUND_SERVICE) != 0) continue;
                if ((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) continue;
                String pkg = sbn.getPackageName();
                if (getPackageName().equals(pkg)) continue;
                int add = n.number > 0 ? n.number : 1;
                Integer old = m.get(pkg);
                m.put(pkg, old == null ? add : old + add);
            }
        }
        if (m.equals(counts)) return;          // nothing visible changed
        counts.clear();
        counts.putAll(m);
        if (onChange != null) onChange.run();
    }

    static boolean isEnabled(Context c) {
        String flat = Settings.Secure.getString(c.getContentResolver(), "enabled_notification_listeners");
        return flat != null && flat.contains(new ComponentName(c, BadgeService.class).flattenToString());
    }
}
