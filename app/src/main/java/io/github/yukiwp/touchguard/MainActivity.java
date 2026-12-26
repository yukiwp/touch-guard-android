package io.github.yukiwp.touchguard;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.service.quicksettings.TileService;
import android.view.*;
import android.widget.*;

public final class MainActivity extends Activity {
    private boolean recording;
    private TextView status;
    private StrokeView pad;
    private Button permission;
    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xfff4f7fc);
        root.setPadding(dp(24), dp(24), dp(24), dp(16));
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(dp(24) + insets.getSystemWindowInsetLeft(), dp(24) + insets.getSystemWindowInsetTop(), dp(24) + insets.getSystemWindowInsetRight(), dp(16) + insets.getSystemWindowInsetBottom());
            return insets;
        });
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content); root.addView(scroll, new LinearLayout.LayoutParams(-1, -1));
        TextView title = text(R.string.app_name, 32); title.setTextColor(0xff163464); content.addView(title);
        content.addView(text(R.string.intro, 18)); content.addView(text(R.string.description, 15));
        content.addView(text(R.string.permission_explanation, 14));
        permission = button(R.string.overlay_permission, v -> {
            try { startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))); }
            catch (ActivityNotFoundException e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
        }); content.addView(permission);
        if (Build.VERSION.SDK_INT >= 33) {
            content.addView(button(R.string.notification_permission, v -> {
                if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            }));
        }
        content.addView(button(R.string.record, v -> { recording = true; pad.reset(); status.setText(R.string.record_instruction); }));
        status = text(GestureStore.load(this) == null ? R.string.not_ready : R.string.ready, 15); content.addView(status);
        pad = new StrokeView(this, points -> {
            if (!GestureMatcher.valid(points)) { status.setText(R.string.draw_stroke); return; }
            if (recording) {
                if (GestureStore.save(this, points)) { recording = false; status.setText(R.string.saved); }
                else status.setText(R.string.lock_failed);
            } else status.setText(GestureMatcher.matches(GestureStore.load(this), points) ? R.string.matched : R.string.not_matched);
        });
        GradientDrawable background = new GradientDrawable(); background.setColor(Color.WHITE); background.setCornerRadius(dp(18)); background.setStroke(dp(1), 0xffcbd5e1); pad.setBackground(background);
        content.addView(pad, new LinearLayout.LayoutParams(-1, dp(230)));
        content.addView(button(R.string.add_tile, v -> addTile()));
        content.addView(button(R.string.start, v -> startLock()));
        content.addView(text(R.string.limits, 13)); content.addView(text(R.string.privacy, 13));
        setContentView(root); root.requestApplyInsets();
    }
    @Override protected void onResume() {
        super.onResume();
        if (permission != null) permission.setEnabled(!Settings.canDrawOverlays(this));
    }
    private TextView text(int resource, int size) {
        TextView view = new TextView(this); view.setText(resource); view.setTextSize(size);
        view.setTextColor(0xff334155); view.setPadding(0, dp(8), 0, dp(8)); return view;
    }
    private Button button(int resource, View.OnClickListener action) {
        Button view = new Button(this); view.setText(resource); view.setAllCaps(false); view.setMinHeight(dp(48)); view.setOnClickListener(action); return view;
    }
    private void startLock() {
        if (!Settings.canDrawOverlays(this) || GestureStore.load(this) == null) { Toast.makeText(this, R.string.need_setup, Toast.LENGTH_LONG).show(); return; }
        if (LockService.running) { Toast.makeText(this, R.string.draw_to_unlock, Toast.LENGTH_LONG).show(); return; }
        try {
            startForegroundService(new Intent(this, LockService.class).putExtra("delay", 3000L));
            Toast.makeText(this, R.string.starting, Toast.LENGTH_LONG).show();
            moveTaskToBack(true);
        } catch (RuntimeException e) { Toast.makeText(this, R.string.lock_failed, Toast.LENGTH_LONG).show(); }
    }
    private void addTile() {
        if (Build.VERSION.SDK_INT >= 33) {
            android.app.StatusBarManager manager = getSystemService(android.app.StatusBarManager.class);
            try {
                manager.requestAddTileService(new ComponentName(this, LockTileService.class), getString(R.string.tile_label), Icon.createWithResource(this, R.drawable.ic_lock), getMainExecutor(), result -> {
                    Toast.makeText(this, R.string.tile_manual, Toast.LENGTH_LONG).show();
                });
            } catch (RuntimeException e) { Toast.makeText(this, R.string.tile_manual, Toast.LENGTH_LONG).show(); }
        } else Toast.makeText(this, R.string.tile_manual, Toast.LENGTH_LONG).show();
    }
}
