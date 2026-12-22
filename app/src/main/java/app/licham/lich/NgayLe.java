package app.licham.lich;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Ngày lễ và Tết có sẵn. */
public final class NgayLe {
    private NgayLe() {}

    private static SuKien le(String ten, boolean am, int ngay, int thang) {
        return new SuKien("le:" + (am ? "a" : "d") + thang + "-" + ngay, ten, "", am, ngay, thang, 0, false, 0, 450);
    }

    private static final List<SuKien> TAT_CA;
    private static final List<SuKien> LON;

    static {
        List<SuKien> l = new ArrayList<>();
        List<SuKien> lon = new ArrayList<>();
        // Dương lịch
        SuKien tetDuong = le("Tết Dương lịch", false, 1, 1);
        l.add(tetDuong); lon.add(tetDuong);
        l.add(le("Quốc tế Phụ nữ", false, 8, 3));
        SuKien giaiPhong = le("Ngày Giải phóng miền Nam", false, 30, 4);
        l.add(giaiPhong); lon.add(giaiPhong);
        SuKien laoDong = le("Quốc tế Lao động", false, 1, 5);
        l.add(laoDong); lon.add(laoDong);
        l.add(le("Quốc tế Thiếu nhi", false, 1, 6));
        l.add(le("Ngày Thương binh Liệt sĩ", false, 27, 7));
        SuKien quocKhanh = le("Quốc khánh", false, 2, 9);
        l.add(quocKhanh); lon.add(quocKhanh);
        l.add(le("Ngày Giải phóng Thủ đô", false, 10, 10));
        l.add(le("Ngày Phụ nữ Việt Nam", false, 20, 10));
        l.add(le("Ngày Nhà giáo Việt Nam", false, 20, 11));
        l.add(le("Ngày thành lập Quân đội nhân dân", false, 22, 12));
        l.add(le("Đêm Giáng sinh", false, 24, 12));
        SuKien giangSinh = le("Giáng sinh", false, 25, 12);
        l.add(giangSinh); lon.add(giangSinh);
        // Âm lịch
        SuKien tet = le("Tết Nguyên đán", true, 1, 1);
        l.add(tet); lon.add(tet);
        l.add(le("Mùng 2 Tết", true, 2, 1));
        l.add(le("Mùng 3 Tết", true, 3, 1));
        l.add(le("Rằm tháng Giêng", true, 15, 1));
        l.add(le("Tết Hàn thực", true, 3, 3));
        SuKien gioTo = le("Giỗ Tổ Hùng Vương", true, 10, 3);
        l.add(gioTo); lon.add(gioTo);
        l.add(le("Lễ Phật Đản", true, 15, 4));
        l.add(le("Tết Đoan Ngọ", true, 5, 5));
        l.add(le("Lễ Vu Lan", true, 15, 7));
        SuKien trungThu = le("Tết Trung thu", true, 15, 8);
        l.add(trungThu); lon.add(trungThu);
        l.add(le("Ông Táo chầu trời", true, 23, 12));
        TAT_CA = Collections.unmodifiableList(l);
        LON = Collections.unmodifiableList(lon);
    }

    public static List<SuKien> tatCa() { return TAT_CA; }

    /** Các dịp lớn, dùng cho danh sách "Lễ Tết sắp tới". */
    public static List<SuKien> lon() { return LON; }
}
