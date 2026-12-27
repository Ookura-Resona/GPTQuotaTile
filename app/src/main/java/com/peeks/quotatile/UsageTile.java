package com.peeks.quotatile;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** A tap opens the dashboard, without a persistent notification or polling. */
public final class UsageTile extends TileService implements Runnable {
    @Override public void onStartListening() {
        super.onStartListening();
        Tile tile = getQsTile();
        if (tile == null) return;
        tile.setState(Tile.STATE_INACTIVE);
        tile.setLabel("GPT 额度");
        if (Build.VERSION.SDK_INT >= 29) tile.setSubtitle("5 小时 · 每周");
        tile.setContentDescription("查看 GPT 的 5 小时和每周剩余额度");
        tile.updateTile();
    }

    @Override public void onClick() {
        super.onClick();
        if (isLocked()) unlockAndRun(this);
        else run();
    }

    @Override @SuppressWarnings("deprecation") public void run() {
        Intent launch = new Intent(this, UsageActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION
                        | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
        if (Build.VERSION.SDK_INT >= 34) {
            PendingIntent pending = PendingIntent.getActivity(this, 51, launch,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            startActivityAndCollapse(pending);
        } else {
            startActivityAndCollapse(launch);
        }
    }
}
