package app.licham.lich;

import java.time.LocalDate;
import java.util.List;

/** Mọi thông tin âm lịch của một ngày dương. Tạo bằng {@link AmLich#thongTin(LocalDate)}. */
public final class ThongTinNgay {
    public final LocalDate duong;
    public final NgayAm am;
    public final int canNgay, chiNgay;
    public final int canThang, chiThang;
    public final int canNam, chiNam;
    /** Tiết khí có mốc rơi đúng vào ngày này, không có thì null. */
    public final String tietKhiHomNay;
    /** Tiết khí đang diễn ra (từ mốc gần nhất trước đó). */
    public final String tietKhiHienTai;
    /** Sao trong vòng 12 trực sao (Thanh Long, Minh Đường…). */
    public final String sao;
    public final boolean hoangDao;
    public final List<GioHoangDao> gioHoangDao;

    ThongTinNgay(LocalDate duong, NgayAm am, int canNgay, int chiNgay, int canThang, int chiThang,
                 int canNam, int chiNam, String tietKhiHomNay, String tietKhiHienTai,
                 String sao, boolean hoangDao, List<GioHoangDao> gioHoangDao) {
        this.duong = duong;
        this.am = am;
        this.canNgay = canNgay;
        this.chiNgay = chiNgay;
        this.canThang = canThang;
        this.chiThang = chiThang;
        this.canNam = canNam;
        this.chiNam = chiNam;
        this.tietKhiHomNay = tietKhiHomNay;
        this.tietKhiHienTai = tietKhiHienTai;
        this.sao = sao;
        this.hoangDao = hoangDao;
        this.gioHoangDao = gioHoangDao;
    }

    public String canChiNgay() { return AmLich.CAN[canNgay] + " " + AmLich.CHI[chiNgay]; }
    public String canChiThang() { return AmLich.CAN[canThang] + " " + AmLich.CHI[chiThang]; }
    public String canChiNam() { return AmLich.CAN[canNam] + " " + AmLich.CHI[chiNam]; }

    /** "Hoàng đạo" hoặc "Hắc đạo". */
    public String loaiNgay() { return hoangDao ? "Hoàng đạo" : "Hắc đạo"; }
}
