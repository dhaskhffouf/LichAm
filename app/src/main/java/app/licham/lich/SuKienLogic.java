package app.licham.lich;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Tính ngày xảy ra của sự kiện (dương hoặc âm, lặp năm hoặc một lần) và các lần nhắc cần bắn. */
public final class SuKienLogic {
    private SuKienLogic() {}

    private static LocalDate duongTrongNam(int ngay, int thang, int nam) {
        int dai = YearMonth.of(nam, thang).lengthOfMonth();
        return LocalDate.of(nam, thang, Math.min(ngay, dai)); // 29/2 năm thường lùi về 28/2
    }

    private static LocalDate amTrongNam(SuKien s, int namAm, boolean nhuan) {
        LocalDate d = AmLich.sangDuong(s.ngay, s.thang, namAm, nhuan);
        if (d == null && s.ngay == 30) d = AmLich.sangDuong(29, s.thang, namAm, nhuan); // tháng thiếu: lùi về 29
        return d;
    }

    private static LocalDate ngayCuThe(SuKien s, int nam) {
        if (!s.am) return duongTrongNam(s.ngay, s.thang, nam);
        return amTrongNam(s, nam, s.nam != 0 && s.nhuan);
    }

    /** Lần xảy ra gần nhất từ ngày tu trở đi (kể cả đúng ngày tu), null nếu đã qua hẳn. */
    public static LocalDate lanXuatHien(SuKien s, LocalDate tu) {
        if (s.nam != 0) {
            LocalDate d = ngayCuThe(s, s.nam);
            return d != null && !d.isBefore(tu) ? d : null;
        }
        if (!s.am) {
            for (int y = tu.getYear(); y <= tu.getYear() + 1; y++) {
                LocalDate d = duongTrongNam(s.ngay, s.thang, y);
                if (!d.isBefore(tu)) return d;
            }
            return null;
        }
        int namAm = AmLich.sangAm(tu).nam;
        for (int y = namAm; y <= namAm + 2; y++) {
            LocalDate d = amTrongNam(s, y, false);
            if (d != null && !d.isBefore(tu)) return d;
        }
        return null;
    }

    public static boolean xayRaVao(SuKien s, LocalDate d) {
        return d.equals(lanXuatHien(s, d));
    }

    /** Còn bao nhiêu ngày đến lần tới, -1 nếu không còn lần nào. */
    public static int conNgay(SuKien s, LocalDate homNay) {
        LocalDate d = lanXuatHien(s, homNay);
        return d == null ? -1 : (int) ChronoUnit.DAYS.between(homNay, d);
    }

    // ------------------------------------------------------------------ nhắc

    public static final class Nhac {
        /** Khóa chống nhắc lặp: mỗi khóa chỉ bắn một lần. */
        public final String khoa;
        public final String tieuDe;
        public final String noiDung;

        Nhac(String khoa, String tieuDe, String noiDung) {
            this.khoa = khoa;
            this.tieuDe = tieuDe;
            this.noiDung = noiDung;
        }
    }

    /**
     * Các lần nhắc đã đến giờ: nhắc trước n ngày (một lần) và nhắc đúng ngày.
     * Người gọi tự ghi nhớ các khóa đã bắn.
     */
    public static List<Nhac> nhacDenHan(List<SuKien> ds, LocalDate homNay, int phutHienTai) {
        List<Nhac> kq = new ArrayList<>();
        for (SuKien s : ds) {
            if (phutHienTai < s.gioNhac) continue;
            LocalDate d = lanXuatHien(s, homNay);
            if (d == null) continue;
            int con = (int) ChronoUnit.DAYS.between(homNay, d);
            String mo = (s.am ? "Âm lịch " : "") + s.ngayText() + (s.ghiChu.isEmpty() ? "" : " · " + s.ghiChu);
            if (con == 0) {
                kq.add(new Nhac(s.id + "|" + d + "|0", "Hôm nay: " + s.ten, mo));
            } else if (s.nhacTruoc > 0 && con <= s.nhacTruoc) {
                kq.add(new Nhac(s.id + "|" + d + "|" + s.nhacTruoc,
                        "Còn " + con + " ngày: " + s.ten, mo + " · " + TiengViet.ngayDayDu(d)));
            }
        }
        return kq;
    }

    /** Nhắc mùng 1 và Rằm lúc gioNhac (phút trong ngày). */
    public static Nhac nhacMungMotRam(LocalDate homNay, int phutHienTai, int gioNhac) {
        if (phutHienTai < gioNhac) return null;
        NgayAm am = AmLich.sangAm(homNay);
        if (am.ngay != 1 && am.ngay != 15) return null;
        String ten = (am.ngay == 1 ? "Mùng 1 " : "Rằm ") + TiengViet.thangAm(am);
        return new Nhac("mr|" + homNay, ten, "Hôm nay " + TiengViet.ngayDayDu(homNay));
    }
}
