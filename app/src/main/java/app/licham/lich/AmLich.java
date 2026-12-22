package app.licham.lich;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Lõi âm lịch Việt Nam, múi giờ GMT+7. Thuật toán của Hồ Ngọc Đức
 * (tính ngày sóc và kinh độ Mặt Trời), không cần dữ liệu tra bảng nên đúng cho nhiều thế kỷ.
 *
 * Chỉ là toán, không đụng Android: chạy và test được bằng JUnit thường.
 */
public final class AmLich {
    private AmLich() {}

    public static final int MUI_GIO = 7;

    public static final String[] CAN = {"Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý"};
    public static final String[] CHI = {"Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"};

    /** 24 tiết khí, bắt đầu từ Xuân phân (kinh độ Mặt Trời 0°), mỗi tiết 15°. */
    public static final String[] TIET_KHI = {
            "Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ", "Tiểu mãn", "Mang chủng",
            "Hạ chí", "Tiểu thử", "Đại thử", "Lập thu", "Xử thử", "Bạch lộ",
            "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông", "Tiểu tuyết", "Đại tuyết",
            "Đông chí", "Tiểu hàn", "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập"};

    /** 12 trực sao; các sao ở vị trí 0, 1, 4, 5, 7, 10 là hoàng đạo. */
    private static final String[] SAO = {
            "Thanh Long", "Minh Đường", "Thiên Hình", "Chu Tước", "Kim Quỹ", "Bảo Quang",
            "Bạch Hổ", "Ngọc Đường", "Thiên Lao", "Huyền Vũ", "Tư Mệnh", "Câu Trận"};
    private static final boolean[] LA_HOANG_DAO = {
            true, true, false, false, true, true, false, true, false, false, true, false};

    /** Chi của ngày → các giờ hoàng đạo (theo thứ tự chi giờ). Hai chi cách nhau 6 dùng chung một dãy. */
    private static final int[][] GIO_HOANG_DAO = {
            {0, 1, 3, 6, 8, 9},
            {2, 3, 5, 8, 10, 11},
            {0, 1, 4, 5, 7, 10},
            {0, 2, 3, 6, 7, 9},
            {2, 4, 5, 8, 9, 11},
            {1, 4, 6, 7, 10, 11}};

    /** Tháng âm 1..12 → vị trí sao khởi đầu (Thanh Long) trong vòng chi. */
    private static final int[] SAO_KHOI = {0, 0, 2, 4, 6, 8, 10, 0, 2, 4, 6, 8, 10};

    private static final double CHU_KY_SOC = 29.530588853;
    private static final double MOC_SOC = 2415021.076998695;

    // ---------------------------------------------------------------- ngày Julius

    /** Số ngày Julius của một ngày dương lịch (lịch Gregory, trước 1582 dùng lịch Julius). */
    static int jdTuNgay(int dd, int mm, int yy) {
        int a = (14 - mm) / 12;
        int y = yy + 4800 - a;
        int m = mm + 12 * a - 3;
        int jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045;
        if (jd < 2299161) {
            jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083;
        }
        return jd;
    }

    static LocalDate ngayTuJd(int jd) {
        int b, c;
        if (jd > 2299160) {
            int a = jd + 32044;
            b = (4 * a + 3) / 146097;
            c = a - (b * 146097) / 4;
        } else {
            b = 0;
            c = jd + 32082;
        }
        int d = (4 * c + 3) / 1461;
        int e = c - (1461 * d) / 4;
        int m = (5 * e + 2) / 153;
        int ngay = e - (153 * m + 2) / 5 + 1;
        int thang = m + 3 - 12 * (m / 10);
        int nam = b * 100 + d - 4800 + m / 10;
        return LocalDate.of(nam, thang, ngay);
    }

    private static int san(double x) {
        return (int) Math.floor(x);
    }

    // ------------------------------------------------------------- thiên văn

    /** Thời điểm (ngày Julius) của ngày sóc thứ k tính từ 1/1/1900. */
    static double ngaySoc(int k) {
        double dr = Math.PI / 180;
        double T = k / 1236.85;
        double T2 = T * T;
        double T3 = T2 * T;
        double jd1 = 2415020.75933 + CHU_KY_SOC * k + 0.0001178 * T2 - 0.000000155 * T3;
        jd1 += 0.00033 * Math.sin((166.56 + 132.87 * T - 0.009173 * T2) * dr);
        double M = 359.2242 + 29.10535608 * k - 0.0000333 * T2 - 0.00000347 * T3;
        double Mpr = 306.0253 + 385.81691806 * k + 0.0107306 * T2 + 0.00001236 * T3;
        double F = 21.2964 + 390.67050646 * k - 0.0016528 * T2 - 0.00000239 * T3;
        double c1 = (0.1734 - 0.000393 * T) * Math.sin(M * dr) + 0.0021 * Math.sin(2 * dr * M);
        c1 -= 0.4068 * Math.sin(Mpr * dr) - 0.0161 * Math.sin(dr * 2 * Mpr);
        c1 -= 0.0004 * Math.sin(dr * 3 * Mpr);
        c1 += 0.0104 * Math.sin(dr * 2 * F) - 0.0051 * Math.sin(dr * (M + Mpr));
        c1 -= 0.0074 * Math.sin(dr * (M - Mpr)) - 0.0004 * Math.sin(dr * (2 * F + M));
        c1 -= 0.0004 * Math.sin(dr * (2 * F - M)) + 0.0006 * Math.sin(dr * (2 * F + Mpr));
        c1 += 0.0010 * Math.sin(dr * (2 * F - Mpr)) + 0.0005 * Math.sin(dr * (2 * Mpr + M));
        double dt;
        if (T < -11) {
            dt = 0.001 + 0.000839 * T + 0.0002261 * T2 - 0.00000845 * T3 - 0.000000081 * T * T3;
        } else {
            dt = -0.000278 + 0.000265 * T + 0.000262 * T2;
        }
        return jd1 + c1 - dt;
    }

    /** Kinh độ Mặt Trời (radian, 0..2π) tại thời điểm Julius jdn. */
    static double kinhDoMatTroi(double jdn) {
        double T = (jdn - 2451545.0) / 36525;
        double T2 = T * T;
        double dr = Math.PI / 180;
        double M = 357.52910 + 35999.05030 * T - 0.0001559 * T2 - 0.00000048 * T * T2;
        double L0 = 280.46645 + 36000.76983 * T + 0.0003032 * T2;
        double DL = (1.914600 - 0.004817 * T - 0.000014 * T2) * Math.sin(dr * M);
        DL += (0.019993 - 0.000101 * T) * Math.sin(dr * 2 * M) + 0.000290 * Math.sin(dr * 3 * M);
        double L = L0 + DL;
        double omega = 125.04 - 1934.136 * T;
        L = L - 0.00569 - 0.00478 * Math.sin(omega * dr);
        L *= dr;
        return L - Math.PI * 2 * Math.floor(L / (Math.PI * 2));
    }

    /** Mặt Trời đang ở cung nào trong 12 cung (mỗi cung 30°) vào đầu ngày Julius {@code ngay}. */
    private static int cungMatTroi(int ngay) {
        return san(kinhDoMatTroi(ngay - 0.5 - MUI_GIO / 24.0) / Math.PI * 6);
    }

    private static int ngaySocDia(int k) {
        return san(ngaySoc(k) + 0.5 + MUI_GIO / 24.0);
    }

    /** Ngày Julius của mồng 1 tháng 11 âm lịch (tháng chứa Đông chí) của năm dương yy. */
    private static int thang11(int yy) {
        int off = jdTuNgay(31, 12, yy) - 2415021;
        int k = san(off / CHU_KY_SOC);
        int nm = ngaySocDia(k);
        if (cungMatTroi(nm) >= 9) {
            nm = ngaySocDia(k - 1);
        }
        return nm;
    }

    /** Vị trí (tính từ tháng 11) của tháng nhuận trong năm có 13 tháng bắt đầu từ a11. */
    private static int viTriThangNhuan(int a11) {
        int k = san((a11 - MOC_SOC) / CHU_KY_SOC + 0.5);
        int i = 1;
        int cung = cungMatTroi(ngaySocDia(k + i));
        int truoc;
        do {
            truoc = cung;
            i++;
            cung = cungMatTroi(ngaySocDia(k + i));
        } while (cung != truoc && i < 14);
        return i - 1;
    }

    // -------------------------------------------------------- dương ↔ âm

    public static NgayAm sangAm(LocalDate d) {
        int dd = d.getDayOfMonth();
        int mm = d.getMonthValue();
        int yy = d.getYear();
        int ngayJd = jdTuNgay(dd, mm, yy);
        // Ước lượng số sóc rồi chỉnh cho chắc: dauThang là ngày sóc gần nhất không sau ngày này.
        // (Bản gốc chỉ thử k và k+1 nên vài ngày sát giờ sóc, như 7/5/2054, ra "ngày 0".)
        int k = san((ngayJd - MOC_SOC) / CHU_KY_SOC);
        while (ngaySocDia(k + 1) <= ngayJd) k++;
        while (ngaySocDia(k) > ngayJd) k--;
        int dauThang = ngaySocDia(k);
        int a11 = thang11(yy);
        int b11 = a11;
        int namAm;
        if (a11 >= dauThang) {
            namAm = yy;
            a11 = thang11(yy - 1);
        } else {
            namAm = yy + 1;
            b11 = thang11(yy + 1);
        }
        int ngayAm = ngayJd - dauThang + 1;
        int diff = Math.floorDiv(dauThang - a11, 29);
        boolean nhuan = false;
        int thangAm = diff + 11;
        if (b11 - a11 > 365) {
            int viTri = viTriThangNhuan(a11);
            if (diff >= viTri) {
                thangAm = diff + 10;
                if (diff == viTri) nhuan = true;
            }
        }
        if (thangAm > 12) thangAm -= 12;
        if (thangAm >= 11 && diff < 4) namAm -= 1;
        return new NgayAm(ngayAm, thangAm, namAm, nhuan);
    }

    /**
     * Ngày dương của một ngày âm. Trả về null nếu ngày âm không tồn tại
     * (tháng nhuận không có, hoặc ngày 30 của tháng chỉ có 29 ngày).
     */
    public static LocalDate sangDuong(int ngay, int thang, int nam, boolean nhuan) {
        if (ngay < 1 || ngay > 30 || thang < 1 || thang > 12) return null;
        int a11, b11;
        if (thang < 11) {
            a11 = thang11(nam - 1);
            b11 = thang11(nam);
        } else {
            a11 = thang11(nam);
            b11 = thang11(nam + 1);
        }
        int k = san(0.5 + (a11 - MOC_SOC) / CHU_KY_SOC);
        int off = thang - 11;
        if (off < 0) off += 12;
        if (b11 - a11 > 365) {
            int viTri = viTriThangNhuan(a11);
            int thangNhuan = viTri - 2;
            if (thangNhuan < 0) thangNhuan += 12;
            if (nhuan && thang != thangNhuan) return null;
            if (nhuan || off >= viTri) off += 1;
        } else if (nhuan) {
            return null;
        }
        int dauThang = ngaySocDia(k + off);
        int jd = dauThang + ngay - 1;
        LocalDate kq = ngayTuJd(jd);
        // Ngày 30 của tháng thiếu sẽ rơi sang tháng sau: loại.
        NgayAm lai = sangAm(kq);
        return lai.ngay == ngay && lai.thang == thang && lai.nam == nam && lai.nhuan == nhuan ? kq : null;
    }

    /** Tháng nhuận của năm âm {@code nam} (1..12), 0 nếu năm đó không nhuận. */
    public static int thangNhuan(int nam) {
        int a11 = thang11(nam - 1);
        int b11 = thang11(nam);
        if (b11 - a11 > 365) {
            int t = viTriThangNhuan(a11) - 2;
            if (t < 0) t += 12;
            if (t < 11) return t; // 1..10 thuộc năm này; 11, 12 thuộc năm âm trước
        }
        a11 = thang11(nam);
        b11 = thang11(nam + 1);
        if (b11 - a11 > 365) {
            int t = viTriThangNhuan(a11) - 2;
            if (t < 0) t += 12;
            if (t >= 11) return t;
        }
        return 0;
    }

    // ------------------------------------------------------------- can chi

    public static int canNgay(LocalDate d) {
        return Math.floorMod(jdTuNgay(d.getDayOfMonth(), d.getMonthValue(), d.getYear()) + 9, 10);
    }

    public static int chiNgay(LocalDate d) {
        return Math.floorMod(jdTuNgay(d.getDayOfMonth(), d.getMonthValue(), d.getYear()) + 1, 12);
    }

    // ------------------------------------------------------------- tiết khí

    private static int cungTietKhi(double jd, int tz) {
        return san(kinhDoMatTroi(jd - tz / 24.0) / Math.PI * 12);
    }

    /** Tên tiết khí nếu mốc tiết khí rơi vào ngày này, ngược lại null. */
    public static String tietKhiHomNay(LocalDate d) {
        int jd = jdTuNgay(d.getDayOfMonth(), d.getMonthValue(), d.getYear());
        int dau = cungTietKhi(jd - 0.5, MUI_GIO);
        int cuoi = cungTietKhi(jd + 0.5, MUI_GIO);
        return dau != cuoi ? TIET_KHI[cuoi] : null;
    }

    /** Tiết khí đang diễn ra trong ngày này. */
    public static String tietKhiHienTai(LocalDate d) {
        int jd = jdTuNgay(d.getDayOfMonth(), d.getMonthValue(), d.getYear());
        return TIET_KHI[cungTietKhi(jd - 0.5, MUI_GIO)];
    }

    // ----------------------------------------------------- hoàng đạo, giờ

    private static int viTriSao(int thangAm, int chiNgay) {
        return Math.floorMod(chiNgay - SAO_KHOI[thangAm], 12);
    }

    public static List<GioHoangDao> gioHoangDao(int chiNgay) {
        int[] ds = GIO_HOANG_DAO[chiNgay % 6];
        List<GioHoangDao> kq = new ArrayList<>(ds.length);
        for (int chi : ds) kq.add(new GioHoangDao(chi));
        return Collections.unmodifiableList(kq);
    }

    // ------------------------------------------------------------ tổng hợp

    public static ThongTinNgay thongTin(LocalDate d) {
        NgayAm am = sangAm(d);
        int canN = canNgay(d);
        int chiN = chiNgay(d);
        int viTri = viTriSao(am.thang, chiN);
        // Can chi tháng và năm tính theo năm âm, tháng nhuận dùng can chi của tháng trước nó.
        int canThang = Math.floorMod(am.nam * 12 + am.thang + 3, 10);
        int chiThang = Math.floorMod(am.thang + 1, 12);
        int canNam = Math.floorMod(am.nam + 6, 10);
        int chiNam = Math.floorMod(am.nam + 8, 12);
        return new ThongTinNgay(d, am, canN, chiN, canThang, chiThang, canNam, chiNam,
                tietKhiHomNay(d), tietKhiHienTai(d), SAO[viTri], LA_HOANG_DAO[viTri], gioHoangDao(chiN));
    }

    /** Thông tin của từng ngày trong một tháng dương, theo thứ tự ngày. */
    public static List<ThongTinNgay> thang(YearMonth ym) {
        List<ThongTinNgay> kq = new ArrayList<>(ym.lengthOfMonth());
        for (int i = 1; i <= ym.lengthOfMonth(); i++) kq.add(thongTin(ym.atDay(i)));
        return kq;
    }
}
