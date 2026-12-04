package com.midotheeng.ankh;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.content.res.XmlResourceParser;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.xmlpull.v1.XmlPullParser;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Gallery of the pack + "which of my apps aren't themed yet" helper.
 * No services, no background work, nothing runs after you close it.
 */
public class MainActivity extends Activity {

    private static final int GOLD = 0xFFE0B04F;
    private static final int GOLD_SOFT = 0xFFF3D894;
    private static final int TEXT = 0xFFE9E3D3;
    private static final int CARD = 0xFF131D3B;

    private boolean pickMode;
    private final List<String> missing = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        String action = getIntent().getAction();
        pickMode = "org.adw.launcher.icons.ACTION_PICK_ICON".equals(action)
                || "com.novalauncher.THEME_PICK_ICON".equals(action);

        float dp = getResources().getDisplayMetrics().density;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * dp);
        root.setPadding(pad, (int) (36 * dp), pad, pad);

        TextView title = text(pickMode ? "Choose an icon" : "Ankh", 34, GOLD, true);
        title.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        root.addView(title);
        root.addView(text("Gold & lapis icons of the pharaohs", 15, GOLD_SOFT, false));

        if (!pickMode) root.addView(statusCard(dp));

        XmlResourceParser xp = getResources().getXml(R.xml.drawable);
        GridLayout grid = null;
        int cell = (getResources().getDisplayMetrics().widthPixels - 2 * pad) / 4;
        try {
            for (int e = xp.getEventType(); e != XmlPullParser.END_DOCUMENT; e = xp.next()) {
                if (e != XmlPullParser.START_TAG) continue;
                if ("category".equals(xp.getName())) {
                    TextView h = text(xp.getAttributeValue(null, "title"), 18, GOLD, true);
                    h.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
                    h.setPadding(0, (int) (22 * dp), 0, (int) (6 * dp));
                    root.addView(h);
                    grid = new GridLayout(this);
                    grid.setColumnCount(4);
                    root.addView(grid);
                } else if ("item".equals(xp.getName()) && grid != null) {
                    String name = xp.getAttributeValue(null, "drawable");
                    int id = getResources().getIdentifier(name, "drawable", getPackageName());
                    if (id != 0) grid.addView(iconCell(name, id, cell, dp));
                }
            }
        } catch (Exception ignored) {
        } finally {
            xp.close();
        }

        ScrollView sv = new ScrollView(this);
        sv.addView(root);
        setContentView(sv);
    }

    private View statusCard(float dp) {
        Set<String> comps = new HashSet<>();
        XmlResourceParser xp = getResources().getXml(R.xml.appfilter);
        try {
            for (int e = xp.getEventType(); e != XmlPullParser.END_DOCUMENT; e = xp.next()) {
                if (e == XmlPullParser.START_TAG && "item".equals(xp.getName())) {
                    String c = xp.getAttributeValue(null, "component");
                    if (c != null) comps.add(c);
                }
            }
        } catch (Exception ignored) {
        } finally {
            xp.close();
        }

        Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(i, 0);
        int themed = 0;
        for (ResolveInfo r : apps) {
            String c = "ComponentInfo{" + r.activityInfo.packageName + "/" + r.activityInfo.name + "}";
            if (comps.contains(c)) themed++;
            else missing.add(r.loadLabel(getPackageManager()) + "  " + c);
        }

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int p = (int) (16 * dp);
        card.setPadding(p, p, p, p);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD);
        bg.setCornerRadius(18 * dp);
        bg.setStroke((int) Math.max(1, dp), 0x66E0B04F);
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = (int) (18 * dp);
        card.setLayoutParams(lp);

        card.addView(text(themed + " of your " + apps.size() + " apps have an Egyptian icon", 16, TEXT, true));
        card.addView(text("Use Ankh as your whole home screen (button below), or keep Nothing Launcher and pick "
                + "Ankh under long-press home → Wallpaper & style → Icon pack.", 14, 0xFFB9B4A6, false));

        card.addView(button("Use Ankh as my home screen", dp, v -> {
            try { startActivity(new Intent(android.provider.Settings.ACTION_HOME_SETTINGS)); }
            catch (Exception e) { Toast.makeText(this, "Open Settings → Apps → Default apps → Home app", Toast.LENGTH_LONG).show(); }
        }));

        if (!missing.isEmpty()) {
            TextView btn = text("Copy list of apps without an icon (" + missing.size() + ")", 14, 0xFF0A1128, true);
            btn.setGravity(Gravity.CENTER);
            int bp = (int) (12 * dp);
            btn.setPadding(bp, bp, bp, bp);
            GradientDrawable bb = new GradientDrawable();
            bb.setColor(GOLD);
            bb.setCornerRadius(24 * dp);
            btn.setBackground(bb);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
            blp.topMargin = (int) (12 * dp);
            btn.setLayoutParams(blp);
            btn.setOnClickListener(v -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("Ankh missing", TextUtils.join("\n", missing)));
                Toast.makeText(this, "Copied — send it to Claude to get those icons drawn", Toast.LENGTH_LONG).show();
            });
            card.addView(btn);
        }
        return card;
    }

    private TextView button(String label, float dp, View.OnClickListener l) {
        TextView btn = text(label, 14, 0xFF0A1128, true);
        btn.setGravity(Gravity.CENTER);
        int bp = (int) (12 * dp);
        btn.setPadding(bp, bp, bp, bp);
        GradientDrawable bb = new GradientDrawable();
        bb.setColor(GOLD);
        bb.setCornerRadius(24 * dp);
        btn.setBackground(bb);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.topMargin = (int) (12 * dp);
        btn.setLayoutParams(blp);
        btn.setOnClickListener(l);
        return btn;
    }

    private View iconCell(String name, int id, int cell, float dp) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
        glp.width = cell;
        box.setLayoutParams(glp);
        box.setPadding(0, (int) (6 * dp), 0, (int) (6 * dp));

        ImageView iv = new ImageView(this);
        iv.setImageResource(id);
        int s = (int) (cell * 0.72f);
        iv.setLayoutParams(new LinearLayout.LayoutParams(s, s));
        box.addView(iv);

        TextView t = text(name.replace('_', ' '), 11, 0xFFB9B4A6, false);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        box.addView(t);

        box.setOnClickListener(v -> {
            if (pickMode) {
                Bitmap bmp = BitmapFactory.decodeResource(getResources(), id);
                Intent r = new Intent();
                r.putExtra("icon", bmp);
                r.putExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE,
                        Intent.ShortcutIconResource.fromContext(this, id));
                setResult(RESULT_OK, r);
                finish();
            }
        });
        return box;
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, 4, 0, 4);
        return t;
    }
}
