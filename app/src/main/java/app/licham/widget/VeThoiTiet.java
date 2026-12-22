package app.licham.widget;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import app.licham.lich.MaThoiTiet;

/** Biểu tượng thời tiết vẽ bằng Canvas: dùng chung cho widget và màn hình trong app. */
public final class VeThoiTiet {
    private VeThoiTiet() {}

    /** Vẽ biểu tượng trong ô vuông cạnh s, tâm (cx, cy). */
    public static void ve(Canvas c, int loai, boolean banNgay, float cx, float cy, float s) {
        switch (loai) {
            case MaThoiTiet.NANG:
                if (banNgay) matTroi(c, cx, cy, 0.25f * s); else trang(c, cx, cy, 0.3f * s);
                break;
            case MaThoiTiet.IT_MAY:
                if (banNgay) matTroi(c, cx - 0.14f * s, cy - 0.14f * s, 0.2f * s);
                else trang(c, cx - 0.12f * s, cy - 0.14f * s, 0.24f * s);
                may(c, cx + 0.04f * s, cy + 0.1f * s, 0.8f * s, false);
                break;
            case MaThoiTiet.NHIEU_MAY:
                may(c, cx + 0.12f * s, cy - 0.12f * s, 0.56f * s, true);
                may(c, cx - 0.04f * s, cy + 0.08f * s, 0.84f * s, false);
                break;
            case MaThoiTiet.SUONG:
                may(c, cx, cy - 0.1f * s, 0.8f * s, false);
                gach(c, cx - 0.3f * s, cy + 0.2f * s, cx + 0.3f * s, 0xFFB7C6DA, 0.06f * s);
                gach(c, cx - 0.2f * s, cy + 0.33f * s, cx + 0.34f * s, 0xFFB7C6DA, 0.06f * s);
                break;
            case MaThoiTiet.MUA_NHO:
                may(c, cx, cy - 0.12f * s, 0.8f * s, true);
                giot(c, cx - 0.14f * s, cy + 0.16f * s, 0.2f * s, s);
                giot(c, cx + 0.12f * s, cy + 0.16f * s, 0.2f * s, s);
                break;
            case MaThoiTiet.MUA:
                may(c, cx, cy - 0.14f * s, 0.8f * s, true);
                giot(c, cx - 0.22f * s, cy + 0.14f * s, 0.24f * s, s);
                giot(c, cx, cy + 0.18f * s, 0.24f * s, s);
                giot(c, cx + 0.22f * s, cy + 0.14f * s, 0.24f * s, s);
                break;
            case MaThoiTiet.DONG:
                may(c, cx, cy - 0.12f * s, 0.82f * s, true);
                satSet(c, cx + 0.02f * s, cy + 0.08f * s, s);
                break;
            case MaThoiTiet.TUYET:
                may(c, cx, cy - 0.12f * s, 0.8f * s, false);
                bong(c, cx - 0.2f * s, cy + 0.2f * s, 0.045f * s);
                bong(c, cx, cy + 0.3f * s, 0.045f * s);
                bong(c, cx + 0.2f * s, cy + 0.2f * s, 0.045f * s);
                break;
            default:
                may(c, cx, cy, 0.8f * s, false);
        }
    }

    private static void matTroi(Canvas c, float x, float y, float r) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(r * 0.24f);
        p.setColor(0xFFFFC24D);
        for (int i = 0; i < 8; i++) {
            double a = Math.PI / 4 * i;
            float cos = (float) Math.cos(a);
            float sin = (float) Math.sin(a);
            c.drawLine(x + cos * r * 1.38f, y + sin * r * 1.38f, x + cos * r * 1.78f, y + sin * r * 1.78f, p);
        }
        p.reset();
        p.setAntiAlias(true);
        p.setShader(new RadialGradient(x - r * 0.3f, y - r * 0.3f, r * 1.5f, 0xFFFFE590, 0xFFFFA726, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, p);
    }

    private static void trang(Canvas c, float x, float y, float r) {
        Path luoi = new Path();
        luoi.addCircle(x, y, r, Path.Direction.CW);
        Path khoet = new Path();
        khoet.addCircle(x + r * 0.5f, y - r * 0.25f, r * 0.82f, Path.Direction.CW);
        luoi.op(khoet, Path.Op.DIFFERENCE);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(x - r, y - r, x + r, y + r, 0xFFFFF3C4, 0xFFE9C95C, Shader.TileMode.CLAMP));
        c.drawPath(luoi, p);
    }

    /** Một đám mây rộng w, tâm (x, y). toi = mây dông, xám hơn. */
    private static void may(Canvas c, float x, float y, float w, boolean toi) {
        float s = w;
        Path m = new Path();
        m.addCircle(x - 0.28f * s, y + 0.06f * s, 0.17f * s, Path.Direction.CW);
        m.addCircle(x - 0.04f * s, y - 0.07f * s, 0.24f * s, Path.Direction.CW);
        m.addCircle(x + 0.24f * s, y + 0.04f * s, 0.18f * s, Path.Direction.CW);
        m.addRoundRect(new RectF(x - 0.44f * s, y + 0.02f * s, x + 0.42f * s, y + 0.23f * s), 0.105f * s, 0.105f * s, Path.Direction.CW);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        int tren = toi ? 0xFFD3DBE8 : 0xFFFFFFFF;
        int duoi = toi ? 0xFF98A8C0 : 0xFFD2E3F8;
        p.setShader(new LinearGradient(x, y - 0.3f * s, x, y + 0.24f * s, tren, duoi, Shader.TileMode.CLAMP));
        c.drawPath(m, p);
    }

    private static void gach(Canvas c, float x0, float y, float x1, int mau, float day) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(day);
        p.setColor(mau);
        c.drawLine(x0, y, x1, y, p);
    }

    private static void giot(Canvas c, float x, float y, float dai, float s) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(0.07f * s);
        p.setColor(0xFF4FA3FF);
        c.drawLine(x, y, x - dai * 0.35f, y + dai, p);
    }

    private static void satSet(Canvas c, float x, float y, float s) {
        Path b = new Path();
        b.moveTo(x + 0.04f * s, y - 0.02f * s);
        b.lineTo(x - 0.12f * s, y + 0.2f * s);
        b.lineTo(x - 0.01f * s, y + 0.2f * s);
        b.lineTo(x - 0.07f * s, y + 0.4f * s);
        b.lineTo(x + 0.14f * s, y + 0.14f * s);
        b.lineTo(x + 0.03f * s, y + 0.14f * s);
        b.close();
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFFFFC83D);
        c.drawPath(b, p);
    }

    private static void bong(Canvas c, float x, float y, float r) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFFEAF3FF);
        c.drawCircle(x, y, r, p);
    }
}
