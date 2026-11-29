# ParkPin G5-P3 — Nghiệm thu Parking Lifecycle Repository

**PASS** tại máy local ngày 26/11/2026.

Baseline `364ae23d90715e5bdbda387882d35b598b41c9ff` trên `main`. Đã đọc báo cáo, kết quả test và bằng chứng nâng cấp G5-P2. Các checksum nguồn G5-P2 khớp trước khi làm. Sau thay đổi, schema, migration và transaction ghi của P2 vẫn giữ nguyên. `ParkingDao` chỉ thêm truy vấn đọc. Build dùng bản sao riêng với JDK 17, Gradle 9.6.0 và SDK 37. [Preflight](../artifacts/g5-p3/preflight.txt) · [JDK và Gradle](../artifacts/g5-p3/gradle-version.txt) · [Hash nguồn đã build](../artifacts/g5-p3/source-hashes.json)

## API và kiểu dữ liệu

| API mới trên `ParkingRepository` | Dữ liệu qua callback |
|---|---|
| `getActiveParking(callback)` | `ActiveParking` gồm `ParkingSpot spot` và `ParkingSession session`, hoặc `null` khi hết phiên |
| `endSession(expectedSessionId, callback)` | `Boolean`. `true` sau khi Room commit `USER_ENDED`. `false` nếu ID sai, cũ, đã kết thúc hoặc vị trí đã bị xóa |
| `getLatestSession(spotId, callback)` | `ParkingSession` mới nhất theo ID, hoặc `null` |
| `getSessionsForSpot(spotId, callback)` | `List<ParkingSession>` từ mới đến cũ. Rỗng nếu không có phiên hoặc vị trí đã bị xóa |
| `countSessionsForSpot(spotId, callback)` | `Long` gồm cả phiên mở và phiên đã kết thúc. 0 nếu không có phiên |
| `getHistoryEntries(callback)` | `List<ParkingHistoryEntry>`. Mỗi hàng chứa vị trí, phiên gần nhất nếu có và tổng số phiên. Bao gồm vị trí active và vị trí legacy chưa có phiên |

`saveActive`, `activate` và các API G1–G4 giữ chữ ký cũ. Repository dùng executor đơn hiện tại và chuyển cả `onResult` lẫn `onError` qua Main Thread. Kết thúc chỉ gọi transaction `ParkingSessionDao.endSession(expectedSessionId, now)` đã có. ID được kiểm tra trong transaction. Lỗi SQL đến `onError` sau rollback.

Active dùng một JOIN giữa phiên mở và vị trí. History dùng một câu SQL có `GROUP BY parkingSpotId`, `COUNT(*)` và `MAX(id)` rồi nối phiên mới nhất. Mỗi kết quả lấy vị trí và phiên từ cùng snapshot. Số câu SQL để đọc một danh sách History là 1, độc lập với số vị trí. [SQL do Room sinh](../artifacts/g5-p3/snapshot-queries.sql)

### Thời lượng

`ParkingDuration.elapsedMillis(startedAt, endedAt, open, now)` trả `Long` theo mili giây. Phiên mở dùng `now` do caller truyền. Phiên đóng dùng `endedAt`. `null` biểu thị thiếu timestamp, đồng hồ lùi trước lúc bắt đầu hoặc khoảng thời gian vượt phạm vi `long`. Thời lượng hợp lệ bằng 0 vẫn trả 0, và phiên dài hơn 24 giờ giữ đủ số mili giây. Utility không cần Android hoặc Room và không dùng `updatedAt`.

## File thay đổi

| File | Nội dung |
|---|---|
| `ParkingRepository.java` | API bất đồng bộ và constructor package-private cho test với Room thật |
| `ParkingDao.java` | Projection active/History, truy vấn phiên mới nhất và đếm phiên |
| `ActiveParking.java`, `ParkingHistoryEntry.java` | Kiểu dữ liệu đọc của Repository |
| `ParkingDuration.java` | Utility Java thuần |
| `ParkingLifecycleRepositoryTest.java` | 12 ca instrumentation chạy Repository và Room thật |
| `ParkingDurationTest.java` | 5 ca unit với timestamp xác định |
| Báo cáo này và `artifacts/g5-p3/` | Log, APK hashes, JUnit, SQL, ảnh và kết quả thử |

## Kiểm thử

| Môi trường | PASS | FAIL | SKIP | BLOCKED |
|---|---:|---:|---:|---:|
| JVM JDK 17 | 9 | 0 | 0 | 0 |
| AVD API 24 | 50 | 0 | 0 | 0 |
| AVD API 37 | 47 | 0 | 3 | 0 |

`assembleDebug` và `assembleDebugAndroidTest` PASS. Toàn bộ test P2 được chạy lại. Ba SKIP là test có điều kiện chỉ chạy trên API 24. AGP ghi chúng dưới dạng `AssumptionViolatedException` trong XML API 37. Các ca đó đều PASS trên API 24. TDD RED trên P2 chỉ ra utility thời lượng chưa tồn tại, rồi suite V4+P3 PASS. [Build log](../artifacts/g5-p3/build.log) · [Connected log](../artifacts/g5-p3/connected.log) · [JUnit API 24](../artifacts/g5-p3/junit-api24.xml) · [JUnit API 37](../artifacts/g5-p3/junit-api37.xml) · [JUnit RED](../artifacts/g5-p3/junit-red.xml) · [Từng test](../artifacts/g5-p3/test-results.json)

| # | Ca bắt buộc | Kết quả | Bằng chứng |
|---:|---|---|---|
| 1 | Đọc phiên hoạt động cùng vị trí | PASS | Repository trên API 24/37 |
| 2 | Không có phiên hoạt động | PASS | Trả null và History rỗng |
| 3 | Kết thúc hợp lệ | PASS | Lý do USER_ENDED, active được hạ |
| 4 | Kết thúc lặp | PASS | Trả false, thời điểm không đổi |
| 5 | Yêu cầu mang ID cũ sau chuyển phiên | PASS | Phiên mới còn mở, phiên cũ SWITCHED |
| 6 | Kết thúc lỗi và rollback | PASS | Trigger QA từ chối hạ active sau khi DAO đã thử đóng phiên. Cả hai bản ghi trở lại trạng thái mở, chỉ có callback lỗi |
| 7 | Kết thúc giữ vị trí và ảnh | PASS | Đường dẫn còn trong Room và JPEG riêng vẫn còn và khác rỗng |
| 8 | Bắt đầu phiên mới tại vị trí cũ | PASS | ID mới, phiên trước còn trong lịch sử |
| 9 | Phiên gần nhất | PASS | ID lớn nhất của vị trí |
| 10 | Đếm phiên | PASS | Đúng tổng cho hai vị trí và 0 sau xóa |
| 11 | Danh sách phiên và History | PASS | Thứ tự ID giảm dần, vị trí legacy trả count 0 và latest null |
| 12 | Legacy `startedAt NULL` | PASS | Room + unit. Kết thúc vẫn giữ NULL và thời lượng chưa xác định |
| 13 | Thời lượng đang hoạt động | PASS | Dùng `now` truyền vào, gồm 0 hợp lệ |
| 14 | Thời lượng đã kết thúc | PASS | Dùng `endedAt` dù `now` khác |
| 15 | Đồng hồ thiết bị lùi | PASS | Trả null; không trừ ra thời lượng âm |
| 16 | Phiên dài hơn 24 giờ | PASS | Giữ đúng 50 giờ ở cả phiên mở lẫn đóng |
| 17 | Sửa vị trí giữ phiên | PASS | ID và `startedAt` không đổi |
| 18 | Callback Main Thread | PASS | Gọi từ Main Thread khi worker bị chặn, kiểm tra callback đúng thread và một lần sau khi nhả worker; lỗi SQL cũng trả trên Main Thread |
| 19 | Xóa vị trí và cascade | PASS | Mất cả phiên mở và đóng, đọc vị trí đã xóa trả null/rỗng/0 |
| 20 | Snapshot khi chuyển phiên | PASS | 40 lần chuyển từ executor ghi độc lập xen kẽ đọc active và History. Mỗi snapshot khớp ID và chỉ có một phiên active |

## Nâng cấp và hồi quy G1–G4

Đã chạy lại nâng cấp bằng APK V3 thật sang APK Room V4 có G5-P3 trên `emulator-5564`. `adb install -r` giữ thời điểm cài ban đầu, hai bản ghi, toàn bộ trường và SHA-256 của JPEG. Phiên legacy duy nhất có `startedAt = NULL`. Sau restart, Home và History vẫn hiện ảnh. Chuyển và xóa qua UI giữ đồng bộ vị trí với phiên. [Kết quả nâng cấp](../artifacts/g5-p3/api24/upgrade-result.json) · [Room trước](../artifacts/g5-p3/api24/room-before-upgrade.json) · [Room sau](../artifacts/g5-p3/api24/room-after-upgrade.json) · [SHA-256 APK](../artifacts/g5-p3/apk-sha256.json)

API 24 PASS **11/11** ca UI gồm ba tab, tên bắt buộc, lưu thủ công, lưu liên tiếp, đổi active, chọn/đổi/bỏ ảnh, bàn phím, xoay, Back và xóa. Room cuối rỗng và crash buffer có 0 crash ParkPin. API 37 PASS cấp/từ chối GPS, lưu vị trí tổng hợp và Intent Google Maps khớp tọa độ Room. Tất cả bản ghi và ảnh trong bằng chứng là dữ liệu QA. [UI API 24](../artifacts/g5-p3/api24/regression-result.json) · [Log API 24](../artifacts/g5-p3/device-api24.log) · [Room cuối](../artifacts/g5-p3/api24/room-after-regression.json) · [Crash buffer](../artifacts/g5-p3/api24/crash-verdict.txt) · [GPS/Maps API 37](../artifacts/g5-p3/api37/gps-maps-result.json) · [Log API 37](../artifacts/g5-p3/device-api37.log) · [Harness QA](../artifacts/g5-p3/qa_regression.py)

Dừng ở nghiệm thu G5-P3. Thay đổi nằm local cùng G5-P2. Design Master và G5-P1 được giữ nguyên. Mã UI và Lifecycle Controller sẽ thuộc đợt tích hợp riêng. Schema vẫn là Room V4.
