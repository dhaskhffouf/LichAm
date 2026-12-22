package app.licham.lich;

/**
 * Một sự kiện của người dùng. Tính theo dương lịch hoặc âm lịch.
 * nam = 0 nghĩa là lặp lại mỗi năm; nam khác 0 là sự kiện một lần vào đúng năm đó.
 */
public final class SuKien {
    public final String id;
    public final String ten;
    public final String ghiChu;
    public final boolean am;
    public final int ngay;
    public final int thang;
    public final int nam;
    /** Chỉ dùng cho sự kiện một lần rơi vào tháng nhuận. */
    public final boolean nhuan;
    /** Nhắc trước bao nhiêu ngày (0 = chỉ nhắc đúng ngày). */
    public final int nhacTruoc;
    /** Giờ nhắc, tính bằng phút trong ngày (7h30 = 450). */
    public final int gioNhac;

    public SuKien(String id, String ten, String ghiChu, boolean am, int ngay, int thang, int nam,
                  boolean nhuan, int nhacTruoc, int gioNhac) {
        this.id = id;
        this.ten = ten;
        this.ghiChu = ghiChu == null ? "" : ghiChu;
        this.am = am;
        this.ngay = ngay;
        this.thang = thang;
        this.nam = nam;
        this.nhuan = nhuan;
        this.nhacTruoc = nhacTruoc;
        this.gioNhac = gioNhac;
    }

    /** "16/11 ÂL" hoặc "24/12". */
    public String ngayText() {
        String s = ngay + "/" + thang;
        if (nam != 0) s += "/" + nam;
        return am ? s + " ÂL" : s;
    }
}
