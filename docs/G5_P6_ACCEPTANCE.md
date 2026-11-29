# ParkPin G5-P6 — Nghiệm thu trên điện thoại thật

**PASS G5-P6**. APK G5-P5 cài tại chỗ trên điện thoại QA Xiaomi `23021RAAEG`, Android 15 / API 35. Đã đối chiếu chữ ký và SHA-256 của `base.apk`. Room nâng V3 → V4 trên hồ sơ ban đầu có 0 bản ghi. [Xác minh thiết bị và APK](../artifacts/g5-p6/device-verification.json). Kết quả cài đặt chi tiết được lưu local.

- **SHA-256 APK** `8c915791fd91b467021680d2f479001d8b22c51851f054b708ed1625bdb01095`
- **Source fingerprint** `78077a9163e30ecc7e55f887aaac9a551dcb5180088d130e8c7ec826be483adc`

## Kết quả thiết bị thật

| Ca | Kiểm tra | Trạng thái | Bằng chứng |
| --- | --- | --- | --- |
| P6-01 | Cài cập nhật, khởi chạy và Room V3 → V4 | **PASS** | [Bằng chứng](../artifacts/g5-p6/device-verification.json) |
| P6-02-empty-navigation-validation | Home/Lịch sử rỗng, ba tab và validation | **PASS** | [Bằng chứng](../artifacts/g5-p6/room-invalid-name.json) |
| P6-03-a-timer-edit | Lưu thủ công, bộ đếm và sửa A giữ phiên | **PASS** | [Bằng chứng](../artifacts/g5-p6/room-a-edited.json) |
| P6-04-a-end-and-reactivate | Hủy, kết thúc, chạm lặp, đọc Lịch sử và kích hoạt lại A | **PASS** | [Bằng chứng](../artifacts/g5-p6/room-a-reactivated.json) |
| P6-05-switch-restart-background-tabs | Hủy/chuyển phiên B, restart, foreground và chuyển tab nhanh | **PASS** | [Bằng chứng](../artifacts/g5-p6/room-b-restarted.json) |
| P6-06-cascade | Kết thúc B, xóa A và giữ nguyên B | **PASS** | [Bằng chứng](../artifacts/g5-p6/room-a-deleted.json) |
| P6-07-keyboard-rotation-back | Bàn phím, xoay, Back | **PASS** | [Bằng chứng](../artifacts/g5-p6/room-draft-not-saved.json) |
| P6-08-photo-picker-storage | Photo Picker, preview, lưu, giữ sau restart, đổi và bỏ ảnh | **PASS** | [Bằng chứng](../artifacts/g5-p6/room-photo-removed.json) |
| P6-09-gps-denied | GPS khi từ chối quyền | **PASS** | [Bằng chứng](../artifacts/g5-p6/screenshots/gps-denied.png) |
| P6-10-gps-maps | GPS được cấp quyền và Maps nhận tọa độ | **PASS** | [Bằng chứng](../artifacts/g5-p6/maps-physical.json) |
| P6-11-offline-manual | Lưu thủ công offline | **PASS** | [Bằng chứng](../artifacts/g5-p6/room-offline.json) |
| P6-12-cleanup-crash | Dọn bản ghi QA, đối chiếu crash buffer | **PASS** | [Bằng chứng](../artifacts/g5-p6/logcat-summary.json) |
| P6-13-delete-photo-file | Cascade và dọn JPEG khi xóa vị trí | **PASS** | [Bằng chứng](../artifacts/g5-p6/room-final.json) |
| P6-legacy-active | Nâng cấp dữ liệu V3 có phiên legacy đang đỗ | **SKIP** | Hồ sơ V3 trên điện thoại rỗng. Fixture legacy có dữ liệu đã kiểm thử trên emulator G5-P5. |

## Ảnh QA

- Home rỗng (`artifacts/g5-p6/screenshots/home-empty.png`, local)
- Lịch sử rỗng (`artifacts/g5-p6/screenshots/history-empty.png`, local)
- A và bộ đếm (`artifacts/g5-p6/screenshots/home-a-active.png`, local)
- Xác nhận kết thúc (`artifacts/g5-p6/screenshots/end-dialog.png`, local)
- Sau khi kết thúc (`artifacts/g5-p6/screenshots/home-ended.png`, local)
- Xác nhận chuyển phiên (`artifacts/g5-p6/screenshots/switch-dialog.png`, local)
- [Lịch sử nhiều phiên](../artifacts/g5-p6/screenshots/history-multiple.png)
- [Lịch sử sau khi xóa A](../artifacts/g5-p6/screenshots/history-only-b.png)
- Form xoay ngang (`artifacts/g5-p6/screenshots/draft-landscape.png`, local)
- Lịch sử có ảnh QA (`artifacts/g5-p6/screenshots/history-photo.png`, local)
- [Form khi từ chối quyền vị trí](../artifacts/g5-p6/screenshots/gps-denied.png)
- Preview QA A (`artifacts/g5-p6/screenshots/photo-preview-a.png`, local)
- Preview QA B (`artifacts/g5-p6/screenshots/photo-preview-b.png`, local)
- [Home sau dọn QA](../artifacts/g5-p6/screenshots/home-after-cleanup.png)

## Phạm vi và tình trạng hiện tại

- Hoàn tất ngày 29/11/2026 với **13 PASS, 0 FAIL, 1 SKIP**. Đã mở kiểm tra 14 ảnh thật. Ca SKIP là nâng cấp V3 có phiên legacy đang mở vì hồ sơ ban đầu trên máy rỗng. [Ca legacy trên emulator G5-P5](../artifacts/g5-p5/api24/room-upgrade-after.json).
- Trên điện thoại Xiaomi, đã thao tác quyền vị trí từ Thông tin ứng dụng. ParkPin báo đúng khi từ chối quyền. Sau khi cấp quyền, tọa độ Room và Maps Intent khớp ở 7 chữ số thập phân. Bằng chứng Room đã ẩn tọa độ. [Room GPS đã ẩn tọa độ](../artifacts/g5-p6/room-gps-physical.json) · [Đối chiếu Maps](../artifacts/g5-p6/maps-physical.json).
- Lưu thủ công thành công khi máy không có mạng mặc định. Đã khôi phục Wi-Fi, dữ liệu di động và quyền vị trí ban đầu.
- Đã xác nhận JPEG tồn tại trước khi xóa bản ghi QA, rồi kiểm tra Room V4 còn 0 vị trí, 0 phiên, 0 ảnh riêng của ParkPin và hai ảnh mẫu dùng cho Picker đã được dọn. Crash buffer cuối có 0 mục ParkPin. [Room trước dọn](../artifacts/g5-p6/room-before-cleanup.json) · [Room cuối](../artifacts/g5-p6/room-final.json) · [Crash log](../artifacts/g5-p6/logcat-summary.json).
