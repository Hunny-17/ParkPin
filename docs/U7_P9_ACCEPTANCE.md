# ParkPin U7-P9 · Smoke trên điện thoại thật

**PASS 7/7 ca smoke theo phạm vi Owner chốt** · 30/11/2026. P8 đã PASS theo Owner Visual Review; runtime API 24 giữ **NOT_RUN** do thiếu môi trường. [Báo cáo P8](U7_P8_ACCEPTANCE.md) · [Ma trận](U7_VISUAL_ACCEPTANCE_MATRIX.md)

Điện thoại QA model `23021RAAEG`, API 35, 1080×2400 ở 440 dpi, font scale 1.0, giao diện tiếng Việt và điều hướng ba nút. Baseline `main` tại `8b1a8f0ac8a86ed4c5851e89ca1ad5f17ead6a8f`. APK QA cuối P8 có application ID riêng `com.tranquochuy.parkpin.u7p7qa`. SHA-256 trên máy tính và trên điện thoại đều khớp `ecc816f2a3ecf313f538c5c8370ec2fe63d57b402c349c35e6cf1a6d5e66ccd9`. Bản ParkPin hiện hữu vẫn được cài cùng với bản QA. [Log khởi động](../artifacts/u7/p9/startup.txt)

| Ca | Kết quả thực tế |
| --- | --- |
| 1. Khởi động và ba tab | **PASS.** Cold start thành công. Mở Home → History → Lưu xe với đúng tab đang chọn. [Home](../artifacts/u7/p9/01-home-launch.png) · [History](../artifacts/u7/p9/02-history-launch.png) |
| 2. Lưu, GPS và Photo Picker | **PASS.** Cấp quyền vị trí chính xác, nhận tọa độ và chọn ảnh fixture trong thư mục QA. Lưu `QA P9 A`, Home báo có GPS và hiển thị được ảnh. [Picker trong thư mục QA](../artifacts/u7/p9/03-picker-qa-album.png) · [Preview](../artifacts/u7/p9/04-save-qa-preview.png) · [Home sau lưu](../artifacts/u7/p9/05-home-active.png) |
| 3. Mở Maps | **PASS.** Bấm Tìm xe trên vị trí đã lưu có GPS. Google Maps vào foreground. [Log Maps đã ẩn tọa độ](../artifacts/u7/p9/maps.txt) |
| 4. Xem, sửa và đặt hiện tại | **PASS.** History hiển thị ảnh và phiên của A. Sửa tên thành `QA P9 A2` và xác minh đúng tên sau khi lưu. Sau khi kết thúc, đặt lại A2 làm hiện tại. History hiển thị “ĐANG ĐỖ” và “2 phiên”. [History lúc đầu](../artifacts/u7/p9/07-history-active.png) · [Sau khi đặt hiện tại](../artifacts/u7/p9/12-history-reactivated.png) |
| 5. Timer và kết thúc phiên | **PASS.** Timer tăng từ 00:02:17 lên 00:02:49. Giờ bắt đầu giữ nguyên sau khi Edit. Xác nhận kết thúc hiển thị thông báo và History ghi lý do “Đã lấy xe”. [Timer](../artifacts/u7/p9/08-timer.png) · [Home sau kết thúc](../artifacts/u7/p9/10-session-ended.png) |
| 6. Dialog và Snackbar | **PASS.** Dialog kết thúc hiển thị đúng A2. Hủy giữ phiên mở. Snackbar đặt hiện tại hiện nền xanh sau thao tác, chữ đọc được và nằm phía trên thanh tab. [Dialog](../artifacts/u7/p9/09-dialog-end.png) · [Snackbar](../artifacts/u7/p9/11-snackbar-activate.png) |
| 7. Quan sát giao diện | **PASS trong cấu hình đã chạy.** Đã mở ảnh Home, Save, History và các ảnh phản hồi. Ba tab, nhãn, ảnh và thao tác chính đọc được. Status bar trên thiết bị hiển thị nền đen với icon sáng. Đây là khác biệt hình ảnh so với API 37 ở P8, vùng nội dung không bị che trong các màn đã xem. [Bộ ảnh P9](../artifacts/u7/p9/) |

Crash buffer không có mục khớp với tiến trình QA. Source ứng dụng giữ nguyên trong P9. Bản QA, vị trí QA và ảnh fixture nằm riêng trên điện thoại để Owner kiểm tra. Bằng chứng trong repo dùng dữ liệu QA và không lưu tọa độ thật. Owner đã duyệt kết quả 7/7 và chấp nhận khác biệt status bar API 35 tại cổng P10.
