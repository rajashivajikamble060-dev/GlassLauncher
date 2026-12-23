package com.raja.glasslauncher;

import android.app.Activity;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.MediaStore;
import android.net.Uri;
import android.text.*;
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

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);
        root.setPadding(dp(12), dp(12), dp(12), dp(12));

        search = new EditText(this);
        search.setHint("ॲप शोधा");
        search.setSingleLine();
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(Color.LTGRAY);
        search.setPadding(dp(20), dp(14), dp(20), dp(14));
        search.setBackground(glass());
        root.addView(search, new LinearLayout.LayoutParams(-1, -2));

        GridView grid = new GridView(this);
        grid.setNumColumns(4);
        grid.setVerticalSpacing(dp(18));
        grid.setPadding(0, dp(18), 0, dp(12));
        root.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout dock = new LinearLayout(this);
        dock.setBackground(glass());
        dock.setPadding(dp(8), dp(8), dp(8), dp(8));
        addDock(dock, "📞", new Intent(Intent.ACTION_DIAL));
        addDock(dock, "💬", new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")));
        addDock(dock, "🌐", new Intent(Intent.ACTION_VIEW, Uri.parse("https://google.com")));
        addDock(dock, "📷", new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA));
        root.addView(dock, new LinearLayout.LayoutParams(-1, -2));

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
                name.setEllipsize(TextUtils.TruncateAt.END);
                name.setGravity(Gravity.CENTER);
                cell.addView(name);
                return cell;
            }
        };
        grid.setAdapter(adapter);
        grid.setOnItemClickListener((p, v, i, id) -> {
            ActivityInfo a = shown.get(i).activityInfo;
            open(new Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .setClassName(a.packageName, a.name));
        });

        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { filter(); }
            public void afterTextChanged(Editable e) {}
        });

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        all.clear();
        all.addAll(getPackageManager().queryIntentActivities(i, 0));
        all.sort(new ResolveInfo.DisplayNameComparator(getPackageManager()));
        search.setText("");
        filter();
    }

    @Override
    public void onBackPressed() {
        search.setText("");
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

    private void addDock(LinearLayout dock, String label, Intent intent) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(30);
        t.setGravity(Gravity.CENTER);
        t.setOnClickListener(v -> open(intent));
        dock.addView(t, new LinearLayout.LayoutParams(0, dp(56), 1));
    }

    private void open(Intent i) {
        try {
            startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            Toast.makeText(this, "उघडता आले नाही", Toast.LENGTH_SHORT).show();
        }
    }

    private GradientDrawable glass() {
