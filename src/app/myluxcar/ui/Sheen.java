package app.myluxcar.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;

/** 按鍵與卡片右上角的柔光。 */
public final class Sheen {
    private Sheen() {}

    private static final Paint FACE = new Paint(Paint.ANTI_ALIAS_FLAG), RIM = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path CLIP = new Path();
    private static final Matrix MOVE = new Matrix();
    private static final java.util.HashMap<String, Shader[]> CACHE = new java.util.HashMap<>();
    static { RIM.setStyle(Paint.Style.STROKE); RIM.setStrokeWidth(1.5f); }

    public static void draw(Canvas c, RectF r, float rad, boolean lightSurface) { draw(c, r, rad, lightSurface, 0f); }

    public static void draw(Canvas c, RectF r, float rad, boolean lightSurface, float glint) {
        float w = r.width(), h = r.height();
        if (w <= 0 || h <= 0) return;
        String key = r.left + "," + r.top + "," + w + "," + h + "," + lightSurface;
        Shader[] s = CACHE.get(key);
        float reach = Math.max(h * 1.5f, Math.min(w, h * 2.6f));
        if (s == null) {
            if (CACHE.size() > 96) CACHE.clear();

            Shader white = new RadialGradient(r.right, r.top, reach, new int[]{0x66FFFFFF, 0x20FFFFFF, 0x00FFFFFF}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP);
            Shader shade = lightSurface ? new RadialGradient(r.left, r.bottom, reach, new int[]{0x14000000, 0x08000000, 0x00000000}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP) : null;
            float rx = Math.min(w, h * 2.2f);
            Shader rim = new LinearGradient(r.right, r.top, r.right - rx * 0.75f, r.top + h * 0.85f,
                    new int[]{lightSurface ? 0xCCFFFFFF : 0x99FFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP);
            s = new Shader[]{white, shade, rim};
            CACHE.put(key, s);
        }
        glint = Math.max(0f, Math.min(1f, glint));
        CLIP.rewind();
        CLIP.addRoundRect(r, rad, rad, Path.Direction.CW);
        if (s[1] != null) { FACE.setShader(s[1]); FACE.setAlpha(255); c.drawPath(CLIP, FACE); }
        float base = lightSurface ? 0f : 140f;
        float a = base + (lightSurface ? 110f : 75f) * glint;
        if (a > 1f) {
            MOVE.reset();
            s[0].setLocalMatrix(MOVE);
            FACE.setShader(s[0]); FACE.setAlpha((int) a);
            c.drawPath(CLIP, FACE);
        }
        MOVE.reset();
        s[2].setLocalMatrix(MOVE);
        RIM.setShader(s[2]); RIM.setAlpha((int) (190 + 65 * glint));
        float in = 0.75f;
        c.drawRoundRect(r.left + in, r.top + in, r.right - in, r.bottom - in, Math.max(0, rad - in), Math.max(0, rad - in), RIM);
    }

    public static final class Glint {
        public static final int DURATION = 380;
        private long start = -1;

        public void start(View host) {
            start = SystemClock.uptimeMillis();
            if (host != null) host.postInvalidateOnAnimation();
        }

        public float value(View host) {
            float v = raw();
            if (start >= 0 && host != null) host.postInvalidateOnAnimation();
            return v;
        }

        float raw() {
            if (start < 0) return 0f;
            float t = (SystemClock.uptimeMillis() - start) / (float) DURATION;
            if (t >= 1f) { start = -1; return 0f; }
            float e = 1f - (1f - t) * (1f - t);
            return (float) Math.sin(Math.PI * e);
        }

        boolean running() { return start >= 0; }
    }

    public static final class Key extends Drawable {
        public final int fillColor;
        private final int strokeColor;
        private final float strokeW, radius;
        private final boolean lightSurface;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final Glint glint = new Glint();
        private boolean wasPressed;

        public Key(int fillColor, int strokeColor, float strokeW, float radius, boolean lightSurface) {
            this.fillColor = fillColor; this.strokeColor = strokeColor; this.strokeW = strokeW; this.radius = radius; this.lightSurface = lightSurface;
        }

        @Override public boolean isStateful() { return true; }

        @Override protected boolean onStateChange(int[] state) {
            boolean pressed = false;
            if (state != null) for (int st : state) if (st == android.R.attr.state_pressed) { pressed = true; break; }
            if (!wasPressed && pressed) { glint.start(null); invalidateSelf(); }
            wasPressed = pressed;
            return false;
        }

        @Override public void draw(Canvas c) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float in = strokeW / 2f;
            r.set(b.left + in, b.top + in, b.right - in, b.bottom - in);
            float rad = radius < 0 ? Math.min(r.width(), r.height()) / 2f : radius;
            p.setStyle(Paint.Style.FILL); p.setColor(fillColor);
            c.drawRoundRect(r, rad, rad, p);
            Sheen.draw(c, r, rad, lightSurface, glint.raw());
            if (strokeColor != 0 && strokeW > 0) {
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(strokeW); p.setColor(strokeColor);
                c.drawRoundRect(r, rad, rad, p);
            }
            if (glint.running()) invalidateSelf();
        }
        @Override public void setAlpha(int a) {}
        @Override public void setColorFilter(ColorFilter cf) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
