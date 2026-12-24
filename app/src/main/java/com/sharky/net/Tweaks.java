package com.sharky.net;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Todos los cambios al sistema. Ninguno toca archivos ni memoria del juego. */
final class Tweaks {
    static final String FF = "com.dts.freefireth";
    static final String FFMAX = "com.dts.freefiremax";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Runnable revert;

    static void toast(Context c, String s) {
        Toast.makeText(c.getApplicationContext(), s, Toast.LENGTH_LONG).show();
    }

    static void apply(Context c, String cmd, String okMessage) {
        Context app = c.getApplicationContext();
        Sh.run(cmd, (ok, out) -> toast(app, ok ? okMessage : "No se pudo: " + out));
    }

    private static int[] physical() throws Exception {
        Matcher s = Pattern.compile("Physical size: (\\d+)x(\\d+)").matcher(Sh.exec("wm size"));
        Matcher d = Pattern.compile("Physical density: (\\d+)").matcher(Sh.exec("wm density"));
        if (!s.find() || !d.find()) throw new Exception("No pude leer la pantalla");
        return new int[]{Integer.parseInt(s.group(1)), Integer.parseInt(s.group(2)),
                Integer.parseInt(d.group(1))};
    }

    /**
     * width = 0 usa la resolución nativa. dpiFactor multiplica la densidad
     * proporcional. Se revierte solo en 15 s si no se confirma.
     */
    static void screen(Context c, int width, float dpiFactor) {
        Context app = c.getApplicationContext();
        new Thread(() -> {
            try {
                if (!Sh.granted()) throw new Exception("Sin conexión. Activa Shizuku.");
                int[] p = physical();
                int w = width == 0 ? p[0] : Math.min(width, p[0]);
                int h = Math.round(p[1] * (w / (float) p[0]) / 2f) * 2;
                int dpi = Math.round(p[2] * (w / (float) p[0]) * dpiFactor);
                // Nunca menos de 280 dp de ancho, para que los menús sigan usables.
                dpi = Math.max(160, Math.min(dpi, w * 160 / 280));
                Sh.exec("wm size " + w + "x" + h + " && wm density " + dpi);
                final String info = w + "x" + h + " a " + dpi + " DPI";
                MAIN.post(() -> arm(app, info));
            } catch (Exception e) {
                MAIN.post(() -> toast(app, "No se pudo: " + e.getMessage()));
            }
        }).start();
    }

    private static void arm(Context app, String info) {
        if (revert != null) MAIN.removeCallbacks(revert);
        revert = () -> {
            revert = null;
            apply(app, "wm size reset; wm density reset", "Pantalla restaurada");
        };
        MAIN.postDelayed(revert, 15000);
        toast(app, info + ". Toca CONSERVAR en 15 s o se revierte.");
    }

    static void keep(Context c) {
        if (revert == null) { toast(c, "No hay cambios pendientes"); return; }
        MAIN.removeCallbacks(revert);
        revert = null;
        toast(c, "Cambios conservados");
    }

    static void animations(Context c, String scale) {
        apply(c, "settings put global window_animation_scale " + scale
                + " && settings put global transition_animation_scale " + scale
                + " && settings put global animator_duration_scale " + scale,
                "Animaciones del sistema: " + scale + "x");
    }

    /** Guarda el valor original de la tasa de refresco antes de cambiarlo. */
    static void refresh(Context c, float hz) {
        Context app = c.getApplicationContext();
        SharedPreferences sp = app.getSharedPreferences("orig", Context.MODE_PRIVATE);
        Sh.run("settings get system peak_refresh_rate; settings get system min_refresh_rate",
                (ok, out) -> {
            if (!ok) { toast(app, "No se pudo: " + out); return; }
            String[] v = out.split("\n");
            if (v.length >= 2 && !sp.contains("peak")) {
                sp.edit().putString("peak", v[0].trim()).putString("min", v[1].trim()).apply();
            }
            apply(app, "settings put system peak_refresh_rate " + hz
                    + " && settings put system min_refresh_rate " + hz,
                    "Refresco pedido: " + Math.round(hz) + " Hz");
        });
    }

    private static String restoreSetting(String name, String value) {
        if (value == null || value.equals("null") || !value.matches("[0-9.]+"))
            return "settings delete system " + name;
        return "settings put system " + name + " " + value;
    }

    static void restoreAll(Context c) {
        if (revert != null) { MAIN.removeCallbacks(revert); revert = null; }
        SharedPreferences sp = c.getApplicationContext()
                .getSharedPreferences("orig", Context.MODE_PRIVATE);
        String cmd = "wm size reset; wm density reset;"
                + " settings put global window_animation_scale 1;"
                + " settings put global transition_animation_scale 1;"
                + " settings put global animator_duration_scale 1;"
                + " cmd power set-fixed-performance-mode-enabled false;"
                + " cmd notification set_dnd off";
        if (sp.contains("peak")) {
            cmd += "; " + restoreSetting("peak_refresh_rate", sp.getString("peak", null))
                    + "; " + restoreSetting("min_refresh_rate", sp.getString("min", null));
        }
        apply(c, cmd, "Todo restaurado");
    }
}
