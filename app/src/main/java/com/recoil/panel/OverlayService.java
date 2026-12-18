package com.recoil.panel;
import android.app.*;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.*;
import android.widget.*;
import java.util.concurrent.atomic.AtomicInteger;

public class OverlayService extends Service {
    private WindowManager wm;
    private View panel;
    private Button toggleBtn;

    @Override public void onCreate() {
        super.onCreate();
        String chId = "recoil_ch";
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(chId, "Recoil", NotificationManager.IMPORTANCE_LOW);
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(ch);
            Notification n = new Notification.Builder(this, chId)
                    .setContentTitle("Recoil Panel").setContentText("Панель активна")
                    .setSmallIcon(android.R.drawable.ic_menu_compass).build();
            startForeground(1, n);
        }
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setBackgroundColor(Color.parseColor("#AA000000"));
        root.setPadding(12, 8, 12, 8);

        TextView drag = new TextView(this);
        drag.setText(" ⠿ "); drag.setTextColor(Color.WHITE); drag.setTextSize(20);
        root.addView(drag);

        Button minus = new Button(this); minus.setText("-");
        minus.setOnClickListener(v -> RecoilService.dy = Math.max(20, RecoilService.dy - 20));
        root.addView(minus);

        toggleBtn = new Button(this); toggleBtn.setText("OFF");
        toggleBtn.setTextColor(Color.WHITE); toggleBtn.setBackgroundColor(Color.RED);
        toggleBtn.setOnClickListener(v -> toggle());
        root.addView(toggleBtn);

        Button plus = new Button(this); plus.setText("+");
        plus.setOnClickListener(v -> RecoilService.dy += 20);
        root.addView(plus);

        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START; lp.x = 40; lp.y = 500;

        drag.setOnTouchListener(new View.OnTouchListener() {
            int sx, sy; float tx, ty;
            @Override public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN: sx = lp.x; sy = lp.y; tx = e.getRawX(); ty = e.getRawY(); return true;
                    case MotionEvent.ACTION_MOVE:
                        lp.x = sx + (int)(e.getRawX() - tx);
                        lp.y = sy + (int)(e.getRawY() - ty);
                        wm.updateViewLayout(root, lp); return true;
                }
                return false;
            }
        });
        panel = root;
        wm.addView(panel, lp);
    }

    private void toggle() {
        RecoilService.running = !RecoilService.running;
        if (RecoilService.running) { toggleBtn.setText("ON"); toggleBtn.setBackgroundColor(Color.parseColor("#008800")); }
        else { toggleBtn.setText("OFF"); toggleBtn.setBackgroundColor(Color.RED); }
    }

    @Override public void onDestroy() { if (panel != null) wm.removeView(panel); super.onDestroy(); }
    @Override public IBinder onBind(Intent i) { return null; }
}
