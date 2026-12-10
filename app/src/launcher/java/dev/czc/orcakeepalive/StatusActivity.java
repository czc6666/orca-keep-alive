package dev.czc.orcakeepalive;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class StatusActivity extends Activity {
    private static final String ORCA_PKG = "dev.orca.app";
    private static final String REPO_URL = "https://github.com/czc6666/orca-keep-alive";

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()
        ));
    }

    private GradientDrawable roundedBg(int color, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        boolean orcaInstalled = false;
        String orcaVersion = "";
        try {
            orcaVersion = getPackageManager().getPackageInfo(ORCA_PKG, 0).versionName;
            orcaInstalled = true;
        } catch (PackageManager.NameNotFoundException ignored) {
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0F172A"));
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(52), dp(22), dp(32));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("Orca KeepAlive");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("v1.1.0 · LSPosed 后台保活模块（有图标版）");
        sub.setTextColor(Color.parseColor("#94A3B8"));
        sub.setTextSize(14);
        sub.setPadding(0, dp(6), 0, dp(20));
        root.addView(sub);

        // Status Card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedBg(Color.parseColor("#1E293B"), 16));
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardLp.bottomMargin = dp(16);
        root.addView(card, cardLp);

        TextView statusTitle = new TextView(this);
        statusTitle.setText(orcaInstalled ? "● 已检测到 Orca (" + orcaVersion + ")" : "● 未检测到 Orca (" + ORCA_PKG + ")");
        statusTitle.setTextColor(orcaInstalled ? Color.parseColor("#34D399") : Color.parseColor("#FBBF24"));
        statusTitle.setTextSize(15);
        statusTitle.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(statusTitle);

        TextView detail = new TextView(this);
        detail.setText(
            "\n启用步骤：\n" +
            "1. 打开 LSPosed 管理器 → 模块 → 启用 Orca KeepAlive\n" +
            "2. 作用域仅勾选 Orca (dev.orca.app)\n" +
            "3. 系统设置将 Orca 设为「完全允许后台行为」并锁后台卡片\n" +
            "4. 强行停止一次 Orca 后重新打开即可生效\n\n" +
            "验证方法：在 LSPosed 日志中搜索 OrcaKeepAlive，看到 Hooked 日志即生效。"
        );
        detail.setTextColor(Color.parseColor("#E2E8F0"));
        detail.setTextSize(13.5f);
        detail.setLineSpacing(dp(4), 1.0f);
        card.addView(detail);

        // Open Orca button
        Button btnOpen = new Button(this);
        btnOpen.setText("打开 Orca");
        btnOpen.setAllCaps(false);
        btnOpen.setTextColor(Color.parseColor("#0F172A"));
        btnOpen.setTypeface(Typeface.DEFAULT_BOLD);
        btnOpen.setTextSize(15);
        btnOpen.setBackground(roundedBg(Color.parseColor("#34D399"), 12));
        btnOpen.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(48)
        );
        btnLp.bottomMargin = dp(12);
        btnOpen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent launch = getPackageManager().getLaunchIntentForPackage(ORCA_PKG);
                if (launch != null) {
                    startActivity(launch);
                } else {
                    Toast.makeText(StatusActivity.this, "未安装 Orca (" + ORCA_PKG + ")", Toast.LENGTH_SHORT).show();
                }
            }
        });
        root.addView(btnOpen, btnLp);

        // Open GitHub button
        Button btnRepo = new Button(this);
        btnRepo.setText("查看 GitHub 开源仓库");
        btnRepo.setAllCaps(false);
        btnRepo.setTextColor(Color.parseColor("#CBD5E1"));
        btnRepo.setTextSize(14);
        btnRepo.setBackground(roundedBg(Color.parseColor("#1E293B"), 12));
        btnRepo.setGravity(Gravity.CENTER);
        btnRepo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(REPO_URL)));
            }
        });
        root.addView(btnRepo, btnLp);

        setContentView(scroll);
    }
}
