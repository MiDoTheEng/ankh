package com.midotheeng.ankh;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.XmlResourceParser;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.DragEvent;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;

import org.xmlpull.v1.XmlPullParser;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Ankh home screen.
 *
 * Long-press any icon to pick it up and drag it: reorder the home screen and dock, drag apps
 * out of the app drawer, drop one app on another to make a folder, or drop on the targets
 * at the top (Remove / App info / Uninstall). Releasing an icon where it started shows a menu.
 *
 * Battery: no services, no wake-ups; the clock is a TextClock (ticks only while visible),
 * apps load once on a background thread and refresh only when a package changes.
 */
public class LauncherActivity extends Activity {

    private static final int GOLD = 0xFFE9C46A;
    private static final int CREAM = 0xFFF6ECD4;
    private static final int LAPIS_GLASS = 0x8C0B1A45;
    /** Icons per page; measured from the screen (see homeGrid layout listener). */
    private int capacity = 16;
    private static final int MAX_DOCK = 5;
    private static final String FOLDER = "folder:";

    static final class App {
        String label;
        ComponentName cn;
        Drawable icon;
        String group;   // automatic-folder group, or null
        private Drawable drawerCopy;
        Drawable drawerIcon() {
            if (drawerCopy == null) {
                Drawable.ConstantState cs = icon.getConstantState();
                drawerCopy = cs != null ? cs.newDrawable().mutate() : icon;
            }
            return drawerCopy;
        }
        String key() { return cn.flattenToString(); }
    }

    /** What is being dragged and where it came from: "home", "dock", "drawer" or "folder:<id>". */
    static final class DragInfo {
        final String entry, source;
        DragInfo(String entry, String source) { this.entry = entry; this.source = source; }
    }

    /** Text fields accept dragged text by default, which swallowed icon drops. This one never does. */
    static final class NoDropEditText extends EditText {
        NoDropEditText(Context c) { super(c); }
        @Override public boolean onDragEvent(DragEvent event) { return false; }
    }

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable reloadApps = this::loadApps;
    private final ExecutorService exec = Executors.newSingleThreadExecutor();
    private final Map<String, Integer> themed = new HashMap<>();
    private final Map<String, App> byKey = new HashMap<>();
    private List<App> all = new ArrayList<>();
    private final List<App> shown = new ArrayList<>();

    private SharedPreferences prefs;
    private float dp;
    private FrameLayout root;
    private LinearLayout homeLayer;
    private GridLayout homeGrid;               // grid of the page you're looking at
    private ImageView cartouche;
    private TextView namePlate;
    private final Map<String, String> concepts = new HashMap<>();
    private PagerFrame pager;                  // follows your finger between pages
    private LinearLayout strip;                // all pages side by side
    private final List<GridLayout> grids = new ArrayList<>();
    private LinearLayout dock;
    private LinearLayout drawer;
    private LinearLayout dropBar;
    private FrameLayout folderOverlay;
    private EditText search;
    private GridView grid;
    private AppAdapter adapter;
    private GestureDetector gestures;
    private BroadcastReceiver packageReceiver;
    private View dragOrigin;
    private boolean dragging;
    private int page = 0;
    private LinearLayout dots;
    private View edgeLeft, edgeRight;
    private Runnable edgeFlip;
    /** Badge views on screen and the app keys each one totals. */
    private final List<Object[]> badges = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        dp = getResources().getDisplayMetrics().density;
        prefs = getSharedPreferences("launcher", MODE_PRIVATE);

        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);

        buildUi();
        loadThemedIcons();
        loadApps();

        packageReceiver = new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent i) {
                main.removeCallbacks(reloadApps);
                main.postDelayed(reloadApps, 1200);
            }
        };
        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_PACKAGE_ADDED);
        f.addAction(Intent.ACTION_PACKAGE_REMOVED);
        f.addAction(Intent.ACTION_PACKAGE_CHANGED);
        f.addDataScheme("package");
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(packageReceiver, f, Context.RECEIVER_EXPORTED);
        else registerReceiver(packageReceiver, f);
    }

    @Override
    protected void onDestroy() {
        if (packageReceiver != null) unregisterReceiver(packageReceiver);
        exec.shutdownNow();
        super.onDestroy();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        closeFolder();
        closeDrawer();
    }

    @Override
    public void onBackPressed() {
        if (folderOverlay.getVisibility() == View.VISIBLE) closeFolder();
        else if (drawer.getVisibility() == View.VISIBLE) closeDrawer();
    }

    // ================================================================== UI

    private void buildUi() {
        root = new FrameLayout(this);

        homeLayer = new LinearLayout(this);
        homeLayer.setOrientation(LinearLayout.VERTICAL);
        homeLayer.setGravity(Gravity.CENTER_HORIZONTAL);
        homeLayer.setOnLongClickListener(v -> { homeMenu(v); return true; });
        homeLayer.setOnDragListener((v, ev) -> {
            if (ev.getAction() == DragEvent.ACTION_DRAG_STARTED) return true;
            if (ev.getAction() == DragEvent.ACTION_DROP) later(ev, di -> insertHome(Integer.MAX_VALUE, di));
            if (ev.getAction() == DragEvent.ACTION_DRAG_ENDED) onDragEnded();
            return true;
        });

        TextClock clock = new TextClock(this);
        clock.setFormat12Hour("h:mm");
        clock.setFormat24Hour("HH:mm");
        clock.setTextSize(68);
        clock.setTextColor(GOLD);
        clock.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        clock.setShadowLayer(10, 0, 3, 0xCC000000);
        clock.setGravity(Gravity.CENTER);
        clock.setOnClickListener(v -> openIntent(new Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS)));
        homeLayer.addView(clock, new LinearLayout.LayoutParams(-2, -2));

        TextClock date = new TextClock(this);
        date.setFormat12Hour("EEEE, d MMMM");
        date.setFormat24Hour("EEEE, d MMMM");
        date.setTextSize(16);
        date.setTextColor(CREAM);
        date.setTypeface(Typeface.SERIF);
        date.setShadowLayer(8, 0, 2, 0xCC000000);
        homeLayer.addView(date, new LinearLayout.LayoutParams(-2, -2));

        cartouche = new ImageView(this);
        cartouche.setImageResource(R.drawable.cartouche_name);
        cartouche.setScaleType(ImageView.ScaleType.CENTER_CROP);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams((int) (200 * dp), (int) (104 * dp));
        clp.topMargin = (int) (6 * dp);
        homeLayer.addView(cartouche, clp);
        namePlate = new TextView(this);
        namePlate.setTextColor(GOLD);
        namePlate.setGravity(Gravity.CENTER);
        namePlate.setShadowLayer(10, 0, 3, 0xDD000000);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(-2, -2);
        nlp.topMargin = (int) (10 * dp);
        homeLayer.addView(namePlate, nlp);
        applyNamePlate();


        pager = new PagerFrame(this);
        strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        pager.addView(strip, new FrameLayout.LayoutParams(-2, -1));
        homeGrid = new GridLayout(this);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(-1, 0, 1f);
        glp.topMargin = (int) (12 * dp);
        homeLayer.addView(pager, glp);
        // how many icons fit on a page is measured from the space the pages actually get
        pager.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, orr, ob) -> {
            int h = b - t, w = r - l;
            if (h <= 0 || w <= 0) return;
            int rows = Math.max(1, (int) (h / cellHeightPx()));
            int cap = Math.max(4, rows * 4);
            boolean widthChanged = w != orr - ol;
            if (cap != capacity || widthChanged) {
                capacity = cap;
                main.post(() -> { reflow(); refreshHome(); });
            }
        });

        dots = new LinearLayout(this);
        dots.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dotsLp = new LinearLayout.LayoutParams(-1, (int) (14 * dp));
        dotsLp.topMargin = (int) (4 * dp);
        homeLayer.addView(dots, dotsLp);

        ImageView handle = new ImageView(this);
        handle.setImageResource(R.drawable.ankh);
        handle.setAlpha(0.85f);
        handle.setContentDescription("All apps");
        handle.setOnClickListener(v -> openDrawer());
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams((int) (34 * dp), (int) (34 * dp));
        hlp.topMargin = (int) (10 * dp);
        hlp.bottomMargin = (int) (6 * dp);
        homeLayer.addView(handle, hlp);

        dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        int dpad = (int) (8 * dp);
        dock.setPadding(dpad, dpad, dpad, dpad);
        dock.setBackground(glass(28, LAPIS_GLASS));
        dock.setMinimumHeight((int) (72 * dp));
        dock.setOnDragListener((v, ev) -> {
            if (ev.getAction() == DragEvent.ACTION_DRAG_STARTED) return true;
            if (ev.getAction() == DragEvent.ACTION_DROP) later(ev, di -> insertDock(Integer.MAX_VALUE, di));
            if (ev.getAction() == DragEvent.ACTION_DRAG_ENDED) onDragEnded();
            return true;
        });
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, -2);
        dlp.leftMargin = dlp.rightMargin = (int) (14 * dp);
        dlp.bottomMargin = (int) (10 * dp);
        homeLayer.addView(dock, dlp);

        root.addView(homeLayer, new FrameLayout.LayoutParams(-1, -1));

        edgeLeft = edgeStrip(false);
        edgeRight = edgeStrip(true);
        root.addView(edgeLeft, new FrameLayout.LayoutParams((int) (30 * dp), -1, Gravity.START));
        root.addView(edgeRight, new FrameLayout.LayoutParams((int) (30 * dp), -1, Gravity.END));

        buildDrawer();
        buildDropBar();
        buildFolderOverlay();

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = insets.getSystemWindowInsetTop();
            int bottom = insets.getSystemWindowInsetBottom();
            homeLayer.setPadding((int) (8 * dp), top + (int) (28 * dp), (int) (8 * dp), bottom);
            drawer.setPadding(0, top, 0, bottom);
            ((FrameLayout.LayoutParams) dropBar.getLayoutParams()).topMargin = top + (int) (8 * dp);
            return insets.consumeSystemWindowInsets();
        });

        gestures = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
                if (e1 == null || folderOverlay.getVisibility() == View.VISIBLE) return false;
                boolean open = drawer.getVisibility() == View.VISIBLE;

                if (Math.abs(vy) < Math.abs(vx) * 1.5f || Math.abs(vy) < 900) return false;
                if (!open && vy < 0) { openDrawer(); return true; }
                if (!open && vy > 0) { expandNotifications(); return true; }
                if (open && vy > 0 && !grid.canScrollVertically(-1)) { closeDrawer(); return true; }
                return false;
            }
        });
        gestures.setIsLongpressEnabled(false);
        gestures.setOnDoubleTapListener(new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                if (drawer.getVisibility() == View.VISIBLE || folderOverlay.getVisibility() == View.VISIBLE) return false;
                if (onIcon(e.getRawX(), e.getRawY())) return false;   // double-tapping an app isn't "lock"
                if (!LockService.lockScreen()) {
                    toast("Turn on \"Ankh: double-tap to lock\" to lock with a double-tap");
                    openIntent(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
                }
                return true;
            }
        });

        setContentView(root);
    }

    private void buildDrawer() {
        drawer = new LinearLayout(this);
        drawer.setOrientation(LinearLayout.VERTICAL);
        drawer.setBackgroundColor(0xEE0A1128);
        drawer.setVisibility(View.GONE);

        search = new NoDropEditText(this);
        search.setHint("Search apps");
        search.setHintTextColor(0x99F6ECD4);
        search.setTextColor(CREAM);
        search.setSingleLine(true);
        search.setImeOptions(EditorInfo.IME_ACTION_GO);
        int sp = (int) (14 * dp);
        search.setPadding(sp, (int) (10 * dp), sp, (int) (10 * dp));
        search.setBackground(glass(24, 0x33F6ECD4));
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) { filter(s.toString()); }
            public void afterTextChanged(Editable s) {}
        });
        search.setOnEditorActionListener((v, id, ev) -> {
            if (!shown.isEmpty()) launch(shown.get(0), v);
            return true;
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.setMargins((int) (16 * dp), (int) (12 * dp), (int) (16 * dp), (int) (8 * dp));
        drawer.addView(search, slp);

        grid = new GridView(this);
        grid.setNumColumns(4);
        grid.setVerticalSpacing((int) (10 * dp));
        grid.setClipToPadding(false);
        grid.setPadding((int) (8 * dp), (int) (6 * dp), (int) (8 * dp), (int) (24 * dp));
        grid.setSelector(new ColorDrawable(Color.TRANSPARENT));
        adapter = new AppAdapter();
        grid.setAdapter(adapter);
        grid.setOnItemClickListener((p, v, pos, id) -> launch(shown.get(pos), v));
        grid.setOnItemLongClickListener((p, v, pos, id) -> {
            startDrag(v, new DragInfo(shown.get(pos).key(), "drawer"));
            hideDrawerNow();   // home screen is right there to drop on
            return true;
        });
        drawer.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1f));

        root.addView(drawer, new FrameLayout.LayoutParams(-1, -1));
    }

    private void buildDropBar() {
        dropBar = new LinearLayout(this);
        dropBar.setGravity(Gravity.CENTER);
        dropBar.setVisibility(View.GONE);
        dropBar.addView(dropZone("✕  Remove", "remove"), new LinearLayout.LayoutParams(0, (int) (52 * dp), 1f));
        dropBar.addView(dropZone("ⓘ  App info", "info"), new LinearLayout.LayoutParams(0, (int) (52 * dp), 1f));
        dropBar.addView(dropZone("🗑  Uninstall", "uninstall"), new LinearLayout.LayoutParams(0, (int) (52 * dp), 1f));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP);
        lp.leftMargin = lp.rightMargin = (int) (10 * dp);
        root.addView(dropBar, lp);
    }

    private View dropZone(String label, String action) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextColor(CREAM);
        t.setTextSize(14);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable normal = glass(20, 0xCC0B1A45);
        GradientDrawable hot = glass(20, 0xEE8E2E1C);
        t.setBackground(normal);
        LinearLayout.LayoutParams m = new LinearLayout.LayoutParams(0, -1, 1f);
        t.setLayoutParams(m);
        t.setOnDragListener((v, ev) -> {
            switch (ev.getAction()) {
                case DragEvent.ACTION_DRAG_STARTED: return true;
                case DragEvent.ACTION_DRAG_ENTERED: v.setBackground(hot); v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); return true;
                case DragEvent.ACTION_DRAG_EXITED: v.setBackground(normal); return true;
                case DragEvent.ACTION_DROP:
                    v.setBackground(normal);
                    later(ev, di -> dropAction(action, di));
                    return true;
                case DragEvent.ACTION_DRAG_ENDED: v.setBackground(normal); onDragEnded(); return true;
            }
            return true;
        });
        FrameLayout wrap = new FrameLayout(this);
        wrap.setPadding((int) (4 * dp), 0, (int) (4 * dp), 0);
        wrap.addView(t, new FrameLayout.LayoutParams(-1, -1));
        return wrap;
    }

    private void buildFolderOverlay() {
        folderOverlay = new FrameLayout(this);
        folderOverlay.setBackgroundColor(0x99000000);
        folderOverlay.setVisibility(View.GONE);
        folderOverlay.setOnClickListener(v -> closeFolder());
        root.addView(folderOverlay, new FrameLayout.LayoutParams(-1, -1));
    }

    private GradientDrawable glass(int radiusDp, int color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radiusDp * dp);
        g.setStroke((int) Math.max(1, dp), 0x66E9C46A);
        return g;
    }

    private LinearLayout cell(Drawable icon, String label, int iconDp, boolean showLabel) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(0, (int) (6 * dp), 0, (int) (6 * dp));
        FrameLayout frame = new FrameLayout(this);
        ImageView iv = new ImageView(this);
        iv.setImageDrawable(icon);
        int isz = (int) (iconDp * dp), pad = (int) (7 * dp);
        frame.addView(iv, new FrameLayout.LayoutParams(isz, isz, Gravity.CENTER));
        TextView badge = badgeView();
        frame.addView(badge, new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END));
        frame.setTag(badge);
        box.addView(frame, new LinearLayout.LayoutParams(isz + 2 * pad, isz + pad));
        if (showLabel) {
            TextView t = new TextView(this);
            t.setText(label);
            t.setTextSize(12);
            t.setTextColor(CREAM);
            t.setShadowLayer(6, 0, 2, 0xDD000000);
            t.setSingleLine(true);
            t.setEllipsize(TextUtils.TruncateAt.END);
            t.setGravity(Gravity.CENTER);
            box.addView(t, new LinearLayout.LayoutParams((int) (80 * dp), -2));
        }
        return box;
    }

    private TextView badgeView() {
        TextView b = new TextView(this);
        b.setTextSize(11);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(0xFFFFF6E0);
        b.setGravity(Gravity.CENTER);
        b.setMinWidth((int) (20 * dp));
        b.setMinHeight((int) (20 * dp));
        b.setPadding((int) (5 * dp), 0, (int) (5 * dp), 0);
        GradientDrawable g = new GradientDrawable();
        g.setColor(0xFFC9372A);
        g.setCornerRadius(10 * dp);
        g.setStroke((int) Math.max(1, 1.5f * dp), GOLD);
        b.setBackground(g);
        b.setVisibility(View.GONE);
        return b;
    }

    /** Remember which badge shows the total of which apps. */
    private void track(View cell, List<String> keys) {
        View frame = ((ViewGroup) cell).getChildAt(0);
        badges.add(new Object[]{frame.getTag(), keys});
    }

    private int countFor(List<String> keys) {
        int n = 0;
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (String k : keys) {
            App a = byKey.get(k);
            if (a == null || !seen.add(a.cn.getPackageName())) continue;
            Integer c = BadgeService.counts.get(a.cn.getPackageName());
            if (c != null) n += c;
        }
        return n;
    }

    private static void showCount(TextView b, int n) {
        if (n <= 0) { b.setVisibility(View.GONE); return; }
        b.setText(n > 99 ? "99+" : String.valueOf(n));
        b.setVisibility(View.VISIBLE);
    }

    private void refreshBadges() {
        for (Object[] o : badges) {
            @SuppressWarnings("unchecked") List<String> keys = (List<String>) o[1];
            showCount((TextView) o[0], countFor(keys));
        }
        // drawer: touch only the cells on screen (a full redraw stutters while scrolling)
        if (grid != null && drawer.getVisibility() == View.VISIBLE) {
            for (int i = 0; i < grid.getChildCount(); i++) {
                Object tag = grid.getChildAt(i).getTag();
                if (!(tag instanceof Object[]) || ((Object[]) tag).length < 4) continue;
                Object[] h = (Object[]) tag;
                if (!(h[3] instanceof App)) continue;
                Integer c = BadgeService.counts.get(((App) h[3]).cn.getPackageName());
                showCount((TextView) h[2], c == null ? 0 : c);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        BadgeService.onChange = this::refreshBadges;   // live updates only while you can see them
        refreshBadges();
        if (!BadgeService.isEnabled(this) && !prefs.getBoolean("askedCounts", false)) {
            prefs.edit().putBoolean("askedCounts", true).apply();
            main.postDelayed(() -> {
                toast("Turn on \"Ankh notification counts\" to see numbers on your icons");
                openIntent(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
            }, 900);
        }
    }

    @Override
    protected void onPause() {
        BadgeService.onChange = null;
        super.onPause();
    }

    // ================================================================== styles

    private String style() { return prefs.getString("style", "egypt"); }

    /** Your name the way each civilisation would write it. */
    private void applyNamePlate() {
        String st = style();
        boolean egypt = st.equals("egypt");
        cartouche.setVisibility(egypt ? View.VISIBLE : View.GONE);
        namePlate.setVisibility(egypt ? View.GONE : View.VISIBLE);
        if (st.equals("roman")) {               // inscription capitals with interpuncts
            namePlate.setText("·AHMED·TAHA·");
            namePlate.setTextSize(30);
            namePlate.setLetterSpacing(0.18f);
            namePlate.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        } else if (st.equals("islamic")) {
            namePlate.setText("۞ أحمد طه ۞");
            namePlate.setTextSize(36);
            namePlate.setLetterSpacing(0f);
            namePlate.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        }
    }

    private void chooseAod(View anchor) {
        String cur = prefs.getString("aod", "off");
        PopupMenu m = new PopupMenu(this, anchor, Gravity.CENTER);
        m.getMenu().add(("off".equals(cur) ? "✓ " : "") + "Off");
        m.getMenu().add(("10".equals(cur) ? "✓ " : "") + "For 10 minutes after the screen goes off");
        m.getMenu().add(("always".equals(cur) ? "✓ " : "") + "Always (until pocket or power button)");
        m.setOnMenuItemClickListener(it -> {
            String t = String.valueOf(it.getTitle()).replace("✓ ", "");
            String mode = t.startsWith("Off") ? "off" : t.startsWith("For 10") ? "10" : "always";
            prefs.edit().putString("aod", mode).apply();
            if (!"off".equals(mode) && !LockService.isRunning()) {
                toast("Turn on \"Ankh: lock screen, AOD & double-tap to lock\"");
                openIntent(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            } else toast("off".equals(mode) ? "Always-on display off" : "Always-on display on");
            return true;
        });
        m.show();
    }

    private void chooseStyle(View anchor) {
        PopupMenu m = new PopupMenu(this, anchor, Gravity.CENTER);
        m.getMenu().add("Ancient Egypt");
        m.getMenu().add("Roman Empire");
        m.getMenu().add("Islamic Golden Age");
        m.setOnMenuItemClickListener(it -> {
            String t = String.valueOf(it.getTitle());
            String st = t.startsWith("Roman") ? "roman" : t.startsWith("Islamic") ? "islamic" : "egypt";
            if (!st.equals(style())) {
                prefs.edit().putString("style", st).apply();
                applyNamePlate();
                signCache.clear();
                toast("Repainting your icons…");
                loadApps();
            }
            return true;
        });
        m.show();
    }

    // ================================================================== data

    private void loadThemedIcons() {
        XmlResourceParser xp = getResources().getXml(R.xml.appfilter);
        try {
            for (int e = xp.getEventType(); e != XmlPullParser.END_DOCUMENT; e = xp.next()) {
                if (e != XmlPullParser.START_TAG || !"item".equals(xp.getName())) continue;
                String c = xp.getAttributeValue(null, "component");
                String d = xp.getAttributeValue(null, "drawable");
                if (c == null || d == null || !c.startsWith("ComponentInfo{")) continue;
                c = c.substring(14, c.length() - 1);
                int slash = c.indexOf('/');
                if (slash < 0) continue;
                String pkg = c.substring(0, slash), cls = c.substring(slash + 1);
                if (cls.startsWith(".")) cls = pkg + cls;
                int id = getResources().getIdentifier(d, "drawable", getPackageName());
                if (id != 0) themed.put(pkg + "/" + cls, id);
            }
        } catch (Exception ignored) {
        } finally {
            xp.close();
        }
    }

    private void loadApps() {
        if (concepts.isEmpty()) {
            for (String kv : getResources().getStringArray(R.array.concepts)) {
                int eq = kv.indexOf('=');
                if (eq > 0) concepts.put(kv.substring(0, eq), kv.substring(eq + 1));
            }
        }
        final String st = style();
        IconStyler.setStyle(st);
        exec.execute(() -> {
            PackageManager pm = getPackageManager();
            Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> ris = pm.queryIntentActivities(i, 0);
            long stamp = 0;
            try { stamp = pm.getPackageInfo(getPackageName(), 0).lastUpdateTime; } catch (Exception ignored) { }
            List<App> list = new ArrayList<>();
            for (ResolveInfo r : ris) {
                App a = new App();
                a.cn = new ComponentName(r.activityInfo.packageName, r.activityInfo.name);
                a.label = String.valueOf(r.loadLabel(pm));
                Integer id = themed.get(a.key());
                a.icon = iconFor(a, id, r, pm, stamp, st);
                a.group = groupOf(id, r.activityInfo.applicationInfo);
                list.add(a);
            }
            Collator col = Collator.getInstance();
            Collections.sort(list, (x, y) -> col.compare(x.label, y.label));
            main.post(() -> {
                all = list;
                byKey.clear();
                for (App a : all) byKey.put(a.key(), a);
                if (!prefs.contains("home")) seedDefaults();
                if (prefs.getBoolean("auto", true)) autoFolders();
                tidyFolders();
                moveFoldersOffMainScreen();
                reflow();
                refreshHome();
                filter(search.getText().toString());
            });
        });
    }

    private final Map<Integer, Bitmap> signCache = new HashMap<>();

    /**
     * Every app gets its own icon: the hieroglyph for its kind fused with the app's own logo
     * in Egyptian enamel (IconStyler). Official apps and Ankh keep their real icons; your own
     * apps keep their hand-drawn ones. Built once and cached on disk.
     */
    private Drawable iconFor(App a, Integer themedId, ResolveInfo r, PackageManager pm, long ankhStamp, String st) {
        Drawable original = r.loadIcon(pm);
        String pkg = a.cn.getPackageName();
        if (getPackageName().equals(pkg) || OFFICIAL.containsKey(pkg)) return original;
        String name = themedId != null ? getResources().getResourceEntryName(themedId) : null;
        int signId = 0;
        if (name != null) {
            String concept = concepts.get(name);
            String signName = st.equals("egypt") ? "sign_" + name
                    : concept != null ? "sign_" + st + "_" + concept : null;
            if (signName != null) signId = getResources().getIdentifier(signName, "drawable", getPackageName());
            // your own apps keep their own drawings in every style
            boolean hasEgyptSign = getResources().getIdentifier("sign_" + name, "drawable", getPackageName()) != 0;
            if (!hasEgyptSign) signId = 0;
            else if (signId == 0) name = null;   // no emblem for this kind yet: logo only
        }
        if (name == null) themedId = null;
        if (themedId != null && signId == 0) {
            try { return getResources().getDrawable(themedId, null); } catch (Exception e) { return original; }
        }
        try {
            long appStamp = pm.getPackageInfo(pkg, 0).lastUpdateTime;
            java.io.File dir = new java.io.File(getFilesDir(), "icons");
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            String file = (a.key() + "_" + st + "_" + (name == null ? "x" : name) + "_" + appStamp + "_" + ankhStamp)
                    .replaceAll("[^A-Za-z0-9_.]", "_") + ".png";
            java.io.File f = new java.io.File(dir, file);
            Bitmap bmp = f.exists() ? android.graphics.BitmapFactory.decodeFile(f.getAbsolutePath()) : null;
            if (bmp == null) {
                Bitmap sign = null;
                if (signId != 0) {
                    sign = signCache.get(signId);
                    if (sign == null) {
                        sign = android.graphics.BitmapFactory.decodeResource(getResources(), signId);
                        signCache.put(signId, sign);
                    }
                }
                bmp = IconStyler.build(sign, original, 192);
                try (java.io.FileOutputStream out = new java.io.FileOutputStream(f)) {
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
                }
            }
            return new BitmapDrawable(getResources(), bmp);
        } catch (Throwable t) {
            if (themedId != null) {
                try { return getResources().getDrawable(themedId, null); } catch (Exception ignored) { }
            }
            return original;
        }
    }

    private void filter(String q) {
        shown.clear();
        String s = q.trim().toLowerCase(Locale.ROOT);
        for (App a : all) if (s.isEmpty() || a.label.toLowerCase(Locale.ROOT).contains(s)) shown.add(a);
        adapter.notifyDataSetChanged();
    }

    private List<String> getList(String k) {
        String v = prefs.getString(k, "");
        List<String> out = new ArrayList<>();
        for (String s : v.split("\n")) if (!s.isEmpty()) out.add(s);
        return out;
    }

    private void putList(String k, List<String> l) {
        prefs.edit().putString(k, TextUtils.join("\n", l)).apply();
    }

    private static boolean isFolder(String entry) { return entry.startsWith(FOLDER); }
    private static String folderId(String entry) { return entry.substring(FOLDER.length()); }
    private List<String> folderApps(String id) { return getList("f." + id + ".apps"); }
    private String folderName(String id) { return prefs.getString("f." + id + ".name", "Folder"); }

    private App firstOfPackage(String pkg) {
        if (pkg == null) return null;
        for (App a : all) if (a.cn.getPackageName().equals(pkg)) return a;
        return null;
    }

    private String handlerPackage(Intent i) {
        ResolveInfo r = getPackageManager().resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY);
        if (r == null || r.activityInfo == null) return null;
        String p = r.activityInfo.packageName;
        return "android".equals(p) ? null : p;
    }

    private void seedDefaults() {
        List<String> dockL = new ArrayList<>();
        Intent[] dockIntents = {
                new Intent(Intent.ACTION_DIAL),
                new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")),
                new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
                new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")),
        };
        for (Intent i : dockIntents) {
            App a = firstOfPackage(handlerPackage(i));
            if (a != null && !dockL.contains(a.key())) dockL.add(a.key());
        }
        String[] homePkgs = {"com.whatsapp", "com.google.android.gm", "com.google.android.apps.maps",
                "com.google.android.calendar", "com.google.android.deskclock", "com.nothing.gallery",
                "com.google.android.apps.photos", "com.nothing.weather", "com.instagram.android",
                "org.telegram.messenger.web", "org.telegram.messenger", "com.google.android.youtube",
                "com.android.vending", "com.strava", "com.android.settings", getPackageName()};
        List<String> homeL = new ArrayList<>();
        for (String p : homePkgs) {
            App a = firstOfPackage(p);
            if (a != null && !dockL.contains(a.key()) && homeL.size() < 16) homeL.add(a.key());
        }
        putList("dock", dockL);
        putList("home", homeL);
    }

    // ================================================================== pages

    private static String pageKey(int p) { return p == 0 ? "home" : "home." + p; }
    private int pageCount() { return Math.max(1, prefs.getInt("pages", 1)); }
    private List<String> pageList() { return getList(pageKey(page)); }

    private void goToPage(int p, boolean animate) {
        p = Math.max(0, Math.min(p, pageCount() - 1));
        if (p >= grids.size()) refreshHome();       // a page was just added
        snapTo(p, animate);
    }

    private int pageWidth() {
        return pager.getWidth() > 0 ? pager.getWidth()
                : getResources().getDisplayMetrics().widthPixels - (int) (16 * dp);
    }

    private void snapTo(int p, boolean animate) {
        p = Math.max(0, Math.min(p, grids.size() - 1));
        boolean changed = p != page;
        page = p;
        if (p < grids.size()) homeGrid = grids.get(p);
        float x = -p * pageWidth();
        strip.animate().cancel();
        if (animate) strip.animate().translationX(x).setDuration(230)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f)).start();
        else strip.setTranslationX(x);
        drawDots();
        if (changed) pager.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    /** Follows the finger sideways; long-press on empty space opens the home menu. */
    final class PagerFrame extends FrameLayout {
        private final int slop;
        private float downX, downY;
        private boolean swiping;
        private android.view.VelocityTracker vt;
        private final Runnable longPress = () -> homeMenu(this);

        PagerFrame(Context c) {
            super(c);
            slop = android.view.ViewConfiguration.get(c).getScaledTouchSlop();
        }

        private void track(MotionEvent e) {
            if (vt == null) vt = android.view.VelocityTracker.obtain();
            vt.addMovement(e);
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent e) {
            track(e);
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getX(); downY = e.getY(); swiping = false;
                    strip.animate().cancel();
                    return false;
                case MotionEvent.ACTION_MOVE:
                    float dx = e.getX() - downX, dy = e.getY() - downY;
                    if (Math.abs(dx) > slop && Math.abs(dx) > Math.abs(dy) * 1.1f) {
                        swiping = true;          // take over from the icon under the finger
                        return true;
                    }
                    return false;
                default:
                    if (!swiping && vt != null) { vt.recycle(); vt = null; }
                    return false;
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            track(e);
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getX(); downY = e.getY(); swiping = false;
                    strip.animate().cancel();
                    postDelayed(longPress, android.view.ViewConfiguration.getLongPressTimeout());
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    float dx = e.getX() - downX, dy = e.getY() - downY;
                    if (!swiping && Math.abs(dx) > slop && Math.abs(dx) > Math.abs(dy) * 1.1f) swiping = true;
                    if (Math.abs(dx) > slop || Math.abs(dy) > slop) removeCallbacks(longPress);
                    if (swiping) {
                        int W = pageWidth();
                        boolean edge = (page == 0 && dx > 0) || (page == grids.size() - 1 && dx < 0);
                        strip.setTranslationX(-page * W + (edge ? dx * 0.3f : dx));
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    removeCallbacks(longPress);
                    if (swiping) {
                        float dx = e.getX() - downX;
                        float vx = 0;
                        if (vt != null) { vt.computeCurrentVelocity(1000); vx = vt.getXVelocity(); }
                        int W = pageWidth(), target = page;
                        if (dx < -W * 0.18f || vx < -650) target = page + 1;
                        else if (dx > W * 0.18f || vx > 650) target = page - 1;
                        snapTo(target, true);
                    }
                    swiping = false;
                    if (vt != null) { vt.recycle(); vt = null; }
                    return true;
                }
            }
            return true;
        }
    }

    private float cellHeightPx() {
        for (int i = 0; i < homeGrid.getChildCount(); i++) {
            int h = homeGrid.getChildAt(i).getHeight();
            if (h > 0) return h;
        }
        boolean labels = prefs.getBoolean("labels", true);
        return (labels ? 96 : 80) * dp;
    }

    /** Make every page fit the screen: extra icons move to the start of the next page. */
    private void reflow() {
        if (capacity <= 0) return;
        for (int p = 0; p < pageCount(); p++) {
            List<String> l = getList(pageKey(p));
            if (l.size() <= capacity) continue;
            List<String> extra = new ArrayList<>(l.subList(capacity, l.size()));
            putList(pageKey(p), new ArrayList<>(l.subList(0, capacity)));
            if (p + 1 >= pageCount()) prefs.edit().putInt("pages", p + 2).apply();
            List<String> next = getList(pageKey(p + 1));
            next.addAll(0, extra);
            putList(pageKey(p + 1), next);
        }
    }

    /** Once: move the automatic folders off the main screen onto the pages after it. */
    private void moveFoldersOffMainScreen() {
        if (prefs.getBoolean("foldersMoved1", false)) return;
        List<String> main0 = getList(pageKey(0));
        List<String> moved = new ArrayList<>();
        for (String e : main0)
            if (isFolder(e) && prefs.getString("f." + folderId(e) + ".group", null) != null) moved.add(e);
        if (!moved.isEmpty()) {
            main0.removeAll(moved);
            putList(pageKey(0), main0);
            if (pageCount() < 2) prefs.edit().putInt("pages", 2).apply();
            List<String> p1 = getList(pageKey(1));
            p1.addAll(0, moved);
            putList(pageKey(1), p1);
        }
        prefs.edit().putBoolean("foldersMoved1", true).apply();
    }

    /** Drop empty pages (except the first) and close the gaps. */
    private void tidyPages() {
        int n = pageCount();
        List<List<String>> pages = new ArrayList<>();
        for (int i = 0; i < n; i++) pages.add(getList(pageKey(i)));
        List<List<String>> kept = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i == 0 || !pages.get(i).isEmpty() || i == page) kept.add(pages.get(i));
        SharedPreferences.Editor ed = prefs.edit();
        for (int i = 0; i < n; i++) ed.remove(pageKey(i));
        for (int i = 0; i < kept.size(); i++) ed.putString(pageKey(i), TextUtils.join("\n", kept.get(i)));
        ed.putInt("pages", kept.size()).apply();
        if (page >= kept.size()) page = kept.size() - 1;
    }

    private View edgeStrip(boolean right) {
        View v = new View(this);
        v.setVisibility(View.GONE);
        GradientDrawable idle = new GradientDrawable(right ? GradientDrawable.Orientation.RIGHT_LEFT
                : GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0x55E9C46A, 0x00E9C46A});
        GradientDrawable hot = new GradientDrawable(right ? GradientDrawable.Orientation.RIGHT_LEFT
                : GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xCCE9C46A, 0x00E9C46A});
        v.setBackground(idle);
        v.setOnDragListener((x, ev) -> {
            switch (ev.getAction()) {
                case DragEvent.ACTION_DRAG_STARTED: return true;
                case DragEvent.ACTION_DRAG_ENTERED:
                    x.setBackground(hot);
                    scheduleFlip(right);
                    return true;
                case DragEvent.ACTION_DRAG_EXITED:
                    x.setBackground(idle);
                    if (edgeFlip != null) main.removeCallbacks(edgeFlip);
                    return true;
                case DragEvent.ACTION_DROP:
                    x.setBackground(idle);
                    later(ev, di -> insertHome(Integer.MAX_VALUE, di));
                    return true;
                case DragEvent.ACTION_DRAG_ENDED:
                    x.setBackground(idle);
                    if (edgeFlip != null) main.removeCallbacks(edgeFlip);
                    onDragEnded();
                    return true;
            }
            return true;
        });
        return v;
    }

    /** Holding an icon at a screen edge flips the page; at the last page it makes a new one. */
    private void scheduleFlip(boolean right) {
        if (edgeFlip != null) main.removeCallbacks(edgeFlip);
        edgeFlip = () -> {
            if (!dragging) return;
            if (right) {
                if (page == pageCount() - 1) {
                    if (pageList().isEmpty()) return;          // already on a fresh empty page
                    prefs.edit().putInt("pages", pageCount() + 1).apply();
                }
                goToPage(page + 1, true);
            } else if (page > 0) {
                goToPage(page - 1, true);
            }
            homeGrid.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            scheduleFlip(right);                               // keep flipping while held there
        };
        main.postDelayed(edgeFlip, 650);
    }

    private void drawDots() {
        dots.removeAllViews();
        int n = pageCount();
        dots.setVisibility(n > 1 ? View.VISIBLE : View.INVISIBLE);
        for (int i = 0; i < n; i++) {
            View d = new View(this);
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(i == page ? GOLD : 0x66F6ECD4);
            d.setBackground(g);
            int sz = (int) ((i == page ? 8 : 6) * dp);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(sz, sz);
            lp.leftMargin = lp.rightMargin = (int) (4 * dp);
            lp.gravity = Gravity.CENTER_VERTICAL;
            dots.addView(d, lp);
        }
    }

    // ================================================================== automatic folders

    /** Icon-pack drawable -> folder name. */
    private static final Map<String, String> GROUPS = new HashMap<>();
    static {
        String[][] g = {
                {"Games", "games"},
                {"Banks", "bank"},
                {"Money", "wallet"},
                {"Government", "government", "identity"},
                {"Travel", "hotel", "flights"},
                {"Rides & cars", "chariot"},
                {"Shopping", "bag"},
                {"Food", "food"},
                {"Health", "fitness", "gym"},
                {"Music", "music", "spotify", "music_yt"},
                {"Watch", "video", "netflix"},
                {"Reading", "scroll", "owl"},
                {"Social", "instagram", "facebook", "x", "snapchat", "linkedin", "lotus", "chat"},
                {"Telecom", "telecom"},
                {"Nothing", "nothing", "earbuds", "watch"},
                {"Icon packs", "iconpack"},
        };
        for (String[] row : g) for (int i = 1; i < row.length; i++) GROUPS.put(row[i], row[0]);
    }

    /** Official apps keep their own icons, but still go in the right folder. */
    private static final Map<String, String> OFFICIAL = new HashMap<>();
    static {
        OFFICIAL.put("ae.gov.adnoc", "Rides & cars");
        OFFICIAL.put("abudhabi.tamm.live", "Government");
        OFFICIAL.put("ae.uaepass.mainapp", "Government");
        OFFICIAL.put("com.uaemoi.smartservices", "Government");
        OFFICIAL.put("com.echannels.moismartservices", "Government");
        OFFICIAL.put("com.doh.sahatna", "Health");
        OFFICIAL.put("ae.damanhealth.daman", "Health");
    }

    /** Apps Eng Ahmed built himself. */
    private static final java.util.Set<String> MY_APPS = new java.util.HashSet<>(java.util.Arrays.asList(
            "app.tint.filters", "com.platen.app", "com.sheet.viewer", "com.calcs.app",
            "app.whitepage.print", "com.shelf.reader", "com.printdrop.app"));

    private String groupOf(Integer drawableId, android.content.pm.ApplicationInfo ai) {
        if (ai != null && (ai.packageName.startsWith("com.midotheeng.") || MY_APPS.contains(ai.packageName)))
            return "My apps";
        if (ai != null && OFFICIAL.containsKey(ai.packageName)) return OFFICIAL.get(ai.packageName);
        if (drawableId != null) return GROUPS.get(getResources().getResourceEntryName(drawableId));
        if (ai == null) return null;
        if (ai.category == android.content.pm.ApplicationInfo.CATEGORY_GAME
                || (ai.flags & android.content.pm.ApplicationInfo.FLAG_IS_GAME) != 0) return "Games";
        switch (ai.category) {
            case android.content.pm.ApplicationInfo.CATEGORY_AUDIO: return "Music";
            case android.content.pm.ApplicationInfo.CATEGORY_VIDEO: return "Watch";
            case android.content.pm.ApplicationInfo.CATEGORY_SOCIAL: return "Social";
            case android.content.pm.ApplicationInfo.CATEGORY_NEWS: return "Reading";
            default: return null;
        }
    }

    private java.util.Set<String> getSet(String k) {
        return new java.util.HashSet<>(prefs.getStringSet(k, new java.util.HashSet<>()));
    }

    /** Finds the folder for a group on any page: {page, id} or null. */
    private String[] findGroupFolder(String group) {
        for (int p = 0; p < pageCount(); p++)
            for (String e : getList(pageKey(p)))
                if (isFolder(e) && group.equals(prefs.getString("f." + folderId(e) + ".group", null)))
                    return new String[]{String.valueOf(p), folderId(e)};
        return null;
    }

    /**
     * Puts every app of a kind (games, banks, government ...) into that kind's folder.
     * Leaves alone: apps you dragged out of such a folder, kinds whose folder you removed,
     * and apps in the dock. New installs are sorted in automatically.
     */
    private void autoFolders() {
        java.util.Set<String> out = getSet("auto.out");
        java.util.Set<String> gone = getSet("auto.gone");
        List<String> dockL = getList("dock");
        Map<String, List<String>> byGroup = new java.util.LinkedHashMap<>();
        for (App a : all) {
            if (a.group == null || out.contains(a.key()) || dockL.contains(a.key()) || gone.contains(a.group)) continue;
            List<String> l = byGroup.get(a.group);
            if (l == null) { l = new ArrayList<>(); byGroup.put(a.group, l); }
            l.add(a.key());
        }
        for (Map.Entry<String, List<String>> en : byGroup.entrySet()) {
            String group = en.getKey();
            List<String> keys = en.getValue();
            String[] found = findGroupFolder(group);
            if (found == null && keys.size() < 2) continue;
            String id;
            if (found == null) {
                id = group.replaceAll("[^A-Za-z]", "").toLowerCase(Locale.ROOT) + (System.nanoTime() % 100000);
                // place it where one of its apps already sits, else on the first page with room
                int targetPage = -1, at = -1;
                for (int p = 0; p < pageCount() && targetPage < 0; p++) {
                    List<String> l = getList(pageKey(p));
                    if (p == 0) continue;   // the main screen stays yours; folders go on the pages after it
                    for (int i = 0; i < l.size(); i++) if (keys.contains(l.get(i))) { targetPage = p; at = i; break; }
                }
                if (targetPage < 0) {
                    for (int p = 1; p < pageCount(); p++) if (getList(pageKey(p)).size() < capacity) { targetPage = p; break; }
                    if (targetPage < 0) { targetPage = pageCount(); prefs.edit().putInt("pages", targetPage + 1).apply(); }
                    at = getList(pageKey(targetPage)).size();
                }
                List<String> l = getList(pageKey(targetPage));
                l.add(Math.min(at, l.size()), FOLDER + id);
                putList(pageKey(targetPage), l);
                prefs.edit().putString("f." + id + ".name", group).putString("f." + id + ".group", group).apply();
            } else {
                id = found[1];
            }
            List<String> apps = folderApps(id);
            for (String k : keys) if (!apps.contains(k)) apps.add(k);
            putList("f." + id + ".apps", apps);
            for (int p = 0; p < pageCount(); p++) {          // they live in the folder now
                List<String> l = getList(pageKey(p));
                if (l.removeAll(keys)) putList(pageKey(p), l);
            }
        }
    }

    // ================================================================== home rendering

    private void refreshHome() {
        boolean labels = prefs.getBoolean("labels", true);
        badges.clear();
        strip.removeAllViews();
        grids.clear();
        int W = pageWidth();
        int cellW = W / 4;
        if (page >= pageCount()) page = pageCount() - 1;
        for (int pg = 0; pg < pageCount(); pg++) {
            final int pgf = pg;
            GridLayout g = new GridLayout(this);
            g.setColumnCount(4);
            g.setOnDragListener((v, ev) -> {
                if (ev.getAction() == DragEvent.ACTION_DRAG_STARTED) return true;
                if (ev.getAction() == DragEvent.ACTION_DROP) later(ev, di -> insertHome(Integer.MAX_VALUE, di));
                if (ev.getAction() == DragEvent.ACTION_DRAG_ENDED) onDragEnded();
                return true;
            });
            List<String> home = getList(pageKey(pg));
            for (int i = 0; i < home.size(); i++) {
                String entry = home.get(i);
                View v;
                if (isFolder(entry)) {
                    String id = folderId(entry);
                    List<String> apps = folderApps(id);
                    if (apps.isEmpty()) continue;
                    v = cell(folderIcon(apps), folderName(id), 58, labels);
                    v.setOnClickListener(x -> openFolder(id));
                    track(v, apps);
                } else {
                    App a = byKey.get(entry);
                    if (a == null) continue;
                    v = cell(a.icon, a.label, 58, labels);
                    v.setOnClickListener(x -> launch(a, x));
                    track(v, Collections.singletonList(entry));
                }
                final int index = i;
                v.setOnLongClickListener(x -> { startDrag(x, new DragInfo(entry, "page:" + pgf)); return true; });
                v.setOnDragListener((x, ev) -> homeCellDrag(x, ev, index, entry));
                GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                lp.width = cellW;
                g.addView(v, lp);
            }
            strip.addView(g, new LinearLayout.LayoutParams(W, -1));
            grids.add(g);
        }
        // the strip must be as wide as all pages together, or pages after the first are cut off
        strip.setLayoutParams(new FrameLayout.LayoutParams(W * grids.size(), -1));
        homeGrid = grids.get(page);
        strip.animate().cancel();
        strip.setTranslationX(-page * W);

        drawDots();

        dock.removeAllViews();
        List<String> dockL = getList("dock");
        for (int j = 0; j < dockL.size(); j++) {
            App a = byKey.get(dockL.get(j));
            if (a == null) continue;
            View v = cell(a.icon, a.label, 54, false);
            v.setOnClickListener(x -> launch(a, x));
            track(v, Collections.singletonList(a.key()));
            final int index = j;
            v.setOnLongClickListener(x -> { startDrag(x, new DragInfo(a.key(), "dock")); return true; });
            v.setOnDragListener((x, ev) -> dockCellDrag(x, ev, index));
            dock.addView(v, new LinearLayout.LayoutParams(0, -2, 1f));
        }
        refreshBadges();
    }

    /** 2x2 preview of the first four apps on a gold-rimmed lapis tile. */
    private Drawable folderIcon(List<String> apps) {
        int S = 192;
        Bitmap bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        RectF r = new RectF(8, 8, S - 8, S - 8);
        p.setColor(0xD90B1A45);
        c.drawRoundRect(r, 46, 46, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(5);
        p.setColor(GOLD);
        c.drawRoundRect(r, 46, 46, p);
        int n = 0;
        for (String k : apps) {
            App a = byKey.get(k);
            if (a == null) continue;
            Drawable d = a.icon.getConstantState() != null ? a.icon.getConstantState().newDrawable().mutate() : a.icon;
            int x = 24 + (n % 2) * 76, y = 24 + (n / 2) * 76;
            d.setBounds(x, y, x + 68, y + 68);
            d.draw(c);
            if (++n == 4) break;
        }
        return new BitmapDrawable(getResources(), bmp);
    }

    // ================================================================== drag & drop

    private static DragInfo info(DragEvent ev) {
        Object o = ev.getLocalState();
        return o instanceof DragInfo ? (DragInfo) o : null;
    }

    private void startDrag(View v, DragInfo info) {
        v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        dragOrigin = v;
        dragging = true;
        boolean appAction = !isFolder(info.entry);
        dropBar.getChildAt(1).setVisibility(appAction ? View.VISIBLE : View.GONE);
        dropBar.getChildAt(2).setVisibility(appAction ? View.VISIBLE : View.GONE);
        dropBar.getChildAt(0).setVisibility("drawer".equals(info.source) ? View.GONE : View.VISIBLE);
        dropBar.setVisibility(View.VISIBLE);
        edgeLeft.setVisibility(View.VISIBLE);
        edgeRight.setVisibility(View.VISIBLE);
        v.startDragAndDrop(ClipData.newPlainText("ankh", info.entry), new View.DragShadowBuilder(v), info, 0);
        v.setAlpha(0.35f);
        if (info.source.startsWith(FOLDER)) {
            View title = folderOverlay.findViewWithTag("title");
            if (title instanceof EditText && openFolderId != null) {
                saveFolderName(openFolderId, (EditText) title);
                hideKeyboard(title);
            }
            openFolderId = null;
            folderOverlay.animate().cancel();
            folderOverlay.setVisibility(View.INVISIBLE);   // removed for real when the drag ends
        }
    }

    /** Icon put back where it was picked up: show its menu (and don't rebuild under it). */
    private boolean putBackMenu;
    private void putBack(View v, DragInfo info) {
        putBackMenu = true;
        main.post(() -> menuFor(v, info));
    }

    /**
     * Android tells every view that the drag ended while walking through them; changing the
     * views during that walk crashes the app. So drop actions and the rebuild run right after.
     */
    private void later(DragEvent ev, java.util.function.Consumer<DragInfo> action) {
        DragInfo di = info(ev);
        main.post(() -> action.accept(di));
    }

    private void onDragEnded() {
        if (!dragging) return;
        dragging = false;
        main.post(this::afterDrag);
    }

    private void afterDrag() {
        if (dragOrigin != null) dragOrigin.setAlpha(1f);
        dragOrigin = null;
        if (folderOverlay.getVisibility() == View.INVISIBLE) {
            folderOverlay.setVisibility(View.GONE);
            folderOverlay.removeAllViews();
        }
        dropBar.setVisibility(View.GONE);
        edgeLeft.setVisibility(View.GONE);
        edgeRight.setVisibility(View.GONE);
        if (edgeFlip != null) main.removeCallbacks(edgeFlip);
        if (putBackMenu) { putBackMenu = false; return; }   // keep the icon the menu is attached to
        tidyPages();
        refreshHome();
    }

    private boolean homeCellDrag(View v, DragEvent ev, int index, String target) {
        DragInfo info = info(ev);
        switch (ev.getAction()) {
            case DragEvent.ACTION_DRAG_STARTED: return true;
            case DragEvent.ACTION_DRAG_LOCATION:
            case DragEvent.ACTION_DRAG_ENTERED:
                if (v != dragOrigin) {
                    boolean centre = isCentre(v, ev) && info != null && !isFolder(info.entry);
                    v.setBackground(centre ? glass(22, 0x66E9C46A) : edgeMarker(v, ev));
                }
                return true;
            case DragEvent.ACTION_DRAG_EXITED:
                v.setBackground(null);
                return true;
            case DragEvent.ACTION_DROP:
                v.setBackground(null);
                if (info == null) return true;
                if (v == dragOrigin) { putBack(v, info); return true; }
                boolean centre = isCentre(v, ev) && !isFolder(info.entry);
                int at = ev.getX() > v.getWidth() / 2f ? index + 1 : index;
                main.post(() -> { if (centre) mergeInto(index, target, info); else insertHome(at, info); });
                return true;
            case DragEvent.ACTION_DRAG_ENDED:
                v.setBackground(null);
                onDragEnded();
                return true;
        }
        return true;
    }

    private boolean dockCellDrag(View v, DragEvent ev, int index) {
        DragInfo info = info(ev);
        switch (ev.getAction()) {
            case DragEvent.ACTION_DRAG_STARTED: return true;
            case DragEvent.ACTION_DRAG_LOCATION:
            case DragEvent.ACTION_DRAG_ENTERED:
                if (v != dragOrigin) v.setBackground(edgeMarker(v, ev));
                return true;
            case DragEvent.ACTION_DRAG_EXITED: v.setBackground(null); return true;
            case DragEvent.ACTION_DROP:
                v.setBackground(null);
                if (info == null) return true;
                if (v == dragOrigin) { putBack(v, info); return true; }
                int at = ev.getX() > v.getWidth() / 2f ? index + 1 : index;
                main.post(() -> insertDock(at, info));
                return true;
            case DragEvent.ACTION_DRAG_ENDED: v.setBackground(null); onDragEnded(); return true;
        }
        return true;
    }

    private static boolean isCentre(View v, DragEvent ev) {
        float fx = ev.getX() / v.getWidth(), fy = ev.getY() / v.getHeight();
        return fx > 0.22f && fx < 0.78f && fy > 0.08f && fy < 0.72f;
    }

    /** A thin gold bar on the side where the icon would be inserted. */
    private Drawable edgeMarker(View v, DragEvent ev) {
        boolean right = ev.getX() > v.getWidth() / 2f;
        GradientDrawable g = new GradientDrawable(right ? GradientDrawable.Orientation.RIGHT_LEFT
                : GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xCCE9C46A, 0x00E9C46A, 0x00E9C46A, 0x00E9C46A});
        g.setCornerRadius(8 * dp);
        return g;
    }

    private void removeFromSource(DragInfo info) {
        if (info.source.startsWith("page:")) {
            String k = pageKey(Integer.parseInt(info.source.substring(5)));
            List<String> h = getList(k); h.remove(info.entry); putList(k, h);
        } else if ("dock".equals(info.source)) {
            List<String> d = getList("dock"); d.remove(info.entry); putList("dock", d);
        } else if (info.source.startsWith(FOLDER)) {
            String id = folderId(info.source);
            List<String> f = folderApps(id); f.remove(info.entry); putList("f." + id + ".apps", f);
            if (prefs.getString("f." + id + ".group", null) != null) {     // remember: keep it out
                java.util.Set<String> out = getSet("auto.out"); out.add(info.entry);
                prefs.edit().putStringSet("auto.out", out).apply();
            }
        }
    }

    private void insertHome(int pos, DragInfo info) {
        if (info == null) return;
        String key = pageKey(page);
        boolean samePage = ("page:" + page).equals(info.source);
        if (!samePage && !"drawer".equals(info.source)) removeFromSource(info);
        if ("drawer".equals(info.source)) {                       // one copy on the home screen
            for (int p = 0; p < pageCount(); p++) {
                if (p == page) continue;
                List<String> l = getList(pageKey(p));
                if (l.remove(info.entry)) putList(pageKey(p), l);
            }
        }
        List<String> h = getList(key);
        int old = h.indexOf(info.entry);
        if (old >= 0) {
            h.remove(old);
            if (old < pos) pos--;
        }
        pos = Math.max(0, Math.min(pos, h.size()));
        h.add(pos, info.entry);
        putList(key, h);
        reflow();   // a full page pushes its last icon on to the next page
        tidyFolders();
        refreshHome();
    }

    private void insertDock(int pos, DragInfo info) {
        if (info == null) return;
        if (isFolder(info.entry)) { toast("Folders live on the home screen"); return; }
        List<String> d = getList("dock");
        int old = d.indexOf(info.entry);
        if (old >= 0) {
            d.remove(old);
            if (old < pos) pos--;
        } else if (d.size() >= MAX_DOCK) {
            toast("The dock is full");
            return;
        }
        if (!"dock".equals(info.source) && !"drawer".equals(info.source)) removeFromSource(info);
        pos = Math.max(0, Math.min(pos, d.size()));
        d.add(pos, info.entry);
        putList("dock", d);
        tidyFolders();
        refreshHome();
    }

    /** Drop an app on a home icon: make a folder, or add to the folder that's there. */
    private void mergeInto(int index, String target, DragInfo info) {
        if (target.equals(info.entry)) return;
        if (isFolder(target) && info.source.equals(target)) return;   // dropped back on its own folder
        String id;
        if (isFolder(target)) {
            id = folderId(target);
            List<String> f = folderApps(id);
            if (!f.contains(info.entry)) f.add(info.entry);
            removeFromSource(info);
            putList("f." + id + ".apps", f);
        } else {
            id = String.valueOf(System.currentTimeMillis());
            List<String> f = new ArrayList<>();
            f.add(target);
            f.add(info.entry);
            removeFromSource(info);
            List<String> h = getList(pageKey(page));
            int at = h.indexOf(target);
            if (at < 0) at = Math.min(index, h.size());
            if (at < h.size() && h.get(at).equals(target)) h.set(at, FOLDER + id);
            else h.add(at, FOLDER + id);
            h.remove(info.entry);
            putList(pageKey(page), h);
            putList("f." + id + ".apps", f);
            prefs.edit().putString("f." + id + ".name", suggestName(f)).apply();
        }
        v_haptic();
        tidyFolders();
        refreshHome();
    }

    private String suggestName(List<String> keys) {
        // name the folder after the shared kind of app, if the icon pack groups them
        String first = null;
        for (String k : keys) {
            Integer id = themed.get(k);
            String n = id == null ? null : getResources().getResourceEntryName(id);
            if (n == null) return "Folder";
            if (first == null) first = n;
            else if (!first.equals(n)) return "Folder";
        }
        if (first == null) return "Folder";
        switch (first) {
            case "games": return "Games";
            case "bank": return "Banks";
            case "wallet": return "Money";
            case "bag": return "Shopping";
            case "hotel": case "flights": return "Travel";
            case "government": return "Government";
            case "music": return "Music";
            case "video": return "Watch";
            case "scroll": return "Reading";
            case "iconpack": return "Icon packs";
            default: return "Folder";
        }
    }

    /** Remove empty folders; a folder with one app turns back into that app. */
    private void tidyFolders() {
        for (int p = 0; p < pageCount(); p++) {
            List<String> h = getList(pageKey(p));
            boolean changed = false;
            for (int i = h.size() - 1; i >= 0; i--) {
                String e = h.get(i);
                if (!isFolder(e)) continue;
                String id = folderId(e);
                List<String> f = folderApps(id);
                boolean auto = prefs.getString("f." + id + ".group", null) != null;
                if (f.isEmpty()) {
                    h.remove(i);
                    prefs.edit().remove("f." + id + ".apps").remove("f." + id + ".name").remove("f." + id + ".group").apply();
                    changed = true;
                } else if (f.size() == 1 && !auto) {
                    if (h.contains(f.get(0))) h.remove(i); else h.set(i, f.get(0));
                    prefs.edit().remove("f." + id + ".apps").remove("f." + id + ".name").apply();
                    changed = true;
                }
            }
            if (changed) putList(pageKey(p), h);
        }
    }

    private void dropAction(String action, DragInfo info) {
        if (info == null) return;
        if ("remove".equals(action)) {
            removeFromSource(info);
            if (info.source.startsWith("page:") && isFolder(info.entry)) {
                String id = folderId(info.entry);
                String group = prefs.getString("f." + id + ".group", null);
                if (group != null) {                                      // don't recreate it
                    java.util.Set<String> gone = getSet("auto.gone"); gone.add(group);
                    prefs.edit().putStringSet("auto.gone", gone).apply();
                }
                prefs.edit().remove("f." + id + ".apps").remove("f." + id + ".name")
                        .remove("f." + id + ".group").apply();
            }
            tidyFolders();
            refreshHome();
        } else if (!isFolder(info.entry)) {
            App a = byKey.get(info.entry);
            if (a == null) return;
            if ("info".equals(action)) appInfo(a); else uninstall(a);
        }
    }

    private void v_haptic() {
        homeGrid.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
    }

    // ================================================================== folders

    private String openFolderId;
    private String openedName;

    private void openFolder(String id) {
        openFolderId = id;
        folderOverlay.removeAllViews();
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        int p = (int) (16 * dp);
        panel.setPadding(p, p, p, p);
        panel.setBackground(glass(28, 0xF00B1A45));
        panel.setClickable(true);   // taps inside don't close it

        EditText title = new NoDropEditText(this);
        title.setText(folderName(id));
        title.setTextColor(GOLD);
        title.setTextSize(20);
        title.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        title.setGravity(Gravity.CENTER);
        title.setBackground(null);
        title.setSingleLine(true);
        title.setImeOptions(EditorInfo.IME_ACTION_DONE);
        title.setOnEditorActionListener((v, a, e) -> { saveFolderName(id, title); hideKeyboard(title); return true; });
        title.setOnFocusChangeListener((v, has) -> { if (!has) saveFolderName(id, title); });
        title.setTag("title");
        panel.addView(title, new LinearLayout.LayoutParams(-1, -2));

        GridLayout g = new GridLayout(this);
        g.setColumnCount(4);
        int panelW = (int) (getResources().getDisplayMetrics().widthPixels * 0.88f);
        int cellW = (panelW - 2 * p) / 4;
        for (String k : folderApps(id)) {
            App a = byKey.get(k);
            if (a == null) continue;
            View v = cell(a.drawerIcon(), a.label, 54, true);
            v.setOnClickListener(x -> { launch(a, x); closeFolder(); });
            Integer fc = BadgeService.counts.get(a.cn.getPackageName());
            showCount((TextView) ((ViewGroup) v).getChildAt(0).getTag(), fc == null ? 0 : fc);
            v.setOnLongClickListener(x -> { startDrag(x, new DragInfo(a.key(), FOLDER + id)); return true; });
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = cellW;
            g.addView(v, lp);
        }
        panel.addView(g, new LinearLayout.LayoutParams(-1, -2));

        TextView hint = new TextView(this);
        hint.setText("Tap the name to rename · drag an app out to remove it");
        hint.setTextColor(0x99F6ECD4);
        hint.setTextSize(11);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, (int) (8 * dp), 0, 0);
        panel.addView(hint, new LinearLayout.LayoutParams(-1, -2));

        folderOverlay.addView(panel, new FrameLayout.LayoutParams(panelW, -2, Gravity.CENTER));
        folderOverlay.setVisibility(View.VISIBLE);
        folderOverlay.setAlpha(0f);
        panel.setScaleX(0.9f);
        panel.setScaleY(0.9f);
        // animate on GPU layers: the folder is drawn once, then just faded/scaled
        folderOverlay.animate().alpha(1f).setDuration(140).withLayer().start();
        panel.animate().scaleX(1f).scaleY(1f).setDuration(140).withLayer().start();
        openedName = folderName(id);
    }

    private void saveFolderName(String id, EditText t) {
        String n = t.getText().toString().trim();
        prefs.edit().putString("f." + id + ".name", n.isEmpty() ? "Folder" : n).apply();
    }

    private void closeFolder() {
        if (folderOverlay.getVisibility() != View.VISIBLE) return;
        boolean renamed = false;
        View title = folderOverlay.findViewWithTag("title");
        if (title instanceof EditText && openFolderId != null) {
            saveFolderName(openFolderId, (EditText) title);
            renamed = !folderName(openFolderId).equals(openedName);
            hideKeyboard(title);
        }
        openFolderId = null;
        final boolean refresh = renamed;
        folderOverlay.animate().alpha(0f).setDuration(110).withLayer().withEndAction(() -> {
            folderOverlay.setVisibility(View.GONE);
            folderOverlay.removeAllViews();
            if (refresh) refreshHome();          // only a new name needs the home screen redrawn
        }).start();
    }

    // ================================================================== actions

    private void launch(App a, View from) {
        Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(a.cn)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        try {
            Bundle opts = from == null ? null : ActivityOptions.makeScaleUpAnimation(
                    from, 0, 0, from.getWidth(), from.getHeight()).toBundle();
            startActivity(i, opts);
        } catch (Exception e) {
            toast("Can't open " + a.label);
        }
    }

    private void openIntent(Intent i) {
        try { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Exception ignored) { }
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    private void hideKeyboard(View v) {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
    }

    private void openDrawer() {
        if (drawer.getVisibility() == View.VISIBLE) return;
        drawer.setVisibility(View.VISIBLE);
        drawer.setAlpha(0f);
        drawer.setTranslationY(root.getHeight() * 0.25f);
        drawer.animate().alpha(1f).translationY(0).setDuration(200).start();
        grid.setSelection(0);
    }

    private void hideDrawerNow() {
        hideKeyboard(search);
        search.clearFocus();
        drawer.animate().cancel();
        drawer.setVisibility(View.GONE);
        drawer.setAlpha(1f);
        drawer.setTranslationY(0);
        if (search.getText().length() > 0) search.setText("");
    }

    private void hideFolderNow() {
        View title = folderOverlay.findViewWithTag("title");
        if (title instanceof EditText && openFolderId != null) {
            saveFolderName(openFolderId, (EditText) title);
            hideKeyboard(title);
        }
        openFolderId = null;
        folderOverlay.animate().cancel();
        folderOverlay.setVisibility(View.GONE);
        folderOverlay.removeAllViews();
    }

    private void closeDrawer() {
        if (drawer.getVisibility() != View.VISIBLE) return;
        hideKeyboard(search);
        search.clearFocus();
        drawer.animate().alpha(0f).translationY(root.getHeight() * 0.25f).setDuration(180)
                .withEndAction(() -> {
                    drawer.setVisibility(View.GONE);
                    if (search.getText().length() > 0) search.setText("");
                }).start();
    }

    @SuppressWarnings({"JavaReflectionMemberAccess", "WrongConstant"})
    private void expandNotifications() {
        try {
            Object sb = getSystemService("statusbar");
            Class.forName("android.app.StatusBarManager").getMethod("expandNotificationsPanel").invoke(sb);
        } catch (Exception ignored) { }
    }

    private void appInfo(App a) {
        openIntent(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + a.cn.getPackageName())));
    }

    private void uninstall(App a) {
        openIntent(new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + a.cn.getPackageName())));
    }

    /** Is this screen point on an app, folder, the dock or the clock area? */
    private boolean onIcon(float x, float y) {
        android.graphics.Rect r = new android.graphics.Rect();
        for (int i = 0; i < homeGrid.getChildCount(); i++) {
            if (homeGrid.getChildAt(i).getGlobalVisibleRect(r) && r.contains((int) x, (int) y)) return true;
        }
        if (dock.getGlobalVisibleRect(r) && r.contains((int) x, (int) y)) return true;
        return homeLayer.getChildAt(0).getGlobalVisibleRect(r) && r.contains((int) x, (int) y);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        gestures.onTouchEvent(ev);
        return super.dispatchTouchEvent(ev);
    }

    // ================================================================== menus

    /** Shown when an icon is picked up and put back down in the same place. */
    private void menuFor(View v, DragInfo info) {
        PopupMenu m = new PopupMenu(this, v);
        if (isFolder(info.entry)) {
            String id = folderId(info.entry);
            m.getMenu().add("Open");
            m.getMenu().add("Remove folder");
            m.setOnMenuItemClickListener(it -> {
                if ("Open".contentEquals(it.getTitle())) openFolder(id);
                else dropAction("remove", info);
                return true;
            });
        } else {
            App a = byKey.get(info.entry);
            if (a == null) return;
            m.getMenu().add("Remove");
            m.getMenu().add("App info");
            m.getMenu().add("Uninstall");
            m.setOnMenuItemClickListener(it -> {
                String t = String.valueOf(it.getTitle());
                if (t.equals("Remove")) dropAction("remove", info);
                else if (t.equals("App info")) appInfo(a);
                else uninstall(a);
                return true;
            });
        }
        m.show();
    }

    private void homeMenu(View v) {
        PopupMenu m = new PopupMenu(this, v, Gravity.CENTER);
        boolean labels = prefs.getBoolean("labels", true);
        m.getMenu().add("All apps");
        m.getMenu().add("Icon style…");
        m.getMenu().add("Wallpaper");
        m.getMenu().add(labels ? "Hide app names" : "Show app names");
        boolean auto = prefs.getBoolean("auto", true);
        m.getMenu().add("Sort apps into folders now");
        m.getMenu().add(auto ? "Turn off automatic folders" : "Turn on automatic folders");
        if (!BadgeService.isEnabled(this)) m.getMenu().add("Show notification counts");
        boolean lockOn = prefs.getBoolean("lockscreen", true) && LockService.isRunning();
        m.getMenu().add(lockOn ? "Turn off Ankh lock screen" : "Turn on Ankh lock screen");
        m.getMenu().add("Always-on display…");
        m.getMenu().add("Icon gallery");
        m.getMenu().add("Choose home app");
        m.setOnMenuItemClickListener(it -> {
            String t = String.valueOf(it.getTitle());
            switch (t) {
                case "All apps": openDrawer(); break;
                case "Icon style…": chooseStyle(v); break;
                case "Wallpaper":
                    openIntent(Intent.createChooser(new Intent(Intent.ACTION_SET_WALLPAPER), "Wallpaper"));
                    break;
                case "Icon gallery": openIntent(new Intent(this, MainActivity.class)); break;
                case "Choose home app": openIntent(new Intent(Settings.ACTION_HOME_SETTINGS)); break;
                case "Always-on display…": chooseAod(v); break;
                case "Turn off Ankh lock screen":
                    prefs.edit().putBoolean("lockscreen", false).apply();
                    toast("Ankh lock screen off");
                    break;
                case "Turn on Ankh lock screen":
                    prefs.edit().putBoolean("lockscreen", true).apply();
                    if (!LockService.isRunning()) {
                        toast("Turn on \"Ankh: lock screen & double-tap to lock\"");
                        openIntent(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
                    } else toast("Ankh lock screen on");
                    break;
                case "Show notification counts":
                    toast("Turn on \"Ankh notification counts\"");
                    openIntent(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
                    break;
                case "Sort apps into folders now":
                    prefs.edit().remove("auto.out").remove("auto.gone").putBoolean("auto", true).apply();
                    prefs.edit().remove("foldersMoved1").apply();
                    autoFolders();
                    tidyFolders();
                    moveFoldersOffMainScreen();
                    reflow();
                    refreshHome();
                    toast("Apps sorted into folders — swipe left to see them");
                    break;
                case "Turn off automatic folders":
                    prefs.edit().putBoolean("auto", false).apply();
                    toast("New apps won't be sorted into folders");
                    break;
                case "Turn on automatic folders":
                    prefs.edit().putBoolean("auto", true).apply();
                    autoFolders();
                    refreshHome();
                    break;
                default:
                    prefs.edit().putBoolean("labels", !labels).apply();
                    refreshHome();
            }
            return true;
        });
        m.show();
    }

    // ================================================================== drawer adapter

    private final class AppAdapter extends BaseAdapter {
        @Override public int getCount() { return shown.size(); }
        @Override public Object getItem(int p) { return shown.get(p); }
        @Override public long getItemId(int p) { return p; }

        @Override
        public View getView(int p, View convert, ViewGroup parent) {
            LinearLayout box;
            ImageView iv;
            TextView t;
            if (convert == null) {
                box = new LinearLayout(LauncherActivity.this);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setGravity(Gravity.CENTER_HORIZONTAL);
                iv = new ImageView(LauncherActivity.this);
                FrameLayout fr = new FrameLayout(LauncherActivity.this);
                int isz = (int) (54 * dp), pad = (int) (7 * dp);
                fr.addView(iv, new FrameLayout.LayoutParams(isz, isz, Gravity.CENTER));
                TextView bd = badgeView();
                fr.addView(bd, new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END));
                box.addView(fr, new LinearLayout.LayoutParams(isz + 2 * pad, isz + pad));
                t = new TextView(LauncherActivity.this);
                t.setTextSize(12);
                t.setTextColor(CREAM);
                t.setSingleLine(true);
                t.setEllipsize(TextUtils.TruncateAt.END);
                t.setGravity(Gravity.CENTER);
                box.addView(t, new LinearLayout.LayoutParams(-1, -2));
                box.setTag(new Object[]{iv, t, bd, null});
            } else {
                box = (LinearLayout) convert;
                Object[] h = (Object[]) box.getTag();
                iv = (ImageView) h[0];
                t = (TextView) h[1];
            }
            TextView badge = (TextView) ((Object[]) box.getTag())[2];
            App a = shown.get(p);
            Object[] holder = (Object[]) box.getTag();
            if (holder[3] != a) {                      // only rebind when the cell shows a new app
                iv.setImageDrawable(a.drawerIcon());
                t.setText(a.label);
                holder[3] = a;
            }
            Integer c = BadgeService.counts.get(a.cn.getPackageName());
            showCount(badge, c == null ? 0 : c);
            return box;
        }
    }
}
