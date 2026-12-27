package app.myluxcar.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

/** 按鈕：主要、次要、危險三種。每個畫面最多一顆主要按鈕。 */
public final class CarButton {
    private CarButton() {}

    public static final int PRIMARY = 0, SECONDARY = 1, DANGER = 2;
    public static final int CHIP = 0, PILL = 1;

    public static final class Palette {
        public int surface, control, raised, field, text, textSub, active, onActive, critical;
        public Typeface typeface;

        public static Palette settingsLight() {
            Palette p = new Palette();
            p.surface = Tokens.LIGHT.CENTER_CONTROL; p.control = Tokens.LIGHT.CENTER_CONTROL; p.raised = Tokens.LIGHT.TRACK; p.field = Tokens.LIGHT.CENTER_BG;
            p.text = Tokens.LIGHT.TEXT_PRIMARY; p.textSub = Tokens.LIGHT.TEXT_SECONDARY;
            p.active = Tokens.LIGHT.ACTIVE; p.onActive = Tokens.LIGHT.TEXT_ON_ACTIVE; p.critical = Tokens.LIGHT.STATUS_RED;
            return p;
        }

        public static Palette settingsDark() {
            Palette p = new Palette();
            p.surface = Tokens.DARK.CENTER_CONTROL; p.control = Tokens.DARK.CENTER_CONTROL; p.raised = Tokens.DARK.TRACK; p.field = Tokens.DARK.CENTER_BG;
            p.text = Tokens.DARK.TEXT_PRIMARY; p.textSub = Tokens.DARK.TEXT_SECONDARY;
            p.active = Tokens.DARK.ACTIVE; p.onActive = Tokens.DARK.TEXT_ON_ACTIVE; p.critical = Tokens.DARK.STATUS_RED;
            return p;
        }
    }

    public static TextView make(Context c, String label, int kind, int shape, boolean onSurface, Palette p) {
        TextView b = new TextView(c);
        b.setText(label);
        b.setTextSize(TypedValue.COMPLEX_UNIT_PX, Scale.CONTROL);
        b.setIncludeFontPadding(false);
        if (p.typeface != null) b.setTypeface(p.typeface);
        b.setGravity(Gravity.CENTER);
        b.setSingleLine(true);
        if (shape == PILL) b.setPadding(40, 0, 40, 0);
        style(b, kind, shape, onSurface, p);
        b.setClickable(true);
        Motion.press(b);
        return b;
    }

    public static void style(TextView b, int kind, int shape, boolean onSurface, Palette p) {
        b.setTextColor(kind == PRIMARY ? p.onActive : kind == DANGER ? p.critical : p.text);
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(999f);
        d.setColor(kind == PRIMARY ? p.active : onSurface ? p.raised : p.control);
        b.setBackground(d);
    }

    public static TextView make(Context c, String label, int kind, int shape, boolean onSurface, Palette p, View.OnClickListener l) {
        TextView b = make(c, label, kind, shape, onSurface, p);
        b.setOnClickListener(l);
        return b;
    }
}
