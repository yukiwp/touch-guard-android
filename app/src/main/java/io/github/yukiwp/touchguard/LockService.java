package io.github.yukiwp.touchguard;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.os.*;
import android.provider.Settings;
import android.service.quicksettings.TileService;
import android.view.*;
import android.widget.Toast;

public final class LockService extends Service {
    private static final String CHANNEL = "touch_guard";
    static volatile boolean running;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private WindowManager windows;
    private StrokeView overlay;
    private boolean receiverRegistered;
    private float[] template;
    private final BroadcastReceiver screenOff = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) { shutdown(); }
    };
    private final Runnable showOverlay = () -> {
        PowerManager power = getSystemService(PowerManager.class);
        KeyguardManager keyguard = getSystemService(KeyguardManager.class);
        if (!running || power == null || !power.isInteractive() || (keyguard != null && keyguard.isKeyguardLocked()) || !Settings.canDrawOverlays(this)) { shutdown(); return; }
        try {
            overlay = new StrokeView(this, stroke -> {
                if (GestureMatcher.matches(template, stroke)) {
                    Toast.makeText(this, R.string.unlocked, Toast.LENGTH_SHORT).show();
                    shutdown();
                }
            });
            WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
            params.gravity = Gravity.TOP | Gravity.START;
            if (Build.VERSION.SDK_INT >= 28) params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            windows.addView(overlay, params);
            updateTile();
        } catch (RuntimeException e) {
            Toast.makeText(this, R.string.lock_failed, Toast.LENGTH_LONG).show(); shutdown();
        }
    };
    @Override public void onCreate() {
        super.onCreate(); windows = getSystemService(WindowManager.class);
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel(CHANNEL, getString(R.string.channel), NotificationManager.IMPORTANCE_LOW));
        IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(screenOff, filter, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(screenOff, filter);
        receiverRegistered = true;
    }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (running) return START_NOT_STICKY;
        template = GestureStore.load(this);
        if (template == null || !Settings.canDrawOverlays(this)) { shutdown(); return START_NOT_STICKY; }
        PendingIntent settings = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification notification = new Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_lock).setContentTitle(getString(R.string.locked))
            .setContentText(getString(R.string.draw_to_unlock)).setContentIntent(settings)
            .setOngoing(true).setOnlyAlertOnce(true).build();
        try {
            if (Build.VERSION.SDK_INT >= 34) startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            else startForeground(1, notification);
            running = true; updateTile();
            long delay = intent != null ? intent.getLongExtra("delay", 500) : 500;
            handler.postDelayed(showOverlay, Math.max(0, Math.min(delay, 3000)));
        } catch (RuntimeException e) {
            Toast.makeText(this, R.string.lock_failed, Toast.LENGTH_LONG).show(); shutdown();
        }
        return START_NOT_STICKY;
    }
    private void shutdown() {
        running = false; handler.removeCallbacksAndMessages(null);
        if (overlay != null) {
            try { windows.removeViewImmediate(overlay); } catch (IllegalArgumentException ignored) { }
            overlay = null;
        }
        stopForeground(STOP_FOREGROUND_REMOVE); updateTile(); stopSelf();
    }
    private void updateTile() { TileService.requestListeningState(this, new ComponentName(this, LockTileService.class)); }
    @Override public void onDestroy() {
        running = false; handler.removeCallbacksAndMessages(null);
        if (overlay != null) {
            try { windows.removeViewImmediate(overlay); } catch (IllegalArgumentException ignored) { }
            overlay = null;
        }
        if (receiverRegistered) unregisterReceiver(screenOff);
        updateTile(); super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
