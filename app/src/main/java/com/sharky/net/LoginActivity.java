package com.sharky.net;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class LoginActivity extends Activity {
    private static final String USER = "SHARKY";
    private static final String PASS = "SHARKNEXV2";

    private EditText field(String hint, int type) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setHintTextColor(0x88FFFFFF);
        e.setTextColor(Color.WHITE);
        e.setSingleLine();
        e.setInputType(type);
        e.setBackground(Ui.glass(this, 16, false));
        int p = Ui.dp(this, 14);
        e.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = Ui.dp(this, 12);
        e.setLayoutParams(lp);
        return e;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        int pad = Ui.dp(this, 28);
        col.setPadding(pad, pad, pad, pad);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_logo);
        col.addView(logo, new LinearLayout.LayoutParams(Ui.dp(this, 140), Ui.dp(this, 140)));
        TextView title = Ui.text(this, "SHARKY.NET", 32, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        col.addView(title);

        EditText user = field("Usuario", InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        EditText pass = field("Contraseña", InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        col.addView(user);
        col.addView(pass);
        col.addView(Ui.button(this, "ENTRAR", true, v -> {
            if (USER.equals(user.getText().toString().trim())
                    && PASS.equals(pass.getText().toString())) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Tweaks.toast(this, "Usuario o contraseña incorrectos");
            }
        }));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(col);
        FrameLayout root = new FrameLayout(this);
        root.addView(new BgView(this));
        root.addView(scroll);
        setContentView(root);
    }
}
