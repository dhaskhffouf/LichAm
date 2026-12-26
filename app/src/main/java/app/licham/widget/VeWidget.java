package app.licham.widget;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;

import app.licham.lich.AmLich;
import app.licham.lich.GioHoangDao;
import app.licham.lich.GioLogic;
import app.licham.lich.LuoiThang;
import app.licham.lich.MaThoiTiet;
import app.licham.lich.NgayAm;
import app.licham.lich.ThongTinNgay;
import app.licham.lich.TiengViet;

/**
 * Vẽ 7 kiểu widget kính mờ bằng Canvas. Mọi kích thước tính bằng dp (nơi gọi đã scale theo mật độ màn hình).
 * Widget thật hiển thị ảnh này; màn Cài đặt › Widget dùng đúng hàm này để xem trước.
 */
public final class VeWidget {
    public static final int NGAY = 0;
    public static final int THOI_TIET = 1;
    public static final int GIO = 2;
    public static final int DAI = 3;
    public static final int DONG_HO = 4;
    public static final int TO_LICH = 5;
    public static final int THANG = 6;
    public static final int SO_KIEU = 7;

    private static final float[][] CO_MAC_DINH = {
            {146, 146}, {146, 146}, {146, 146}, {306, 74}, {306, 146}, {306, 146}, {306, 306}};
    private static final String[] TEN = {
            "2×2 Ngày", "2×2 Thời tiết", "2×2 Giờ hoàng đạo", "4×1 Gọn", "4×2 Đồng hồ", "4×2 Tờ lịch", "4×4 Cả tháng"};

    private static final Typeface REG = Typeface.create("sans-serif", Typeface.NORMAL);
    private static final Typeface MED = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private static final Typeface BOLD = Typeface.create("sans-serif", Typeface.BOLD);
    private static final Typeface LIGHT = Typeface.create("sans-serif-light", Typeface.NORMAL);

    public static float[] kichThuocMacDinh(int loai) {
        return CO_MAC_DINH[loai];
    }

    public static String ten(int loai) {
        return TEN[loai];
    }

    /** Vẽ widget kiểu loai vào canvas có kích thước w×h dp. */
    public static void ve(Canvas c, int loai, float w, float h, WidgetDuLieu d, WidgetMau m) {
        new VeWidget(c, m).chay(loai, w, h, d);
    }

    private final Canvas c;
    private final WidgetMau m;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    private VeWidget(Canvas c, WidgetMau m) {
        this.c = c;
        this.m = m;
    }

    private void chay(int loai, float w, float h, WidgetDuLieu d) {
        switch (loai) {
            case NGAY: veNgay(w, h, d); break;
            case THOI_TIET: veThoiTiet(w, h, d); break;
            case GIO: veGio(w, h, d); break;
            case DAI: veDai(w, h, d); break;
            case DONG_HO: veDongHo(w, h, d); break;
            case TO_LICH: veToLich(w, h, d); break;
            default: veThang(w, h, d);
        }
    }

    // ------------------------------------------------------------ vật liệu vẽ

    private void nen(float w, float h, float ban) {
        RectF r = new RectF(0.6f, 0.6f, w - 0.6f, h - 0.6f);
        p.reset();
        p.setAntiAlias(true);
        p.setShader(new LinearGradient(0, 0, 0, h, m.kinhTren, m.kinhDuoi, Shader.TileMode.CLAMP));
        c.drawRoundRect(r, ban, ban, p);
        p.reset();
        p.setAntiAlias(true);
        float anhSang = m.kieu == WidgetMau.THEO_NEN ? 0.22f : 0.10f;
        p.setShader(new LinearGradient(0, 0, 0, h * 0.55f, WidgetMau.alpha(0xFFFFFFFF, anhSang),
                WidgetMau.alpha(0xFFFFFFFF, 0f), Shader.TileMode.CLAMP));
        c.drawRoundRect(r, ban, ban, p);
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.2f);
        p.setColor(m.vien);
        c.drawRoundRect(r, ban, ban, p);
    }

    /** Vẽ chữ, trả về bề rộng đã vẽ. toiDa > 0 thì tự thu nhỏ cho vừa. */
    private float chu(String s, float x, float y, float co, int mau, Typeface tf, Paint.Align canh, float toiDa) {
        return chu(s, x, y, co, mau, tf, canh, toiDa, 0f);
    }

    private float chu(String s, float x, float y, float co, int mau, Typeface tf, Paint.Align canh, float toiDa, float cach) {
        p.reset();
        p.setAntiAlias(true);
        p.setTypeface(tf);
        p.setTextSize(co);
        p.setLetterSpacing(cach);
        p.setColor(mau);
        p.setTextAlign(canh);
        float rong = p.measureText(s);
        if (toiDa > 0 && rong > toiDa) {
            co = Math.max(co * toiDa / rong * 0.97f, co * 0.6f);
            p.setTextSize(co);
            rong = p.measureText(s);
            if (rong > toiDa) {
                int n = s.length();
                while (n > 1 && p.measureText(s.substring(0, n) + "…") > toiDa) n--;
                s = s.substring(0, n).trim() + "…";
                rong = p.measureText(s);
            }
        }
        c.drawText(s, x, y, p);
        return rong;
    }

    private float rongChu(String s, float co, Typeface tf) {
        p.reset();
        p.setAntiAlias(true);
        p.setTypeface(tf);
        p.setTextSize(co);
        return p.measureText(s);
    }

    /** Viên thuốc chữ. Trả về bề rộng. */
    private float chip(String s, float x, float top, float cao, float co, int nen, int mau) {
        float rong = rongChu(s, co, MED) + cao * 0.9f;
        p.reset();
        p.setAntiAlias(true);
        p.setColor(nen);
        c.drawRoundRect(x, top, x + rong, top + cao, cao / 2, cao / 2, p);
        chu(s, x + rong / 2, top + cao / 2 + co * 0.35f, co, mau, MED, Paint.Align.CENTER, 0);
        return rong;
    }

    private void chipHoangDao(float x, float top, float cao, float co, ThongTinNgay t, float toiDa) {
        String s = t.loaiNgay() + " · " + t.sao;
        float rong = rongChu(s, co, MED) + cao * 0.9f;
        if (toiDa > 0 && rong > toiDa) co = co * toiDa / rong;
        chip(s, x, top, cao, co, t.hoangDao ? WidgetMau.alpha(WidgetMau.XANH_LA, 0.22f) : m.chip,
                t.hoangDao ? WidgetMau.XANH_LA_DAM : m.chu);
    }

    private void vong(float cx, float cy, float r, float day, float tienDo, int nenVong, int mau) {
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(day);
        p.setColor(nenVong);
        c.drawCircle(cx, cy, r, p);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(mau);
        RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
        c.drawArc(o, -90, 360f * Math.max(0.03f, Math.min(1f, tienDo)), false, p);
    }

    private static float tuoiTrang(NgayAm a) {
        return (a.ngay - 0.5f) / 29.53f;
    }

    private static boolean[] laHoangDao(ThongTinNgay t) {
        boolean[] hd = new boolean[12];
        for (GioHoangDao g : t.gioHoangDao) hd[g.chi] = true;
        return hd;
    }

    private static String khoangGio(GioHoangDao g) {
        return g.tuGio + "–" + g.denGio + "h";
    }

    private void diemXanh(float x, float y) {
        p.reset();
        p.setAntiAlias(true);
        p.setColor(WidgetMau.XANH_LA);
        c.drawCircle(x, y, 3.2f, p);
    }

    private static String gio(WidgetDuLieu d) {
        return String.format(Locale.ROOT, "%02d:%02d", d.bayGio.getHour(), d.bayGio.getMinute());
    }

    private static String khoangNhiet(WidgetDuLieu d) {
        return d.thap + "°–" + d.cao + "° · Mưa " + d.mua + "%";
    }

    // ------------------------------------------------------------- 2×2 ngày

    private void veNgay(float w, float h, WidgetDuLieu d) {
        float pd = 14;
        ThongTinNgay t = d.hom;
        nen(w, h, 22);
        chu(TiengViet.thu(t.duong).toUpperCase(Locale.ROOT), pd, pd + 10, 11, m.chuPhu, MED, Paint.Align.LEFT, w - 2 * pd, 0.16f);
        float to = Math.min(h * 0.34f, 54f);
        float y = pd + 10 + 8 + to * 0.78f;
        chu(String.valueOf(t.duong.getDayOfMonth()), pd - 1, y, to, m.chu, BOLD, Paint.Align.LEFT, 0);
        chu("Âm lịch " + TiengViet.ngayThangAm(t.am), pd, y + 21, 13, m.chu, MED, Paint.Align.LEFT, w - 2 * pd);
        if (h >= 130) {
            chu(AmLich.CAN[t.canThang] + " " + AmLich.CHI[t.chiThang] + " · " + TiengViet.thangAm(t.am), pd, y + 37, 11.5f, m.chuPhu,
                    REG, Paint.Align.LEFT, w - 2 * pd);
        }
        chipHoangDao(pd, h - pd - 20, 20, 10.5f, t, w - 2 * pd);
    }

    // ---------------------------------------------------------- 2×2 thời tiết

    private void veThoiTiet(float w, float h, WidgetDuLieu d) {
        float pd = 14;
        nen(w, h, 22);
        if (!d.coThoiTiet) {
            chu("Thời tiết", w / 2, h / 2 - 2, 15, m.chu, MED, Paint.Align.CENTER, w - 2 * pd);
            chu("Đang chờ dữ liệu", w / 2, h / 2 + 16, 11, m.chuPhu, REG, Paint.Align.CENTER, w - 2 * pd);
            return;
        }
        diemXanh(pd + 3.5f, pd + 7);
        chu(d.viTri, pd + 11, pd + 11, 12, m.chu, MED, Paint.Align.LEFT, w - 2 * pd - 44);
        VeThoiTiet.ve(c, MaThoiTiet.loai(d.ma), d.banNgay, w - pd - 18, pd + 40, 40);
        float to = Math.min(h * 0.37f, 54f);
        float y = h * 0.60f;
        chu(d.nhiet + "°", pd - 2, y, to, m.chu, LIGHT, Paint.Align.LEFT, w - 2 * pd);
        chu(d.moTa, pd, y + 20, 15, m.chu, MED, Paint.Align.LEFT, w - 2 * pd);
        chu(khoangNhiet(d), pd, y + 36, 11, m.chuPhu, REG, Paint.Align.LEFT, w - 2 * pd);
    }

    // -------------------------------------------------------- 2×2 giờ hoàng đạo

    private void veGio(float w, float h, WidgetDuLieu d) {
        float pd = 14;
        nen(w, h, 22);
        chu("Giờ hoàng đạo", pd, pd + 10, 11.5f, m.chu, MED, Paint.Align.LEFT, w - 2 * pd);
        float tren = pd + 20;
        float duoi = h - pd - 16;
        float cx = w / 2;
        float cy = (tren + duoi) / 2;
        float r = Math.min(w / 2 - pd - 6, (duoi - tren) / 2 - 2);
        float day = Math.max(7f, r * 0.2f);
        boolean[] hd = laHoangDao(d.hom);
        RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(day);
        for (int i = 0; i < 12; i++) {
            p.setColor(hd[i] ? WidgetMau.VANG : m.rai);
            c.drawArc(o, -105 + i * 30 + 3, 24, false, p);
        }
        // Kim giờ
        double goc = Math.toRadians(-105 + GioLogic.viTriTrenDai(d.bayGio.toLocalTime()) * 30);
        float kx = cx + (float) Math.cos(goc) * r;
        float ky = cy + (float) Math.sin(goc) * r;
        p.reset();
        p.setAntiAlias(true);
        p.setColor(0xFFFFFFFF);
        c.drawCircle(kx, ky, day * 0.62f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.4f);
        p.setColor(WidgetMau.alpha(0xFF14213D, 0.25f));
        c.drawCircle(kx, ky, day * 0.62f, p);

        GioLogic.KetQua k = d.ketTiep;
        if (k != null) {
            chu(k.dangTrong ? "đang" : "kế tiếp", cx, cy - r * 0.28f, 9.5f, m.chuPhu, REG, Paint.Align.CENTER, r * 1.3f);
            chu(k.gio.tenChi(), cx, cy + r * 0.28f, Math.min(22f, r * 0.62f), m.chu, BOLD, Paint.Align.CENTER, r * 1.3f);
            chu(khoangGio(k.gio), cx, cy + r * 0.28f + 13, 9.5f, m.chuPhu, REG, Paint.Align.CENTER, r * 1.3f);
            chu((k.dangTrong ? "Còn " : "Sau ") + GioLogic.chuPhut(k.phut), w / 2, h - pd + 1, 11.5f, m.chu, MED, Paint.Align.CENTER, w - 2 * pd);
        } else {
            chu("Hết giờ", cx, cy - 2, 14, m.chu, MED, Paint.Align.CENTER, r * 1.3f);
            chu("hôm nay", cx, cy + 13, 10, m.chuPhu, REG, Paint.Align.CENTER, r * 1.3f);
        }
    }

    // ---------------------------------------------------------------- 4×1 gọn

    private void veDai(float w, float h, WidgetDuLieu d) {
        float pd = 16;
        ThongTinNgay t = d.hom;
        nen(w, h, 22);
        float cy = h / 2;
        float to = Math.min(h * 0.62f, 44f);
        float bw = chu(String.valueOf(t.duong.getDayOfMonth()), pd, cy + to * 0.36f, to, m.chu, BOLD, Paint.Align.LEFT, 0);
        float x = pd + bw + 12;
        boolean coTT = d.hienThoiTiet && d.coThoiTiet;
        float phai = coTT ? 66f : 0f;
        float iconCx = w - pd - phai - 22;
        float toiDa = (coTT ? iconCx - 27 : w - pd) - x;
        chu(TiengViet.thu(t.duong), x, cy - 2, 16, m.chu, BOLD, Paint.Align.LEFT, toiDa);
        chu("Âm lịch " + TiengViet.ngayThangAm(t.am) + " · " + AmLich.CAN[t.canNgay] + " " + AmLich.CHI[t.chiNgay],
                x, cy + 15, 12, m.chuPhu, REG, Paint.Align.LEFT, toiDa);
        if (coTT) {
            VeThoiTiet.ve(c, MaThoiTiet.loai(d.ma), d.banNgay, iconCx, cy, Math.min(h * 0.66f, 40f));
            chu(d.nhiet + "°", w - pd, cy + 2, 24, m.chu, MED, Paint.Align.RIGHT, 0);
            chu(d.moTa, w - pd, cy + 17, 11, m.chuPhu, REG, Paint.Align.RIGHT, 62);
        }
    }

    // ------------------------------------------------------------- 4×2 đồng hồ

    /** Widget đồng hồ cao từ 170dp trở lên dùng bố cục cao (khung giờ chiếm nhiều chiều cao hơn). */
    public static boolean laCao(float h) {
        return h >= 170f;
    }

    /** Khung giờ thật (TextClock) chiếm tỉ lệ này của chiều cao widget. */
    public static float tiLeKhungGio(float h) {
        return laCao(h) ? 0.52f : 0.40f;
    }

    /** Khung giờ chiếm tỉ lệ này của chiều rộng widget. */
    public static final float TI_LE_RONG_GIO = 0.48f;

    /** Hệ số phóng: bố cục đồng hồ thiết kế ở rộng 340dp, rộng hơn thì phóng đều mọi thứ theo tỉ lệ. */
    public static float heSo(float w, float h) {
        return Math.max(0.7f, Math.min(1.5f, Math.min(w / 340f, h / 140f)));
    }

    /** Chiều cao "ảo" sau khi quy về bố cục rộng 340dp; dùng để chọn bố cục thấp hay cao. */
    public static float chieuCaoAo(float w, float h) {
        return h / heSo(w, h);
    }

    /** Cạnh nút làm mới của widget đồng hồ, dp thật. */
    public static final float CANH_NUT = 26f;

    /**
     * Vị trí nút làm mới của widget đồng hồ, dp thật (góc trên-trái của nút): góc dưới phải ô thời tiết.
     * Trả về {trái, trên}.
     */
    public static float[] nutDongHo(float w, float h) {
        float s = heSo(w, h);
        float wv = w / s, hv = h / s;
        float k = Math.max(0f, Math.min(1f, (hv - 140f) / 90f));
        float duoi = hv - (46f + 12f * k) - 3f;
        return new float[]{(wv - 16f - 4f) * s - CANH_NUT, (duoi - 4f) * s - CANH_NUT};
    }

    private void veDongHo(float w, float h, WidgetDuLieu d) {
        float s = heSo(w, h);
        c.save();
        c.scale(s, s);
        veDongHoAo(w / s, h / s, d);
        c.restore();
    }

    private void veDongHoAo(float w, float h, WidgetDuLieu d) {
        float pd = 16;
        ThongTinNgay t = d.hom;
        nen(w, h, 24);
        // Cỡ mọi thứ nở dần theo chiều cao để không còn khoảng trống: k = 0 (thấp) … 1 (cao)
        float k = Math.max(0f, Math.min(1f, (h - 140f) / 90f));
        float cao = 46f + 12f * k;          // chiều cao dải tuần
        float yS = h - cao;                  // mép trên dải tuần
        float g = 1.12f + 0.05f * k;         // hệ số chữ khối ngày
        // Giờ: khung 50% rộng × (40% | 52%) cao, chữ tự co, canh giữa theo chiều dọc.
        // Độ đậm (Nhạt/Vừa/Đậm) và cỡ chữ (Nhỏ/Vừa/Lớn) theo Cài đặt, chỉ dùng cho ảnh xem trước
        // trong app — widget thật dùng TextClock + setTextAppearance/autoSize riêng.
        Typeface tfGio = d.dongHoDam <= 0 ? LIGHT : d.dongHoDam >= 2 ? BOLD : MED;
        float heSoCo = d.dongHoCo <= 0 ? 0.82f : d.dongHoCo >= 2 ? 1.2f : 1f;
        float bw = w * TI_LE_RONG_GIO, bh = h * tiLeKhungGio(h);
        float rongMot = rongChu(gio(d), 1f, tfGio);   // bề rộng chữ giờ ở cỡ 1
        float coToiDaKhung = Math.min((bw - 14f - 8f) / rongMot, (bh - 2f) / 1.172f);   // trần do khung cho phép
        float co = Math.min(coToiDaKhung, 72f * heSoCo);
        if (d.veGio) {
            float dinhDong = (bh + 2f - 1.172f * co) / 2f;
            chu(gio(d), 14f, dinhDong + 0.928f * co, co, m.chu, tfGio, Paint.Align.LEFT, 0);
        }
        // Cột phải (theo mẫu): nhiệt độ lớn ở góc trên phải, nơi ở hai dòng bên trái nó,
        // ô thời tiết ở dưới. Nút làm mới nằm ở góc dưới phải của ô thời tiết (xem nutDongHo).
        float x0 = w * TI_LE_RONG_GIO;
        boolean coTT = d.hienThoiTiet && d.coThoiTiet;
        float duoi = yS - 3f;                              // đáy ô = đáy dòng Âm lịch
        if (coTT) {
            float coT = 31f + 8f * k;
            String nhiet = d.nhiet + "°";
            float rongT = rongChu(nhiet, coT, LIGHT);
            chu(nhiet, w - pd, 10f + 0.74f * coT, coT, m.chu, LIGHT, Paint.Align.RIGHT, 0);
            // Nơi ở: đủ cao thì tách hai dòng ở dấu phẩy cuối ("Xã X," / "Tỉnh"), chữ to nhưng không bị cắt
            boolean haiDong = h >= 132f && d.viTri.lastIndexOf(", ") > 0;
            float rongViTri = w - pd - x0 - 11 - rongT - 6;
            if (haiDong) {
                int cat = d.viTri.lastIndexOf(", ");
                diemXanh(x0 + 3.5f, 15);
                String xa = d.viTri.substring(0, cat + 1), tinh = d.viTri.substring(cat + 2);
                float cv = Math.min(14.5f, 14.5f * rongViTri / Math.max(rongChu(xa, 14.5f, MED), rongChu(tinh, 14.5f, MED)) * 0.97f);
                chu(xa, x0 + 11, 20, cv, m.chu, MED, Paint.Align.LEFT, rongViTri);
                chu(tinh, x0 + 11, 37, cv, m.chu, MED, Paint.Align.LEFT, rongViTri);
            } else {
                diemXanh(x0 + 3.5f, 16);
                chu(d.viTri, x0 + 11, 21, 14f, m.chu, MED, Paint.Align.LEFT, rongViTri);
            }
            float top = Math.max(haiDong ? 46f : 36f, duoi - (50f + 46f * k));
            float day = duoi - top;
            float giua = top + day / 2;
            p.reset();
            p.setAntiAlias(true);
            p.setColor(m.rai);
            c.drawRoundRect(x0, top, w - pd, top + day, 14, 14, p);
            float ic = Math.min(34f + 8f * k, day - 12f);
            VeThoiTiet.ve(c, MaThoiTiet.loai(d.ma), d.banNgay, x0 + 8 + ic / 2, giua, ic);
            float tx = x0 + 8 + ic + 7;
            float rongTT = w - pd - 7 - tx;
            // Ô giờ không còn nhiệt độ lớn nên chữ được cả bề ngang: không bao giờ bị cắt
            String khoang = d.thap + "°–" + d.cao + "°";
            String mua = "Mưa " + d.mua + "%";
            String dongHai = khoang + " · " + mua;
            float rongCuoi = rongTT - 26f;     // dòng cuối chừa chỗ cho nút làm mới ở góc dưới phải ô
            boolean vuaCapNhat = rongChu("Cập nhật " + d.luc, 10.5f, REG) <= rongCuoi;
            java.util.ArrayList<String> dong = new java.util.ArrayList<>();
            dong.add(d.moTa);
            if (rongChu(dongHai, 10.5f, REG) <= rongCuoi) {
                dong.add(dongHai);
            } else {
                dong.add(khoang);
                dong.add(mua);
            }
            if (vuaCapNhat && day >= 58f && dong.size() < 3) dong.add("Cập nhật " + d.luc);
            else if (vuaCapNhat && day >= 70f && dong.size() < 4) dong.add("Cập nhật " + d.luc);
            float cm = 14f + 1.5f * k;
            float cach = day >= 70f ? 16f : 14f;
            float y0 = giua - (dong.size() - 1) * cach / 2f + 4f;
            for (int i = 0; i < dong.size(); i++) {
                chu(dong.get(i), tx, y0 + i * cach, i == 0 ? cm : 10.5f, i == 0 ? m.chu : m.chuPhu, i == 0 ? MED : REG,
                        Paint.Align.LEFT, rongTT);
            }
        }
        float toiDaTrai = (coTT ? x0 : w) - pd - 6;
        float toiDaAm = toiDaTrai;
        chu(TiengViet.thu(t.duong) + ", " + TiengViet.ngayThang(t.duong), pd, yS - 5 - 15 * g, 15 * g, m.chu, BOLD,
                Paint.Align.LEFT, toiDaTrai);
        chu("Âm lịch: " + t.am.ngay + " " + TiengViet.thangAm(t.am), pd, yS - 5, 12.5f * g, m.chuPhu, REG,
                Paint.Align.LEFT, toiDaAm);
        // Dải tuần
        List<LuoiThang.O> tuan = d.tuan;
        float cot = (w - 2 * 8f) / 7;
        float f = cao / 46f;
        for (int i = 0; i < 7 && i < tuan.size(); i++) {
            LuoiThang.O o = tuan.get(i);
            float cx = 8 + cot * i + cot / 2;
            boolean homNay = o.ngay.equals(t.duong);
            if (homNay) {
                p.reset();
                p.setAntiAlias(true);
                p.setColor(WidgetMau.alpha(m.chu, m.kieu == WidgetMau.SANG ? 0.10f : 0.26f));
                c.drawRoundRect(cx - cot / 2 + 2, yS - 3, cx + cot / 2 - 2, h - 3, 12, 12, p);
            }
            boolean cn = o.ngay.getDayOfWeek() == DayOfWeek.SUNDAY;
            chu(TiengViet.thuNgan(o.ngay.getDayOfWeek()), cx, h - 36 * f, 10 * f, cn ? m.chuCN : m.chuPhu, REG, Paint.Align.CENTER, 0);
            chu(String.valueOf(o.ngay.getDayOfMonth()), cx, h - 20 * f, 16 * f, cn ? m.chuCN : m.chu, BOLD, Paint.Align.CENTER, 0);
            chu(o.mung1 ? o.nhanAm : String.valueOf(o.am.ngay), cx, h - 8 * f, 8.5f * f,
                    (o.mung1 || o.ram) ? WidgetMau.VANG : m.chuPhu, REG, Paint.Align.CENTER, 0);
        }
    }

    // --------------------------------------------------------------- 4×2 tờ lịch

    private void veToLich(float w, float h, WidgetDuLieu d) {
        float pd = 12;
        ThongTinNgay t = d.hom;
        nen(w, h, 24);
        boolean coGio = d.hienGioHD;
        float cao = coGio ? h * 0.54f : h - 2 * pd;
        // Tờ lịch bên trái
        float tw = 74;
        RectF to = new RectF(pd, pd, pd + tw, pd + cao);
        p.reset();
        p.setAntiAlias(true);
        p.setShader(new LinearGradient(to.left, to.top, to.right, to.bottom, WidgetMau.F_HONG, WidgetMau.F_TIM, Shader.TileMode.CLAMP));
        c.drawRoundRect(to, 16, 16, p);
        float tcx = to.centerX();
        chu("THÁNG " + t.duong.getMonthValue(), tcx, to.top + 17, 9.5f, 0xE6FFFFFF, MED, Paint.Align.CENTER, tw - 8, 0.12f);
        float so = Math.min(cao * 0.5f, 44f);
        chu(String.valueOf(t.duong.getDayOfMonth()), tcx, to.top + 20 + so * 0.9f, so, 0xFFFFFFFF, BOLD, Paint.Align.CENTER, tw - 8);
        chu(TiengViet.thu(t.duong), tcx, to.bottom - 10, 12, 0xFFFFFFFF, MED, Paint.Align.CENTER, tw - 8);
        // Vòng trăng + chữ
        boolean coTT = d.hienThoiTiet && d.coThoiTiet;
        float ringCx = to.right + 30;
        float cy = pd + cao / 2;
        vong(ringCx, cy, 19, 5, tuoiTrang(t.am), m.rai, 0xFFFFFFFF);
        chu(String.valueOf(t.am.ngay), ringCx, cy + 6.5f, 18, m.chu, BOLD, Paint.Align.CENTER, 0);
        float tx = ringCx + 31;
        float rongPhai = coTT ? 50f : 8f;
        float toiDa = w - pd - rongPhai - tx;
        chu("Âm lịch " + TiengViet.ngayThangAm(t.am), tx, cy - 9, 16.5f, m.chu, BOLD, Paint.Align.LEFT, toiDa);
        chu(AmLich.CAN[t.canNgay] + " " + AmLich.CHI[t.chiNgay] + " · " + AmLich.CAN[t.canThang] + " " + AmLich.CHI[t.chiThang],
                tx, cy + 7, 10.5f, m.chuPhu, REG, Paint.Align.LEFT, toiDa);
        chipHoangDao(tx, cy + 16, 19, 10, t, toiDa);
        if (coTT) {
            VeThoiTiet.ve(c, MaThoiTiet.loai(d.ma), d.banNgay, w - pd - 20, cy - 2, 32);
            chu(d.nhiet + "°", w - pd - 1, cy + 30, 20, m.chu, MED, Paint.Align.RIGHT, 0);
        }
        // Dải giờ hoàng đạo
        if (coGio) {
            float y0 = pd + cao + 16;
            chu("Giờ hoàng đạo", pd + 2, y0, 11, m.chu, BOLD, Paint.Align.LEFT, 0);
            GioLogic.KetQua k = d.ketTiep;
            String s = k == null ? "hết giờ hoàng đạo hôm nay"
                    : (k.dangTrong ? "đang: " : "kế tiếp: ") + k.gio.tenChi() + " " + khoangGio(k.gio) + " · "
                    + (k.dangTrong ? "còn " : "sau ") + GioLogic.chuPhut(k.phut);
            chu(s, w - pd - 2, y0, 10, m.chuPhu, REG, Paint.Align.RIGHT, w * 0.6f);
            dai12(pd + 2, y0 + 7, w - 2 * pd - 4, 9, d, 8.5f);
        }
    }

    /** Dải 12 giờ Tý…Hợi, giờ hoàng đạo tô vàng, kim chỉ giờ hiện tại, chữ tên giờ bên dưới. */
    private void dai12(float x, float y, float rong, float cao, WidgetDuLieu d, float coChu) {
        boolean[] hd = laHoangDao(d.hom);
        float o = rong / 12;
        for (int i = 0; i < 12; i++) {
            p.reset();
            p.setAntiAlias(true);
            p.setColor(hd[i] ? WidgetMau.VANG : m.rai);
            c.drawRoundRect(x + o * i + 1, y, x + o * (i + 1) - 1, y + cao, 3.5f, 3.5f, p);
            chu(AmLich.CHI[i], x + o * i + o / 2, y + cao + coChu + 2, coChu, m.chuPhu, REG, Paint.Align.CENTER, o);
        }
        float kx = x + (float) (GioLogic.viTriTrenDai(d.bayGio.toLocalTime()) * o);
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.2f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(m.chu);
        c.drawLine(kx, y - 3, kx, y + cao + 3, p);
    }

    // --------------------------------------------------------------- 4×4 tháng

    private void veThang(float w, float h, WidgetDuLieu d) {
        float pd = 16;
        ThongTinNgay t = d.hom;
        nen(w, h, 26);
        boolean coTT = d.hienThoiTiet && d.coThoiTiet;
        float traiToiDa = coTT ? w * 0.54f : w - 2 * pd;
        chu(TiengViet.thu(t.duong) + ", " + TiengViet.ngayThang(t.duong), pd, 30, 19, m.chu, BOLD, Paint.Align.LEFT, traiToiDa);
        chu("Âm lịch: " + t.am.ngay + " " + TiengViet.thangAm(t.am) + " · " + AmLich.CAN[t.canNgay] + " " + AmLich.CHI[t.chiNgay],
                pd, 47, 11.5f, m.chuPhu, REG, Paint.Align.LEFT, traiToiDa);
        if (coTT) {
            diemXanh(pd + 3.5f, 58);
            chu(d.viTri, pd + 11, 62, 11, m.chuPhu, REG, Paint.Align.LEFT, traiToiDa);
            VeThoiTiet.ve(c, MaThoiTiet.loai(d.ma), d.banNgay, w - pd - 84, 42, 36);
            chu(d.nhiet + "°", w - pd, 52, 28, m.chu, LIGHT, Paint.Align.RIGHT, 0);
            chu(d.moTa + " · " + d.thap + "°–" + d.cao + "°", w - pd, 65, 10.5f, m.chuPhu, REG, Paint.Align.RIGHT, w * 0.4f);
        }
        p.reset();
        p.setAntiAlias(true);
        p.setStrokeWidth(1f);
        p.setColor(m.duongKe);
        c.drawLine(pd, 70, w - pd, 70, p);

        YearMonth ym = YearMonth.from(t.duong);
        NgayAm giua = AmLich.sangAm(ym.atDay(15));
        chu("Tháng " + ym.getMonthValue() + " · " + ym.getYear(), pd, 89, 13, m.chu, BOLD, Paint.Align.LEFT, 0);
        chu("Tháng " + giua.thang + " ÂL · năm " + AmLich.CAN[Math.floorMod(giua.nam + 6, 10)] + " " + AmLich.CHI[Math.floorMod(giua.nam + 8, 12)],
                w - pd, 89, 10.5f, m.chuPhu, REG, Paint.Align.RIGHT, w * 0.55f);

        List<LuoiThang.O> luoi = LuoiThang.tao(ym);
        int hang = luoi.size() / 7;
        float cot = (w - 2 * 10f) / 7;
        float dauLuoi = 113;
        float duoiLuoi = h - 66f;
        float caoHang = (duoiLuoi - dauLuoi) / hang;
        for (int i = 0; i < 7; i++) {
            DayOfWeek dw = DayOfWeek.of(i + 1);
            chu(TiengViet.thuNgan(dw), 10 + cot * i + cot / 2, 104, 10.5f, dw == DayOfWeek.SUNDAY ? m.chuCN : m.chuPhu, REG,
                    Paint.Align.CENTER, 0);
        }
        float coSo = hang >= 6 ? 11.5f : 13.5f;
        float coAm = hang >= 6 ? 7.5f : 8.5f;
        for (int r = 0; r < hang; r++) {
            for (int k = 0; k < 7; k++) {
                LuoiThang.O o = luoi.get(r * 7 + k);
                float cx = 10 + cot * k + cot / 2;
                float top = dauLuoi + caoHang * r;
                boolean homNay = o.ngay.equals(t.duong);
                if (homNay) {
                    p.reset();
                    p.setAntiAlias(true);
                    p.setColor(WidgetMau.alpha(m.chu, m.kieu == WidgetMau.SANG ? 0.10f : 0.26f));
                    c.drawRoundRect(cx - cot / 2 + 2, top + 0.5f, cx + cot / 2 - 2, top + caoHang - 0.5f, 10, 10, p);
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(1f);
                    p.setColor(WidgetMau.alpha(m.chu, 0.45f));
                    c.drawRoundRect(cx - cot / 2 + 2, top + 0.5f, cx + cot / 2 - 2, top + caoHang - 0.5f, 10, 10, p);
                }
                boolean cn = o.ngay.getDayOfWeek() == DayOfWeek.SUNDAY;
                float mo = o.trongThang ? 1f : 0.42f;
                int mauSo = WidgetMau.alpha(cn ? m.chuCN : m.chu, mo);
                int mauAm = (o.mung1 || o.ram) ? WidgetMau.alpha(WidgetMau.VANG, o.trongThang ? 1f : 0.6f) : WidgetMau.alpha(m.chuPhu, mo);
                chu(String.valueOf(o.ngay.getDayOfMonth()), cx, top + caoHang * 0.52f, coSo, mauSo, BOLD, Paint.Align.CENTER, 0);
                chu(o.nhanAm, cx, top + caoHang * 0.52f + coAm + 2.5f, coAm, mauAm, REG, Paint.Align.CENTER, cot - 2);
            }
        }
        // Chip phía dưới
        float cx = pd;
        float cy = h - 60;
        boolean xuong = false;
        for (int i = 0; i < d.chipNgay.size() + 1; i++) {
            String s;
            boolean vang = false;
            if (i == 0) {
                s = t.loaiNgay() + " · " + t.sao;
                vang = t.hoangDao;
            } else {
                s = d.chipNgay.get(i - 1);
            }
            float rong = rongChu(s, 10.5f, MED) + 18;
            if (cx + rong > w - pd) {
                if (xuong) break;
                xuong = true;
                cx = pd;
                cy += 23;
            }
            if (cy + 20 > h - 8) break;
            chip(s, cx, cy, 20, 10.5f, vang ? WidgetMau.alpha(WidgetMau.VANG, 0.95f) : m.chip, vang ? WidgetMau.NAVY : m.chu);
            cx += rong + 6;
        }
    }
}
