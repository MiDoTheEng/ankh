package com.midotheeng.ankh;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Ankh lock screen. Shown on top of the phone's own lock screen when the screen turns on.
 * Swipe up → your fingerprint / PIN prompt (the real, secure lock) → phone. Double-tap → screen off.
 * No background work: it exists only while it's on screen.
 */
public class LockActivity extends Activity {

    /** Unlocked another way (fingerprint, face): get out of the way. */
    private final android.content.BroadcastReceiver unlocked = new android.content.BroadcastReceiver() {
        @Override public void onReceive(android.content.Context c, android.content.Intent i) { finish(); }
    };

    private static final int GOLD = 0xFFE9C46A;
    private static final int CREAM = 0xFFF6ECD4;

    private float dp;
    private View content;
    private GestureDetector gestures;
    private float downY;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        dp = getResources().getDisplayMetrics().density;
        if (Build.VERSION.SDK_INT >= 27) setShowWhenLocked(true);
        else getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);

        FrameLayout root = new FrameLayout(this);
        GradientDrawable shade = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x99000000, 0x33000000, 0xAA000000});
        root.setBackground(shade);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        content = col;

        TextClock clock = new TextClock(this);
        clock.setFormat12Hour("h:mm");
        clock.setFormat24Hour("HH:mm");
        clock.setTextSize(88);
        clock.setTextColor(GOLD);
        clock.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        clock.setShadowLayer(14, 0, 4, 0xDD000000);
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-2, -2);
        cl.topMargin = (int) (96 * dp);
        col.addView(clock, cl);

        TextClock date = new TextClock(this);
        date.setFormat12Hour("EEEE, d MMMM");
        date.setFormat24Hour("EEEE, d MMMM");
        date.setTextSize(18);
        date.setTextColor(CREAM);
        date.setTypeface(Typeface.SERIF);
        date.setShadowLayer(8, 0, 2, 0xDD000000);
        col.addView(date, new LinearLayout.LayoutParams(-2, -2));

        String style = getSharedPreferences("launcher", MODE_PRIVATE).getString("style", "egypt");
        if (style.equals("egypt")) {
            ImageView cartouche = new ImageView(this);
            cartouche.setImageResource(R.drawable.cartouche_name);
            cartouche.setScaleType(ImageView.ScaleType.CENTER_CROP);
            LinearLayout.LayoutParams ctl = new LinearLayout.LayoutParams((int) (220 * dp), (int) (114 * dp));
            ctl.topMargin = (int) (10 * dp);
            col.addView(cartouche, ctl);
        } else {
            TextView plate = new TextView(this);
            plate.setText(style.equals("roman") ? "·AHMED·TAHA·" : "۞ أحمد طه ۞");
            plate.setTextSize(style.equals("roman") ? 32 : 38);
            if (style.equals("roman")) plate.setLetterSpacing(0.18f);
            plate.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
            plate.setTextColor(GOLD);
            plate.setShadowLayer(10, 0, 3, 0xDD000000);
            LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(-2, -2);
            pl.topMargin = (int) (14 * dp);
            col.addView(plate, pl);
        }

        col.addView(notificationRow(), new LinearLayout.LayoutParams(-2, -2));

        col.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1f));

        ImageView ankh = new ImageView(this);
        ankh.setImageResource(R.drawable.ankh);
        col.addView(ankh, new LinearLayout.LayoutParams((int) (48 * dp), (int) (48 * dp)));
        ankh.animate().translationY(-10 * dp).setDuration(900).setInterpolator(new AccelerateInterpolator())
                .withEndAction(new Runnable() {
                    boolean up = true;
                    @Override public void run() {
                        up = !up;
                        if (!isFinishing()) ankh.animate().translationY(up ? -10 * dp : 0).setDuration(900).withEndAction(this).start();
                    }
                }).start();

        TextView hint = new TextView(this);
        hint.setText("Swipe up to unlock");
        hint.setTextColor(0xCCF6ECD4);
        hint.setTextSize(14);
        hint.setTypeface(Typeface.SERIF);
        hint.setShadowLayer(6, 0, 2, 0xDD000000);
        LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-2, -2);
        hl.topMargin = (int) (6 * dp);
        hl.bottomMargin = (int) (48 * dp);
        col.addView(hint, hl);

        root.addView(col, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        registerReceiver(unlocked, new android.content.IntentFilter(android.content.Intent.ACTION_USER_PRESENT));

        gestures = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onDown(MotionEvent e) { return true; }
            @Override public boolean onDoubleTap(MotionEvent e) {
                if (!LockService.lockScreen()) finish();
                return true;
            }
            @Override public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
                if (vy < -800 && Math.abs(vy) > Math.abs(vx)) { unlock(); return true; }
                return false;
            }
        });
    }

    /** Apps with unread notifications, with their counts. */
    private View notificationRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setPadding(0, (int) (22 * dp), 0, 0);
        List<Map.Entry<String, Integer>> list = new ArrayList<>(BadgeService.counts.entrySet());
        Collections.sort(list, (a, b) -> b.getValue() - a.getValue());
        PackageManager pm = getPackageManager();
        int shown = 0;
        for (Map.Entry<String, Integer> e : list) {
            if (shown == 6) break;
            Drawable icon;
            try { icon = pm.getApplicationIcon(e.getKey()); } catch (Exception ex) { continue; }
            FrameLayout f = new FrameLayout(this);
            ImageView iv = new ImageView(this);
            iv.setImageDrawable(icon);
            int s = (int) (38 * dp);
            f.addView(iv, new FrameLayout.LayoutParams(s, s, Gravity.CENTER));
            TextView n = new TextView(this);
            n.setText(e.getValue() > 99 ? "99+" : String.valueOf(e.getValue()));
            n.setTextSize(10);
            n.setTypeface(Typeface.DEFAULT_BOLD);
            n.setTextColor(0xFFFFF6E0);
            n.setGravity(Gravity.CENTER);
            n.setMinWidth((int) (18 * dp));
            n.setPadding((int) (4 * dp), 0, (int) (4 * dp), 0);
            GradientDrawable g = new GradientDrawable();
            g.setColor(0xFFC9372A);
            g.setCornerRadius(9 * dp);
            g.setStroke((int) Math.max(1, dp), GOLD);
            n.setBackground(g);
            f.addView(n, new FrameLayout.LayoutParams(-2, (int) (18 * dp), Gravity.TOP | Gravity.END));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(s + (int) (12 * dp), s + (int) (8 * dp));
            lp.leftMargin = lp.rightMargin = (int) (4 * dp);
            row.addView(f, lp);
            shown++;
        }
        return row;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        gestures.onTouchEvent(ev);
        // the clock and everything follow the finger upwards
        if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) downY = ev.getRawY();
        else if (ev.getActionMasked() == MotionEvent.ACTION_MOVE) {
            float dy = Math.min(0, ev.getRawY() - downY);
            content.setTranslationY(dy * 0.6f);
            content.setAlpha(1f + dy / (getResources().getDisplayMetrics().heightPixels * 0.5f));
        } else if (ev.getActionMasked() == MotionEvent.ACTION_UP || ev.getActionMasked() == MotionEvent.ACTION_CANCEL) {
            float dy = ev.getRawY() - downY;
            if (dy < -getResources().getDisplayMetrics().heightPixels * 0.22f) unlock();
            else content.animate().translationY(0).alpha(1f).setDuration(180).start();
        }
        return true;
    }

    private void unlock() {
        content.animate().translationY(-content.getHeight() * 0.3f).alpha(0f).setDuration(160).start();
        KeyguardManager km = (KeyguardManager) getSystemService(KEYGUARD_SERVICE);
        if (km != null && km.isKeyguardLocked() && Build.VERSION.SDK_INT >= 26) {
            // hand over to the phone's real lock (fingerprint / PIN)
            km.requestDismissKeyguard(this, new KeyguardManager.KeyguardDismissCallback() {
                @Override public void onDismissSucceeded() { finish(); }
                @Override public void onDismissCancelled() { reset(); }
                @Override public void onDismissError() { finish(); }
            });
        } else {
            finish();
        }
    }

    private void reset() {
        content.animate().translationY(0).alpha(1f).setDuration(180).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // fingerprint/face may have unlocked the phone before this screen appeared
        if (!LockService.phoneLocked(this)) { finish(); return; }
        getWindow().getDecorView().postDelayed(() -> {
            if (!isFinishing() && !LockService.phoneLocked(this)) finish();
        }, 400);
    }

    @Override
    public void onBackPressed() { /* a lock screen doesn't go "back" */ }

    @Override
    protected void onDestroy() {
        try { unregisterReceiver(unlocked); } catch (Exception ignored) { }
        super.onDestroy();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, android.R.anim.fade_out);
    }
}
