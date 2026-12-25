package app.licham.widget;

import android.graphics.Color;

/** Bộ màu của widget kính mờ: Sáng, Tối hoặc Theo nền (kính trong suốt, chữ trắng). */
public final class WidgetMau {
    public static final int SANG = 0;
    public static final int TOI = 1;
    public static final int THEO_NEN = 2;

    public static final int VANG = 0xFFFFB627;
    public static final int SAN_HO = 0xFFF26B5B;
    public static final int XANH = 0xFF3E9BFF;
    public static final int TROI = 0xFF8FD6FF;
    public static final int NAVY = 0xFF14213D;
    public static final int XANH_LA = 0xFF2ECC71;
    public static final int XANH_LA_DAM = 0xFF1F7A4D;  // chữ nhãn "Hoàng Đạo" đọc rõ trên chip xanh lá nhạt
    public static final int F_HONG = 0xFFFF9A8B;  // ô ngày của widget Tờ lịch (gradient san hô → tím, đồng bộ Mẫu F)
    public static final int F_TIM = 0xFFA391E8;

    public final int kieu;
    public final int kinhTren;
    public final int kinhDuoi;
    public final int vien;
    public final int chu;
    public final int chuPhu;
    public final int chuCN;
    public final int chip;
    public final int rai;       // nền mờ (ô hôm nay, ô thời tiết)
    public final int duongKe;

    private WidgetMau(int kieu, int kinhTren, int kinhDuoi, int vien, int chu, int chuPhu, int chuCN,
                      int chip, int rai, int duongKe) {
        this.kieu = kieu;
        this.kinhTren = kinhTren;
        this.kinhDuoi = kinhDuoi;
        this.vien = vien;
        this.chu = chu;
        this.chuPhu = chuPhu;
        this.chuCN = chuCN;
        this.chip = chip;
        this.rai = rai;
        this.duongKe = duongKe;
    }

    public static int alpha(int mau, float a) {
        return Color.argb(Math.round(255 * a), Color.red(mau), Color.green(mau), Color.blue(mau));
    }

    public static WidgetMau cho(int kieu) {
        return cho(kieu, 0.5f);
    }

    /**
     * @param trongSuot Độ trong của kính: 0 = mờ đục (nền gần như một khối màu),
     *                  1 = trong suốt (gần như chỉ còn viền, thấy rõ hình nền máy).
     *                  0.5 cho đúng các con số gốc trước khi có tùy chỉnh này.
     */
    public static WidgetMau cho(int kieu, float trongSuot) {
        float t = Math.max(0f, Math.min(1f, trongSuot));
        // he = 1 đúng bằng t = 0.5 (các con số gốc). Dưới 0.5 tăng dần lên mờ đục hơn (tối đa ~1.7, bị
        // chặn lại ở hàm co()); trên 0.5 giảm dần xuống trong suốt hơn (còn ~0.3 ở t = 1).
        float he = 1f + (0.5f - t) * 1.4f;
        switch (kieu) {
            case SANG:
                return new WidgetMau(kieu, alpha(0xFFFFFFFF, co(0.88f, he)), alpha(0xFFFFFFFF, co(0.74f, he)), alpha(0xFFFFFFFF, 0.95f),
                        NAVY, 0xFF5E6B86, SAN_HO, alpha(NAVY, 0.08f), alpha(NAVY, 0.07f), alpha(NAVY, 0.12f));
            case TOI:
                return new WidgetMau(kieu, alpha(0xFF1B2A4A, co(0.86f, he)), alpha(0xFF101B33, co(0.80f, he)), alpha(0xFFFFFFFF, 0.16f),
                        0xFFFFFFFF, alpha(0xFFFFFFFF, 0.72f), 0xFFFF9A91, alpha(0xFFFFFFFF, 0.12f), alpha(0xFFFFFFFF, 0.10f),
                        alpha(0xFFFFFFFF, 0.16f));
            default:
                return new WidgetMau(THEO_NEN, alpha(0xFFFFFFFF, co(0.34f, he)), alpha(0xFFFFFFFF, co(0.14f, he)), alpha(0xFFFFFFFF, 0.50f),
                        0xFFFFFFFF, alpha(0xFFFFFFFF, 0.82f), 0xFFFFC2BD, alpha(0xFFFFFFFF, 0.22f), alpha(0xFFFFFFFF, 0.20f),
                        alpha(0xFFFFFFFF, 0.28f));
        }
    }

    /** Co độ mờ gốc theo hệ số [he], giữ trong [0.06, 1]. he=1 giữ nguyên như trước khi có tùy chỉnh. */
    private static float co(float goc, float he) {
        return Math.max(0.06f, Math.min(1f, goc * he));
    }
}
