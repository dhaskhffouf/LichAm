package app.licham.lich;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Lưới lịch tháng (tuần bắt đầu từ thứ Hai), mỗi ô kèm ngày âm. */
public final class LuoiThang {
    private LuoiThang() {}

    public static final class O {
        public final LocalDate ngay;
        public final boolean trongThang;
        public final NgayAm am;
        /** "14", hoặc "1/11" nếu là mùng 1 (có đánh dấu tháng). */
        public final String nhanAm;
        public final boolean mung1;
        public final boolean ram;

        O(LocalDate ngay, boolean trongThang, NgayAm am) {
            this.ngay = ngay;
            this.trongThang = trongThang;
            this.am = am;
            this.mung1 = am.ngay == 1;
            this.ram = am.ngay == 15;
            this.nhanAm = mung1 ? TiengViet.ngayThangAm(am) : String.valueOf(am.ngay);
        }
    }

    /** 35 hoặc 42 ô, đủ các tuần chứa tháng ym. */
    public static List<O> tao(YearMonth ym) {
        LocalDate dau = ym.atDay(1);
        int lech = dau.getDayOfWeek().getValue() - 1;
        int soO = ((lech + ym.lengthOfMonth() + 6) / 7) * 7;
        LocalDate bd = dau.minusDays(lech);
        List<O> kq = new ArrayList<>(soO);
        for (int i = 0; i < soO; i++) {
            LocalDate d = bd.plusDays(i);
            kq.add(new O(d, YearMonth.from(d).equals(ym), AmLich.sangAm(d)));
        }
        return kq;
    }

    /** Bảy ngày của tuần chứa ngày d, từ thứ Hai. */
    public static List<O> tuan(LocalDate d) {
        LocalDate t2 = d.minusDays(d.getDayOfWeek().getValue() - 1);
        List<O> kq = new ArrayList<>(7);
        for (int i = 0; i < 7; i++) {
            LocalDate x = t2.plusDays(i);
            kq.add(new O(x, true, AmLich.sangAm(x)));
        }
        return kq;
    }
}
