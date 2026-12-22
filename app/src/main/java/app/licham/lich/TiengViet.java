package app.licham.lich;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** Chữ tiếng Việt cho ngày tháng, không phụ thuộc ngôn ngữ của máy. */
public final class TiengViet {
    private TiengViet() {}

    private static final String[] THU = {"Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ nhật"};
    private static final String[] THU_NGAN = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};

    public static String thu(LocalDate d) {
        return THU[d.getDayOfWeek().getValue() - 1];
    }

    public static String thuNgan(DayOfWeek w) {
        return THU_NGAN[w.getValue() - 1];
    }

    /** "22 tháng 12". */
    public static String ngayThang(LocalDate d) {
        return d.getDayOfMonth() + " tháng " + d.getMonthValue();
    }

    /** "22/12/2026". */
    public static String ngayDayDu(LocalDate d) {
        return d.getDayOfMonth() + "/" + d.getMonthValue() + "/" + d.getYear();
    }

    /** "tháng 11" hoặc "tháng 6 nhuận". */
    public static String thangAm(NgayAm a) {
        return "tháng " + a.thang + (a.nhuan ? " nhuận" : "");
    }

    /** "14/11" cho ngày âm, "14/6N" nếu tháng nhuận. */
    public static String ngayThangAm(NgayAm a) {
        return a.ngay + "/" + a.thang + (a.nhuan ? "N" : "");
    }
}
