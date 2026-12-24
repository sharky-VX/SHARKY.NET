package com.sharky.net;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class FloatService extends Service {
    private WindowManager wm;
    private View bubble, menu;
    private WindowManager.LayoutParams bubbleParams;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("menu", "Menú flotante",
                NotificationManager.IMPORTANCE_LOW));
        startForeground(1, new Notification.Builder(this, "menu")
                .setSmallIcon(R.drawable.ic_fin)
                .setContentTitle("SHARKY.NET")
                .setContentText("Menú flotante activo")
                .build());
        wm = getSystemService(WindowManager.class);
        showBubble();
    }

    private WindowManager.LayoutParams params(int w, int h) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, h,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START;
        return p;
    }

    private void showBubble() {
        ImageView b = new ImageView(this);
        b.setImageResource(R.drawable.ic_logo);
        int size = Ui.dp(this, 52);
        bubbleParams = params(size, size);
        bubbleParams.y = Ui.dp(this, 120);
        b.setAlpha(0.9f);
        int slop = ViewConfiguration.get(this).getScaledTouchSlop();
        b.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY;
            int startX, startY;
            boolean moved;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    downX = e.getRawX(); downY = e.getRawY();
                    startX = bubbleParams.x; startY = bubbleParams.y;
                    moved = false;
                } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
                    if (Math.hypot(dx, dy) > slop) moved = true;
                    if (moved) {
                        bubbleParams.x = startX + (int) dx;
                        bubbleParams.y = startY + (int) dy;
                        wm.updateViewLayout(v, bubbleParams);
                    }
                } else if (e.getAction() == MotionEvent.ACTION_UP && !moved) {
                    toggleMenu();
                }
                return true;
            }
        });
        bubble = b;
        wm.addView(bubble, bubbleParams);
    }

    private void toggleMenu() {
        if (menu != null) { wm.removeView(menu); menu = null; return; }
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xEE2A0008, 0xEE08080C, 0xEE1C0006});
        bg.setCornerRadius(Ui.dp(this, 24));
        bg.setStroke(Ui.dp(this, 1), 0x88FF1E3C);
        root.setBackground(bg);
        int pad = Ui.dp(this, 12);
        root.setPadding(pad, pad, pad, pad);

        TextView title = Ui.text(this, "SHARKY.NET          ✕", 17, Color.WHITE);
        title.setOnClickListener(v -> toggleMenu());
        root.addView(title);

        LinearLayout tabs = new LinearLayout(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        String[] shortNames = {"SENSI", "PANTALLA", "FPS"};
        for (int i = 0; i < shortNames.length; i++) {
            int n = i;
            TextView t = Ui.button(this, shortNames[i], false, v -> Panels.fill(this, content, n));
            t.setTextSize(11);
            tabs.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(tabs);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        Panels.fill(this, content, 0);

        android.util.DisplayMetrics d = getResources().getDisplayMetrics();
        WindowManager.LayoutParams p = params(
                Math.min(Ui.dp(this, 300), d.widthPixels),
                Math.min(Ui.dp(this, 420), (int) (d.heightPixels * 0.9f)));
        p.gravity = Gravity.CENTER;
        menu = root;
        wm.addView(menu, p);
    }

    @Override public void onDestroy() {
        if (menu != null) wm.removeView(menu);
        if (bubble != null) wm.removeView(bubble);
        menu = null;
        bubble = null;
        super.onDestroy();
    }
}
