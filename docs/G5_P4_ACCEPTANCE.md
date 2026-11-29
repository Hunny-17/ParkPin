# ParkPin G5-P4 — Nghiệm thu Parking Lifecycle Controller

## Baseline và môi trường

- Branch **main**, Git HEAD **364ae23d90715e5bdbda387882d35b598b41c9ff**. APK được build từ HEAD này cùng thay đổi local G5-P2, G5-P3 và G5-P4.
- JDK 17, Gradle 9.6.0, Android SDK 37. Android Emulator 37.2.12.0 (build 16428233). AVD riêng **ParkPin_G5P4_API24** (Android 7.0, x86_64, emulator-5568) và **ParkPin_G5P4_API37** (Android 17, x86_64, emulator-5570).
- Kiểm tra SHA-256 của các file Java đã nghiệm thu G5-P3. Thay đổi Java trên các file đã có tập trung ở ba Fragment và việc xếp giao dịch điều hướng trong MainActivity. Schema Room V4, Repository, DAO, migration và tài liệu thiết kế khóa được giữ nguyên.
- Build trong thư mục QA riêng với JDK 17. Tệp Gradle criteria local hiện có được giữ tại workspace. [Preflight](../artifacts/g5-p4/preflight.txt) · [API 24](../artifacts/g5-p4/device-api24.txt) · [API 37](../artifacts/g5-p4/device-api37.txt)

## Build và hồi quy

| Hạng mục | Kết quả |
| --- | --- |
| APK debug và APK instrumentation | PASS |
| JVM | 19 PASS, gồm 10 ca controller |
| Instrumentation API 24 | 51 PASS |
| Instrumentation API 37 | 48 PASS, 3 SKIP |
| Hồi quy G1–G4 trên API 24 | 11/11 PASS |
| GPS và Maps trên API 37 | PASS |
| Nâng cấp APK V3 → V4 tại chỗ trên API 24 | PASS |

Ba ca `Api24CompatibilityTest` sử dụng JUnit assumption để giới hạn ở API 24. Báo cáo XML của AGP ghi các assumption này trong thẻ failure. Kết quả JSON phân loại ba ca đó là SKIP.

[Build log](../artifacts/g5-p4/build.log) · [Instrumentation log](../artifacts/g5-p4/connected.log) · [Kết quả từng test và SHA-256 APK](../artifacts/g5-p4/test-results.json)

## Kết quả 25 ca yêu cầu

| Ca | Kiểm tra | Kết quả | Bằng chứng |
| --- | --- | --- | --- |
| 01 | Khởi động khi chưa có phiên | **PASS** | Home không hiện nút kết thúc khi Room không có phiên đang mở. |
| 02 | Bắt đầu phiên mới | **PASS** | Lưu vị trí từ form. Vị trí và phiên mở đồng bộ trong Room. |
| 03 | Bộ đếm thời gian thực | **PASS** | UI Automator đọc hai mốc thời lượng trên cùng phiên. |
| 04 | Phiên dài hơn 24 giờ | **PASS** | JVM định dạng 25:01:01 từ đồng hồ kiểm thử. |
| 05 | Phiên legacy | **PASS** | Nâng cấp APK với vị trí có ảnh. Home và Room giữ thời điểm bắt đầu chưa xác định. |
| 06 | Đồng hồ thiết bị lùi | **PASS** | JVM và DAO dùng đồng hồ kiểm thử. Thời lượng trước startedAt là null, 0 ms hợp lệ. |
| 07 | Hủy kết thúc phiên | **PASS** | Bấm Hủy trong dialog kết thúc. Snapshot Room trước và sau giống nhau. |
| 08 | Xác nhận kết thúc phiên | **PASS** | Home báo thành công, Room ghi USER_ENDED và History hiển thị phiên đóng. |
| 09 | Kết thúc thất bại và thử lại | **PASS** | JVM phủ nhánh hồi phục và thử lại. SQLite trigger trong instrumentation xác minh rollback. |
| 10 | Nhấn kết thúc liên tục | **PASS** | JVM giữ một lệnh end khi nhấn liên tiếp. Instrumentation thử lại cùng ID. |
| 11 | Callback dùng ID phiên cũ | **PASS** | JVM và instrumentation dùng ID đã cũ sau khi đổi phiên. |
| 12 | Tìm xe giữ nguyên phiên | **PASS** | Maps nhận tọa độ QA đúng với Room. Phiên giữ nguyên sau khi quay lại ParkPin. |
| 13 | Chuyển phiên từ Lưu xe | **PASS** | Lưu B khi A đang đỗ, xác nhận chuyển. Room có một phiên mở của B. |
| 14 | Hủy chuyển phiên giữ form và ảnh | **PASS** | API 24 giữ tên và ảnh chọn. API 37 giữ đủ năm trường và GPS. Room giữ nguyên. |
| 15 | Đặt hiện tại từ Lịch sử | **PASS** | Đặt hiện tại từ History, xác nhận khi phiên khác đang mở. |
| 16 | Chỉnh sửa giữ nguyên thời gian bắt đầu | **PASS** | Sửa tên và đổi ảnh. So sánh toàn bộ phiên mở trước và sau khi sửa. |
| 17 | Giữ lịch sử nhiều phiên | **PASS** | Tái kích hoạt vị trí cũ. Room giữ hai phiên của vị trí đó và lý do SWITCHED. |
| 18 | Kết thúc giữ GPS và ảnh | **PASS** | API 24 so byte JPEG. API 37 so toàn bộ tọa độ và metadata GPS. |
| 19 | Background và foreground | **PASS** | Nhấn Home hệ thống, mở lại và đọc bộ đếm. Room giữ cùng phiên. |
| 20 | Force-stop và khởi động lại | **PASS** | Force-stop qua ADB rồi khởi động lại. Thời lượng và phiên được khôi phục. |
| 21 | Xoay màn hình | **PASS** | Xoay ngang rồi dọc trên emulator, so snapshot và giá trị hiển thị. |
| 22 | Chuyển Fragment liên tục | **PASS** | Bốn vòng chuyển nhanh ba Fragment. Home hiển thị lại timer. |
| 23 | Một ticker foreground | **PASS** | Ticker giả xác minh từng lượt chỉ có một Runnable, hủy khi View pause hoặc dispose. |
| 24 | Callback tới sau khi View bị hủy | **PASS** | Callback đọc/kết thúc/chuyển đến sau khi dispose không render hoặc ghi thêm. |
| 25 | Xóa vị trí có nhiều phiên | **PASS** | Xác nhận cảnh báo xóa, kiểm tra cascade trên vị trí có hai phiên. |

## Controller và xác minh dữ liệu

- Home đăng ký observer trong `onResume`, hủy tick và vô hiệu callback đọc cũ trong `onPause`, giải phóng controller khi View bị hủy. Bộ đếm tính lại từ `startedAt` và đồng hồ hệ thống mỗi giây. JVM xác minh một tick đang chờ, cập nhật ngay theo đồng hồ, hủy callback đọc/ghi đến muộn, 25 giờ và đồng hồ lùi.
- Home khóa thao tác kết thúc trong lúc chờ transaction và gửi ID phiên hiển thị trong dialog. Kết quả `false` buộc đọc lại phiên. Kiểm thử controller mô phỏng lỗi để xác nhận đường retry. Instrumentation gây lỗi SQLite trong transaction và kiểm tra rollback của cả hai bảng cùng callback trên main thread.
- Lưu xe và Lịch sử đọc phiên trước khi đưa ra xác nhận, kiểm tra lại ID nếu phiên thay đổi trong lúc dialog mở, rồi dùng transaction `saveActive` hoặc `activate` hiện có. History lấy danh sách từ truy vấn tổng hợp G5-P3. Xóa vị trí thực hiện cascade toàn bộ lịch sử phiên của vị trí đó.
- Các snapshot Room được truy vấn trên bản sao DB/WAL lấy từ AVD. Tên vị trí, thông tin nhập, JPEG và tọa độ đều là dữ liệu QA. GPS dùng tọa độ giả lập `10.125000, 106.500000`.

## Bằng chứng Android

- **Home và vòng đời** [Phiên đang đỗ](../artifacts/g5-p4/api37/screenshots/active-timer.png) · [Phiên legacy](../artifacts/g5-p4/api24/screenshots/legacy-home.png) · [Xoay ngang](../artifacts/g5-p4/api37/screenshots/timer-landscape.png) · [Sau force-stop](../artifacts/g5-p4/api37/screenshots/timer-after-force-stop.png) · [Home sau kết thúc](../artifacts/g5-p4/api37/screenshots/after-end-home.png)
- **Dialog và Lịch sử** [Xác nhận kết thúc](../artifacts/g5-p4/api37/screenshots/end-confirm.png) · [Xác nhận chuyển từ Lưu xe](../artifacts/g5-p4/api24/screenshots/save-switch-confirm.png) · [Form giữ GPS và các trường](../artifacts/g5-p4/api37/screenshots/cancel-keeps-fields-gps.png) · [Ảnh giữ lại trong form](../artifacts/g5-p4/api24/screenshots/cancel-keeps-photo-draft.png) · [Chuyển từ Lịch sử](../artifacts/g5-p4/api24/screenshots/history-switch-confirm.png) · [Phiên đã kết thúc](../artifacts/g5-p4/api37/screenshots/history-user-ended.png) · [Xóa có cảnh báo cascade](../artifacts/g5-p4/api24/screenshots/delete-with-cascade-warning.png)
- **Nâng cấp APK và Room** [Kết quả nâng cấp](../artifacts/g5-p4/api24/upgrade-result.json) · [V3](../artifacts/g5-p4/api24/room-before-upgrade.json) · [V4](../artifacts/g5-p4/api24/room-after-upgrade.json) · [Trước chuyển](../artifacts/g5-p4/api24/room-before-save-switch.json) · [Sau chuyển](../artifacts/g5-p4/api24/room-after-save-switch.json) · [Sau hủy kết thúc](../artifacts/g5-p4/api37/room-end-cancelled.json) · [Sau xác nhận kết thúc](../artifacts/g5-p4/api37/room-after-user-end.json) · [Sau xóa nhiều phiên](../artifacts/g5-p4/api24/room-after-multi-session-delete.json)
- **Tái hiện và sửa chuyển tab** [Ảnh trước sửa](../artifacts/g5-p4/navigation-before-fix.png) · [Ảnh sau sửa](../artifacts/g5-p4/navigation-after-fix.png) · [Instrumentation trước sửa](../artifacts/g5-p4/rapid-nav-red.log) · [Instrumentation sau sửa](../artifacts/g5-p4/rapid-nav-green.log)
- **Log emulator** [Toolchain](../artifacts/g5-p4/toolchain.txt) · [Ảnh timer API 24](../artifacts/g5-p4/api24/screenshots/active-timer.png) · [Ảnh timer API 24 sau xoay](../artifacts/g5-p4/api24/screenshots/timer-landscape.png) · [API 24 UI và nâng cấp APK cuối](../artifacts/g5-p4/ui-final-api24.log) · [API 24 logcat](../artifacts/g5-p4/api24/parkpin-logcat.txt) · [API 37 UI APK cuối](../artifacts/g5-p4/ui-final-api37.log) · [API 37 logcat](../artifacts/g5-p4/api37/parkpin-logcat.txt)

## Danh sách file

| File | Thay đổi |
| --- | --- |
| `app/src/main/java/com/tranquochuy/parkpin/ui/ParkingLifecycleController.java` | Trạng thái phiên, ticker, xác nhận, khóa và callback |
| `app/src/main/java/com/tranquochuy/parkpin/ui/ParkingDialogs.java` | Dialog xác nhận chuyển dùng chung |
| `app/src/main/java/com/tranquochuy/parkpin/ui/ParkingSessionText.java` | Định dạng thời lượng và mốc thời gian |
| `app/src/main/java/com/tranquochuy/parkpin/ui/HomeFragment.java` | Điều phối theo lifecycle View, kết thúc và retry |
| `app/src/main/java/com/tranquochuy/parkpin/ui/SaveParkingFragment.java` | Xác nhận chuyển khi lưu mới, giữ draft nếu hủy |
| `app/src/main/java/com/tranquochuy/parkpin/ui/HistoryFragment.java` | Phiên gần nhất, số phiên, xác nhận chuyển và cảnh báo xóa |
| `app/src/main/res/layout/screen_home.xml` | Khối thời lượng, nút kết thúc và thông báo |
| `app/src/main/res/layout/item_parking_spot.xml` | Khối tóm tắt phiên |
| `app/src/main/res/drawable/bg_parking_timer.xml` | Nền của khối thời lượng |
| `app/src/test/java/com/tranquochuy/parkpin/ui/ParkingLifecycleControllerTest.java` | Kiểm thử thời gian, callback, khóa và xác nhận |
| `app/src/main/java/com/tranquochuy/parkpin/MainActivity.java` | Theo dõi đích mới nhất của các giao dịch Fragment đang chờ |
| `app/src/androidTest/java/com/tranquochuy/parkpin/NavigationRapidSwitchTest.java` | Hồi quy chuyển tab trong cùng lượt main thread |
| `docs/G5_P4_ACCEPTANCE.md` | Báo cáo nghiệm thu |
| `artifacts/g5-p4/` | Script QA, kết quả máy đọc, log, JUnit, snapshot và ảnh Android |

## Kết luận và giới hạn

**PASS G5-P4.** 25/25 PASS, 0 FAIL, 0 SKIP, 0 BLOCKED.

Các lần dừng kịch bản API 24 lúc đầu yêu cầu sửa cách đọc và thao tác UI. Lần chạm thứ hai ở tọa độ nút Lưu nằm ngoài dialog nên Android đóng dialog và Room không đổi. Android 7 cũng nối nhãn của ô nhập vào văn bản accessibility. Kịch bản cũng dùng quãng vuốt theo chiều cao viewport để đọc timer khi xoay ngang. Lượt APK cuối tiếp tục từ fixture đã xác minh sau khi daemon ADB kết nối lại. [Tái hiện chạm ngoài dialog](../artifacts/g5-p4/rapid-tap-diagnosis.log)

Đã sửa lỗi lệch giữa tab được chọn và Fragment hiển thị khi giao dịch điều hướng còn đang chờ. Test tái hiện lỗi trước sửa và PASS trên APK cuối.

Ở viewport 320 dp, nhãn của nút Đặt hiện tại sẵn có xuống nhiều dòng. Thao tác thực hiện được trong regression. Phần bố cục nút thuộc lớp giao diện hiện hành.

Toàn bộ thay đổi G5-P2, G5-P3 và G5-P4 vẫn nằm local trên main.
