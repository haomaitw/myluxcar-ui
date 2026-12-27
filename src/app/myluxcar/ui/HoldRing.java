package app.myluxcar.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

/** 長按回饋：外框在 0.8 秒內走完一圈。畫在根視圖的 overlay，不影響版面。 */
public final class HoldRing extends Drawable {
    public static final long HOLD_MS = 800;

    private static final long SHOW_MS = 160;

    private static final long TAP_MS = Motion.PRESS + 30;
    private static final long FULL_MS = 120, LOST_MS = 10_000;
    private static final float SINK = 0.06f, GAP = 6f, STROKE = 4f;

    public static final int VIEW = 0, CELL = 1, RING = 2;

    private static HoldRing cur;

    private final View v;
    private final ViewGroup root;
    private final RectF card = new RectF(), t = new RectF();
    private final float rad;
    private final boolean hold, light;
    private final int mode;
    private final long at = SystemClock.uptimeMillis();
    private long upAt, firedAt;
    private float k, upK;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Path ring, seg;
    private PathMeasure pm;
    private final Runnable tick = this::step;

    public static void down(View v, RectF card, float rad, boolean hold, int mode, boolean light) {
        try {
            if (cur != null) cur.finish();
            if (v == null || !v.isAttachedToWindow() || !(v.getRootView() instanceof ViewGroup)) return;
            HoldRing h = new HoldRing(v, (ViewGroup) v.getRootView(), card, rad, hold, mode, light);
            cur = h;
            h.root.getOverlay().add(h);
            h.step();
        } catch (Throwable ignored) { cur = null; }
    }

    public static void up() {
        HoldRing h = cur;
        if (h == null || h.upAt != 0) return;
        h.upAt = Math.max(SystemClock.uptimeMillis(), h.at + TAP_MS); h.upK = h.upAt == h.at + TAP_MS ? 1f : h.k;
        h.kick();
    }

    public static void fired() {
        HoldRing h = cur;
        if (h == null || h.upAt != 0) return;
        h.firedAt = SystemClock.uptimeMillis(); h.upAt = h.firedAt + FULL_MS; h.upK = 0; h.k = 0;
        h.scaleView(1f);
        h.kick();
    }

    public static float scale(View v) {
        HoldRing h = cur;
        return h == null || h.v != v || h.mode != CELL || Motion.reduced ? 1f : 1f - SINK * h.k;
    }

    private HoldRing(View v, ViewGroup root, RectF in, float rad, boolean hold, int mode, boolean light) {
        this.v = v; this.root = root; this.rad = rad; this.hold = hold; this.mode = mode; this.light = light;
        int[] a = new int[2], b = new int[2];
        v.getLocationInWindow(a); root.getLocationInWindow(b);
        if (in == null) card.set(0, 0, v.getWidth(), v.getHeight()); else card.set(in);
        float sx = v.getScaleX(), sy = v.getScaleY();
        card.set(card.left * sx, card.top * sy, card.right * sx, card.bottom * sy);
        card.offset(a[0] - b[0], a[1] - b[1]);
        float o = GAP + STROKE + 2;
        setBounds((int) (card.left - o), (int) (card.top - o), (int) Math.ceil(card.right + o), (int) Math.ceil(card.bottom + o));
    }

    private void kick() { v.removeCallbacks(tick); step(); }

    private void step() {
        if (cur != this) return;
        long now = SystemClock.uptimeMillis(), el = now - at;
        if (!v.isAttachedToWindow() || !v.isShown()) { finish(); return; }
        if (upAt == 0 && el > LOST_MS) { up(); return; }
        boolean more;
        if (upAt == 0 || (firedAt == 0 && now < upAt)) {
            float q = Math.min(1f, el / (float) Motion.PRESS);
            k = Motion.reduced ? 1f : Motion.OUT.getInterpolation(q);
            more = q < 1f || upAt != 0 || (hold && el < HOLD_MS + 50);
        } else {
            float q = Math.max(0f, Math.min(1f, (now - upAt) / (float) Motion.RELEASE));
            k = upK * (1 - Motion.OUT.getInterpolation(q));
            if (q >= 1f) { finish(); return; }
            more = true;
        }
        if (firedAt == 0) scaleView(1f - SINK * k);
        if (mode == CELL) v.invalidate();
        invalidateSelf();
        if (more) v.postOnAnimation(tick); else v.postDelayed(tick, LOST_MS);
    }

    private void scaleView(float s) {
        if (mode != VIEW || Motion.reduced) return;
        v.setScaleX(s); v.setScaleY(s);
    }

    private void finish() {
        if (cur == this) cur = null;
        v.removeCallbacks(tick);
        if (firedAt == 0) scaleView(1f);
        if (mode == CELL) v.invalidate();
        try { root.getOverlay().remove(this); } catch (Throwable ignored) {}
    }

    @Override public void draw(Canvas c) {
        long now = SystemClock.uptimeMillis();
        if (mode != RING && k > 0.01f) {
            float s = Motion.reduced ? 0 : SINK * k / 2f;
            t.set(card.left + card.width() * s, card.top + card.height() * s, card.right - card.width() * s, card.bottom - card.height() * s);
            p.setStyle(Paint.Style.FILL); p.setColor(0xFF020305); p.setAlpha(Math.round((light ? 41 : 92) * k));
            c.drawRoundRect(t, rad, rad, p);
        }
        if (!hold) return;
        long el = (firedAt != 0 ? firedAt : upAt != 0 ? upAt : now) - at;
        if (el < SHOW_MS && firedAt == 0) return;
        float a = Math.min(1f, (el - SHOW_MS) / 80f), f = firedAt != 0 ? 1f : Math.min(1f, (el - SHOW_MS) / (float) (HOLD_MS - SHOW_MS));
        if (firedAt != 0) a = 1f;
        if (upAt != 0 && now > upAt) a *= Math.max(0f, 1f - (now - upAt) / (float) Motion.RELEASE);
        if (a <= 0.01f) return;
        if (ring == null) build();
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(STROKE); p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(light ? 0xFFC3CAD4 : 0xFF2A313C); p.setAlpha(Math.round(255 * a));
        c.drawPath(ring, p);
        p.setColor(light ? Tokens.LIGHT.ACTIVE : Tokens.DARK.ACTIVE); p.setAlpha(Math.round(255 * a));
        if (f >= 1f) c.drawPath(ring, p);
        else { seg.rewind(); pm.getSegment(0, pm.getLength() * f, seg, true); c.drawPath(seg, p); }
    }

    private void build() {
        float o = GAP + STROKE / 2f, l = card.left - o, tp = card.top - o, r = card.right + o, b = card.bottom + o;
        float q = Math.min(rad + o, Math.min(r - l, b - tp) / 2f), d = 2 * q, mx = (l + r) / 2f;
        ring = new Path(); seg = new Path();
        ring.moveTo(mx, tp);
        ring.lineTo(r - q, tp); ring.arcTo(r - d, tp, r, tp + d, -90, 90, false);
        ring.lineTo(r, b - q); ring.arcTo(r - d, b - d, r, b, 0, 90, false);
        ring.lineTo(l + q, b); ring.arcTo(l, b - d, l + d, b, 90, 90, false);
        ring.lineTo(l, tp + q); ring.arcTo(l, tp, l + d, tp + d, 180, 90, false);
        ring.close();
        pm = new PathMeasure(ring, false);
    }

    @Override public void setAlpha(int a) {}
    @Override public void setColorFilter(ColorFilter cf) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
