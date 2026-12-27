package app.myluxcar.ui;

import android.graphics.Path;

/** 將 SVG 的 path 資料轉為 android.graphics.Path。格式錯誤時回傳 null。 */
public final class SvgPath {
    private SvgPath() {}

    private static final java.util.Map<String, Path> CACHE = new java.util.HashMap<>();

    public static synchronized Path parse(String d) {
        if (d == null) return null;
        if (CACHE.containsKey(d)) return CACHE.get(d);
        Path p;
        try { p = build(d); } catch (Throwable t) { p = null; }
        CACHE.put(d, p);
        return p;
    }

    private static Path build(String d) {
        Path p = new Path();
        int i = 0, n = d.length();
        char cmd = 0;
        float cx = 0, cy = 0, sx = 0, sy = 0, qx = 0, qy = 0, kx = 0, ky = 0;
        char prev = 0;
        float[] a = new float[6];
        int[] pos = {0};
        while (true) {
            i = skip(d, i);
            if (i >= n) break;
            char ch = d.charAt(i);
            if (Character.isLetter(ch)) { cmd = ch; i++; }
            else if (cmd == 0) return null;
            pos[0] = i;
            switch (cmd) {
                case 'M': case 'm': {
                    num(d, pos, a, 2); boolean rel = cmd == 'm';
                    cx = rel ? cx + a[0] : a[0]; cy = rel ? cy + a[1] : a[1]; sx = cx; sy = cy; p.moveTo(cx, cy);
                    cmd = rel ? 'l' : 'L'; break;
                }
                case 'L': case 'l': { num(d, pos, a, 2); boolean rel = cmd == 'l'; cx = rel ? cx + a[0] : a[0]; cy = rel ? cy + a[1] : a[1]; p.lineTo(cx, cy); break; }
                case 'H': case 'h': { num(d, pos, a, 1); cx = cmd == 'h' ? cx + a[0] : a[0]; p.lineTo(cx, cy); break; }
                case 'V': case 'v': { num(d, pos, a, 1); cy = cmd == 'v' ? cy + a[0] : a[0]; p.lineTo(cx, cy); break; }
                case 'Q': case 'q': {
                    num(d, pos, a, 4); boolean rel = cmd == 'q';
                    qx = rel ? cx + a[0] : a[0]; qy = rel ? cy + a[1] : a[1];
                    float x = rel ? cx + a[2] : a[2], y = rel ? cy + a[3] : a[3];
                    p.quadTo(qx, qy, x, y); cx = x; cy = y; break;
                }
                case 'T': case 't': {
                    num(d, pos, a, 2); boolean rel = cmd == 't';
                    boolean q = prev == 'Q' || prev == 'q' || prev == 'T' || prev == 't';
                    qx = q ? 2 * cx - qx : cx; qy = q ? 2 * cy - qy : cy;
                    float x = rel ? cx + a[0] : a[0], y = rel ? cy + a[1] : a[1];
                    p.quadTo(qx, qy, x, y); cx = x; cy = y; break;
                }
                case 'C': case 'c': {
                    num(d, pos, a, 6); boolean rel = cmd == 'c';
                    float x1 = rel ? cx + a[0] : a[0], y1 = rel ? cy + a[1] : a[1];
                    kx = rel ? cx + a[2] : a[2]; ky = rel ? cy + a[3] : a[3];
                    float x = rel ? cx + a[4] : a[4], y = rel ? cy + a[5] : a[5];
                    p.cubicTo(x1, y1, kx, ky, x, y); cx = x; cy = y; break;
                }
                case 'S': case 's': {
                    num(d, pos, a, 4); boolean rel = cmd == 's';
                    boolean c = prev == 'C' || prev == 'c' || prev == 'S' || prev == 's';
                    float x1 = c ? 2 * cx - kx : cx, y1 = c ? 2 * cy - ky : cy;
                    kx = rel ? cx + a[0] : a[0]; ky = rel ? cy + a[1] : a[1];
                    float x = rel ? cx + a[2] : a[2], y = rel ? cy + a[3] : a[3];
                    p.cubicTo(x1, y1, kx, ky, x, y); cx = x; cy = y; break;
                }
                case 'Z': case 'z': p.close(); cx = sx; cy = sy; prev = cmd; cmd = 0; i = pos[0]; continue;
                default: return null;
            }
            prev = cmd == 'L' && (prev == 'M') ? 'L' : cmd;
            i = pos[0];
        }
        return p;
    }

    private static int skip(String d, int i) {
        while (i < d.length()) { char c = d.charAt(i); if (c == ' ' || c == ',' || c == '\n' || c == '\t' || c == '\r') i++; else break; }
        return i;
    }

    private static void num(String d, int[] pos, float[] out, int count) {
        int i = pos[0], n = d.length();
        for (int k = 0; k < count; k++) {
            i = skip(d, i);
            int s = i;
            if (i < n && (d.charAt(i) == '-' || d.charAt(i) == '+')) i++;
            boolean dot = false, exp = false;
            while (i < n) {
                char c = d.charAt(i);
                if (c >= '0' && c <= '9') i++;
                else if (c == '.' && !dot && !exp) { dot = true; i++; }
                else if ((c == 'e' || c == 'E') && !exp) { exp = true; i++; if (i < n && (d.charAt(i) == '-' || d.charAt(i) == '+')) i++; }
                else break;
            }
            if (i == s) throw new IllegalArgumentException("number expected at " + s);
            out[k] = Float.parseFloat(d.substring(s, i));
        }
        pos[0] = i;
    }
}
