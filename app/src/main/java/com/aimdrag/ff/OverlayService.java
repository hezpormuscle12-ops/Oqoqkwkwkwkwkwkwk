package com.aimdrag.ff;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;

public class OverlayService extends Service {

    public static final String ACTION_SHOW = "SHOW";
    public static final String ACTION_HIDE = "HIDE";

    private WindowManager wm;
    private View crosshair;
    private WindowManager.LayoutParams params;
    private boolean added = false;

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String act = intent != null ? intent.getAction() : ACTION_SHOW;

        if (ACTION_SHOW.equals(act)) {
            showCrosshair();
        } else if (ACTION_HIDE.equals(act)) {
            hideCrosshair();
        }
        return START_STICKY;
    }

    private void showCrosshair() {
        if (added) return;

        crosshair = LayoutInflater.from(this).inflate(R.layout.overlay_crosshair, null);
        ImageView img = crosshair.findViewById(R.id.crosshairImg);

        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT);

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 400;
        params.y = 800;

        // Kéo tâm bằng chuột / chạm
        crosshair.setOnTouchListener(new View.OnTouchListener() {
            float dx, dy;
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        dx = e.getRawX() - params.x;
                        dy = e.getRawY() - params.y;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = (int) (e.getRawX() - dx);
                        params.y = (int) (e.getRawY() - dy);
                        wm.updateViewLayout(crosshair, params);
                        return true;
                    case MotionEvent.ACTION_HOVER_MOVE: // chuột OTG
                        params.x = (int) e.getRawX() - img.getWidth() / 2;
                        params.y = (int) e.getRawY() - img.getHeight() / 2;
                        wm.updateViewLayout(crosshair, params);
                        return true;
                }
                return false;
            }
        });

        wm.addView(crosshair, params);
        added = true;
    }

    private void hideCrosshair() {
        if (added && crosshair != null) {
            try { wm.removeView(crosshair); } catch (Exception ignored) {}
            crosshair = null;
            added = false;
        }
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onDestroy() {
        super.onDestroy();
        hideCrosshair();
    }
}
