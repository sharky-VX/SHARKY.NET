package com.sharky.net;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private static final String SHIZUKU = "moe.shizuku.privileged.api";
    private LinearLayout panel;
    private TextView status;
    private int tab = -1;

    private final Shizuku.OnRequestPermissionResultListener permission = (code, result) -> update();

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(this, 18);
        col.setPadding(pad, pad, pad, pad);

        TextView title = Ui.text(this, "SHARKY.NET", 28, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(title);
        status = Ui.text(this, "", 14, 0xFFFFFFFF);
        col.addView(status);

        col.addView(Ui.button(this, "ACTIVAR MENÚ FLOTANTE", true, v -> startMenu()));
        col.addView(Ui.button(this, "CERRAR MENÚ FLOTANTE", false, v ->
                stopService(new Intent(this, FloatService.class))));
        col.addView(Ui.button(this, "ABRIR FREE FIRE", false, v -> open(Tweaks.FF)));
        col.addView(Ui.button(this, "ABRIR FREE FIRE MAX", false, v -> open(Tweaks.FFMAX)));

        col.addView(Ui.button(this, "CONECTAR (depuración inalámbrica)", false, v -> show(-1)));
        for (int i = 0; i < Panels.TABS.length; i++) {
            int n = i;
            col.addView(Ui.button(this, Panels.TABS[i], false, v -> show(n)));
        }
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        col.addView(panel);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(col);
        FrameLayout root = new FrameLayout(this);
        root.addView(new BgView(this));
        root.addView(scroll);
        setContentView(root);

        Shizuku.addRequestPermissionResultListener(permission);
        show(-1);
    }

    @Override protected void onResume() { super.onResume(); update(); }

    @Override protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permission);
        super.onDestroy();
    }

    private void update() {
        status.setText(Sh.granted() ? "● Conectado" : Sh.running()
                ? "● Shizuku activo, falta dar permiso" : "● Sin conexión");
        status.setTextColor(Sh.granted() ? 0xFF3CFF8A : 0xFFFF6677);
    }

    private void show(int n) {
        tab = n;
        if (tab >= 0) { Panels.fill(this, panel, tab); return; }
        panel.removeAllViews();
        LinearLayout k = Ui.card(this, "Conectar sin PC ni root");
        k.addView(Ui.text(this,
                "1. Instala Shizuku.\n"
              + "2. Ajustes > Acerca del teléfono > toca 7 veces \"Número de compilación\".\n"
              + "3. Conéctate a una red wifi.\n"
              + "4. En Opciones de desarrollador activa \"Depuración inalámbrica\".\n"
              + "5. En Shizuku toca Emparejar y escribe el código en la notificación.\n"
              + "6. En Shizuku toca Iniciar.\n"
              + "7. Vuelve aquí y toca DAR PERMISO.\n\n"
              + "Tras reiniciar el teléfono hay que tocar Iniciar otra vez.", 13, 0xFFEEEEEE));
        k.addView(Ui.button(this, "INSTALAR / ABRIR SHIZUKU", false, v -> {
            Intent i = getPackageManager().getLaunchIntentForPackage(SHIZUKU);
            if (i == null) i = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + SHIZUKU));
            safeStart(i);
        }));
        k.addView(Ui.button(this, "OPCIONES DE DESARROLLADOR", false, v ->
                safeStart(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))));
        k.addView(Ui.button(this, "DAR PERMISO", true, v -> {
            if (!Sh.running()) Tweaks.toast(this, "Primero inicia Shizuku");
            else if (Sh.granted()) Tweaks.toast(this, "Ya está conectado");
            else Shizuku.requestPermission(1);
            update();
        }));
        panel.addView(k);
    }

    private void safeStart(Intent i) {
        try { startActivity(i); }
        catch (Exception e) { Tweaks.toast(this, "No se pudo abrir"); }
    }

    private void open(String pkg) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) Tweaks.toast(this, "El juego no está instalado");
        else safeStart(i);
    }

    private void startMenu() {
        if (!Settings.canDrawOverlays(this)) {
            Tweaks.toast(this, "Permite \"Mostrar sobre otras apps\" y vuelve a tocar el botón");
            safeStart(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
            return;
        }
        startForegroundService(new Intent(this, FloatService.class));
        Tweaks.toast(this, "Menú flotante activado");
    }
}
