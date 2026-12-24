package com.sharky.net;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.display.DisplayManager;
import android.os.BatteryManager;
import android.view.Display;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Secciones compartidas por la app y el menú flotante. */
final class Panels {
    static final String[] TABS = {"SENSI", "PANTALLA", "RENDIMIENTO"};

    static void fill(Context c, LinearLayout box, int tab) {
        box.removeAllViews();
        if (tab == 0) sensi(c, box);
        else if (tab == 1) screen(c, box);
        else performance(c, box);
        box.addView(Ui.button(c, "RESTAURAR TODO", true, v -> Tweaks.restoreAll(c)));
    }

    private static void sensi(Context c, LinearLayout box) {
        LinearLayout k = Ui.card(c, "Sensibilidad (DPI)");
        k.addView(Ui.text(c, "Cambia la densidad de pantalla. La diferencia en Free Fire "
                + "depende del equipo: pruébala en el campo de entrenamiento.", 12, 0xFFCCCCCC));
        String[] names = {"NORMAL", "ALTA (+20%)", "EXAGERADA (+40%)", "EXTREMA (+60%)"};
        float[] factors = {1f, 1.2f, 1.4f, 1.6f};
        for (int i = 0; i < names.length; i++) {
            float f = factors[i];
            k.addView(Ui.button(c, names[i], false, v -> Tweaks.screen(c, 0, f)));
        }
        k.addView(Ui.button(c, "CONSERVAR CAMBIOS", true, v -> Tweaks.keep(c)));
        box.addView(k);
    }

    private static void screen(Context c, LinearLayout box) {
        LinearLayout k = Ui.card(c, "Resolución");
        k.addView(Ui.text(c, "Menos píxeles = menos trabajo para la GPU.", 12, 0xFFCCCCCC));
        String[] names = {"NATIVA", "900p", "810p", "720p (más fluido)"};
        int[] widths = {0, 900, 810, 720};
        for (int i = 0; i < names.length; i++) {
            int w = widths[i];
            k.addView(Ui.button(c, names[i], false, v -> Tweaks.screen(c, w, 1f)));
        }
        k.addView(Ui.button(c, "720p + SENSI EXAGERADA", false, v -> Tweaks.screen(c, 720, 1.4f)));
        k.addView(Ui.button(c, "CONSERVAR CAMBIOS", true, v -> Tweaks.keep(c)));
        box.addView(k);

        DisplayManager dm = c.getSystemService(DisplayManager.class);
        float max = 60;
        for (Display.Mode m : dm.getDisplay(Display.DEFAULT_DISPLAY).getSupportedModes())
            max = Math.max(max, m.getRefreshRate());
        LinearLayout r = Ui.card(c, "Tasa de refresco (máx. detectada: " + Math.round(max) + " Hz)");
        final float top = max;
        r.addView(Ui.button(c, "FORZAR " + Math.round(max) + " Hz", false, v -> Tweaks.refresh(c, top)));
        r.addView(Ui.button(c, "FIJAR 60 Hz (ahorra batería)", false, v -> Tweaks.refresh(c, 60)));
        box.addView(r);
    }

    private static void performance(Context c, LinearLayout box) {
        LinearLayout s = Ui.card(c, "Estado del teléfono");
        TextView info = Ui.text(c, "", 13, 0xFFFFFFFF);
        Runnable update = () -> {
            ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo();
            c.getSystemService(ActivityManager.class).getMemoryInfo(m);
            Intent b = c.getApplicationContext().registerReceiver(null,
                    new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            int temp = b == null ? 0 : b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            info.setText("RAM libre: " + (m.availMem >> 20) + " de " + (m.totalMem >> 20)
                    + " MB\nBatería: " + (temp / 10f) + " °C");
        };
        update.run();
        s.addView(info);
        s.addView(Ui.button(c, "ACTUALIZAR", false, v -> update.run()));
        box.addView(s);

        LinearLayout k = Ui.card(c, "Optimización");
        k.addView(Ui.button(c, "LIBERAR RAM (cierra procesos en 2.º plano)", false, v ->
                Tweaks.apply(c, "am kill-all", "Procesos en segundo plano cerrados")));
        k.addView(Ui.button(c, "LIMPIAR CACHÉ DE APPS", false, v ->
                Tweaks.apply(c, "pm trim-caches 999G", "Caché limpiada")));
        k.addView(Ui.button(c, "OPTIMIZAR FREE FIRE (tarda unos minutos)", false, v -> compile(c, Tweaks.FF)));
        k.addView(Ui.button(c, "OPTIMIZAR FREE FIRE MAX", false, v -> compile(c, Tweaks.FFMAX)));
        k.addView(Ui.button(c, "MODO RENDIMIENTO SOSTENIDO", false, v ->
                Tweaks.apply(c, "cmd power set-fixed-performance-mode-enabled true",
                        "Activado (algunos equipos no lo soportan)")));
        k.addView(Ui.button(c, "NO MOLESTAR AL JUGAR", false, v ->
                Tweaks.apply(c, "cmd notification set_dnd priority", "No molestar activado")));
        k.addView(Ui.button(c, "ANIMACIONES RÁPIDAS (0.5x)", false, v -> Tweaks.animations(c, "0.5")));
        k.addView(Ui.button(c, "SIN ANIMACIONES", false, v -> Tweaks.animations(c, "0")));
        box.addView(k);
    }

    private static void compile(Context c, String pkg) {
        Tweaks.toast(c, "Optimizando, espera el aviso final...");
        Tweaks.apply(c, "cmd package compile -m speed -f " + pkg, "Optimización terminada");
    }
}
