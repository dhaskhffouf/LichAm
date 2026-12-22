package app.licham.lich;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class LogicTest {

    private static SuKien gio(String ten, boolean am, int ngay, int thang, int nacTruoc) {
        return new SuKien("id-" + ten, ten, "", am, ngay, thang, 0, false, nacTruoc, 450);
    }

    // ---------------------------------------------------------------- giờ

    @Test
    public void chiGio() {
        assertEquals(0, GioLogic.chiGio(23));
        assertEquals(0, GioLogic.chiGio(0));
        assertEquals(1, GioLogic.chiGio(1));
        assertEquals(1, GioLogic.chiGio(2));
        assertEquals(2, GioLogic.chiGio(3));
        assertEquals(5, GioLogic.chiGio(10));
        assertEquals(6, GioLogic.chiGio(11));
        assertEquals(11, GioLogic.chiGio(21));
        assertEquals(11, GioLogic.chiGio(22));
    }

    @Test
    public void ketTiepDungNhuDemo() {
        // 22/12/2026, 10h40: giờ Tỵ chưa phải hoàng đạo, kế tiếp giờ Ngọ 11–13h, còn 20 phút
        ThongTinNgay t = AmLich.thongTin(LocalDate.parse("2026-12-22"));
        GioLogic.KetQua k = GioLogic.ketTiep(t.gioHoangDao, LocalTime.of(10, 40));
        assertNotNull(k);
        assertEquals("Ngọ", k.gio.tenChi());
        assertEquals("11-13", k.gio.khoang());
        assertFalse(k.dangTrong);
        assertEquals(20, k.phut);
        assertEquals("20 phút", GioLogic.chuPhut(k.phut));

        // Đang trong giờ Ngọ lúc 12h10: còn 50 phút
        GioLogic.KetQua trong = GioLogic.ketTiep(t.gioHoangDao, LocalTime.of(12, 10));
        assertTrue(trong.dangTrong);
        assertEquals(50, trong.phut);

        // Sau giờ Dậu (17–19h) hôm nay còn Tý cuối ngày? Ngày Ngọ có Tý, nên 20h → giờ Tý 23h
        GioLogic.KetQua tuoi = GioLogic.ketTiep(t.gioHoangDao, LocalTime.of(20, 0));
        assertEquals("Tý", tuoi.gio.tenChi());
        assertEquals(180, tuoi.phut);
        assertEquals("3 giờ", GioLogic.chuPhut(180));
        assertEquals("1 giờ 5 phút", GioLogic.chuPhut(65));
    }

    @Test
    public void ketTiepHetNgay() {
        // Ngày chi Sửu (1): Dần Mão Tỵ Thân Tuất Hợi. Sau 23h không còn giờ nào hôm nay
        List<GioHoangDao> ds = AmLich.gioHoangDao(1);
        assertNull(GioLogic.ketTiep(ds, LocalTime.of(23, 30)));
        // 21h30 đang trong giờ Hợi (21–23h), còn 90 phút
        GioLogic.KetQua k = GioLogic.ketTiep(ds, LocalTime.of(21, 30));
        assertTrue(k.dangTrong);
        assertEquals(90, k.phut);
        // Ngày chi Tý (0) có giờ Tý lúc 0h30: đang trong giờ, còn 30 phút
        GioLogic.KetQua dem = GioLogic.ketTiep(AmLich.gioHoangDao(0), LocalTime.of(0, 30));
        assertTrue(dem.dangTrong);
        assertEquals(30, dem.phut);
    }

    @Test
    public void viTriTrenDai() {
        assertEquals(0.5, GioLogic.viTriTrenDai(LocalTime.of(0, 0)), 1e-9);
        assertEquals(5.8333, GioLogic.viTriTrenDai(LocalTime.of(10, 40)), 1e-3);
        assertTrue(GioLogic.viTriTrenDai(LocalTime.of(23, 30)) < 12);
    }

    // ------------------------------------------------------------- lưới tháng

    @Test
    public void luoiThang12Nam2026() {
        List<LuoiThang.O> o = LuoiThang.tao(YearMonth.of(2026, 12));
        assertEquals(35, o.size());
        assertEquals(LocalDate.parse("2026-11-30"), o.get(0).ngay);
        assertFalse(o.get(0).trongThang);
        assertEquals(LocalDate.parse("2027-01-03"), o.get(34).ngay);
        // 9/12/2026 là mùng 1 tháng 11 âm, nhãn "1/11"
        LuoiThang.O m1 = o.get(9);
        assertEquals(LocalDate.parse("2026-12-09"), m1.ngay);
        assertTrue(m1.mung1);
        assertEquals("1/11", m1.nhanAm);
        // 23/12 là Rằm
        assertEquals(LocalDate.parse("2026-12-23"), o.get(23).ngay);
        assertTrue(o.get(23).ram);
        assertEquals("15", o.get(23).nhanAm);
    }

    @Test
    public void luoiThangSauTuan() {
        // Tháng 8/2026 bắt đầu từ thứ Bảy → cần 6 tuần
        assertEquals(42, LuoiThang.tao(YearMonth.of(2026, 8)).size());
        // Tháng 2/2027 vừa đủ 4 tuần, bắt đầu thứ Hai
        assertEquals(28, LuoiThang.tao(YearMonth.of(2027, 2)).size());
    }

    @Test
    public void tuanBatDauThuHai() {
        List<LuoiThang.O> t = LuoiThang.tuan(LocalDate.parse("2026-12-22"));
        assertEquals(LocalDate.parse("2026-12-21"), t.get(0).ngay);
        assertEquals(LocalDate.parse("2026-12-27"), t.get(6).ngay);
    }

    // ------------------------------------------------------------- sự kiện

    @Test
    public void gioAmLapMoiNam() {
        LocalDate hom = LocalDate.parse("2026-12-22");
        // Giỗ 16/11 âm → 24/12/2026 (đúng demo)
        assertEquals(LocalDate.parse("2026-12-24"), SuKienLogic.lanXuatHien(gio("Giỗ ông nội", true, 16, 11, 1), hom));
        assertEquals(2, SuKienLogic.conNgay(gio("Giỗ ông nội", true, 16, 11, 1), hom));
        // 20/12 âm → 27/1/2027, 3/2 âm → 10/3/2027
        assertEquals(LocalDate.parse("2027-01-27"), SuKienLogic.lanXuatHien(gio("Giỗ bà ngoại", true, 20, 12, 3), hom));
        assertEquals(LocalDate.parse("2027-03-10"), SuKienLogic.lanXuatHien(gio("Sinh nhật mẹ", true, 3, 2, 1), hom));
        // Đúng ngày hôm nay thì vẫn tính
        assertEquals(hom, SuKienLogic.lanXuatHien(gio("x", true, 14, 11, 0), hom));
        assertEquals(0, SuKienLogic.conNgay(gio("x", true, 14, 11, 0), hom));
    }

    @Test
    public void duongLapMoiNamVaNgayThuHai() {
        LocalDate hom = LocalDate.parse("2026-12-22");
        assertEquals(LocalDate.parse("2026-12-25"), SuKienLogic.lanXuatHien(gio("Giáng sinh", false, 25, 12, 0), hom));
        assertEquals(LocalDate.parse("2027-01-01"), SuKienLogic.lanXuatHien(gio("Tết Tây", false, 1, 1, 0), hom));
        // 29/2: năm thường lùi về 28/2
        assertEquals(LocalDate.parse("2027-02-28"), SuKienLogic.lanXuatHien(gio("Nhuận", false, 29, 2, 0), hom));
        assertEquals(LocalDate.parse("2028-02-29"), SuKienLogic.lanXuatHien(gio("Nhuận", false, 29, 2, 0), LocalDate.parse("2028-01-01")));
    }

    @Test
    public void sukienMotLan() {
        SuKien s = new SuKien("a", "Họp lớp", "", false, 10, 1, 2027, false, 1, 450);
        assertEquals(LocalDate.parse("2027-01-10"), SuKienLogic.lanXuatHien(s, LocalDate.parse("2026-12-22")));
        assertNull(SuKienLogic.lanXuatHien(s, LocalDate.parse("2027-01-11")));
        assertEquals(-1, SuKienLogic.conNgay(s, LocalDate.parse("2027-02-01")));
    }

    @Test
    public void ngay30CuaThangThieuLuiVe29() {
        // Tìm một tháng âm thiếu trong 2027 rồi kiểm tra sự kiện 30/tháng đó vẫn có ngày
        LocalDate tu = LocalDate.parse("2027-01-01");
        for (int th = 1; th <= 12; th++) {
            LocalDate d29 = AmLich.sangDuong(29, th, 2027, false);
            if (d29 != null && AmLich.sangDuong(30, th, 2027, false) == null) {
                LocalDate kq = SuKienLogic.lanXuatHien(gio("x", true, 30, th, 0), tu);
                assertEquals(d29, kq);
                return;
            }
        }
        throw new AssertionError("2027 phải có tháng thiếu");
    }

    @Test
    public void nhacDungNgayVaNhacTruoc() {
        SuKien gio = new SuKien("g1", "Giỗ ông nội", "", true, 16, 11, 0, false, 1, 450); // 7h30
        List<SuKien> ds = Arrays.asList(gio);
        // 23/12 7h31: còn 1 ngày → nhắc trước
        List<SuKienLogic.Nhac> a = SuKienLogic.nhacDenHan(ds, LocalDate.parse("2026-12-23"), 451);
        assertEquals(1, a.size());
        assertTrue(a.get(0).tieuDe.startsWith("Còn 1 ngày"));
        // chưa tới giờ nhắc
        assertEquals(0, SuKienLogic.nhacDenHan(ds, LocalDate.parse("2026-12-23"), 400).size());
        // 22/12: còn 2 ngày, ngoài khung nhắc trước 1 ngày
        assertEquals(0, SuKienLogic.nhacDenHan(ds, LocalDate.parse("2026-12-22"), 600).size());
        // đúng ngày 24/12
        List<SuKienLogic.Nhac> b = SuKienLogic.nhacDenHan(ds, LocalDate.parse("2026-12-24"), 460);
        assertEquals(1, b.size());
        assertTrue(b.get(0).tieuDe.startsWith("Hôm nay"));
        assertFalse(a.get(0).khoa.equals(b.get(0).khoa));
        // khóa ổn định giữa các lần gọi trong cùng một ngày
        assertEquals(a.get(0).khoa, SuKienLogic.nhacDenHan(ds, LocalDate.parse("2026-12-23"), 900).get(0).khoa);
    }

    @Test
    public void nhacMungMotVaRam() {
        assertNull(SuKienLogic.nhacMungMotRam(LocalDate.parse("2026-12-22"), 900, 450)); // 14 âm
        SuKienLogic.Nhac r = SuKienLogic.nhacMungMotRam(LocalDate.parse("2026-12-23"), 451, 450); // 15 âm
        assertNotNull(r);
        assertEquals("Rằm tháng 11", r.tieuDe);
        assertNull(SuKienLogic.nhacMungMotRam(LocalDate.parse("2026-12-23"), 449, 450));
        assertEquals("Mùng 1 tháng 11", SuKienLogic.nhacMungMotRam(LocalDate.parse("2026-12-09"), 500, 450).tieuDe);
    }

    // ---------------------------------------------------------- sắp tới, lễ

    @Test
    public void sapToiDungNhuDemo() {
        LocalDate hom = LocalDate.parse("2026-12-22");
        List<SuKien> nd = new ArrayList<>();
        nd.add(gio("Giỗ ông nội", true, 16, 11, 1));
        List<SapToi.Muc> ds = SapToi.tao(nd, true, hom, 30);
        // Hôm nay: Đông chí + Ngày thành lập Quân đội
        assertEquals(hom, ds.get(0).ngay);
        assertTrue(ds.get(0).ten.contains("Đông chí"));
        assertTrue(ds.get(0).ten.contains("Ngày thành lập Quân đội nhân dân"));
        // 23/12: Rằm tháng 11
        assertEquals(LocalDate.parse("2026-12-23"), ds.get(1).ngay);
        assertTrue(ds.get(1).ten.contains("Rằm tháng 11"));
        // 24/12 có giỗ (sự kiện riêng) cùng Đêm Giáng sinh
        SapToi.Muc m24 = ds.get(2);
        assertEquals(LocalDate.parse("2026-12-24"), m24.ngay);
        assertTrue(m24.suKienRieng);
        assertTrue(m24.ten.contains("Giỗ ông nội · 16/11 ÂL"));
        // sắp theo ngày
        for (int i = 1; i < ds.size(); i++) assertTrue(!ds.get(i).ngay.isBefore(ds.get(i - 1).ngay));
    }

    @Test
    public void leLonSapToi() {
        List<SapToi.Muc> ds = SapToi.leLonSapToi(LocalDate.parse("2026-12-22"), 3);
        assertEquals(3, ds.size());
        assertEquals("Giáng sinh", ds.get(0).ten);
        assertEquals(3, ds.get(0).conNgay);
        assertEquals("Tết Dương lịch", ds.get(1).ten);
        assertEquals(10, ds.get(1).conNgay);
        assertEquals("Tết Nguyên đán", ds.get(2).ten);
        assertEquals(46, ds.get(2).conNgay);
    }

    @Test
    public void leTrongNgay() {
        assertTrue(SapToi.leTrongNgay(LocalDate.parse("2026-12-25")).contains("Giáng sinh"));
        assertTrue(SapToi.leTrongNgay(LocalDate.parse("2027-02-06")).contains("Tết Nguyên đán"));
        assertTrue(SapToi.leTrongNgay(LocalDate.parse("2026-12-26")).isEmpty());
    }

    // --------------------------------------------------------- thời tiết

    @Test
    public void maThoiTiet() {
        assertEquals("Ít mây", MaThoiTiet.moTa(1));
        assertEquals("Dông", MaThoiTiet.moTa(95));
        assertEquals("Không rõ", MaThoiTiet.moTa(1234));
        assertEquals(MaThoiTiet.NANG, MaThoiTiet.loai(0));
        assertEquals(MaThoiTiet.MUA, MaThoiTiet.loai(65));
        assertEquals(MaThoiTiet.DONG, MaThoiTiet.loai(99));
    }

    @Test
    public void tiengViet() {
        assertEquals("Thứ Ba", TiengViet.thu(LocalDate.parse("2026-12-22")));
        assertEquals("Chủ nhật", TiengViet.thu(LocalDate.parse("2026-12-27")));
        assertEquals("22 tháng 12", TiengViet.ngayThang(LocalDate.parse("2026-12-22")));
        assertEquals("1/6N", TiengViet.ngayThangAm(AmLich.sangAm(LocalDate.parse("2025-07-25"))));
    }
}
