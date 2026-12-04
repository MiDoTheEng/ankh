package com.midotheeng.ankh;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.XmlResourceParser;
import android.graphics.Color;
import android.graphics.Typeface;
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
import android.text.TextWatcher;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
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
 * Ankh home screen. Battery notes: no services, no wake-ups; the clock is a TextClock
 * (ticks only while visible), apps are loaded once on a background thread and refreshed
 * only when a package is installed/removed.
 */
public class LauncherActivity extends Activity {

    private static final int GOLD = 0xFFE9C46A;
    private static final int CREAM = 0xFFF6ECD4;
    private static final int LAPIS_GLASS = 0x8C0B1A45;
    private static final int MAX_HOME = 24;
    private static final int MAX_DOCK = 5;

    static final class App {
        String label;
        ComponentName cn;
        Drawable icon;
        String key() { return cn.flattenToString(); }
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
    private EditText search;
    private GridView grid;
    private AppAdapter adapter;
    private GestureDetector gestures;
    private BroadcastReceiver packageReceiver;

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
        closeDrawer();   // Home pressed while we're in front
    }

    @Override
    public void onBackPressed() {
        if (drawer.getVisibility() == View.VISIBLE) closeDrawer();
    }

    // ------------------------------------------------------------------ UI

    private void buildUi() {
        root = new FrameLayout(this);

        homeLayer = new LinearLayout(this);
        homeLayer.setOrientation(LinearLayout.VERTICAL);
        homeLayer.setGravity(Gravity.CENTER_HORIZONTAL);
        homeLayer.setOnLongClickListener(v -> { homeMenu(v); return true; });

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
        dock.setBackground(glass(28));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, -2);
        dlp.leftMargin = dlp.rightMargin = (int) (14 * dp);
        dlp.bottomMargin = (int) (10 * dp);
        homeLayer.addView(dock, dlp);

        root.addView(homeLayer, new FrameLayout.LayoutParams(-1, -1));

        // ---- app drawer
        drawer = new LinearLayout(this);
        drawer.setOrientation(LinearLayout.VERTICAL);
        drawer.setBackgroundColor(0xEE0A1128);
        drawer.setVisibility(View.GONE);

        search = new EditText(this);
        search.setHint("Search apps");
        search.setHintTextColor(0x99F6ECD4);
        search.setTextColor(CREAM);
        search.setSingleLine(true);
        search.setImeOptions(EditorInfo.IME_ACTION_GO);
        int sp = (int) (14 * dp);
        search.setPadding(sp, (int) (10 * dp), sp, (int) (10 * dp));
        GradientDrawable sb = new GradientDrawable();
        sb.setColor(0x33F6ECD4);
        sb.setCornerRadius(24 * dp);
        sb.setStroke((int) Math.max(1, dp), 0x66E9C46A);
        search.setBackground(sb);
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
        grid.setSelector(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        adapter = new AppAdapter();
        grid.setAdapter(adapter);
        grid.setOnItemClickListener((p, v, pos, id) -> launch(shown.get(pos), v));
        grid.setOnItemLongClickListener((p, v, pos, id) -> { drawerMenu(v, shown.get(pos)); return true; });
        drawer.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1f));

        root.addView(drawer, new FrameLayout.LayoutParams(-1, -1));

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = insets.getSystemWindowInsetTop();
            int bottom = insets.getSystemWindowInsetBottom();
            homeLayer.setPadding((int) (8 * dp), top + (int) (28 * dp), (int) (8 * dp), bottom);
            drawer.setPadding(0, top, 0, bottom);
            return insets.consumeSystemWindowInsets();
        });

        gestures = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
                if (e1 == null || Math.abs(vy) < Math.abs(vx) * 1.5f || Math.abs(vy) < 900) return false;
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

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        gestures.onTouchEvent(ev);
        return super.dispatchTouchEvent(ev);
    }

    private GradientDrawable glass(int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(LAPIS_GLASS);
        g.setCornerRadius(radiusDp * dp);
        g.setStroke((int) Math.max(1, dp), 0x55E9C46A);
        return g;
    }

    private View appCell(App a, int iconDp, boolean label, View.OnLongClickListener lc) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(0, (int) (6 * dp), 0, (int) (6 * dp));
        ImageView iv = new ImageView(this);
        iv.setImageDrawable(a.icon);
        box.addView(iv, new LinearLayout.LayoutParams((int) (iconDp * dp), (int) (iconDp * dp)));
        if (label) {
            TextView t = new TextView(this);
            t.setText(a.label);
            t.setTextSize(12);
            t.setTextColor(CREAM);
            t.setShadowLayer(6, 0, 2, 0xDD000000);
            t.setSingleLine(true);
            t.setEllipsize(android.text.TextUtils.TruncateAt.END);
            t.setGravity(Gravity.CENTER);
            box.addView(t, new LinearLayout.LayoutParams((int) (80 * dp), -2));
        }
        box.setOnClickListener(v -> launch(a, v));
        box.setOnLongClickListener(lc);
        return box;
    }

    // ------------------------------------------------------------------ data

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
        prefs.edit().putString(k, android.text.TextUtils.join("\n", l)).apply();
    }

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

    private void refreshHome() {
        boolean labels = prefs.getBoolean("labels", true);
        homeGrid.removeAllViews();
        int cell = (getResources().getDisplayMetrics().widthPixels - (int) (16 * dp)) / 4;
        for (String k : getList("home")) {
            App a = byKey.get(k);
            if (a == null) continue;
            View v = appCell(a, 58, labels, view -> { homeItemMenu(view, a); return true; });
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = cell;
            homeGrid.addView(v, lp);
        }
        dock.removeAllViews();
        for (String k : getList("dock")) {
            App a = byKey.get(k);
            if (a == null) continue;
            View v = appCell(a, 54, false, view -> { dockItemMenu(view, a); return true; });
            dock.addView(v, new LinearLayout.LayoutParams(0, -2, 1f));
        }
        dock.setVisibility(dock.getChildCount() == 0 ? View.GONE : View.VISIBLE);
    }

    // ------------------------------------------------------------------ actions

    private void launch(App a, View from) {
        Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(a.cn)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        try {
            Bundle opts = from == null ? null : ActivityOptions.makeScaleUpAnimation(
                    from, 0, 0, from.getWidth(), from.getHeight()).toBundle();
            startActivity(i, opts);
        } catch (Exception e) {
            android.widget.Toast.makeText(this, "Can't open " + a.label, android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void openIntent(Intent i) {
        try { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Exception ignored) { }
    }

    private void openDrawer() {
        if (drawer.getVisibility() == View.VISIBLE) return;
        drawer.setVisibility(View.VISIBLE);
        drawer.setAlpha(0f);
        drawer.setTranslationY(root.getHeight() * 0.25f);
        drawer.animate().alpha(1f).translationY(0).setDuration(200).start();
        grid.setSelection(0);
    }

    private void closeDrawer() {
        if (drawer.getVisibility() != View.VISIBLE) return;
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(search.getWindowToken(), 0);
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

    private void addTo(String list, int max, App a) {
        List<String> l = getList(list);
        if (!l.contains(a.key())) {
            if (l.size() >= max) {
                android.widget.Toast.makeText(this, list.equals("dock") ? "Dock is full" : "Home is full",
                        android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            l.add(a.key());
            putList(list, l);
        }
        refreshHome();
    }

    private void removeFrom(String list, App a) {
        List<String> l = getList(list);
        l.remove(a.key());
        putList(list, l);
        refreshHome();
    }

    private void move(String list, App a, int delta) {
        List<String> l = getList(list);
        int i = l.indexOf(a.key()), j = i + delta;
        if (i < 0 || j < 0 || j >= l.size()) return;
        Collections.swap(l, i, j);
        putList(list, l);
        refreshHome();
    }

    // ------------------------------------------------------------------ menus

    private void drawerMenu(View v, App a) {
        PopupMenu m = new PopupMenu(this, v);
        m.getMenu().add("Add to home");
        m.getMenu().add("Add to dock");
        m.getMenu().add("App info");
        m.getMenu().add("Uninstall");
        m.setOnMenuItemClickListener(it -> {
            String t = String.valueOf(it.getTitle());
            if (t.equals("Add to home")) { addTo("home", MAX_HOME, a); closeDrawer(); }
            else if (t.equals("Add to dock")) { addTo("dock", MAX_DOCK, a); closeDrawer(); }
            else if (t.equals("App info")) appInfo(a);
            else uninstall(a);
            return true;
        });
        m.show();
    }

    private void homeItemMenu(View v, App a) {
        PopupMenu m = new PopupMenu(this, v);
        m.getMenu().add("Move earlier");
        m.getMenu().add("Move later");
        m.getMenu().add("Move to dock");
        m.getMenu().add("Remove from home");
        m.getMenu().add("App info");
        m.getMenu().add("Uninstall");
        m.setOnMenuItemClickListener(it -> {
            String t = String.valueOf(it.getTitle());
            switch (t) {
                case "Move earlier": move("home", a, -1); break;
                case "Move later": move("home", a, 1); break;
                case "Move to dock": addTo("dock", MAX_DOCK, a); removeFrom("home", a); break;
                case "Remove from home": removeFrom("home", a); break;
                case "App info": appInfo(a); break;
                default: uninstall(a);
            }
            return true;
        });
        m.show();
    }

    private void dockItemMenu(View v, App a) {
        PopupMenu m = new PopupMenu(this, v);
        m.getMenu().add("Move earlier");
        m.getMenu().add("Move later");
        m.getMenu().add("Remove from dock");
        m.getMenu().add("App info");
        m.setOnMenuItemClickListener(it -> {
            String t = String.valueOf(it.getTitle());
            switch (t) {
                case "Move earlier": move("dock", a, -1); break;
                case "Move later": move("dock", a, 1); break;
                case "Remove from dock": removeFrom("dock", a); break;
                default: appInfo(a);
            }
            return true;
        });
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

    // ------------------------------------------------------------------ drawer adapter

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
                t.setEllipsize(android.text.TextUtils.TruncateAt.END);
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
