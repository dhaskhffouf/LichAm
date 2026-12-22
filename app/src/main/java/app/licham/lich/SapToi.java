package app.licham.lich;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Danh sách "Sắp tới" và "Lễ Tết sắp tới" cho màn Hôm nay và tab Sự kiện. */
public final class SapToi {
    private SapToi() {}

    public static final class Muc {
        public final LocalDate ngay;
        public final String ten;
        /** Có ít nhất một sự kiện của người dùng trong ngày này. */
        public final boolean suKienRieng;
        public final int conNgay;

        Muc(LocalDate ngay, String ten, boolean suKienRieng, int conNgay) {
            this.ngay = ngay;
            this.ten = ten;
            this.suKienRieng = suKienRieng;
            this.conNgay = conNgay;
        }
    }

    private static final class Gop {
        final List<String> ten = new ArrayList<>();
        boolean rieng;
    }

    /**
     * Các mốc trong soNgay ngày tới (từ tu): tiết khí, mùng 1, Rằm, ngày lễ (nếu coLe) và sự kiện của người dùng.
     * Cùng một ngày thì gộp thành một dòng.
     */
    public static List<Muc> tao(List<SuKien> nguoiDung, boolean coLe, LocalDate tu, int soNgay) {
        Map<LocalDate, Gop> theoNgay = new LinkedHashMap<>();
        for (int i = 0; i < soNgay; i++) {
            LocalDate d = tu.plusDays(i);
            Gop g = null;
            String tiet = AmLich.tietKhiHomNay(d);
            NgayAm am = AmLich.sangAm(d);
            if (tiet != null || am.ngay == 1 || am.ngay == 15) {
                g = new Gop();
                if (tiet != null) g.ten.add(tiet);
                if (am.ngay == 1) g.ten.add("Mùng 1 " + TiengViet.thangAm(am));
                if (am.ngay == 15) g.ten.add("Rằm " + TiengViet.thangAm(am));
                theoNgay.put(d, g);
            }
        }
        if (coLe) {
            for (SuKien le : NgayLe.tatCa()) them(theoNgay, le, tu, soNgay, false);
        }
        for (SuKien s : nguoiDung) them(theoNgay, s, tu, soNgay, true);

        List<Muc> kq = new ArrayList<>();
        for (Map.Entry<LocalDate, Gop> e : theoNgay.entrySet()) {
            String ten = String.join(" · ", e.getValue().ten);
            kq.add(new Muc(e.getKey(), ten, e.getValue().rieng, (int) ChronoUnit.DAYS.between(tu, e.getKey())));
        }
        Collections.sort(kq, new Comparator<Muc>() {
            @Override
            public int compare(Muc a, Muc b) {
                return a.ngay.compareTo(b.ngay);
            }
        });
        return kq;
    }

    private static void them(Map<LocalDate, Gop> m, SuKien s, LocalDate tu, int soNgay, boolean rieng) {
        LocalDate d = SuKienLogic.lanXuatHien(s, tu);
        if (d == null || ChronoUnit.DAYS.between(tu, d) >= soNgay) return;
        Gop g = m.get(d);
        if (g == null) {
            g = new Gop();
            m.put(d, g);
        }
        g.ten.add(rieng && s.am ? s.ten + " · " + s.ngay + "/" + s.thang + " ÂL" : s.ten);
        if (rieng) g.rieng = true;
    }

    /** Các dịp lớn kế tiếp (Tết, lễ lớn), sắp theo ngày, tối đa n dòng. */
    public static List<Muc> leLonSapToi(LocalDate tu, int n) {
        List<Muc> kq = new ArrayList<>();
        for (SuKien le : NgayLe.lon()) {
            LocalDate d = SuKienLogic.lanXuatHien(le, tu);
            if (d != null) kq.add(new Muc(d, le.ten, false, (int) ChronoUnit.DAYS.between(tu, d)));
        }
        Collections.sort(kq, new Comparator<Muc>() {
            @Override
            public int compare(Muc a, Muc b) {
                return a.ngay.compareTo(b.ngay);
            }
        });
        return kq.size() > n ? new ArrayList<>(kq.subList(0, n)) : kq;
    }

    /** Tên các ngày lễ rơi vào đúng ngày d, dùng cho chi tiết ngày và chấm trên lịch. */
    public static List<String> leTrongNgay(LocalDate d) {
        List<String> kq = new ArrayList<>();
        for (SuKien le : NgayLe.tatCa()) if (SuKienLogic.xayRaVao(le, d)) kq.add(le.ten);
        return kq;
    }
}
