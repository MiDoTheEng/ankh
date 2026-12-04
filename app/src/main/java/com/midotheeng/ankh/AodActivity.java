package com.midotheeng.ankh;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Themed always-on display. Android doesn't let apps replace the built-in AOD, so this keeps
 * the screen on at minimum brightness with almost every pixel black (on OLED black pixels are
 * off). Battery guards: pocket/face-down sensor, optional 10-minute limit, not below 20%.
 */
public class AodActivity extends Activity implements SensorEventListener {

    /** Unlocked another way (fingerprint, face): get out of the way. */
    private final android.content.BroadcastReceiver unlocked = new android.content.BroadcastReceiver() {
        @Override public void onReceive(android.content.Context c, android.content.Intent i) { finish(); }
    };

    static volatile boolean showing;

    private static final int DIM_GOLD = 0xFF9C7A34;
    private final Handler h = new Handler(Looper.getMainLooper());
    private final Random rnd = new Random();
    private FrameLayout root;
    private LinearLayout col;
    private TextView clock, date;
    private String style;
    private SensorManager sensors;
    private GestureDetector gestures;
    private float dp;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            updateClock();
            shift();
            Calendar c = Calendar.getInstance();
            long toNextMinute = (60 - c.get(Calendar.SECOND)) * 1000L - c.get(Calendar.MILLISECOND) + 50;
            h.postDelayed(this, toNextMinute);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        showing = true;
        dp = getResources().getDisplayMetrics().density;
        style = getSharedPreferences("launcher", MODE_PRIVATE).getString("style", "egypt");

        if (Build.VERSION.SDK_INT >= 27) { setShowWhenLocked(true); setTurnScreenOn(true); }
        else getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.screenBrightness = 0.01f;                        // as dim as the screen goes
        getWindow().setAttributes(lp);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);

        ImageView emblem = new ImageView(this);
        int emblemRes = style.equals("roman") ? R.drawable.sign_roman_social
                : style.equals("islamic") ? R.drawable.sign_islamic_social : R.drawable.sign_eye;
        emblem.setImageResource(emblemRes);
        emblem.setColorFilter(dimFilter(0.45f));
        col.addView(emblem, new LinearLayout.LayoutParams((int) (54 * dp), (int) (54 * dp)));

        clock = new TextView(this);
        clock.setTextColor(DIM_GOLD);
        clock.setTypeface(Typeface.create(Typeface.SERIF, Typeface.NORMAL));
        clock.setTextSize(style.equals("roman") ? 44 : 64);
        if (style.equals("roman")) clock.setLetterSpacing(0.08f);
        clock.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-2, -2);
        cl.topMargin = (int) (6 * dp);
        col.addView(clock, cl);

        date = new TextView(this);
        date.setTextColor(0xFF6E5A30);
        date.setTypeface(Typeface.SERIF);
        date.setTextSize(15);
        col.addView(date, new LinearLayout.LayoutParams(-2, -2));

        col.addView(notificationRow(), new LinearLayout.LayoutParams(-2, -2));

        root.addView(col, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        setContentView(root);
        registerReceiver(unlocked, new android.content.IntentFilter(android.content.Intent.ACTION_USER_PRESENT));

        gestures = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onDown(MotionEvent e) { return true; }
            @Override public boolean onDoubleTap(MotionEvent e) { wake(); return true; }
        });

        sensors = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        String mode = getSharedPreferences("launcher", MODE_PRIVATE).getString("aod", "off");
        if ("10".equals(mode)) h.postDelayed(this::sleepNow, 10 * 60 * 1000L);
    }

    @Override
    protected void onResume() {
        super.onResume();
        h.removeCallbacks(tick);
        tick.run();
        Sensor prox = sensors == null ? null : sensors.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        if (prox != null) sensors.registerListener(this, prox, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    protected void onPause() {
        h.removeCallbacks(tick);
        if (sensors != null) sensors.unregisterListener(this);
        super.onPause();
        // leaving the AOD for anything else ends it (no lingering bright screen)
        if (!isFinishing()) finish();
    }

    @Override
    protected void onDestroy() {
        showing = false;
        try { unregisterReceiver(unlocked); } catch (Exception ignored) { }
        h.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    /** Pocket or face down: screen off until you next wake the phone. */
    @Override
    public void onSensorChanged(SensorEvent e) {
        if (e.sensor.getType() == Sensor.TYPE_PROXIMITY && e.values[0] < Math.min(3f, e.sensor.getMaximumRange())) {
            sleepNow();
        }
    }

    @Override public void onAccuracyChanged(Sensor s, int a) { }

    private void sleepNow() {
        LockService.suppressAod = true;                 // don't come back until you wake the phone
        finish();
        LockService.lockScreen();
    }

    /** Double-tap: wake up properly (Ankh lock screen if it's on, else the phone's own). */
    private void wake() {
        SharedPreferences p = getSharedPreferences("launcher", MODE_PRIVATE);
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        getWindow().setAttributes(lp);
        if (p.getBoolean("lockscreen", true)) {
            startActivity(new Intent(this, LockActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
        finish();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        gestures.onTouchEvent(ev);
        return true;
    }

    @Override public void onBackPressed() { }

    // ------------------------------------------------------------------ content

    private void updateClock() {
        Calendar c = Calendar.getInstance();
        int hh = c.get(Calendar.HOUR_OF_DAY), mm = c.get(Calendar.MINUTE);
        boolean h24 = android.text.format.DateFormat.is24HourFormat(this);
        int hour = h24 ? hh : (hh % 12 == 0 ? 12 : hh % 12);
        switch (style) {
            case "roman":
                clock.setText(roman(hour) + " · " + (mm == 0 ? "—" : roman(mm)));
                break;
            case "islamic":
                clock.setText(arabicDigits(String.format(java.util.Locale.ROOT, "%d:%02d", hour, mm)));
                break;
            default:
                clock.setText(String.format(java.util.Locale.ROOT, "%d:%02d", hour, mm));
        }
        date.setText(android.text.format.DateFormat.format("EEEE, d MMMM", c));
    }

    /** Burn-in protection: the whole block moves a little every minute. */
    private void shift() {
        col.setTranslationX((rnd.nextFloat() - 0.5f) * 40 * dp);
        col.setTranslationY((rnd.nextFloat() - 0.5f) * 120 * dp);
    }

    static String roman(int n) {
        int[] v = {50, 40, 10, 9, 5, 4, 1};
        String[] s = {"L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < v.length; i++) while (n >= v[i]) { b.append(s[i]); n -= v[i]; }
        return b.toString();
    }

    static String arabicDigits(String s) {
        StringBuilder b = new StringBuilder();
        for (char ch : s.toCharArray()) b.append(ch >= '0' && ch <= '9' ? (char) ('٠' + (ch - '0')) : ch);
        return b.toString();
    }

    private static ColorMatrixColorFilter dimFilter(float k) {
        ColorMatrix m = new ColorMatrix();
        m.setSaturation(0.35f);
        ColorMatrix scale = new ColorMatrix();
        scale.setScale(k, k * 0.9f, k * 0.6f, 1f);
        m.postConcat(scale);
        return new ColorMatrixColorFilter(m);
    }

    /** Small dimmed icons of apps with unread notifications, with counts. */
    private View notificationRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setPadding(0, (int) (18 * dp), 0, 0);
        List<Map.Entry<String, Integer>> list = new ArrayList<>(BadgeService.counts.entrySet());
        Collections.sort(list, (a, b) -> b.getValue() - a.getValue());
        PackageManager pm = getPackageManager();
        int n = 0;
        for (Map.Entry<String, Integer> e : list) {
            if (n == 5) break;
            Drawable icon;
            try { icon = pm.getApplicationIcon(e.getKey()).mutate(); } catch (Exception ex) { continue; }
            LinearLayout one = new LinearLayout(this);
            one.setGravity(Gravity.CENTER_VERTICAL);
            ImageView iv = new ImageView(this);
            iv.setImageDrawable(icon);
            iv.setColorFilter(dimFilter(0.5f));
            one.addView(iv, new LinearLayout.LayoutParams((int) (22 * dp), (int) (22 * dp)));
            TextView c = new TextView(this);
            c.setText(e.getValue() > 99 ? "99+" : String.valueOf(e.getValue()));
            c.setTextColor(0xFF7A6232);
            c.setTextSize(12);
            c.setPadding((int) (3 * dp), 0, (int) (10 * dp), 0);
            one.addView(c);
            row.addView(one);
            n++;
        }
        return row;
    }
}
