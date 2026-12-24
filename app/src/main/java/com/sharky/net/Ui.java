package com.sharky.net;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Estilo "vidrio líquido" rojo y negro. */
final class Ui {
    static final int RED = 0xFFFF1E3C;

    static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable glass(Context c, int radius, boolean strong) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                strong ? new int[]{0xCCFF1E3C, 0x99A0001C, 0xCC55000F}
                       : new int[]{0x38FFFFFF, 0x14FF1E3C, 0x22FFFFFF});
        g.setCornerRadius(dp(c, radius));
        g.setStroke(dp(c, 1), 0x66FFFFFF);
        return g;
    }

    static TextView text(Context c, String s, int sp, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setPadding(0, dp(c, 4), 0, dp(c, 4));
        return t;
    }

    static TextView button(Context c, String s, boolean strong, View.OnClickListener l) {
        TextView t = text(c, s, 14, Color.WHITE);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 14), dp(c, 13), dp(c, 14), dp(c, 13));
        t.setBackground(new RippleDrawable(ColorStateList.valueOf(0x55FFFFFF),
                glass(c, 18, strong), null));
        t.setOnClickListener(l);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(c, 8);
        t.setLayoutParams(p);
        return t;
    }

    static LinearLayout card(Context c, String title) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(c, 16), dp(c, 12), dp(c, 16), dp(c, 16));
        l.setBackground(glass(c, 24, false));
        TextView t = text(c, title, 16, RED);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        l.addView(t);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(c, 12);
        l.setLayoutParams(p);
        return l;
    }
}
