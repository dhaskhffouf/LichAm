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
        switch (kieu) {
            case SANG:
                return new WidgetMau(kieu, alpha(0xFFFFFFFF, 0.88f), alpha(0xFFFFFFFF, 0.74f), alpha(0xFFFFFFFF, 0.95f),
                        NAVY, 0xFF5E6B86, SAN_HO, alpha(NAVY, 0.08f), alpha(NAVY, 0.07f), alpha(NAVY, 0.12f));
            case TOI:
                return new WidgetMau(kieu, alpha(0xFF1B2A4A, 0.86f), alpha(0xFF101B33, 0.80f), alpha(0xFFFFFFFF, 0.16f),
                        0xFFFFFFFF, alpha(0xFFFFFFFF, 0.72f), 0xFFFF9A91, alpha(0xFFFFFFFF, 0.12f), alpha(0xFFFFFFFF, 0.10f),
                        alpha(0xFFFFFFFF, 0.16f));
            default:
                return new WidgetMau(THEO_NEN, alpha(0xFFFFFFFF, 0.34f), alpha(0xFFFFFFFF, 0.14f), alpha(0xFFFFFFFF, 0.50f),
                        0xFFFFFFFF, alpha(0xFFFFFFFF, 0.82f), 0xFFFFC2BD, alpha(0xFFFFFFFF, 0.22f), alpha(0xFFFFFFFF, 0.20f),
                        alpha(0xFFFFFFFF, 0.28f));
        }
    }
}
