package app.myluxcar.ui;

import android.content.Context;
import android.text.InputFilter;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** 確認視窗。「取消」在左、動作在右；沒有執行動作就關閉時，呼叫 onAbandon。 */
public final class CarDialog {
    public final LinearLayout box;
    private final Context c;
    private final CarButton.Palette p;
    private Runnable closer = () -> {};

    public Runnable onAbandon;
    private boolean acted;
    public static CarDialog current() { return openDlg == null ? null : openDlg.get(); }

    public CarDialog(Context c, CarButton.Palette p) {
        this.c = c; this.p = p;
        box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(56, 52, 56, 44);

        boolean lt = isLight(p);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(lt ? 0xFFFFFFFF : 0xFF11151C);
        bg.setCornerRadius(Scale.R_CARD);
        bg.setStroke(2, lt ? 0xFFD4DAE2 : 0xFF2A303B);
        box.setBackground(bg);
        box.setClickable(true);
    }

    public static boolean isLightPal(CarButton.Palette p) { return isLight(p); }
    static boolean isLight(CarButton.Palette p) {
        int t = p.text; return ((t >> 16 & 255) * 3 + (t >> 8 & 255) * 6 + (t & 255)) / 10 < 128;
    }

    private View hero;

    public View icon(String name) {
        android.widget.ImageView iv = new android.widget.ImageView(c);
        iv.setImageDrawable(new LineIcon(name, p.text));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(56, 56); lp.bottomMargin = 24;
        box.addView(iv, lp);
        hero = iv;
        return iv;
    }

    public View item(String iconName, String title, String desc) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        android.widget.ImageView iv = new android.widget.ImageView(c);
        iv.setImageDrawable(new LineIcon(iconName, title == null ? p.textSub : p.text));
        LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(40, 40); il.rightMargin = 24; il.topMargin = title == null ? 0 : 2;
        row.addView(iv, il);
        LinearLayout col = new LinearLayout(c); col.setOrientation(LinearLayout.VERTICAL);
        if (title != null) {
            TextView t = text(title, Scale.CONTROL, p.text);

            t.setTypeface(p.typeface != null ? p.typeface : android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, 500, false));
            col.addView(t);
        }
        if (desc != null && !desc.isEmpty()) {
            TextView d = text(desc, Scale.BODY, p.textSub);
            d.setLineSpacing(6, 1f);
            d.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_BALANCED);
            LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(-1, -2); dl.topMargin = title == null ? 4 : 8;
            col.addView(d, dl);
        }
        row.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, -2); rl.bottomMargin = 26;
        box.addView(row, rl);
        return row;
    }

    public void setCloser(Runnable r) { closer = r == null ? () -> {} : () -> { try { r.run(); } catch (IllegalArgumentException | IllegalStateException ignored) {} }; }
    private boolean closing;

    public void dismiss() {
        if (closing) return;
        closing = true;
        if (box.getParent() == null || !box.isAttachedToWindow()) { closer.run(); return; }
        Motion.popOut(box, closer);
    }

    boolean closing() { return closing; }

    private TextView text(String s, int px, int color) {
        TextView t = new TextView(c);
        t.setText(s); t.setTextColor(color);
        t.setTextSize(TypedValue.COMPLEX_UNIT_PX, px);
        t.setIncludeFontPadding(false);
        if (p.typeface != null) t.setTypeface(p.typeface);
        return t;
    }

    public TextView title(String s) {
        TextView t = text(s, Scale.TITLE, p.text);
        t.setPadding(0, 0, 0, 20);
        box.addView(t);
        return t;
    }

    public TextView eyebrow(String s) {
        TextView t = text(s, Scale.BODY, p.textSub);
        t.setPadding(0, 0, 0, 8);
        box.addView(t);
        return t;
    }

    public TextView message(String s, int gapBelow) {
        TextView m = text(s, Scale.BODY, p.textSub);
        m.setLineSpacing(8, 1f);
        m.setPadding(0, 0, 0, gapBelow);
        box.addView(m);
        return m;
    }

    public TextView line(CharSequence s) {
        TextView t = text("", Scale.CONTROL, p.text);
        t.setText(s);
        box.addView(t);
        return t;
    }

    public EditText field(String hint, int max, int inputType) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setHintTextColor((p.textSub & 0xFFFFFF) | 0x8C000000);
        e.setTextColor(p.text);
        e.setTextSize(TypedValue.COMPLEX_UNIT_PX, Scale.CONTROL);
        e.setSingleLine(true);
        if (inputType != 0) e.setInputType(inputType);
        e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(max)});
        e.setPadding(28, 0, 28, 0);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(p.field); bg.setCornerRadius(Scale.R_CHIP);
        e.setBackground(bg);
        LinearLayout.LayoutParams el = new LinearLayout.LayoutParams(-1, 88); el.bottomMargin = 36;
        box.addView(e, el);
        return e;
    }

    public TextView actions(String cancel, String ok, int okKind, Runnable onCancel, Runnable onOk) {
        if (ok == null) return single(cancel, onCancel);
        LinearLayout row = new LinearLayout(c);
        TextView no = CarButton.make(c, cancel, CarButton.SECONDARY, CarButton.CHIP, true, p);
        TextView yes = CarButton.make(c, ok, okKind, CarButton.CHIP, true, p);
        no.setOnClickListener(v -> { dismiss(); if (onCancel != null) onCancel.run(); });
        yes.setOnClickListener(v -> { acted = true; dismiss(); if (onOk != null) onOk.run(); });
        btnText(no); btnText(yes);
        row.addView(no, new LinearLayout.LayoutParams(0, Scale.DIALOG_BUTTON_H, 1f));
        LinearLayout.LayoutParams yl = new LinearLayout.LayoutParams(0, Scale.DIALOG_BUTTON_H, 1f); yl.leftMargin = 18;
        row.addView(yes, yl);
        box.addView(row);
        return yes;
    }

    public TextView single(String label, Runnable onClick) {
        TextView b = CarButton.make(c, label, CarButton.SECONDARY, CarButton.CHIP, true, p);
        b.setOnClickListener(v -> { dismiss(); if (onClick != null) onClick.run(); });
        btnText(b);
        box.addView(b, new LinearLayout.LayoutParams(-1, Scale.DIALOG_BUTTON_H));
        return b;
    }

    public void list(String[] items, java.util.function.IntConsumer pick) {
        ScrollView sc = new ScrollView(c);
        LinearLayout list = new LinearLayout(c); list.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < items.length; i++) {
            final int k = i;
            TextView row = text(items[i], Scale.CONTROL, p.text);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL); row.setPadding(28, 0, 28, 0);
            row.setSingleLine(true); row.setEllipsize(android.text.TextUtils.TruncateAt.END);
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setColor(p.field); bg.setCornerRadius(Scale.R_CHIP);
            row.setBackground(bg);
            row.setOnClickListener(v -> { dismiss(); pick.accept(k); });

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 96); lp.bottomMargin = 12;
            list.addView(row, lp);
        }
        sc.addView(list);

        int rows = Math.min(items.length, 10);
        if (items.length > rows) {
            sc.setVerticalScrollBarEnabled(true); sc.setScrollbarFadingEnabled(false);
            sc.setVerticalFadingEdgeEnabled(true); sc.setFadingEdgeLength(72);
        }
        box.addView(sc, new LinearLayout.LayoutParams(-1, rows * 108 - (items.length > rows ? 54 : 0)));
        TextView no = CarButton.make(c, "取消", CarButton.SECONDARY, CarButton.CHIP, true, p, v -> dismiss());
        btnText(no);
        LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(-1, Scale.DIALOG_BUTTON_H); nl.topMargin = 24;
        box.addView(no, nl);
    }

    public void multiList(String[] items, final String okLabel, final int okKind, final java.util.function.Consumer<int[]> done) {
        final boolean[] sel = new boolean[items.length];
        ScrollView sc = new ScrollView(c);
        LinearLayout list = new LinearLayout(c); list.setOrientation(LinearLayout.VERTICAL);
        final TextView[] yesRef = new TextView[1];
        final Runnable refresh = () -> {
            int n = 0; for (boolean b : sel) if (b) n++;
            TextView y = yesRef[0];
            if (y != null) { y.setText(n == 0 ? okLabel : okLabel + "（" + n + "）"); y.setEnabled(n > 0); y.setAlpha(n > 0 ? 1f : 0.4f); }
        };
        for (int i = 0; i < items.length; i++) {
            final int k = i;
            final TextView row = text(items[i], Scale.CONTROL, p.text);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL); row.setPadding(28, 0, 28, 0);
            row.setSingleLine(true); row.setEllipsize(android.text.TextUtils.TruncateAt.END);
            final android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setCornerRadius(Scale.R_CHIP);
            final Runnable paint = () -> {
                if (sel[k]) { bg.setColor((p.active & 0xFFFFFF) | 0x33000000); bg.setStroke(3, p.active); row.setText("\u2713  " + items[k]); }
                else { bg.setColor(p.field); bg.setStroke(0, 0); row.setText(items[k]); }
            };
            paint.run();
            row.setBackground(bg);
            row.setOnClickListener(v -> { sel[k] = !sel[k]; paint.run(); refresh.run(); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 96); lp.bottomMargin = 12;
            list.addView(row, lp);
        }
        sc.addView(list);
        int rows = Math.min(items.length, 9);
        if (items.length > rows) {
            sc.setVerticalScrollBarEnabled(true); sc.setScrollbarFadingEnabled(false);
            sc.setVerticalFadingEdgeEnabled(true); sc.setFadingEdgeLength(72);
        }
        box.addView(sc, new LinearLayout.LayoutParams(-1, rows * 108 - (items.length > rows ? 54 : 0)));
        LinearLayout row = new LinearLayout(c);
        TextView no = CarButton.make(c, "取消", CarButton.SECONDARY, CarButton.CHIP, true, p);
        TextView yes = CarButton.make(c, okLabel, okKind, CarButton.CHIP, true, p);
        yesRef[0] = yes;
        no.setOnClickListener(v -> dismiss());
        yes.setOnClickListener(v -> {
            int n = 0; for (boolean b : sel) if (b) n++;
            if (n == 0) return;
            int[] out = new int[n]; int j = 0;
            for (int i = 0; i < sel.length; i++) if (sel[i]) out[j++] = i;
            dismiss(); done.accept(out);
        });
        btnText(no); btnText(yes);
        row.addView(no, new LinearLayout.LayoutParams(0, Scale.DIALOG_BUTTON_H, 1f));
        LinearLayout.LayoutParams yl = new LinearLayout.LayoutParams(0, Scale.DIALOG_BUTTON_H, 1f); yl.leftMargin = 18;
        row.addView(yes, yl);
        LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, Scale.DIALOG_BUTTON_H); rl.topMargin = 24;
        box.addView(row, rl);
        refresh.run();
    }

    public static void btnText(TextView b) { if (b != null) b.setTextSize(TypedValue.COMPLEX_UNIT_PX, Scale.DIALOG_BUTTON_TEXT); }

    private static java.lang.ref.WeakReference<android.app.Dialog> open;
    private static java.lang.ref.WeakReference<CarDialog> openDlg;
    private static long openAt;

    public android.app.Dialog showAsDialog(int width) { return showAsDialog(width, null); }

    public android.app.Dialog showAsDialog(int width, View anchor) {
        if (c instanceof android.app.Activity && (((android.app.Activity) c).isFinishing() || ((android.app.Activity) c).isDestroyed())) return null;
        android.app.Dialog prev = open == null ? null : open.get();
        CarDialog prevD = openDlg == null ? null : openDlg.get();
        long now = android.os.SystemClock.uptimeMillis();
        if (prev != null && prev.isShowing() && prevD != null && prevD.closing) { prev.dismiss(); prev = null; }
        else if ((prev != null && prev.isShowing()) || now - openAt < 600) return prev;
        openAt = now;
        android.app.Dialog d = new android.app.Dialog(c);
        d.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        d.setContentView(box);
        android.view.Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));

            if (width >= 700 && width <= 900) width = Scale.DIALOG_W;
            w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setGravity(android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL);
            { android.view.WindowManager.LayoutParams a = w.getAttributes(); a.y = Scale.DIALOG_TOP; w.setAttributes(a); }
            final android.view.Window ww = w;
            box.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                try {
                    int sh = v.getResources().getDisplayMetrics().heightPixels, h = b - t;
                    int y = Math.max(64, Math.min(Scale.DIALOG_TOP, sh - 150 - h));
                    android.view.WindowManager.LayoutParams a = ww.getAttributes();
                    if (a.y != y) { a.y = y; ww.setAttributes(a); }
                } catch (Throwable ignored) {}
            });
            w.setWindowAnimations(android.R.style.Animation_Toast);
            w.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setDimAmount(isLight(p) ? 0.4f : 0.7f);
            if (anchor != null && anchor.getWindowToken() != null) {
                android.view.WindowManager.LayoutParams lp = w.getAttributes();
                lp.type = android.view.WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG;
                lp.token = anchor.getWindowToken();
                w.setAttributes(lp);
            }
        }
        setCloser(d::dismiss);
        d.setOnDismissListener(x -> {
            if (open != null && open.get() == d) open = null;
            Runnable ab = acted ? null : onAbandon; onAbandon = null;
            if (ab != null) try { ab.run(); } catch (Throwable ignored) {}
        });
        open = new java.lang.ref.WeakReference<>(d);
        openDlg = new java.lang.ref.WeakReference<>(this);
        try { d.show(); } catch (Throwable t) { android.util.Log.w("CarDialog", "show: " + t); open = null; return null; }
        enter();

        return d;
    }

    public void enter() {
        Motion.popIn(box);
        if (hero != null) {
            hero.setAlpha(0f); hero.setTranslationY(12f);
            hero.animate().alpha(1f).translationY(0f).setStartDelay(80).setDuration(Motion.OPEN).setInterpolator(Motion.OUT).start();
        }
    }

    public void add(View v, LinearLayout.LayoutParams lp) { box.addView(v, lp); }
}
