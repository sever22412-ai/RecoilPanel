package com.recoil.panel;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.view.accessibility.AccessibilityEvent;

public class RecoilService extends AccessibilityService {
    public static volatile boolean running = false;
    public static volatile int dy = 120;
    private static RecoilService instance;

    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        new Thread(() -> {
            while (true) {
                if (running && instance != null) {
                    Path p = new Path();
                    p.moveTo(650, 1000);
                    p.lineTo(650, 1000 + dy);
                    GestureDescription.StrokeDescription st = new GestureDescription.StrokeDescription(p, 0, 150);
                    GestureDescription gd = new GestureDescription.Builder().addStroke(st).build();
                    try { instance.dispatchGesture(gd, null, null); } catch (Exception ignored) {}
                    try { Thread.sleep(40); } catch (InterruptedException e) { break; }
                } else {
                    try { Thread.sleep(50); } catch (InterruptedException e) { break; }
                }
            }
        }).start();
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}
}
