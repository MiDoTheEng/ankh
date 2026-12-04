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
    private static final int MAX_HOME = 28;
    private static final int MAX_DOCK = 5;
    private static final String FOLDER = "folder:";

    static final class App {
        String label;
        ComponentName cn;
        Drawable icon;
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
    private final ExecutorService exec = Executors.newSingleThreadExecutor();
    private final Map<String, Integer> themed = new HashMap<>();
    private final Map<String, App> byKey = new HashMap<>();
    private List<App> all = new ArrayList<>();
    private final List<App> shown = new ArrayList<>();

    private SharedPreferences prefs;
    private float dp;
    private FrameLayout root;
    private LinearLayout homeLayer;
    private GridLayout homeGrid;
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
            @Override public void onReceive(Context c, Intent i) { loadApps(); }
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
            if (ev.getAction() == DragEvent.ACTION_DROP) insertHome(Integer.MAX_VALUE, info(ev));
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

        ImageView cartouche = new ImageView(this);
        cartouche.setImageResource(R.drawable.cartouche_name);
        cartouche.setScaleType(ImageView.ScaleType.CENTER_CROP);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams((int) (200 * dp), (int) (104 * dp));
        clp.topMargin = (int) (6 * dp);
        homeLayer.addView(cartouche, clp);

        homeLayer.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1f));

        homeGrid = new GridLayout(this);
        homeGrid.setColumnCount(4);
        homeGrid.setOnDragListener((v, ev) -> {
            if (ev.getAction() == DragEvent.ACTION_DRAG_STARTED) return true;
            if (ev.getAction() == DragEvent.ACTION_DROP) insertHome(Integer.MAX_VALUE, info(ev));
            if (ev.getAction() == DragEvent.ACTION_DRAG_ENDED) onDragEnded();
            return true;
        });
        homeLayer.addView(homeGrid, new LinearLayout.LayoutParams(-1, -2));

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
            if (ev.getAction() == DragEvent.ACTION_DROP) insertDock(Integer.MAX_VALUE, info(ev));
            if (ev.getAction() == DragEvent.ACTION_DRAG_ENDED) onDragEnded();
            return true;
        });
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, -2);
        dlp.leftMargin = dlp.rightMargin = (int) (14 * dp);
        dlp.bottomMargin = (int) (10 * dp);
        homeLayer.addView(dock, dlp);

        root.addView(homeLayer, new FrameLayout.LayoutParams(-1, -1));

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
                if (e1 == null || Math.abs(vy) < Math.abs(vx) * 1.5f || Math.abs(vy) < 900) return false;
                if (folderOverlay.getVisibility() == View.VISIBLE) return false;
                boolean open = drawer.getVisibility() == View.VISIBLE;
                if (!open && vy < 0) { openDrawer(); return true; }
                if (!open && vy > 0) { expandNotifications(); return true; }
                if (open && vy > 0 && !grid.canScrollVertically(-1)) { closeDrawer(); return true; }
                return false;
            }
        });
        gestures.setIsLongpressEnabled(false);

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
                    dropAction(action, info(ev));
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
        ImageView iv = new ImageView(this);
        iv.setImageDrawable(icon);
        box.addView(iv, new LinearLayout.LayoutParams((int) (iconDp * dp), (int) (iconDp * dp)));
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
        exec.execute(() -> {
            PackageManager pm = getPackageManager();
            Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> ris = pm.queryIntentActivities(i, 0);
            List<App> list = new ArrayList<>();
            for (ResolveInfo r : ris) {
                App a = new App();
                a.cn = new ComponentName(r.activityInfo.packageName, r.activityInfo.name);
                a.label = String.valueOf(r.loadLabel(pm));
                Integer id = themed.get(a.key());
                Drawable d = null;
                if (id != null) {
                    try { d = getResources().getDrawable(id, null); } catch (Exception ignored) { }
                }
                a.icon = d != null ? d : r.loadIcon(pm);
                list.add(a);
            }
            Collator col = Collator.getInstance();
            Collections.sort(list, (x, y) -> col.compare(x.label, y.label));
            main.post(() -> {
                all = list;
                byKey.clear();
                for (App a : all) byKey.put(a.key(), a);
                if (!prefs.contains("home")) seedDefaults();
                refreshHome();
                filter(search.getText().toString());
            });
        });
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

    // ================================================================== home rendering

    private void refreshHome() {
        boolean labels = prefs.getBoolean("labels", true);
        homeGrid.removeAllViews();
        int cellW = (getResources().getDisplayMetrics().widthPixels - (int) (16 * dp)) / 4;
        List<String> home = getList("home");
        for (int i = 0; i < home.size(); i++) {
            String entry = home.get(i);
            View v;
            if (isFolder(entry)) {
                String id = folderId(entry);
                List<String> apps = folderApps(id);
                if (apps.isEmpty()) continue;
                v = cell(folderIcon(apps), folderName(id), 58, labels);
                v.setOnClickListener(x -> openFolder(id));
            } else {
                App a = byKey.get(entry);
                if (a == null) continue;
                v = cell(a.icon, a.label, 58, labels);
                v.setOnClickListener(x -> launch(a, x));
            }
            final int index = i;
            v.setOnLongClickListener(x -> { startDrag(x, new DragInfo(entry, "home")); return true; });
            v.setOnDragListener((x, ev) -> homeCellDrag(x, ev, index, entry));
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = cellW;
            homeGrid.addView(v, lp);
        }

        dock.removeAllViews();
        List<String> dockL = getList("dock");
        for (int j = 0; j < dockL.size(); j++) {
            App a = byKey.get(dockL.get(j));
            if (a == null) continue;
            View v = cell(a.icon, a.label, 54, false);
            v.setOnClickListener(x -> launch(a, x));
            final int index = j;
            v.setOnLongClickListener(x -> { startDrag(x, new DragInfo(a.key(), "dock")); return true; });
            v.setOnDragListener((x, ev) -> dockCellDrag(x, ev, index));
            dock.addView(v, new LinearLayout.LayoutParams(0, -2, 1f));
        }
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
        v.startDragAndDrop(ClipData.newPlainText("ankh", info.entry), new View.DragShadowBuilder(v), info, 0);
        v.setAlpha(0.35f);
        if (info.source.startsWith(FOLDER)) hideFolderNow();
    }

    private void onDragEnded() {
        if (!dragging) return;
        dragging = false;
        if (dragOrigin != null) dragOrigin.setAlpha(1f);
        dragOrigin = null;
        dropBar.setVisibility(View.GONE);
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
                if (v == dragOrigin) { menuFor(v, info); return true; }
                if (isCentre(v, ev) && !isFolder(info.entry)) mergeInto(index, target, info);
                else insertHome(ev.getX() > v.getWidth() / 2f ? index + 1 : index, info);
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
                if (v == dragOrigin) { menuFor(v, info); return true; }
                insertDock(ev.getX() > v.getWidth() / 2f ? index + 1 : index, info);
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
        if ("home".equals(info.source)) {
            List<String> h = getList("home"); h.remove(info.entry); putList("home", h);
        } else if ("dock".equals(info.source)) {
            List<String> d = getList("dock"); d.remove(info.entry); putList("dock", d);
        } else if (info.source.startsWith(FOLDER)) {
            String id = folderId(info.source);
            List<String> f = folderApps(id); f.remove(info.entry); putList("f." + id + ".apps", f);
        }
    }

    private void insertHome(int pos, DragInfo info) {
        if (info == null) return;
        List<String> h = getList("home");
        int old = h.indexOf(info.entry);
        if (old >= 0) {
            h.remove(old);
            if (old < pos) pos--;
        } else if (h.size() >= MAX_HOME) {
            toast("The home screen is full");
            return;
        }
        if (!"home".equals(info.source) && !"drawer".equals(info.source)) removeFromSource(info);
        pos = Math.max(0, Math.min(pos, h.size()));
        h.add(pos, info.entry);
        putList("home", h);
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
            List<String> h = getList("home");
            int at = h.indexOf(target);
            if (at < 0) at = Math.min(index, h.size());
            if (at < h.size() && h.get(at).equals(target)) h.set(at, FOLDER + id);
            else h.add(at, FOLDER + id);
            h.remove(info.entry);
            putList("home", h);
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
        List<String> h = getList("home");
        boolean changed = false;
        for (int i = h.size() - 1; i >= 0; i--) {
            String e = h.get(i);
            if (!isFolder(e)) continue;
            List<String> f = folderApps(folderId(e));
            if (f.isEmpty()) { h.remove(i); changed = true; }
            else if (f.size() == 1) {
                if (h.contains(f.get(0))) h.remove(i); else h.set(i, f.get(0));
                prefs.edit().remove("f." + folderId(e) + ".apps").remove("f." + folderId(e) + ".name").apply();
                changed = true;
            }
        }
        if (changed) putList("home", h);
    }

    private void dropAction(String action, DragInfo info) {
        if (info == null) return;
        if ("remove".equals(action)) {
            removeFromSource(info);
            if ("home".equals(info.source) && isFolder(info.entry)) {
                String id = folderId(info.entry);
                prefs.edit().remove("f." + id + ".apps").remove("f." + id + ".name").apply();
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
            View v = cell(a.icon, a.label, 54, true);
            v.setOnClickListener(x -> { launch(a, x); closeFolder(); });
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
        folderOverlay.animate().alpha(1f).setDuration(150).start();
        panel.animate().scaleX(1f).scaleY(1f).setDuration(150).start();
    }

    private void saveFolderName(String id, EditText t) {
        String n = t.getText().toString().trim();
        prefs.edit().putString("f." + id + ".name", n.isEmpty() ? "Folder" : n).apply();
    }

    private void closeFolder() {
        if (folderOverlay.getVisibility() != View.VISIBLE) return;
        View title = folderOverlay.findViewWithTag("title");
        if (title instanceof EditText && openFolderId != null) {
            saveFolderName(openFolderId, (EditText) title);
            hideKeyboard(title);
        }
        openFolderId = null;
        folderOverlay.animate().alpha(0f).setDuration(120).withEndAction(() -> {
            folderOverlay.setVisibility(View.GONE);
            folderOverlay.removeAllViews();
            refreshHome();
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
        m.getMenu().add("Wallpaper");
        m.getMenu().add(labels ? "Hide app names" : "Show app names");
        m.getMenu().add("Icon gallery");
        m.getMenu().add("Choose home app");
        m.setOnMenuItemClickListener(it -> {
            String t = String.valueOf(it.getTitle());
            switch (t) {
                case "All apps": openDrawer(); break;
                case "Wallpaper":
                    openIntent(Intent.createChooser(new Intent(Intent.ACTION_SET_WALLPAPER), "Wallpaper"));
                    break;
                case "Icon gallery": openIntent(new Intent(this, MainActivity.class)); break;
                case "Choose home app": openIntent(new Intent(Settings.ACTION_HOME_SETTINGS)); break;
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
                box.addView(iv, new LinearLayout.LayoutParams((int) (54 * dp), (int) (54 * dp)));
                t = new TextView(LauncherActivity.this);
                t.setTextSize(12);
                t.setTextColor(CREAM);
                t.setSingleLine(true);
                t.setEllipsize(TextUtils.TruncateAt.END);
                t.setGravity(Gravity.CENTER);
                box.addView(t, new LinearLayout.LayoutParams(-1, -2));
                box.setTag(new Object[]{iv, t});
            } else {
                box = (LinearLayout) convert;
                Object[] h = (Object[]) box.getTag();
                iv = (ImageView) h[0];
                t = (TextView) h[1];
            }
            App a = shown.get(p);
            iv.setImageDrawable(a.icon);
            t.setText(a.label);
            return box;
        }
    }
}
