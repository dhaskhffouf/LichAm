# Lịch Âm

Ứng dụng Android lịch âm Việt Nam: ngày âm, can chi, tiết khí, hoàng đạo và giờ hoàng đạo, thời tiết tự cập nhật, widget màn hình chính, nhắc sự kiện theo ngày âm.

![icon](docs/icon.png)

## Tình trạng

Bước 1 (xong): khung dự án Kotlin + Jetpack Compose, icon, 4 tab giữ chỗ, cập nhật OTA qua GitHub Releases, lệnh phát hành.
Các bước sau: lõi âm lịch và màn Hôm nay/Lịch, thời tiết, sự kiện, widget.

## Chạy thử trong Android Studio

- Mở thư mục này, đợi Sync xong, chọn cấu hình `app`, bấm Run.
- Bản debug cài **song song** với bản chính thức (applicationId `app.licham.demo`, tên "Lịch Âm DEMO") và không tự cập nhật.

## Phát hành bản mới (OTA)

Làm một lần:

1. Cài GitHub CLI và đăng nhập: `gh auth login`.
2. Tạo file `keystore.properties` ở thư mục gốc (không đưa lên git), 4 dòng:
   ```
   storeFile=D:/duong/dan/khoa.jks
   storePassword=...
   keyAlias=...
   keyPassword=...
   ```
3. Commit hết thay đổi, đứng ở nhánh `main`.

Mỗi lần phát hành, gõ ở Terminal của Android Studio:

```
.\gradlew phatHanh
```

Lệnh tự tăng phiên bản (1.0 → 1.1 → ... → 1.9 → 2.0), build APK release đã ký, `git push`, rồi tạo GitHub Release kèm file `LichAm_vX.Y.apk`. Lần đầu (chưa có tag nào) nó phát hành đúng bản đang ghi trong `app/build.gradle` (1.0) và in ra SHA-256 của khóa; dán SHA đó vào biến `khoaDung` trong `app/publish.gradle` để các lần sau chặn ký nhầm khóa.

## Cách app tự cập nhật

- Khi mở app: hỏi GitHub bản Release mới nhất; có bản mới thì hiện hộp thoại và thẻ "Có bản mới" trong Cài đặt.
- Khi quay lại sau ít nhất 3 giờ: kiểm tra êm, hiện thẻ và gửi một thông báo (mỗi phiên bản một lần).
- Bấm "Cập nhật ngay": tải APK về rồi mở bộ cài đặt của Android. Lần đầu Android sẽ xin quyền "cài ứng dụng không rõ nguồn gốc" cho Lịch Âm.
- Nội dung hộp thoại lấy từ commit gần nhất của bạn (không tính commit `release: vX.Y`), nên hãy viết commit cuối bằng một câu mô tả thay đổi.

## Công nghệ

Kotlin, Jetpack Compose (Material 3), Gradle 8.14, AGP 8.13, minSdk 26.
