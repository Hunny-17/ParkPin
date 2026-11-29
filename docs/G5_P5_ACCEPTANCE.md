# ParkPin G5-P5 — Nghiệm thu kỹ thuật tích hợp

**PASS G5-P5**. APK debug bàn giao G5-P6 được lấy từ clean build của source snapshot bên dưới và xác minh lại byte APK đang cài trên hai AVD. Physical Device QA có trạng thái **SKIP** trong G5-P5.

| Mục | Kết quả |
| --- | --- |
| QA-01 · Source Integrity | **PASS** |
| QA-02 · Clean Build | **PASS** |
| QA-03 · Room V4 & Migration | **PASS** |
| QA-04 · Business Lifecycle E2E | **PASS** |
| QA-05 · Concurrency | **PASS** |
| QA-06 · Android Lifecycle | **PASS** |
| QA-07 · Regression | **PASS** |
| QA-08 · Visual & Interaction | **PASS** |
| QA-09 · APK Integrity | **PASS** |
| QA-10 · Acceptance Evidence | **PASS** |

## QA-01 — Source Integrity

- `main` tại `364ae23d90715e5bdbda387882d35b598b41c9ff`. Đối chiếu 74 build input trước chỉnh sửa với bản P4 đã build. Kết quả khớp từng file, gồm source chưa được Git theo dõi. Báo cáo và bằng chứng P2, P3, P4 được đối chiếu SHA-256 trước và sau. AVD API 37 được tái sử dụng và tự ghi nối vào log P4 đang mở. SHA-256 của toàn bộ phần log P4 ban đầu vẫn khớp. [Đối chiếu phần log gốc](../artifacts/g5-p5/prior-evidence-live-log.json)
- G5-P5 chỉnh hàng nút trong `item_parking_spot.xml` và bổ sung `ParkingTickerLifecycleTest.java` cho phép đo trên Android. Design Master U0–U6 và G5-P1 vẫn ở bản đã khóa.
- Snapshot QA dùng JDK 17 như các lượt nghiệm thu trước. `gradle/gradle-daemon-jvm.properties` local yêu cầu JDK 25 và được giữ ở workspace với SHA-256 ghi riêng. Fingerprint dùng đường dẫn chuẩn hóa đã sắp xếp và SHA-256 byte của từng build input. [Diff ban đầu](../artifacts/g5-p5/working-tree-initial.patch) · [Danh sách untracked](../artifacts/g5-p5/working-tree-untracked.txt) · [Đối chiếu P2/P3/P4](../artifacts/g5-p5/source-integrity.json) · [Manifest nguồn](../artifacts/g5-p5/source-final.json)

## QA-02 — Clean Build

Lệnh chạy trong snapshot riêng gồm `:app:clean`, `:app:testDebugUnitTest`, `:app:assembleDebug`, `:app:assembleDebugAndroidTest` và `:app:lintDebug`. Build dùng JDK 17.0.21.1, Gradle 9.6.0, compile SDK 37.

| Mốc | Lỗi lint | Cảnh báo lint |
| --- | ---: | ---: |
| HEAD đối chứng | 0 | 108 |
| G5-P2/P3/P4 trước sửa | 0 | 111 |
| APK G5-P5 cuối | 0 | 111 |

So với HEAD, 106 cảnh báo giữ nguyên, 5 xuất hiện và 2 biến mất. Chênh lệch thuộc `HardcodedText` ở Home và `SetTextI18n` ở Home hoặc Save, đã có tại đầu P5. P5 không phát sinh cảnh báo lint. Cảnh báo cú pháp Groovy DSL bị deprecate xuất hiện ở cả build HEAD và build cuối. [Build cuối](../artifacts/g5-p5/build.log) · [Build đối chứng](../artifacts/g5-p5/build-baseline.log) · [Đối chiếu cảnh báo đầy đủ](../artifacts/g5-p5/lint-comparison.json)

## QA-03 — Room V4 & Migration

- Instrumentation chạy fresh V4 và V1/V2/V3 → V4 trên cả API 24 lẫn API 37. Các test bao phủ V3 có hoặc thiếu vị trí active, từ chối dữ liệu có nhiều active, unique slot, cascade, rollback và reopen.
- API 24 cài V3, tạo hai vị trí QA bằng giao diện và chọn JPEG thật qua trình chọn tài liệu. Tọa độ GPS cố định được gán vào bản ghi fixture V3 trước nâng cấp. `install -r` giữ thời điểm cài ban đầu, toàn bộ trường và ID vị trí, byte JPEG và đúng một phiên legacy có `startedAt = NULL`. Snapshot sau force-stop/restart trùng với snapshot sau nâng cấp. Chuỗi migration tăng dần do Room thực thi. [Room V3](../artifacts/g5-p5/api24/room-upgrade-before.json) · [Room V4](../artifacts/g5-p5/api24/room-upgrade-after.json) · [Sau restart](../artifacts/g5-p5/api24/room-upgrade-restart.json) · [Kiểm tra APK đã cài](../artifacts/g5-p5/api24/installed-parkpin-g5-p5-debug.json)

## QA-04 — Business Lifecycle E2E

Luồng UI trên API 37 đi qua Fragment và Repository của APK bàn giao. Các mốc lưu, sửa, kết thúc, chuyển và xóa được đối chiếu với snapshot Room. Instrumentation xác minh riêng API đọc và transaction của Repository.

| Ca | Kiểm tra | Kết quả | Bằng chứng |
| --- | --- | --- | --- |
| 01 | Khởi động khi chưa có vị trí | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/room-e2e-01-empty.json) |
| 02 | Lưu vị trí A | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/room-e2e-02-save-a.json) |
| 03 | Kiểm tra phiên và bộ đếm | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/screenshots/home-active.png) |
| 04 | Chỉnh sửa vị trí A | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/room-e2e-04-edit-a.json) |
| 05 | Tìm xe | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/maps-intent.txt) |
| 06 | Hủy kết thúc phiên | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/room-e2e-06-cancel-end.json) |
| 07 | Kết thúc phiên A | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/room-e2e-07-end-a.json) |
| 08 | Kiểm tra lịch sử phiên A | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/checks.json) |
| 09 | Đặt lại A thành hiện tại | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/room-e2e-09-reopen-a.json) |
| 10 | Lưu B và xác nhận chuyển phiên | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/room-e2e-10-offline-switch.json) |
| 11 | Kiểm tra lịch sử A và B | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/screenshots/history-multi-session.png) |
| 12 | Restart ứng dụng | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/room-e2e-12-restart.json) |
| 13 | Kết thúc B | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/room-e2e-13-end-b.json) |
| 14 | Xác nhận xóa A | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/screenshots/dialog-delete.png) |
| 15 | Kiểm tra dữ liệu và ảnh còn lại | **PASS** | [Bằng chứng](../artifacts/g5-p5/api37/room-e2e-15-after-delete.json) |

## QA-05 — Concurrency

- Nhấn Lưu hai lần trên API 37 và xác nhận chuyển chỉ tạo một vị trí B và một phiên mới. Hủy dialog giữ bản nháp và Room giữ trạng thái trước chuyển.
- API 24 dùng kết nối SQLite QA riêng giữ khóa ghi. Hai chạm nút xác nhận kết thúc và xoay màn hình diễn ra khi khóa còn giữ. Ảnh 640 × 320 hiển thị “Đang kết thúc phiên đỗ...”. Sau khi mở khóa, đúng một phiên kết thúc bằng `USER_ENDED`. [Ảnh khi khóa ghi](../artifacts/g5-p5/api24/screenshots/rotation-while-writer-locked.png) · [Room sau mở khóa](../artifacts/g5-p5/api24/room-rotation-after-pending-end.json)
- Instrumentation kiểm tra 40 lượt chuyển phiên xen kẽ đọc snapshot, ID cũ, kết thúc lặp và rollback SQLite trên cả hai API. Kiểm thử controller xác minh callback đến sau khi View đã hủy và thông báo chỉ xuất hiện sau kết quả ghi. Bốn vòng chạm nhanh qua ba tab đưa nội dung về đúng Trang chủ. [Kết quả API 24](../artifacts/g5-p5/api24/instrumentation.json) · [Kết quả API 37](../artifacts/g5-p5/api37/instrumentation.json)

## QA-06 — Android Lifecycle

- UI Automator ghi nhận bộ đếm tiếp tục đúng trên phiên cũ sau background/foreground và force-stop/restart. Test Android mới gắn `TextWatcher` lên TextView bộ đếm thật để đo render lúc resume, pause, chuyển Fragment và tái tạo Activity. Phạm vi đo là cập nhật ticker trên các View đã quan sát. [Sau restart](../artifacts/g5-p5/api37/screenshots/home-after-restart.png) · [Sau foreground](../artifacts/g5-p5/api37/screenshots/home-after-foreground.png)
- Đổi đồng hồ **AVD API 24**, đọc lại epoch bằng ADB và xác minh bộ đếm vượt 25 giờ. Khi đồng hồ lùi trước thời điểm bắt đầu, UI hiển thị “Không xác định”. Xác nhận kết thúc khi đó báo lỗi và Room giữ nguyên. Đồng hồ được khôi phục sau ca test. [Hơn 24 giờ](../artifacts/g5-p5/api24/screenshots/clock-over-24h.png) · [Lỗi và thử lại](../artifacts/g5-p5/api24/screenshots/error-end-clock-rollback.png) · [Room sau lỗi](../artifacts/g5-p5/api24/room-error-end-room-retained.json)

## QA-07 — Regression

| Bộ test | G5-P4 | G5-P5 |
| --- | --- | --- |
| JVM | 19 PASS | 19 PASS |
| Instrumentation API 24 | 51 PASS | 52 PASS |
| Instrumentation API 37 | 48 PASS, 3 SKIP | 49 PASS, 3 SKIP |

Mỗi API tăng một ca do `realHomeTickerStopsOnPauseAndAfterViewDestruction`. Ba ca `Api24CompatibilityTest` giữ điều kiện chỉ chạy trên API 24. Navigation, CRUD, GPS từ chối và cấp quyền, Maps, Photo Picker, ảnh sau restart, cleanup ảnh, lưu khi chế độ máy bay bật và Wi-Fi tắt, cùng migration đều có bằng chứng. API 24 dùng picker tài liệu và API 37 dùng Photo Picker của hệ điều hành. [JUnit và từng ca](../artifacts/g5-p5/test-results.json) · [Logcat API 24](../artifacts/g5-p5/api24/logcat.txt) · [Logcat API 37](../artifacts/g5-p5/api37/logcat.txt)

## QA-08 — Visual & Interaction

PP-VIS-01 tái hiện trên APK P4 với viền dưới bị cắt ở viewport 320 dp. P5 bỏ căn hàng theo baseline và điều chỉnh đệm nút. Ảnh APK cuối cho thấy chữ và viền đầy đủ. UI Automator đo nút 77 × 48 dp và thao tác chạm gần mép dưới đổi vị trí thành hiện tại. [Trước sửa](../artifacts/g5-p5/before-fix/screenshots/PP-VIS-01-before.png) · [Sau sửa](../artifacts/g5-p5/api24/screenshots/PP-VIS-01-after.png)

| Trạng thái | Ảnh Android đã mở kiểm tra |
| --- | --- |
| Home đang đỗ, bộ đếm và ảnh QA | [Mở ảnh](../artifacts/g5-p5/api37/screenshots/home-active.png) |
| Home báo kết thúc phiên | [Mở ảnh](../artifacts/g5-p5/api37/screenshots/home-ended.png) |
| Phiên legacy, nội dung thời lượng không xác định hiển thị đầy đủ | [Mở ảnh](../artifacts/g5-p5/api24/screenshots/legacy-full.png) |
| Dialog kết thúc phiên | [Mở ảnh](../artifacts/g5-p5/api37/screenshots/dialog-end.png) |
| Dialog chuyển phiên với chế độ máy bay | [Mở ảnh](../artifacts/g5-p5/api37/screenshots/dialog-switch.png) |
| Lịch sử có nhiều phiên, kèm lý do chuyển phiên | [Mở ảnh](../artifacts/g5-p5/api37/screenshots/history-multi-session.png) |
| Lịch sử sau xóa A, chỉ còn B và ảnh B | [Mở ảnh](../artifacts/g5-p5/api37/screenshots/history-after-delete.png) |
| Màn hình 320 dp, viền và nhãn nút hiển thị đầy đủ | [Mở ảnh](../artifacts/g5-p5/api24/screenshots/PP-VIS-01-after.png) |
| Thông báo lỗi thật khi đồng hồ lùi | [Mở ảnh](../artifacts/g5-p5/api24/screenshots/error-end-clock-rollback.png) |
| Xoay khi UI đang kết thúc phiên và SQLite giữ khóa ghi | [Mở ảnh](../artifacts/g5-p5/api24/screenshots/rotation-while-writer-locked.png) |

## QA-09 — APK Integrity

| Trường | Giá trị |
| --- | --- |
| Fingerprint nguồn SHA-256 | `78077a9163e30ecc7e55f887aaac9a551dcb5180088d130e8c7ec826be483adc` |
| APK SHA-256 | `8c915791fd91b467021680d2f479001d8b22c51851f054b708ed1625bdb01095` |
| Dung lượng | 7886021 byte |
| Application ID | `com.tranquochuy.parkpin` |
| Version name / code | `0.5.0-g4-dev` / `5` |
| Min / target SDK | `24` / `37` |
| Variant và ký | Debug, chứng thư debug, APK Signature Scheme v2 |

Hash của `base.apk` trên mỗi AVD được đọc lại qua ADB và trùng hash file bàn giao. APK bàn giao G5-P6 `artifacts/g5-p5/parkpin-g5-p5-debug.apk` (local) · [APK manifest](../artifacts/g5-p5/apk-manifest.json) · [Kiểm tra chữ ký](../artifacts/g5-p5/apk-signature.txt)

## QA-10 — Acceptance Evidence

[Kết quả từng ca](../artifacts/g5-p5/test-results.json) · [Kịch bản ADB](../artifacts/g5-p5/qa_emulator.py) · [Diễn biến API 24](../artifacts/g5-p5/ui-api24.log) · [Diễn biến API 37](../artifacts/g5-p5/ui-api37.log). Room snapshots lấy từ bản sao DB/WAL. Tên vị trí, tọa độ và ảnh trong bằng chứng đều là fixture QA. Các đoạn gián đoạn do cuộn, chọn thẻ Lịch sử và định dạng UTC được chạy lại từ snapshot fixture đã đối chiếu. Cùng APK debug được dùng trong các lượt tiếp tục.

### Tồn đọng

- Cảnh báo bản địa hóa đã tồn tại trong G5 trước P5 và deprecation Gradle đã có ở HEAD.
- Physical Device QA được ghi tại [G5-P6](G5_P6_ACCEPTANCE.md). APK nghiệm thu chuẩn được lưu local.
