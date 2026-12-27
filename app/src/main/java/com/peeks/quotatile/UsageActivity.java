package com.peeks.quotatile;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

/** Translucent host. All web content and authentication stay in the user's browser. */
public final class UsageActivity extends Activity {
    private static final String USAGE = "https://chatgpt.com/codex/settings/usage";
    private static final String SESSION = "android.support.customtabs.extra.SESSION";
    private static final String HEIGHT = "androidx.browser.customtabs.extra.INITIAL_ACTIVITY_HEIGHT_PX";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) return;
        // Resolve an ordinary browser locally so verified app links do not reopen the chat.
        // This test URI is never launched or requested.
        Intent probe = new Intent(Intent.ACTION_VIEW, Uri.parse("https://browser.invalid/"));
        probe.addCategory(Intent.CATEGORY_BROWSABLE);
        ComponentName resolved = probe.resolveActivity(getPackageManager());
        if (resolved != null && !"android".equals(resolved.getPackageName())
                && open(resolved.getPackageName())) return;
        if (open("com.android.chrome")) return;
        if (open(null)) return;
        Toast.makeText(this, "找不到浏览器，请在 ChatGPT 设置中打开「用量」。",
                Toast.LENGTH_LONG).show();
        finish();
    }

    private boolean open(String browser) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(USAGE));
        intent.addCategory(Intent.CATEGORY_BROWSABLE);
        if (browser != null) intent.setPackage(browser);
        // Follow the AndroidX Custom Tabs public intent format, without a bound session.
        Bundle extras = new Bundle();
        extras.putBinder(SESSION, null);
        int screen = getResources().getDisplayMetrics().heightPixels;
        extras.putInt(HEIGHT, screen * 2 / 3);
        intent.putExtras(extras);
        try {
            startActivityForResult(intent, 5);
            return true;
        } catch (RuntimeException failedToOpen) {
            return false;
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        finish();
    }
}
