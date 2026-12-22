package app.licham.lich;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;

import org.junit.Test;

public class AmLichTest {

    private static NgayAm am(String iso) {
        return AmLich.sangAm(LocalDate.parse(iso));
    }

    @Test
    public void mungMotTetCacNamQuen() {
        // Mùng 1 Tết Việt Nam (dương lịch)
        String[] tet = {
                "2010-02-14", "2011-02-03", "2012-01-23", "2013-02-10", "2014-01-31", "2015-02-19",
                "2016-02-08", "2017-01-28", "2018-02-16", "2019-02-05", "2020-01-25", "2021-02-12",
                "2022-02-01", "2023-01-22", "2024-02-10", "2025-01-29", "2026-02-17", "2027-02-06"};
        for (String s : tet) {
            LocalDate d = LocalDate.parse(s);
            assertEquals(s, new NgayAm(1, 1, d.getYear(), false), AmLich.sangAm(d));
            assertEquals(s, d, AmLich.sangDuong(1, 1, d.getYear(), false));
        }
    }

    @Test
    public void thangNhuanCacNamBiet() {
        assertEquals(6, AmLich.thangNhuan(2017));
        assertEquals(4, AmLich.thangNhuan(2020));
        assertEquals(2, AmLich.thangNhuan(2023));
        assertEquals(6, AmLich.thangNhuan(2025));
        assertEquals(5, AmLich.thangNhuan(2028));
        assertEquals(0, AmLich.thangNhuan(2024));
        assertEquals(0, AmLich.thangNhuan(2026));
        // 25/7/2025 là mùng 1 tháng 6 nhuận
        assertEquals(new NgayAm(1, 6, 2025, true), am("2025-07-25"));
        assertEquals(LocalDate.parse("2025-07-25"), AmLich.sangDuong(1, 6, 2025, true));
    }

    @Test
    public void homNayVaThangHaiMuoiHai2026() {
        ThongTinNgay t = AmLich.thongTin(LocalDate.parse("2026-12-22"));
        assertEquals(new NgayAm(14, 11, 2026, false), t.am);
        assertEquals("Đông chí", t.tietKhiHomNay);
        assertEquals("Bính Ngọ", t.canChiNam());
        assertEquals(6, t.gioHoangDao.size());
    }

    @Test
    public void canChiNam() {
        assertEquals("Giáp Thìn", AmLich.thongTin(LocalDate.parse("2024-06-01")).canChiNam());
        assertEquals("Ất Tỵ", AmLich.thongTin(LocalDate.parse("2025-06-01")).canChiNam());
        assertEquals("Đinh Mùi", AmLich.thongTin(LocalDate.parse("2027-06-01")).canChiNam());
        // Trước Tết vẫn thuộc năm âm cũ: 1/2/2026 còn là năm Ất Tỵ
        assertEquals("Ất Tỵ", AmLich.thongTin(LocalDate.parse("2026-02-01")).canChiNam());
    }

    @Test
    public void canChiNgayMocQuen() {
        assertEquals("Mậu Ngọ", AmLich.thongTin(LocalDate.parse("2000-01-01")).canChiNgay());
        assertEquals("Giáp Tuất", AmLich.thongTin(LocalDate.parse("1900-01-01")).canChiNgay());
    }

    @Test
    public void tietKhiBonMuaNam2026() {
        assertEquals("Xuân phân", AmLich.tietKhiHomNay(LocalDate.parse("2026-03-20")));
        assertEquals("Hạ chí", AmLich.tietKhiHomNay(LocalDate.parse("2026-06-21")));
        assertEquals("Thu phân", AmLich.tietKhiHomNay(LocalDate.parse("2026-09-23")));
        assertEquals("Đông chí", AmLich.tietKhiHomNay(LocalDate.parse("2026-12-22")));
        assertNull(AmLich.tietKhiHomNay(LocalDate.parse("2026-12-23")));
        assertEquals("Đông chí", AmLich.tietKhiHienTai(LocalDate.parse("2026-12-30")));
    }

    @Test
    public void moiNgayDoiQuayLaiDungMotNgay() {
        LocalDate d = LocalDate.of(1900, 1, 1);
        LocalDate cuoi = LocalDate.of(2100, 12, 31);
        NgayAm truoc = null;
        while (!d.isAfter(cuoi)) {
            NgayAm a = AmLich.sangAm(d);
            assertEquals("khứ hồi " + d, d, AmLich.sangDuong(a.ngay, a.thang, a.nam, a.nhuan));
            if (truoc != null) {
                if (a.ngay == 1) {
                    assertTrue("tháng dài 29/30 ngày, trước " + d, truoc.ngay == 29 || truoc.ngay == 30);
                } else {
                    assertEquals("ngày liền " + d, truoc.ngay + 1, a.ngay);
                    assertEquals(truoc.thang, a.thang);
                    assertEquals(truoc.nam, a.nam);
                    assertEquals(truoc.nhuan, a.nhuan);
                }
            }
            truoc = a;
            d = d.plusDays(1);
        }
    }

    @Test
    public void ngayAmKhongTonTaiThiTraVeNull() {
        assertNull("2024 không có tháng nhuận", AmLich.sangDuong(1, 6, 2024, true));
        assertNull("tháng nhuận sai số", AmLich.sangDuong(1, 5, 2025, true));
        assertNull("ngày 0", AmLich.sangDuong(0, 1, 2026, false));
        assertNull("tháng 13", AmLich.sangDuong(1, 13, 2026, false));
        // Tìm một tháng thiếu (29 ngày): ngày 30 của nó không tồn tại
        boolean gap = false;
        for (int thang = 1; thang <= 12 && !gap; thang++) {
            LocalDate d29 = AmLich.sangDuong(29, thang, 2026, false);
            if (d29 != null && AmLich.sangAm(d29.plusDays(1)).ngay == 1) {
                assertNull(AmLich.sangDuong(30, thang, 2026, false));
                gap = true;
            }
        }
        assertTrue(gap);
    }

    @Test
    public void gioHoangDaoDinhDang() {
        for (int chi = 0; chi < 12; chi++) {
            assertEquals(6, AmLich.gioHoangDao(chi).size());
        }
        GioHoangDao ty = new GioHoangDao(0);
        assertEquals("Tý", ty.tenChi());
        assertEquals("23-01", ty.khoang());
        assertEquals("05-07", new GioHoangDao(3).khoang());
        // Ngày Tý (chi 0): Tý, Sửu, Mão, Ngọ, Thân, Dậu
        StringBuilder sb = new StringBuilder();
        for (GioHoangDao g : AmLich.gioHoangDao(0)) sb.append(g.tenChi()).append(' ');
        assertEquals("Tý Sửu Mão Ngọ Thân Dậu ", sb.toString());
    }

    @Test
    public void khopBanPythonDaKiemChung() throws Exception {
        String ngoai = System.getProperty("golden.file");
        InputStream in = ngoai != null
                ? new FileInputStream(ngoai)
                : AmLichTest.class.getResourceAsStream("/lich/golden_python.csv");
        assertNotNull("thiếu golden_python.csv", in);
        int dem = 0;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String dong;
            while ((dong = r.readLine()) != null) {
                if (dong.isEmpty()) continue;
                String[] c = dong.split(",", -1);
                LocalDate d = LocalDate.parse(c[0]);
                ThongTinNgay t = AmLich.thongTin(d);
                String nhan = "ngày " + d;
                assertEquals(nhan, new NgayAm(Integer.parseInt(c[1]), Integer.parseInt(c[2]),
                        Integer.parseInt(c[3]), c[4].equals("1")), t.am);
                assertEquals(nhan, Integer.parseInt(c[5]), t.canNgay);
                assertEquals(nhan, Integer.parseInt(c[6]), t.chiNgay);
                assertEquals(nhan, Integer.parseInt(c[7]), t.canThang);
                assertEquals(nhan, Integer.parseInt(c[8]), t.chiThang);
                assertEquals(nhan, Integer.parseInt(c[9]), t.canNam);
                assertEquals(nhan, Integer.parseInt(c[10]), t.chiNam);
                assertEquals(nhan, c[11].equals("-") ? null : c[11], t.tietKhiHomNay);
                assertEquals(nhan, c[12], t.tietKhiHienTai);
                assertEquals(nhan, c[13], t.sao);
                assertEquals(nhan, c[14].equals("1"), t.hoangDao);
                int[] mongDoi = Arrays.stream(c[15].split(" ")).mapToInt(Integer::parseInt).toArray();
                int[] thucTe = t.gioHoangDao.stream().mapToInt(g -> g.chi).toArray();
                assertTrue(nhan + " giờ hoàng đạo", Arrays.equals(mongDoi, thucTe));
                dem++;
            }
        }
        assertTrue(dem > 1000);
    }

    @Test
    public void thangTrongLichDayDu() {
        assertEquals(31, AmLich.thang(java.time.YearMonth.of(2026, 12)).size());
        assertFalse(AmLich.thang(java.time.YearMonth.of(2026, 12)).get(0).am.nhuan);
    }
}
