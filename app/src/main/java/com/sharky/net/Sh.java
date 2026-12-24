package com.sharky.net;

import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rikka.shizuku.Shizuku;

/** Ejecuta comandos con permisos ADB mediante Shizuku. */
final class Sh {
    interface Done { void result(boolean ok, String output); }

    private static final ExecutorService POOL = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    static boolean running() {
        try { return Shizuku.pingBinder(); } catch (Throwable e) { return false; }
    }

    static boolean granted() {
        try {
            return running() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable e) { return false; }
    }

    /** Bloqueante: llamar solo fuera del hilo principal. */
    static String exec(String command) throws Exception {
        Method m = Shizuku.class.getDeclaredMethod("newProcess",
                String[].class, String[].class, String.class);
        m.setAccessible(true);
        Process p = (Process) m.invoke(null,
                new String[]{"sh", "-c", "{ " + command + " ; } 2>&1"}, null, null);
        StringBuilder out = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = r.readLine()) != null) out.append(line).append('\n');
        }
        int code = p.waitFor();
        p.destroy();
        if (code != 0) throw new Exception(out.length() > 0 ? out.toString().trim() : "código " + code);
        return out.toString().trim();
    }

    static void run(String command, Done done) {
        POOL.execute(() -> {
            boolean ok = false;
            String out;
            try {
                if (!granted()) throw new Exception("Sin conexión. Activa Shizuku en la pestaña Conectar.");
                out = exec(command);
                ok = true;
            } catch (Exception e) {
                out = String.valueOf(e.getMessage());
            }
            final boolean fOk = ok;
            final String fOut = out;
            MAIN.post(() -> done.result(fOk, fOut));
        });
    }
}
