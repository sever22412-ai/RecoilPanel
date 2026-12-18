package com.recoil.panel;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;

public class RecoilService extends AccessibilityService {
    public static volatile int dy = 100;
    public static volatile int camX = 1600;
    public static volatile int camY = 420;
    private static RecoilService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean busy = false;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    public static void triggerSwipe() {
        if (instance != null) instance.doSwipe();
    }

    private void doSwipe() {
        if (busy) return;
        busy = true;
        Path p = new Path();
        p.moveTo(camX, camY);
        p.lineTo(camX, camY + dy);
        GestureDescription.StrokeDescription st =
                new GestureDescription.StrokeDescription(p, 0, 550);
        GestureDescription gd = new GestureDescription.Builder().addStroke(st).build();
        boolean ok = dispatchGesture(gd, new GestureResultCallback() {
            @Override public void onCompleted(GestureDescription g) { busy = false; }
            @Override public void onCancelled(GestureDescription g) { busy = false; }
        }, handler);
        if (!ok) busy = false;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}
}
