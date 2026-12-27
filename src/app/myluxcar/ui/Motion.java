package app.myluxcar.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.StateListAnimator;
import android.animation.ValueAnimator;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.view.HapticFeedbackConstants;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;

/** 動效：按壓、進場、離場、交叉淡入。reduced 為 true 時只保留必要的變化。 */
public final class Motion {
    public static volatile boolean reduced = false;
    private Motion() {}

    public static final int FAST = Tokens.DURATION_FAST, BASE = Tokens.DURATION_BASE, EXIT = Tokens.DURATION_EXIT, SLOW = Tokens.DURATION_SLOW;

    public static final float BLUR = 0f;

    public static final Interpolator OUT = new PathInterpolator(0.22f, 1f, 0.36f, 1f);

    public static final Interpolator IN = new PathInterpolator(0.4f, 0f, 1f, 1f);

    public static final Interpolator SPRING = new PathInterpolator(0.22f, 1f, 0.36f, 1f);

    public static final int PRESS = Tokens.DURATION_PRESS, RELEASE = Tokens.DURATION_RELEASE, OPEN = Tokens.DURATION_OPEN, CLOSE = Tokens.DURATION_CLOSE;
    public static final float PRESS_SCALE = 0.97f;

    public static final int POP = OPEN, POP_OUT = CLOSE;

    private static final int TAG_BLUR = 0x7f0f0f61;

    public static void blur(final View v, float from, final float to, int duration, Interpolator curve) {
        if (v == null || Build.VERSION.SDK_INT < 31 || (from <= 0.5f && to <= 0.5f)) return;
        try {
            Object old = v.getTag(TAG_BLUR);
            if (old instanceof ValueAnimator) ((ValueAnimator) old).cancel();
            ValueAnimator a = ValueAnimator.ofFloat(from, to);
            a.setDuration(duration);
            a.setInterpolator(curve);
            a.addUpdateListener(x -> setBlur(v, (Float) x.getAnimatedValue()));
            a.addListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator animation) {
                    if (v.getTag(TAG_BLUR) == animation) { v.setTag(TAG_BLUR, null); if (to <= 0.5f) setBlur(v, 0f); }
                }
            });
            v.setTag(TAG_BLUR, a);
            setBlur(v, from);
            a.start();
        } catch (Throwable ignored) {
            setBlur(v, 0f);
        }
    }

    private static void setBlur(View v, float r) {
        try {
            v.setRenderEffect(r <= 0.5f ? null : RenderEffect.createBlurEffect(r, r, Shader.TileMode.DECAL));
        } catch (Throwable ignored) {}
    }

    public static void popIn(View v) {
        if (v == null) return;
        v.animate().cancel();
        if (reduced) { v.setAlpha(1f); v.setScaleX(1f); v.setScaleY(1f); return; }
        v.setAlpha(0f); v.setScaleX(1f); v.setScaleY(1f); v.setTranslationY(v.getTranslationY() + 12f);
        v.animate().alpha(1f).translationYBy(-12f).setDuration(POP).setInterpolator(OUT).setListener(null).start();
    }

    public static void popInPlace(View v) {
        if (v == null) return;
        v.animate().cancel();
        if (reduced) { v.setAlpha(1f); v.setScaleX(1f); v.setScaleY(1f); return; }
        v.setAlpha(0f); v.setScaleX(1f); v.setScaleY(1f);
        v.animate().alpha(1f).setDuration(POP).setInterpolator(OUT).setListener(null).start();
    }

    public static void riseIn(View v) {
        if (v == null) return;
        v.animate().cancel();
        if (reduced) { v.setAlpha(1f); v.setScaleX(1f); v.setScaleY(1f); v.setTranslationY(0f); return; }
        v.setAlpha(0f); v.setScaleX(1f); v.setScaleY(1f); v.setTranslationY(16f);
        v.animate().alpha(1f).translationY(0f).setDuration(POP).setInterpolator(OUT).setListener(null).start();
    }

    public static void panelOut(final View v, final View also, final Runnable end) {
        if (v == null) { if (end != null) end.run(); return; }
        v.animate().cancel();
        if (reduced) {
            if (also != null) { also.animate().cancel(); also.setAlpha(0f); }
            v.setAlpha(0f);
            if (end != null) end.run();
            return;
        }
        if (also != null) { also.animate().cancel(); also.animate().alpha(0f).setDuration(POP_OUT).setInterpolator(IN).start(); }
        v.animate().alpha(0f).translationY(v.getTranslationY() + 16f).setDuration(POP_OUT).setInterpolator(IN).withEndAction(() -> { if (end != null) end.run(); }).start();
    }

    public static void panelIn(View v, View also) {
        riseIn(v);
        if (also != null) {
            also.animate().cancel();
            if (reduced) { also.setAlpha(1f); return; }
            also.setAlpha(0f); also.animate().alpha(1f).setDuration(POP).setInterpolator(OUT).start();
        }
    }

    public static void popOut(final View v, final Runnable end) {
        if (v == null) { if (end != null) end.run(); return; }
        v.animate().cancel();
        if (reduced) { v.setAlpha(0f); v.setScaleX(1f); v.setScaleY(1f); setBlur(v, 0f); if (end != null) end.run(); return; }
        final float ty = v.getTranslationY();
        v.animate().alpha(0f).translationY(ty + 8f).setDuration(POP_OUT).setInterpolator(IN).withEndAction(() -> {
            v.setScaleX(1f); v.setScaleY(1f); v.setTranslationY(ty); setBlur(v, 0f);
            if (end != null) end.run();
        }).start();
    }

    public static void slideIn(View v, float dx, float dy) {
        if (v == null) return;
        v.animate().cancel();
        if (reduced) { v.setAlpha(1f); v.setTranslationX(0f); v.setTranslationY(0f); setBlur(v, 0f); return; }
        v.setAlpha(0f); v.setTranslationX(dx); v.setTranslationY(dy);
        v.animate().alpha(1f).translationX(0f).translationY(0f).setDuration(BASE).setInterpolator(OUT).setListener(null).start();
        blur(v, BLUR, 0f, BASE, OUT);
    }

    public static void slideOut(final View v, float dx, float dy, final Runnable then) {
        if (v == null) { if (then != null) then.run(); return; }
        v.animate().cancel();
        if (reduced) { v.setTranslationX(0f); v.setTranslationY(0f); setBlur(v, 0f); if (then != null) then.run(); return; }
        blur(v, 0f, BLUR, EXIT, IN);
        v.animate().alpha(0f).translationX(dx).translationY(dy).setDuration(EXIT).setInterpolator(IN).withEndAction(() -> {
            v.setTranslationX(0f); v.setTranslationY(0f); setBlur(v, 0f);
            if (then != null) then.run();
        }).start();
    }

    public static void dropIn(View v, float fromDy) {
        if (v == null) return;
        v.animate().cancel();
        if (reduced) { v.setAlpha(1f); v.setTranslationY(0f); setBlur(v, 0f); return; }
        v.setAlpha(0.4f); v.setTranslationY(fromDy);
        v.animate().alpha(1f).translationY(0f).setDuration(OPEN).setInterpolator(OUT).setListener(null).start();
        blur(v, BLUR, 0f, OPEN, OUT);
    }

    public static void liftOut(final View v, float toDy, final Runnable end) {
        if (v == null) { if (end != null) end.run(); return; }
        v.animate().cancel();
        if (reduced) { v.setAlpha(0f); setBlur(v, 0f); if (end != null) end.run(); return; }
        blur(v, 0f, BLUR, BASE, IN);
        v.animate().alpha(0f).translationY(toDy).setDuration(BASE).setInterpolator(IN).withEndAction(() -> {
            setBlur(v, 0f);
            if (end != null) end.run();
        }).start();
    }

    public static void press(View v) {
        if (v == null || reduced || v.getStateListAnimator() != null) return;
        StateListAnimator s = new StateListAnimator();
        AnimatorSet down = new AnimatorSet();
        down.playTogether(ObjectAnimator.ofFloat(null, "scaleX", PRESS_SCALE), ObjectAnimator.ofFloat(null, "scaleY", PRESS_SCALE));
        down.setDuration(PRESS);
        down.setInterpolator(OUT);
        AnimatorSet up = new AnimatorSet();
        up.playTogether(ObjectAnimator.ofFloat(null, "scaleX", 1f), ObjectAnimator.ofFloat(null, "scaleY", 1f));
        up.setDuration(RELEASE);
        up.setInterpolator(OUT);
        s.addState(new int[]{android.R.attr.state_pressed}, down);
        s.addState(new int[]{}, up);
        v.setStateListAnimator(s);
    }

    public static void pressDown(View v) {
        if (reduced) return;
        v.animate().cancel();
        v.animate().scaleX(PRESS_SCALE).scaleY(PRESS_SCALE).setDuration(PRESS).setInterpolator(OUT).setListener(null).start();
    }

    public static void pressUp(View v) {
        if (reduced) { v.setScaleX(1f); v.setScaleY(1f); return; }
        v.animate().cancel();
        v.animate().scaleX(1f).scaleY(1f).setDuration(RELEASE).setInterpolator(OUT).setListener(null).start();
    }

    public static void tap(View v) {
        if (v == null) return;
        try { v.playSoundEffect(SoundEffectConstants.CLICK); } catch (Throwable ignored) {}
        try { v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); } catch (Throwable ignored) {}
    }

    public static void selectSwap(final android.widget.TextView from, final android.widget.TextView to, int selBg, final int selFg, final int fg, float r) {
        if (reduced) {
            try {
                android.graphics.drawable.GradientDrawable nb = new android.graphics.drawable.GradientDrawable();
                nb.setColor(selBg); nb.setCornerRadius(r); to.setBackground(nb); to.setTextColor(selFg);
                if (from != null) { from.setBackground(null); from.setTextColor(fg); }
            } catch (Throwable ignored) {}
            return;
        }
        try {
            final android.graphics.drawable.GradientDrawable nb = new android.graphics.drawable.GradientDrawable();
            nb.setColor(selBg); nb.setCornerRadius(r); nb.setAlpha(0);
            to.setBackground(nb);
            final android.graphics.drawable.Drawable ob = from == null ? null : from.getBackground();
            final int fromFg0 = from == null ? fg : from.getCurrentTextColor(), toFg0 = to.getCurrentTextColor();
            final android.animation.ArgbEvaluator ev = new android.animation.ArgbEvaluator();
            ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
            a.setDuration(FAST);
            a.setInterpolator(OUT);
            a.addUpdateListener(x -> {
                float k = (Float) x.getAnimatedValue();
                nb.setAlpha(Math.round(255 * k));
                to.setTextColor((Integer) ev.evaluate(k, toFg0, selFg));
                if (from != null) {
                    if (ob != null) ob.setAlpha(Math.round(255 * (1 - k)));
                    from.setTextColor((Integer) ev.evaluate(k, fromFg0, fg));
                }
            });
            a.addListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator x) { if (from != null) { from.setBackground(null); from.setTextColor(fg); } to.setTextColor(selFg); nb.setAlpha(255); }
            });
            a.start();
        } catch (Throwable t) { if (from != null) { from.setBackground(null); from.setTextColor(fg); } to.setTextColor(selFg); }
    }

    public static void crossfadeText(final android.widget.TextView t, final CharSequence text) {
        if (t == null) return;
        CharSequence cur = t.getText();
        if (cur != null && text != null && cur.toString().contentEquals(text)) return;
        if (reduced || !t.isShown() || t.getAlpha() < 0.99f) { t.setText(text); return; }
        t.animate().cancel();
        t.animate().alpha(0f).setDuration(FAST / 2).setInterpolator(IN).setListener(null).withEndAction(() -> {
            t.setText(text);
            t.animate().alpha(1f).setDuration(FAST / 2).setInterpolator(OUT).setListener(null).start();
        }).start();
    }
}
