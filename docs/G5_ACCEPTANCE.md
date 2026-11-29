# ParkPin — Nghiệm thu G5 Parking Lifecycle

G5 bổ sung vòng đời phiên đỗ cho Home, Lưu xe và Lịch sử. Room V4 và bộ kiểm thử G5 kế thừa baseline `364ae23d90715e5bdbda387882d35b598b41c9ff`. Design Master U0–U6 và G5-P1 giữ nguyên.

## Phạm vi và quy tắc nghiệp vụ

- Mỗi thời điểm có tối đa một phiên mở. Lưu vị trí mới hoặc đặt một vị trí cũ làm hiện tại bắt đầu phiên. Khi chuyển, giao dịch Room đóng phiên trước với `SWITCHED` và mở phiên mới. Xác nhận hủy giữ nguyên dữ liệu.
- **Đã lấy xe** kết thúc đúng phiên đang hiển thị với `USER_ENDED` và giữ vị trí, GPS và ảnh. ID phiên bảo vệ thao tác lặp hoặc yêu cầu cũ. Sửa vị trí giữ nguyên phiên và thời điểm bắt đầu.
- Bộ đếm tính từ thời điểm bắt đầu. Lịch sử hiển thị số phiên và phiên gần nhất. Thời lượng chưa xác định được hiển thị riêng với thời lượng 0. Đồng hồ lùi không sinh thời lượng âm. Phiên dài hơn 24 giờ vẫn hiển thị đủ thời gian.
- Xóa vị trí sau xác nhận dùng khóa ngoại `ON DELETE CASCADE` để xóa mọi phiên của vị trí đó. Ảnh riêng được dọn sau khi xóa thành công. Vị trí khác và các phiên, ảnh của chúng được giữ.

## Room V4

`parking_sessions` lưu `parkingSpotId`, thời điểm bắt đầu và kết thúc, lý do kết thúc và `openSlot`. Phiên mở dùng `openSlot = 1`, phiên đóng dùng `NULL`. Unique index và các giao dịch DAO giữ nhất quán `ParkingSpot.active` với phiên mở. Repository đọc phiên và vị trí từ cùng một truy vấn và trả callback trên Main Thread.

Migration V1 → V2 → V3 → V4 giữ dữ liệu vị trí, metadata, GPS và ảnh. V3 có một vị trí active được cấp phiên legacy với `startedAt = NULL`. Lịch sử V3 không sinh phiên đóng giả. Migration từ chối nhiều vị trí active hoặc cờ active ngoài miền 0/1 và giữ dữ liệu cũ. [Schema V4](../artifacts/g5-p2/schema-v4.sql) · [Nâng cấp V3 có phiên đang mở](../artifacts/g5-p5/api24/room-upgrade-after.json)

## Kết quả kỹ thuật và thiết bị thật

| Gói | Kết quả | Bằng chứng |
| --- | --- | --- |
| G5-P2 · Room V4 và migration | PASS | [Báo cáo P2](G5_P2_ACCEPTANCE.md) · [Kết quả](../artifacts/g5-p2/test-results.json) |
| G5-P3 · Repository và duration | 20/20 PASS | [Báo cáo P3](G5_P3_ACCEPTANCE.md) · [Kết quả](../artifacts/g5-p3/test-results.json) |
| G5-P4 · Controller, tích hợp và điều hướng nhanh | 25/25 PASS | [Báo cáo P4](G5_P4_ACCEPTANCE.md) · [Kết quả](../artifacts/g5-p4/test-results.json) |
| G5-P5 · Nghiệm thu kỹ thuật tích hợp | 10/10 nhóm QA, 15/15 bước E2E. JVM 19 PASS. Instrumentation API 24: 52 PASS. API 37: 49 PASS, 3 SKIP theo phạm vi API 24 | [Báo cáo P5](G5_P5_ACCEPTANCE.md) · [Kết quả](../artifacts/g5-p5/test-results.json) |
| G5-P6 · Điện thoại Xiaomi Android 15 / API 35 | 13/13 ca bắt buộc PASS, 0 FAIL, 1 ngoại lệ SKIP | [Báo cáo P6](G5_P6_ACCEPTANCE.md) · [Kết quả](../artifacts/g5-p6/test-results.json) |

## Đối chiếu checklist Physical QA

Owner xác nhận [prompt G5-P6](G5_P6_QA_PROMPT.md) là chuẩn nghiệm thu. Bảng sau đối chiếu 20 tiêu chí với các lượt kiểm thử đã chạy. Nhiều tiêu chí dùng chung một ca P6. Các lượt bổ sung P7 chỉ kiểm tra phiên đang mở khi xoay và mở Maps, cùng bảo toàn GPS và ảnh khi kết thúc hoặc xóa vị trí khác. [Bằng chứng bổ sung](../artifacts/g5-p6/p7-targeted-physical.json)

| Tiêu chí | Môi trường và bằng chứng |
| --- | --- |
| PHY-01 · APK Integrity | **Điện thoại.** P6-01 đọc `base.apk` và xác minh SHA-256 trùng APK bàn giao. [Xác minh APK](../artifacts/g5-p6/device-verification.json) |
| PHY-02 · Nâng cấp tại chỗ | **Điện thoại.** P6-01 giữ lần cài ban đầu và nâng Room V3 → V4 trên hồ sơ rỗng. **Emulator.** Nâng cấp với dữ liệu V3, GPS, ảnh và vị trí đang active đã PASS. [Điện thoại](../artifacts/g5-p6/device-verification.json) · [Emulator](../artifacts/g5-p2/api24/upgrade-result.json) |
| PHY-03 · Khởi động | **Điện thoại.** P6-01, P6-02 và P6-12 xác minh khởi chạy, Home trống và crash buffer có 0 mục ParkPin. [Crash log](../artifacts/g5-p6/logcat-summary.json) |
| PHY-04 · Lưu thủ công | **Điện thoại.** P6-03 tạo đúng một phiên khi lưu A. P6-11 lưu được khi không có mạng mặc định. [Room A](../artifacts/g5-p6/room-a-created.json) · [Offline](../artifacts/g5-p6/room-offline.json) |
| PHY-05 · GPS vật lý | **Điện thoại.** P6-09 và P6-10 kiểm tra từ chối quyền và tọa độ hợp lệ khi cấp. Tọa độ thực được ẩn trong bằng chứng. [Room GPS](../artifacts/g5-p6/room-gps-physical.json) |
| PHY-06 · Photo Picker | **Điện thoại.** P6-08 chọn hai ảnh QA, xem trước, lưu, hiển thị lại sau restart, đổi và bỏ ảnh. [Kết quả](../artifacts/g5-p6/test-results.json) |
| PHY-07 · Parking Timer | **Điện thoại.** P6-03 quan sát timer tăng. P7 đối chiếu giá trị hiển thị với thời gian thiết bị và `startedAt` của phiên. [Số đo timer](../artifacts/g5-p6/p7-targeted-physical.json) |
| PHY-08 · Background/Foreground | **Điện thoại.** P6-05 kiểm tra timer tiếp tục tăng và dữ liệu phiên giữ nguyên. [Room sau foreground](../artifacts/g5-p6/room-b-foreground.json) |
| PHY-09 · Force-stop/Restart | **Điện thoại.** P6-05 xác minh cùng phiên B sau force-stop và mở lại. [Room sau restart](../artifacts/g5-p6/room-b-restarted.json) |
| PHY-10 · Xoay và ticker | **Điện thoại.** P6-07 giữ draft khi xoay. P7 xác nhận cùng phiên và timer tăng đúng khi xoay ngang rồi dọc. **Emulator và JVM.** Test lifecycle đo View đã hủy ngừng cập nhật và chỉ còn một tick được lập lịch. Số Runnable không được đo trên điện thoại. [Điện thoại](../artifacts/g5-p6/p7-targeted-physical.json) · [Kỹ thuật](../artifacts/g5-p5/test-results.json) |
| PHY-11 · Tìm xe | **Điện thoại.** P7 chạm Tìm xe tại Home khi B đang đỗ, Maps nhận đúng tọa độ và bản chụp Room giữ nguyên phiên mở. [Bằng chứng](../artifacts/g5-p6/p7-targeted-physical.json) |
| PHY-12 · Hủy kết thúc | **Điện thoại.** P6-04 so sánh Room trước và sau khi hủy, dữ liệu giống nhau. [Room sau hủy](../artifacts/g5-p6/room-a-end-cancelled.json) |
| PHY-13 · Đã lấy xe | **Điện thoại.** P6-04 và P7 đóng đúng phiên với `USER_ENDED`, kể cả khi nhấn lặp ở P6. [Room A đã kết thúc](../artifacts/g5-p6/room-a-ended.json) |
| PHY-14 · Bảo toàn dữ liệu | **Điện thoại.** P7 kết thúc B khi có GPS và JPEG. Metadata vị trí và GPS giữ nguyên, byte JPEG trước và sau giống nhau. [Bằng chứng](../artifacts/g5-p6/p7-targeted-physical.json) |
| PHY-15 · Lịch sử | **Điện thoại.** P6-04 và P6-05 kiểm tra số phiên, thời lượng, thời điểm và lý do đóng trong Lịch sử. [Ảnh Lịch sử](../artifacts/g5-p6/screenshots/history-multiple.png) |
| PHY-16 · Đặt hiện tại | **Điện thoại.** P6-04 thao tác nút tại Lịch sử. Một phiên mới được tạo và phiên cũ giữ nguyên. [Room tái kích hoạt A](../artifacts/g5-p6/room-a-reactivated.json) |
| PHY-17 · Chuyển phiên | **Điện thoại.** P6-05 xác minh hủy chuyển giữ nguyên, xác nhận mở B và đóng phiên trước với `SWITCHED`. [Room sau chuyển](../artifacts/g5-p6/room-b-switched.json) |
| PHY-18 · Chỉnh sửa vị trí | **Điện thoại.** P6-03 và P6-08 giữ ID và thời điểm bắt đầu khi sửa ghi chú hoặc ảnh. [Room sau sửa A](../artifacts/g5-p6/room-a-edited.json) |
| PHY-19 · Cascade Delete | **Điện thoại.** P6-06, P6-12, P6-13 và P7 kiểm tra xác nhận xóa, cascade đúng phiên và JPEG của vị trí, đồng thời giữ phiên và JPEG của vị trí khác. [Room sau xóa A](../artifacts/g5-p6/room-a-deleted.json) · [Bổ sung](../artifacts/g5-p6/p7-targeted-physical.json) |
| PHY-20 · Visual & Interaction | **Điện thoại.** Mở lại cả 14 ảnh và kiểm tra chữ, viền cùng thao tác Đặt hiện tại, bàn phím, xoay và Back. **Emulator.** PP-VIS-01 tại 320 dp xác nhận chữ, viền và vùng chạm 77 × 48 dp, gồm lần chạm gần mép dưới. [Lịch sử trên điện thoại](../artifacts/g5-p6/screenshots/history-only-b.png) · [Ảnh 320 dp](../artifacts/g5-p5/api24/screenshots/PP-VIS-01-after.png) · [Kết quả chạm](../artifacts/g5-p5/api24/checks.json) |

## Fingerprint, ngoại lệ và bước tiếp theo

- Fingerprint SHA-256 của 75 build input đã nghiệm thu là `78077a9163e30ecc7e55f887aaac9a551dcb5180088d130e8c7ec826be483adc`. APK debug SHA-256 `8c915791fd91b467021680d2f479001d8b22c51851f054b708ed1625bdb01095`, 7.886.021 byte. [Manifest nguồn](../artifacts/g5-p5/source-final.json) · [Manifest APK](../artifacts/g5-p5/apk-manifest.json)
- Ca nâng cấp V3 có phiên đang mở **SKIP trên điện thoại** vì hồ sơ ban đầu rỗng và **PASS trên Emulator API 24** với `startedAt = NULL`, ảnh và GPS được bảo toàn. Ba test compatibility API 24 được SKIP đúng điều kiện trên API 37.
- Lint P5 có 0 lỗi và 111 cảnh báo, cùng số với G5 trước P5. Một log P4 được Emulator ghi nối. SHA-256 của phần gốc vẫn khớp. [So sánh lint](../artifacts/g5-p5/lint-comparison.json) · [Đối chiếu log](../artifacts/g5-p5/prior-evidence-live-log.json)
- APK chuẩn và bằng chứng chi tiết của P2–P6 được giữ local. Git lưu tập bằng chứng chọn lọc, gồm manifest, kết quả và ảnh QA đã kiểm tra. Các báo cáo lịch sử có liên kết chi tiết dùng trong workspace QA.
- Roadmap tiếp theo **U7 → G6**. [Roadmap](ROADMAP.md)
