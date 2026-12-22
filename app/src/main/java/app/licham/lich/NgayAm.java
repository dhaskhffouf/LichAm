package app.licham.lich;

import java.util.Objects;

/** Một ngày theo âm lịch: ngày, tháng, năm âm và có phải tháng nhuận không. */
public final class NgayAm {
    public final int ngay;
    public final int thang;
    public final int nam;
    public final boolean nhuan;

    public NgayAm(int ngay, int thang, int nam, boolean nhuan) {
        this.ngay = ngay;
        this.thang = thang;
        this.nam = nam;
        this.nhuan = nhuan;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof NgayAm)) return false;
        NgayAm k = (NgayAm) o;
        return ngay == k.ngay && thang == k.thang && nam == k.nam && nhuan == k.nhuan;
    }

    @Override
    public int hashCode() {
        return Objects.hash(ngay, thang, nam, nhuan);
    }

    /** Dạng 14/11/2026, tháng nhuận thêm chữ N: 3/6N/2025. */
    @Override
    public String toString() {
        return ngay + "/" + thang + (nhuan ? "N" : "") + "/" + nam;
    }
}
