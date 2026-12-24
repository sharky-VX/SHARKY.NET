package com.sharky.net;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

/** Fondo animado: manchas líquidas rojas y burbujas que suben. */
public class BgView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final long start = System.currentTimeMillis();

    public BgView(Context c) { super(c); }

    @Override protected void onDraw(Canvas canvas) {
        float t = (System.currentTimeMillis() - start) / 1000f;
        float w = getWidth(), h = getHeight();
        canvas.drawColor(0xFF07070A);
        for (int i = 0; i < 4; i++) {
            float x = w * (0.5f + 0.42f * (float) Math.sin(t * (0.23 + i * 0.05) + i * 1.7));
            float y = h * (0.5f + 0.42f * (float) Math.cos(t * (0.17 + i * 0.04) + i * 2.3));
            float r = w * (0.55f + 0.08f * (float) Math.sin(t * 0.6 + i));
            paint.setShader(new RadialGradient(x, y, r,
                    i % 2 == 0 ? 0x77FF1E3C : 0x668A0018, 0x00000000, Shader.TileMode.CLAMP));
            canvas.drawCircle(x, y, r, paint);
        }
        paint.setShader(null);
        for (int i = 0; i < 22; i++) {
            float speed = 0.025f + (i % 5) * 0.009f;
            float y = h * (1 - ((t * speed + i * 0.137f) % 1f));
            float x = w * ((i * 0.618f) % 1f) + (float) Math.sin(t + i) * 18;
            paint.setColor(0x30FFFFFF);
            canvas.drawCircle(x, y, 3 + (i % 6) * 2, paint);
        }
        postInvalidateDelayed(33);
    }
}
