# ParkPin G5-P2 — Nghiệm thu Room V4

**PASS** tại máy local ngày 26/11/2026. Kết quả chỉ áp dụng cho thay đổi Room V4 trong phạm vi G5-P2.

Baseline `364ae23d90715e5bdbda387882d35b598b41c9ff` trên `main`. HEAD được fast-forward từ local cũ sau khi kiểm tra phần chênh chỉ là thiết kế đã khóa. Giữ nguyên file local chưa theo dõi `gradle/gradle-daemon-jvm.properties` và build từ hai bản sao nguồn riêng bằng JDK Microsoft 17.0.21.1, Gradle 9.6.0 và SDK 37. Hai AVD mới dành riêng cho đợt này dùng API 24 và API 37. [Preflight](../artifacts/g5-p2/preflight.txt) · [Gradle/JDK](../artifacts/g5-p2/gradle-version.txt) · [CI baseline SUCCESS](https://github.com/Hunny-17/ParkPin/actions/runs/45763870374)

## Thay đổi

| File | Nội dung |
|---|---|
| `ParkPinDatabase.java` | Room V4, giữ 1→2 và 2→3, thêm 3→4 với kiểm tra dữ liệu legacy trước DDL |
| `ParkingSession.java` | Entity riêng và hai index cho các phiên |
| `ParkingSessionDao.java` | Giao dịch bắt đầu, chuyển và kết thúc cùng cờ active. Kết thúc theo ID phiên để yêu cầu lặp hoặc cũ không đóng phiên mới |
| `ParkingDao.java` | Giữ các chữ ký `saveActive`, `setActive`, `deleteById` mà Repository và UI đang dùng |
| `ParkingMigrationTest.java` | Fresh V4, đủ chuỗi migration, dữ liệu legacy và ảnh, DB nhiều active được bảo toàn |
| `ParkingSessionDaoTest.java` | Một phiên mở, chuyển/kết thúc, bất biến, rollback, cascade, reopen và chỉnh sửa |
| `ParkingDaoTest.java`, `ParkingPhotoTest.java` | Giữ assertion dữ liệu cũ, đăng ký đến V4 và tách thứ tự tạo vị trí khỏi thứ tự bắt đầu phiên trong fixture |
| `artifacts/g5-p2/`, báo cáo này | Log, JUnit XML, kết quả từng phương thức, SQL snapshots và ảnh QA |

### Schema và chính sách dữ liệu

- V3 có `parking_spots` và index `active`. V4 giữ nguyên các cột và các giá trị của bảng đó.
- V4 thêm `parking_sessions` với `id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL`, `parkingSpotId INTEGER NOT NULL`, `startedAt INTEGER NULL`, `endedAt INTEGER NULL`, `endReason TEXT NULL` và `openSlot INTEGER NULL`.
- Index thường theo `parkingSpotId`. Unique index theo `openSlot` bảo đảm chỉ một giá trị `1` và cho phép nhiều giá trị `NULL`. Các câu lệnh ghi của DAO tự gán `1` khi mở và `NULL` khi đóng. Không có tham số slot từ caller.
- FK `parkingSpotId` → `parking_spots.id` dùng `ON DELETE CASCADE`. Xóa vị trí xóa **toàn bộ lịch sử phiên của vị trí đó**, kể cả phiên mở. Kết thúc phiên bằng `USER_ENDED` giữ vị trí, thông tin và ảnh. Chuyển sang vị trí khác đóng phiên trước với `SWITCHED`.
- Migration chỉ tạo một phiên mở nếu có một vị trí active. Phiên legacy có `startedAt = NULL`. Không tạo phiên cho các hàng lịch sử. Khi đóng hoặc chuyển phiên legacy, giữ `startedAt = NULL`, nên không có thời lượng để tính.
- Khi đồng hồ lùi, yêu cầu kết thúc hoặc chuyển sớm hơn thời điểm bắt đầu bị từ chối và transaction rollback. Dữ liệu không bị ép thành thời lượng bằng 0 để che lỗi đồng hồ. Đặt lại cùng vị trí active trả thành công mà giữ nguyên ID và thời điểm.
- Nếu phát hiện nhiều vị trí active hoặc cờ active ngoài 0/1, migration dừng trước khi tạo bảng. Fixture nhiều active đã xác minh vẫn ở V3 và giữ cả hai hàng. Với dữ liệu thật gặp tình huống này, đánh dấu **BLOCKED** cho bộ dữ liệu đó, giữ và sao lưu DB/WAL, kiểm tra bản sao rồi để Owner xác định vị trí thực sự active hoặc không có vị trí active. Sau quyết định, dùng quy trình sửa dữ liệu được duyệt để điều chỉnh cờ trong một transaction rồi kiểm thử migration lại. Không dùng thứ tự ID hoặc timestamp để tự quyết định và không xóa hàng.

## Kiểm thử tự động

| Lệnh / môi trường | PASS | FAIL | SKIP |
|---|---:|---:|---:|
| `testDebugUnitTest` | 4 | 0 | 0 |
| `connectedDebugAndroidTest` · API 24 | 38 | 0 | 0 |
| `connectedDebugAndroidTest` · API 37 | 35 | 0 | 3 |

`assembleDebug` và `assembleDebugAndroidTest` đều hoàn tất. Ba SKIP trên API 37 là các ca giới hạn ở SDK 24. Android test XML của AGP xuất chúng dưới dạng failure có `AssumptionViolatedException`. Bộ ca đó đã chạy và PASS trên API 24. TDD RED trên V3 xác nhận đúng khác biệt schema, kỳ vọng 4 và nhận 3.

[Build V3](../artifacts/g5-p2/build-v3.log) · [Build/test V4](../artifacts/g5-p2/build-v4.log) · [Connected log](../artifacts/g5-p2/connected-v4.log) · [JUnit API 24](../artifacts/g5-p2/junit-api24.xml) · [JUnit API 37](../artifacts/g5-p2/junit-api37.xml) · [JUnit RED](../artifacts/g5-p2/junit-red-api24.xml) · [Kết quả từng phương thức](../artifacts/g5-p2/test-results.json)

| # | Ca bắt buộc | API 24 | API 37 |
|---:|---|---|---|
| 1 | Fresh V4, schema và hai index | PASS | PASS |
| 2 | V3 → V4 có phiên active | PASS | PASS |
| 3 | V3 → V4 không có phiên active | PASS | PASS |
| 4 | V1 → V4 | PASS | PASS |
| 5 | V2 → V4 | PASS | PASS |
| 6 | GPS, metadata, photoPath và bytes ảnh | PASS | PASS |
| 7 | Unique index chặn phiên mở thứ hai | PASS | PASS |
| 8 | Lưu vị trí tạo phiên đầu tiên | PASS | PASS |
| 9 | Chuyển và đóng phiên trước bằng SWITCHED | PASS | PASS |
| 10 | Kết thúc bằng USER_ENDED, giữ vị trí và ảnh | PASS | PASS |
| 11 | Yêu cầu kết thúc lặp/cũ không đổi phiên | PASS | PASS |
| 12 | Đặt lại cùng vị trí active là idempotent | PASS | PASS |
| 13 | Đặt lại vị trí cũ tạo phiên mới | PASS | PASS |
| 14 | SQLite từ chối insert sau cập nhật và rollback toàn bộ | PASS | PASS |
| 15 | FK CASCADE xóa phiên mở và đóng của vị trí bị xóa | PASS | PASS |
| 16 | Đóng và mở lại database | PASS | PASS |
| 17 | Sửa metadata, GPS và ảnh giữ phiên | PASS | PASS |
| 18 | Đồng hồ lùi và thời điểm bắt đầu legacy không tạo thời lượng sai | PASS | PASS |
| + | Nhiều active chặn upgrade và giữ nguyên V3 | PASS | PASS |

## Nâng cấp APK và hồi quy G1–G4

APK V3 được build từ baseline và cài lên AVD API 24 mới. Tạo một vị trí lịch sử và một vị trí active có metadata và ảnh qua DocumentsUI thật. Sau `adb install -r` APK V4, Android giữ `firstInstallTime`, Room giữ nguyên toàn bộ hai hàng và JPEG giữ nguyên SHA-256. Room chỉ thêm một phiên legacy với `startedAt = NULL`. Đã mở và kiểm tra ảnh trên Home, History và file JPEG. Sau force-stop và mở lại, dữ liệu vẫn khớp. Đặt vị trí lịch sử thành active đóng phiên legacy bằng `SWITCHED`, giữ thời điểm bắt đầu chưa biết. Xóa các vị trí thử qua UI dọn cả phiên và JPEG.

[APK SHA-256](../artifacts/g5-p2/apk-sha256.json) · [Lệnh cài cập nhật](../artifacts/g5-p2/api24/install-v4.txt) · [Kết quả nâng cấp](../artifacts/g5-p2/api24/upgrade-result.json) · [Schema SQL V3](../artifacts/g5-p2/schema-v3.sql) · [Schema SQL V4](../artifacts/g5-p2/schema-v4.sql) · [Room trước](../artifacts/g5-p2/api24/room-before-upgrade.json) · [Room sau](../artifacts/g5-p2/api24/room-after-upgrade.json) · [Room sau chuyển](../artifacts/g5-p2/api24/room-after-switch.json) · [Home sau nâng cấp](../artifacts/g5-p2/api24/screenshots/v4-after-upgrade.png) · [Ảnh trong History](../artifacts/g5-p2/api24/screenshots/v4-history-photo.png)

API 37 PASS luồng G3 qua UI. Từ chối quyền dùng được chế độ thủ công. Cấp quyền lấy tọa độ tổng hợp từ AVD, lưu Room với một phiên mở và gửi cùng cặp tọa độ đến Google Maps đến 7 chữ số thập phân. Bằng chứng GPS chỉ chứa tọa độ tổng hợp. [GPS/Maps](../artifacts/g5-p2/api37/gps-maps-result.json) · [Log API 37](../artifacts/g5-p2/device-api37.log)

API 24 PASS **11/11** ca hồi quy UI G1–G4. Luồng thực tế bao gồm Home/Lưu xe/Lịch sử, tên bắt buộc, lưu thủ công, nhấn lưu liên tiếp, đổi vị trí active, chọn/đổi/bỏ ảnh, bàn phím, xoay, Back và xóa. Mỗi lần đọc Room đều kiểm tra phiên mở trùng vị trí active. Room cuối rỗng và crash buffer ghi 0 ParkPin. [Hồi quy UI](../artifacts/g5-p2/api24/regression-result.json) · [Log API 24](../artifacts/g5-p2/device-api24.log) · [Room cuối](../artifacts/g5-p2/api24/room-after-regression.json) · [Crash buffer](../artifacts/g5-p2/api24/crash-verdict.txt) · [Script QA](../artifacts/g5-p2/qa_upgrade.py)

Không có ca bắt buộc FAIL hoặc BLOCKED trong các môi trường QA đã chạy. Ba ca API 24 có SKIP đúng phạm vi trên API 37. Dữ liệu nhiều active chỉ xuất hiện trong fixture kiểm thử từ chối migration. Không chạy bản V4 trên điện thoại chứa dữ liệu người dùng.

Giữ thay đổi local để tích hợp cùng G5-P3/P4. Phạm vi kết thúc ở lớp dữ liệu Room. Design Master, G5-P1, Repository, Fragment và Lifecycle Controller giữ nguyên.
