package com.linlin.pet;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.parseColor("#06131F"));
        root.setPadding(dp(26), dp(26), dp(26), dp(26));

        TextView title = new TextView(this);
        title.setText("小鲸鱼");
        title.setTextColor(Color.parseColor("#CDEFFF"));
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView desc = new TextView(this);
        desc.setText("\n第一步：点下面的「开启小鲸鱼」\n"
                + "第二步：允许「显示在其他应用上层」\n"
                + "第三步：回到桌面，它就飘在那儿了\n\n"
                + "· 按住可以拖到任何位置\n"
                + "· 点一下它会说话\n"
                + "· 任务栏通知里也能关掉它");
        desc.setTextColor(Color.parseColor("#9FC8DA"));
        desc.setTextSize(15);
        desc.setGravity(Gravity.CENTER);
        desc.setLineSpacing(dp(4), 1f);
        root.addView(desc);

        Button start = new Button(this);
        start.setText("开启小鲸鱼");
        start.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startPet();
            }
        });
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        lp1.topMargin = dp(22);
        root.addView(start, lp1);

        Button stop = new Button(this);
        stop.setText("关闭");
        stop.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                stopService(new Intent(MainActivity.this, PetService.class));
                Toast.makeText(MainActivity.this, "已经收起来啦", Toast.LENGTH_SHORT).show();
            }
        });
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        lp2.topMargin = dp(10);
        root.addView(stop, lp2);

        setContentView(root);
    }

    private void startPet() {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "请打开「显示在其他应用上层」的开关", Toast.LENGTH_LONG).show();
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(i);
            return;
        }
        Intent si = new Intent(this, PetService.class);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(si);
        else startService(si);
        Toast.makeText(this, "小鲸鱼出来啦", Toast.LENGTH_SHORT).show();
        finish();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
