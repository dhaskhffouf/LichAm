package app.licham.widget;

import app.licham.lich.GioLogic;
import app.licham.lich.LuoiThang;
import app.licham.lich.ThongTinNgay;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Mọi thứ widget cần để vẽ. Phần Kotlin điền vào, phần vẽ chỉ đọc. */
public final class WidgetDuLieu {
    public LocalDateTime bayGio;
    public ThongTinNgay hom;
    public List<LuoiThang.O> tuan = new ArrayList<>();
    public GioLogic.KetQua ketTiep;

    public boolean coThoiTiet;
    public int nhiet;
    public int thap;
    public int cao;
    public int mua;
    public int ma;
    public boolean banNgay = true;
    public String moTa = "";
    public String viTri = "";
    public String luc = "";

    public boolean hienThoiTiet = true;
    public boolean hienGioHD = true;
    /** true: vẽ luôn giờ vào ảnh (bản xem trước). false: widget dùng TextClock thật để giờ tự chạy. */
    public boolean veGio;
    /** Độ đậm chữ giờ khi vẽ vào ảnh xem trước: 0 = Nhạt, 1 = Vừa, 2 = Đậm. */
    public int dongHoDam = 1;
    /** Hệ số phóng cỡ chữ giờ khi vẽ vào ảnh xem trước: 0 = Nhỏ, 1 = Vừa, 2 = Lớn. */
    public int dongHoCo = 1;
    /** Vài dòng ngắn cho widget lớn, ví dụ "22/12 · Ngày thành lập Quân đội". */
    public List<String> chipNgay = new ArrayList<>();
}
