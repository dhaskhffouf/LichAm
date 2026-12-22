package app.licham.lich;

import java.util.Locale;

/** Một giờ hoàng đạo: tên chi (Tý, Sửu…) và khoảng giờ. Giờ Tý chạy từ 23h hôm trước đến 1h. */
public final class GioHoangDao {
    public final int chi;       // 0 = Tý … 11 = Hợi
    public final int tuGio;     // giờ bắt đầu, 0..23
    public final int denGio;    // giờ kết thúc, 0..23 (Tý: 23 → 1)

    GioHoangDao(int chi) {
        this.chi = chi;
        this.tuGio = (2 * chi + 23) % 24;
        this.denGio = (2 * chi + 1) % 24;
    }

    public String tenChi() {
        return AmLich.CHI[chi];
    }

    /** Ví dụ "23-01", "05-07". */
    public String khoang() {
        return String.format(Locale.ROOT, "%02d-%02d", tuGio, denGio);
    }

    @Override
    public String toString() {
        return tenChi() + " (" + khoang() + ")";
    }
}
