package com.peeks.quotatile;

import android.app.Activity;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.function.Consumer;

public final class SetupActivity extends Activity implements View.OnClickListener, Consumer<Integer> {
    private static final int INK = 0xff122f2c;
    private static final int BRAND = 0xff06584e;
    private static final int MUTED = 0xff4d6460;
    private static final String MANUAL = "下拉并展开控制中心，点编辑，把「GPT 额度」拖到常用区域。";
    private static final int ADD = 101;
    private static final int PREVIEW = 102;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.setBackgroundColor(0xfff4f8f6);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(26), dp(48), dp(26), dp(40));
        scroll.addView(body, -1, -2);
        ImageView mark = new ImageView(this);
        mark.setImageResource(R.drawable.launcher);
        body.addView(mark, dp(56), dp(56));
        line(body, "GPT 额度", 30, INK, 18, true);
        line(body, "聊天时下拉控制中心，轻点一次就能查看 5 小时和每周剩余额度，以及各自的重置时间。", 16, MUTED, 8, false);
        if (Build.VERSION.SDK_INT >= 33) {
            action(body, "添加到控制中心", ADD);
            action(body, "试试打开用量页", PREVIEW);
        } else {
            action(body, "查看官方用量页", PREVIEW);
        }
        line(body, "手动添加", 16, INK, 32, true);
        line(body, MANUAL, 15, MUTED, 6, false);
        line(body, "第一次查看", 16, INK, 22, true);
        line(body, "请在浏览器的 chatgpt.com 登录和 App 相同的账号。支持半屏的浏览器会弹出可展开的用量页，关闭即可返回。", 15, MUTED, 6, false);
        line(body, "独立快捷工具  ·  无需读取聊天或登录信息", 12, MUTED, 32, false);
        setContentView(scroll);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void line(LinearLayout body, String value, int size, int color, int top, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setLineSpacing(dp(3), 1f);
        t.setPadding(0, dp(top), 0, 0);
        body.addView(t, -1, -2);
    }

    private void action(LinearLayout body, String text, int id) {
        Button b = new Button(this);
        b.setId(id);
        b.setText(text);
        b.setTextSize(16);
        b.setAllCaps(false);
        b.setGravity(Gravity.CENTER);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setPadding(dp(12), dp(14), dp(12), dp(14));
        boolean primary = id == ADD || Build.VERSION.SDK_INT < 33;
        GradientDrawable back = new GradientDrawable();
        back.setColor(primary ? BRAND : 0xffdceee8);
        back.setCornerRadius(dp(18));
        b.setBackground(back);
        b.setTextColor(primary ? 0xffffffff : BRAND);
        b.setOnClickListener(this);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(primary ? 26 : 12);
        body.addView(b, p);
    }

    @Override public void onClick(View view) {
        if (view.getId() == PREVIEW) {
            startActivity(new Intent(this, UsageActivity.class));
            return;
        }
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                StatusBarManager status = getSystemService(StatusBarManager.class);
                if (status != null) {
                    status.requestAddTileService(new ComponentName(this, UsageTile.class),
                            "GPT 额度", Icon.createWithResource(this, R.drawable.meter),
                            getMainExecutor(), this);
                    return;
                }
            } catch (RuntimeException unavailable) {
                // The system panel may be customized by the phone manufacturer.
            }
        }
        message(MANUAL);
    }

    // Android 13+ StatusBarManager results: 2 added, 1 already present.
    @Override public void accept(Integer result) {
        if (result == 2) {
            message("已添加。现在下拉控制中心，点「GPT 额度」试试。");
        } else if (result == 1) {
            message("已在控制中心，可点编辑调整位置。");
        } else {
            message(MANUAL);
        }
    }

    private void message(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }
}
