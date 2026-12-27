package app.myluxcar.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;

/** 0 到 100 的滑桿。按下即跳到手指位置。 */
public final class CarSlider extends View {
    public interface Cb { void on(int v, boolean done); }
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int track, fill, knob; private final Cb cb;
    private int v; private boolean down;

    public CarSlider(Context c, int value, int track, int fill, int knob, String label, Cb cb) {
        super(c);
        v = clamp(value); this.track = track; this.fill = fill; this.knob = knob; this.cb = cb;
        setContentDescription(label);
    }
    private static int clamp(int x) { return Math.max(0, Math.min(100, x)); }
    private float r() { return down ? 22 : 18; }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (!isEnabled()) return false;
        int a = e.getActionMasked();
        if (a == MotionEvent.ACTION_DOWN) { down = true; if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true); }
        boolean end = a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL;
        if (a != MotionEvent.ACTION_CANCEL) {
            int n = clamp(Math.round((e.getX() - 22) / Math.max(1f, getWidth() - 44) * 100));
            if (n != v) { v = n; cb.on(v, false); }
        }
        if (end) { down = false; cb.on(v, true); if (a == MotionEvent.ACTION_UP) performClick(); }
        invalidate();
        return true;
    }
    @Override public boolean performClick() { super.performClick(); return true; }

    @Override protected void onDraw(Canvas c) {
        float y = getHeight() / 2f, x = 22 + (getWidth() - 44) * v / 100f;
        p.setColor(track); c.drawRoundRect(22, y - 5, getWidth() - 22, y + 5, 5, 5, p);
        p.setColor(fill); c.drawRoundRect(22, y - 5, x, y + 5, 5, 5, p);
        p.setColor(knob); c.drawCircle(x, y, r(), p);
        p.setColor(fill); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3); c.drawCircle(x, y, r() - 1.5f, p); p.setStyle(Paint.Style.FILL);
    }
}
