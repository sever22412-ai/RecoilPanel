package com.recoil.panel;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(40, 80, 40, 40);
        ll.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView tv = new TextView(this);
        tv.setText("1) Включи спец. возможности (Recoil Panel)\n2) Запусти панель\n3) Разреши поверх окон");
        tv.setTextSize(16);
        tv.setPadding(0, 0, 0, 40);
        ll.addView(tv);
        Button b1 = new Button(this);
        b1.setText("1. Спец. возможности");
        b1.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        ll.addView(b1);
        Button b2 = new Button(this);
        b2.setText("2. Запустить плавающую панель");
        b2.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            } else {
                startForegroundService(new Intent(this, OverlayService.class));
            }
        });
        ll.addView(b2);
        setContentView(ll);
    }
}
