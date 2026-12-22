package app.licham;

/** Thông tin một bản cập nhật mới trên GitHub Releases. */
public final class UpdateOffer {
    public final String tag;
    public final String notes;
    public final String apkUrl;
    public final long sizeBytes;

    public UpdateOffer(String tag, String notes, String apkUrl, long sizeBytes) {
        this.tag = tag;
        this.notes = notes == null ? "" : notes;
        this.apkUrl = apkUrl;
        this.sizeBytes = sizeBytes;
    }

    /** Tên hiển thị của phiên bản, bỏ chữ v đầu: v1.1 thành 1.1. */
    public String versionName() {
        return tag.replaceFirst("^[vV]", "");
    }

    /** Dung lượng dạng 3,2 MB (rỗng nếu không biết). */
    public String sizeText() {
        if (sizeBytes <= 0) return "";
        double mb = sizeBytes / (1024.0 * 1024.0);
        return String.format(java.util.Locale.forLanguageTag("vi-VN"), "%.1f MB", mb);
    }
}
