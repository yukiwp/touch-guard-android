package io.github.yukiwp.touchguard;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public final class LockTileService extends TileService {
    @Override public void onStartListening() {
        Tile tile = getQsTile();
        if (tile == null) return;
        tile.setState(LockService.running ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(getString(R.string.tile_label));
        if (Build.VERSION.SDK_INT >= 29) tile.setSubtitle(getString(LockService.running ? R.string.tile_active : R.string.tile_idle));
        tile.updateTile();
    }
    @Override public void onClick() {
        super.onClick();
        if (isLocked()) unlockAndRun(this::launch); else launch();
    }
    @SuppressWarnings("deprecation")
    private void launch() {
        Intent intent = new Intent(this, StartLockActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        if (Build.VERSION.SDK_INT >= 34) {
            PendingIntent pending = PendingIntent.getActivity(this, 1, intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            startActivityAndCollapse(pending);
        } else launchLegacy(intent);
    }
    // Only invoked on API 26-33; the PendingIntent overload was added in API 34.
    // AGP 8.9 lint does not account for the SDK guard for this specific check.
    @android.annotation.SuppressLint("StartActivityAndCollapseDeprecated")
    @SuppressWarnings("deprecation")
    private void launchLegacy(Intent intent) { startActivityAndCollapse(intent); }
}
