package com.raja.glasslauncher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private final List<ResolveInfo> all = new ArrayList<>();
    private final List<ResolveInfo> shown = new ArrayList<>();
    private EditText search;
    private BaseAdapter adapter;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        try {
            build();
        } catch (Throwable e) {
            showError(e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            if (adapter != null) load();
        } catch (Throwable e) {
            showError(e);
        }
    }

    private void build() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);

        search = new EditText(this);
        search.setHint("ॲप शोधा");
        search.setSingleLine();
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(Color.WHITE);
        search.setPadding(dp(20), dp(14), dp(20), dp(14));
        search.setBackground(glass());
        root.addView(search, new LinearLayout.LayoutParams(-1, -2));

        GridView grid = new GridView(this);
        grid.setNumColumns(4);
        grid.setVerticalSpacing(dp(18));
        grid.setPadding(0, dp(18), 0, dp(12));
        root.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1));

        adapter = new BaseAdapter() {
            public int getCount() { return shown.size(); }
            public Object getItem(int i) { return shown.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View old, ViewGroup parent) {
                LinearLayout cell = new LinearLayout(MainActivity.this);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setGravity(Gravity.CENTER);

                ImageView icon = new ImageView(MainActivity.this);
                icon.setImageDrawable(shown.get(i).loadIcon(getPackageManager()));
                icon.setPadding(dp(8), dp(8), dp(8), dp(8));
                icon.setBackground(glass());
                cell.addView(icon, new LinearLayout.LayoutParams(dp(64), dp(64)));

                TextView name = new TextView(MainActivity.this);
                name.setText(shown.get(i).loadLabel(getPackageManager()));
                name.setTextColor(Color.WHITE);
                name.setShadowLayer(4, 0, 1, Color.BLACK);
                name.setTextSize(12);
                name.setSingleLine();
                name.setGravity(Gravity.CENTER);
                cell.addView(name);
                return cell;
            }
        };
        grid.setAdapter(adapter);
        grid.setOnItemClickListener((p, v, i, id) -> {
            ActivityInfo a = shown.get(i).activityInfo;
            try {
                startActivity(new Intent(Intent.ACTION_MAIN)
                        .addCategory(Intent.CATEGORY_LAUNCHER)
                        .setClassName(a.packageName, a.name)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (Exception e) {
                Toast.makeText(this, "उघडता आले नाही", Toast.LENGTH_SHORT).show();
            }
        });

        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { filter(); }
            public void afterTextChanged(Editable e) {}
        });

        setContentView(root);
    }

    private void load() {
        Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        all.clear();
        all.addAll(getPackageManager().queryIntentActivities(i, 0));
        all.sort(new ResolveInfo.DisplayNameComparator(getPackageManager()));
        filter();
    }

    private void filter() {
        String q = search.getText().toString().toLowerCase();
        shown.clear();
        for (ResolveInfo r : all) {
            if (r.loadLabel(getPackageManager()).toString().toLowerCase().contains(q)) {
                shown.add(r);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void showError(Throwable e) {
        TextView t = new TextView(this);
        t.setText(android.util.Log.getStackTraceString(e));
        t.setTextColor(Color.WHITE);
        t.setBackgroundColor(Color.BLACK);
        t.setPadding(dp(16), dp(48), dp(16), dp(16));
        setContentView(t);
    }

    private GradientDrawable glass() {
        GradientDrawable g = new GradientDrawable();
        g.setColor(0x44FFFFFF);
        g.setCornerRadius(dp(22));
        g.setStroke(dp(1), 0x88FFFFFF);
        return g;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
