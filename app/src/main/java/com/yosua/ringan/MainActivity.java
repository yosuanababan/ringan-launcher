package com.yosua.ringan;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
    private static final String PREFS = "ringan";
    private static final String KEY_FAVS = "favs";
    private static final int MAX_FAVS = 6;

    private ListView listView;
    private LinearLayout favBox;
    private IndexBarView indexBar;
    private AppAdapter adapter;
    private SharedPreferences prefs;

    private final ArrayList<Object> rows = new ArrayList<>();
    private final HashMap<Character, Integer> letterPos = new HashMap<>();
    private final HashMap<String, AppEntry> byKey = new HashMap<>();
    private final ArrayList<AppEntry> favorites = new ArrayList<>();
    private final Handler ui = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        buildUi();
        loadApps();
    }

    @Override
    public void onBackPressed() {
        // Launcher: tombol back tidak menutup layar utama.
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private int dimen(String name) {
        int id = getResources().getIdentifier(name, "dimen", "android");
        return id > 0 ? getResources().getDimensionPixelSize(id) : 0;
    }

    private void buildUi() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xCC000000);

        int top = dimen("status_bar_height");
        int nav = dimen("navigation_bar_height");

        listView = new ListView(this);
        listView.setDivider(null);
        listView.setDividerHeight(0);
        listView.setVerticalScrollBarEnabled(false);
        listView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        listView.setClipToPadding(false);
        listView.setPadding(0, top + dp(8), 0, nav + dp(12));
        adapter = new AppAdapter();
        listView.setAdapter(adapter);
        root.addView(listView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.CENTER_HORIZONTAL);
        right.setPadding(0, top, 0, nav);

        favBox = new LinearLayout(this);
        favBox.setOrientation(LinearLayout.VERTICAL);
        favBox.setGravity(Gravity.CENTER_HORIZONTAL);
        right.addView(favBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        indexBar = new IndexBarView(this);
        indexBar.setListener(new IndexBarView.Listener() {
            @Override
            public void onLetter(char c) {
                jumpTo(c);
            }
        });
        right.addView(indexBar, new LinearLayout.LayoutParams(dp(60), 0, 1f));

        root.addView(right, new FrameLayout.LayoutParams(
                dp(60), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.END));

        setContentView(root);
    }

    private void jumpTo(char c) {
        Integer pos = letterPos.get(c);
        if (pos == null) {
            int start = IndexBarView.LETTERS.indexOf(c);
            for (int i = start + 1; i < IndexBarView.LETTERS.length(); i++) {
                pos = letterPos.get(IndexBarView.LETTERS.charAt(i));
                if (pos != null) break;
            }
        }
        if (pos != null) listView.setSelectionFromTop(pos, 0);
    }

    private void loadApps() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                PackageManager pm = getPackageManager();
                List<ResolveInfo> res = new ArrayList<>();
                Intent main = new Intent(Intent.ACTION_MAIN, null);
                main.addCategory(Intent.CATEGORY_LAUNCHER);
                res.addAll(pm.queryIntentActivities(main, 0));
                Intent lean = new Intent(Intent.ACTION_MAIN, null);
                lean.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
                res.addAll(pm.queryIntentActivities(lean, 0));

                final ArrayList<AppEntry> apps = new ArrayList<>();
                HashSet<String> seen = new HashSet<>();
                final String self = getPackageName();
                for (ResolveInfo ri : res) {
                    if (ri.activityInfo == null) continue;
                    String pkg = ri.activityInfo.packageName;
                    String cls = ri.activityInfo.name;
                    if (self.equals(pkg)) continue;
                    String key = pkg + "/" + cls;
                    if (!seen.add(key)) continue;
                    CharSequence lbl = ri.loadLabel(pm);
                    String label = lbl == null ? "" : lbl.toString().trim();
                    if (label.isEmpty()) label = pkg;
                    Drawable icon = ri.loadIcon(pm);
                    apps.add(new AppEntry(label, pkg, cls, icon));
                }
                final Collator coll = Collator.getInstance(Locale.getDefault());
                Collections.sort(apps, (a, b) -> {
                    int r = Integer.compare(AppEntry.rank(a.letter()), AppEntry.rank(b.letter()));
                    if (r != 0) return r;
                    return coll.compare(a.label, b.label);
                });

                final ArrayList<Object> builtRows = new ArrayList<>();
                final HashMap<Character, Integer> builtPos = new HashMap<>();
                final HashMap<String, AppEntry> builtMap = new HashMap<>();
                char last = 0;
                for (AppEntry e : apps) {
                    char l = e.letter();
                    if (l != last) {
                        builtPos.put(l, builtRows.size());
                        builtRows.add(String.valueOf(l));
                        last = l;
                    }
                    builtRows.add(e);
                    builtMap.put(e.key(), e);
                }

                ui.post(new Runnable() {
                    @Override
                    public void run() {
                        rows.clear();
                        rows.addAll(builtRows);
                        letterPos.clear();
                        letterPos.putAll(builtPos);
                        byKey.clear();
                        byKey.putAll(builtMap);
                        adapter.notifyDataSetChanged();
                        rebuildFavs();
                    }
                });
            }
        }).start();
    }

    private Set<String> favSet() {
        Set<String> s = prefs.getStringSet(KEY_FAVS, null);
        return s == null ? new HashSet<String>() : new HashSet<>(s);
    }

    private void rebuildFavs() {
        favBox.removeAllViews();
        favorites.clear();
        for (String k : favSet()) {
            AppEntry e = byKey.get(k);
            if (e != null) favorites.add(e);
        }
        final Collator coll = Collator.getInstance(Locale.getDefault());
        Collections.sort(favorites, (a, b) -> coll.compare(a.label, b.label));
        int n = Math.min(favorites.size(), MAX_FAVS);
        for (int i = 0; i < n; i++) {
            final AppEntry e = favorites.get(i);
            ImageView iv = new ImageView(this);
            iv.setImageDrawable(e.icon);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setContentDescription(e.label);
            TypedValue tv = new TypedValue();
            getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, tv, true);
            iv.setBackgroundResource(tv.resourceId);
            iv.setOnClickListener(v -> launch(e));
            iv.setOnLongClickListener(v -> {
                showAppDialog(e);
                return true;
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(40), dp(40));
            lp.topMargin = dp(4);
            lp.bottomMargin = dp(4);
            favBox.addView(iv, lp);
        }
        if (n > 0) {
            View gap = new View(this);
            favBox.addView(gap, new LinearLayout.LayoutParams(1, dp(8)));
        }
    }

    private void showAppDialog(final AppEntry e) {
        boolean isFav = favSet().contains(e.key());
        String[] items = isFav
                ? new String[]{"Buka", "Info aplikasi", "Hapus dari favorit"}
                : new String[]{"Buka", "Info aplikasi", "Tambah ke favorit"};
        new AlertDialog.Builder(this)
                .setTitle(e.label)
                .setItems(items, (d, which) -> {
                    if (which == 0) launch(e);
                    else if (which == 1) openAppInfo(e);
                    else toggleFav(e);
                })
                .show();
    }

    private void toggleFav(AppEntry e) {
        Set<String> s = favSet();
        if (s.contains(e.key())) {
            s.remove(e.key());
            prefs.edit().putStringSet(KEY_FAVS, s).apply();
            rebuildFavs();
        } else {
            if (s.size() >= MAX_FAVS) {
                Toast.makeText(this, "Maksimal " + MAX_FAVS + " favorit", Toast.LENGTH_SHORT).show();
                return;
            }
            s.add(e.key());
            prefs.edit().putStringSet(KEY_FAVS, s).apply();
            rebuildFavs();
        }
    }

    private void openAppInfo(AppEntry e) {
        try {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", e.pkg, null));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception ex) {
            Toast.makeText(this, "Tidak bisa membuka info aplikasi", Toast.LENGTH_SHORT).show();
        }
    }

    private void launch(AppEntry e) {
        try {
            Intent i = new Intent(Intent.ACTION_MAIN);
            i.addCategory(Intent.CATEGORY_LAUNCHER);
            i.setComponent(new ComponentName(e.pkg, e.cls));
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            startActivity(i);
        } catch (Exception ex) {
            Intent i = getPackageManager().getLaunchIntentForPackage(e.pkg);
            if (i != null) {
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            } else {
                Toast.makeText(this, "Aplikasi tidak bisa dibuka", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private class AppAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return rows.size();
        }

        @Override
        public Object getItem(int i) {
            return rows.get(i);
        }

        @Override
        public long getItemId(int i) {
            return i;
        }

        @Override
        public int getViewTypeCount() {
            return 2;
        }

        @Override
        public int getItemViewType(int i) {
            return rows.get(i) instanceof String ? 0 : 1;
        }

        @Override
        public boolean isEnabled(int i) {
            return getItemViewType(i) == 1;
        }

        @Override
        public View getView(int i, View convertView, ViewGroup parent) {
            Object item = rows.get(i);
            if (item instanceof String) {
                TextView tv;
                if (convertView instanceof TextView) {
                    tv = (TextView) convertView;
                } else {
                    tv = (TextView) getLayoutInflater().inflate(R.layout.item_header, parent, false);
                }
                tv.setText((String) item);
                return tv;
            }
            final AppEntry e = (AppEntry) item;
            View v;
            if (convertView != null && !(convertView instanceof TextView)) {
                v = convertView;
            } else {
                v = getLayoutInflater().inflate(R.layout.item_app, parent, false);
            }
            ((ImageView) v.findViewById(R.id.icon)).setImageDrawable(e.icon);
            ((TextView) v.findViewById(R.id.label)).setText(e.label);
            v.setOnClickListener(view -> launch(e));
            v.setOnLongClickListener(view -> {
                showAppDialog(e);
                return true;
            });
            return v;
        }
    }
}
