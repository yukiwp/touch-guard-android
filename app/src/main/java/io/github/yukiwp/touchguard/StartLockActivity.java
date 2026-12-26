package io.github.yukiwp.touchguard;

import android.app.Activity;
import android.content.Intent;
import android.provider.Settings;
import android.widget.Toast;

/** Visible, short-lived entry point: starts the FGS while foreground, then returns to video. */
public final class StartLockActivity extends Activity {
    private boolean handled;
    @Override protected void onResume() {
        super.onResume();
        if (handled) return;
        handled = true;
        if (!LockService.running) {
            if (!Settings.canDrawOverlays(this) || GestureStore.load(this) == null) {
                Toast.makeText(this, R.string.need_setup, Toast.LENGTH_LONG).show();
                startActivity(new Intent(this, MainActivity.class));
            } else {
                try { startForegroundService(new Intent(this, LockService.class).putExtra("delay", 500L)); }
                catch (RuntimeException e) { Toast.makeText(this, R.string.lock_failed, Toast.LENGTH_LONG).show(); }
            }
        } else Toast.makeText(this, R.string.draw_to_unlock, Toast.LENGTH_SHORT).show();
        finish();
    }
}
