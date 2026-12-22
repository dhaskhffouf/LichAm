package app.licham.lich;

import java.time.LocalTime;
import java.util.List;

/** Giờ hiện tại đang ở giờ nào (Tý, Sửu…), giờ hoàng đạo kế tiếp và còn bao lâu. */
public final class GioLogic {
    private GioLogic() {}

    /** Kết quả: đang trong một giờ hoàng đạo (còn phut phút) hay giờ hoàng đạo kế tiếp (sau phut phút). */
    public static final class KetQua {
        public final GioHoangDao gio;
        public final boolean dangTrong;
        public final int phut;

        KetQua(GioHoangDao gio, boolean dangTrong, int phut) {
            this.gio = gio;
            this.dangTrong = dangTrong;
            this.phut = phut;
        }
    }

    /** Chi của giờ: 23h–1h là Tý (0), 1h–3h là Sửu (1)… */
    public static int chiGio(int gio24) {
        return ((gio24 + 1) / 2) % 12;
    }

    private static int phutBatDau(int chi) {
        return chi == 0 ? 23 * 60 : (2 * chi - 1) * 60;
    }

    /**
     * Giờ hoàng đạo đang diễn ra hoặc kế tiếp trong ngày. Trả về null nếu hôm nay không còn giờ hoàng đạo nào nữa.
     */
    public static KetQua ketTiep(List<GioHoangDao> ds, LocalTime bayGio) {
        int m = bayGio.getHour() * 60 + bayGio.getMinute();
        int c = chiGio(bayGio.getHour());
        GioHoangDao dangO = tim(ds, c);
        if (dangO != null) {
            int ketThuc = c == 0 ? (m < 60 ? 60 : 1440) : (2 * c + 1) * 60;
            return new KetQua(dangO, true, ketThuc - m);
        }
        for (int k = 1; k <= 12; k++) {
            int chi = (c + k) % 12;
            GioHoangDao g = tim(ds, chi);
            if (g == null) continue;
            int bd = phutBatDau(chi);
            if (bd < m) return null; // đã sang ngày hôm sau
            return new KetQua(g, false, bd - m);
        }
        return null;
    }

    /** Vị trí kim chỉ giờ trên dải 12 ô Tý…Hợi (0 = 23h hôm trước, 12 = 23h). Từ 23h trở đi dừng ở cuối dải. */
    public static double viTriTrenDai(LocalTime t) {
        int m = t.getHour() * 60 + t.getMinute();
        if (m >= 23 * 60) return 11.999;
        return (m + 60) / 120.0;
    }

    private static GioHoangDao tim(List<GioHoangDao> ds, int chi) {
        for (GioHoangDao g : ds) if (g.chi == chi) return g;
        return null;
    }

    /** "20 phút", "1 giờ 5 phút". */
    public static String chuPhut(int phut) {
        if (phut < 60) return phut + " phút";
        int h = phut / 60;
        int p = phut % 60;
        return p == 0 ? h + " giờ" : h + " giờ " + p + " phút";
    }
}
