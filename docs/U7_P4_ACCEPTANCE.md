# ParkPin U7-P4 · Nghiệm thu Save Parking Native

**TECH PASS · Visual QA NOT_RUN** · 30/11/2026 · `main` tại `8b1a8f0ac8a86ed4c5851e89ca1ad5f17ead6a8f`.

Owner duyệt U7-P3 TECH PASS với 16/16 unit test, 16 Home View ID đúng kiểu và ticker hiện hữu. Visual QA P1–P3 giữ trạng thái NOT_RUN và chuyển sang P8–P9. G5 đã COMPLETE. Trước khi triển khai, đã đọc tài liệu P0–P3, ghi nhận yêu cầu bảo toàn thay đổi local và xác nhận working tree chưa có triển khai P4. [Preflight](U7_P0_PREFLIGHT.md) · [Kế hoạch U7](U7_IMPLEMENTATION_PLAN.md) · [Visual QA Matrix](U7_VISUAL_ACCEPTANCE_MATRIX.md) · [P1](U7_P1_ACCEPTANCE.md) · [P2](U7_P2_ACCEPTANCE.md) · [P3](U7_P3_ACCEPTANCE.md)

## Ánh xạ Design Master sang Android

| Thiết kế đã khóa | Android Native |
| --- | --- |
| U2 `.screen-head` | Nền trắng `#FFFFFF`, nhãn xanh, heading và logo U0 từ `u7_logo`. Chế độ sửa hiển thị “CHỈNH SỬA VỊ TRÍ” và “Cập nhật chỗ đỗ xe.” |
| U2 `.gps` | Card xanh dương `#2563EB`, icon mục tiêu từ `u7_ic_gps`, tiêu đề trắng, nhãn tùy chọn, vùng trạng thái trắng và hành động vàng. Chấm viền navy có bốn màu theo trạng thái, kèm thông báo chữ và nhãn hành động. |
| U2 `.formcard` | Card vàng `#F4C430`, bước 01, ô trắng `#FFFFFF`. Tên, cặp Tầng/Khu vực, Cột/ô đỗ và Ghi chú theo đúng thứ tự. Nhãn gắn với field qua `labelFor`. Ví dụ U2 là hint của ô trống. Tên là trường bắt buộc duy nhất. |
| U2 `.photo-card` | Card cam `#E87524`, bước 02, icon `u7_ic_camera`, viền nét đứt khi trống và viền liền khi có ảnh. Camera là biểu tượng của hành động mở Picker. Nút chọn/đổi vàng, nút bỏ màu trắng, ảnh từ draft riêng và thông báo lưu trên thiết bị. |
| U2 `.save` và `.save-status` | CTA xanh `#42D65B` với `u7_ic_check`, variant disabled xám thép `#B1B8C0`. Trạng thái tải hoặc lưu hiển thị nền vàng. Viền lỗi `#C92A2A` cùng chữ đỏ đậm `#7A1111`. |
| G5-P1 · Bắt đầu phiên mới và phản hồi lưu | Luồng `prepareSwitch` tiếp tục dùng `ParkingDialogs.confirmSwitch`. Hủy chỉ giải phóng trạng thái đang lưu. Xác nhận dùng callback ghi hiện hữu. Sửa gọi `updateDetails`. Thành công phát Toast và về Home sau callback ghi. |

Resource P1 được dùng trực tiếp gồm `u7_colors`, kích thước trong `u7_dimens`, typography `Heading`, `Section`, `Body`, `Label`, `Caption` và `Button`, cùng `Card`, `LayeredCard`, `Badge`, `IconContainer`, `TextInput`, `TextInputEditText`, nút Primary/Secondary và drawable disabled/focus. Các panel dùng shadow lệch 3 dp ngang, 4 dp dọc và viền navy `#142438`. [U2 V1](design/u2/ParkPin-U2-Bold-Urban-V1.html) · [G5-P1 Lifecycle V1](design/g5/ParkPin-G5-P1-Lifecycle-V1.html)

## File thay đổi trong P4

| File | Nội dung |
| --- | --- |
| [screen_save_parking.xml](../app/src/main/res/layout/screen_save_parking.xml) | Bố cục cuộn native và các nhóm U2 trong Fragment Save. |
| [SaveParkingFragment.java](../app/src/main/java/com/tranquochuy/parkpin/ui/SaveParkingFragment.java) | Nối nhãn, màu và visibility với trạng thái GPS, draft ảnh, bản ghi và thao tác lưu hiện hữu. |
| [u7_save.xml](../app/src/main/res/values/u7_save.xml) | Style và chuỗi tiếng Việt dùng riêng cho Save. |
| [u7_save_action.xml](../app/src/main/res/drawable/u7_save_action.xml), [u7_save_step.xml](../app/src/main/res/drawable/u7_save_step.xml) | Hành động vàng có trạng thái press/disabled và ô số bước navy. |
| [u7_save_gps_dot.xml](../app/src/main/res/drawable/u7_save_gps_dot.xml), [u7_save_photo_box.xml](../app/src/main/res/drawable/u7_save_photo_box.xml) | Chấm trạng thái GPS và khung ảnh theo draft. |
| [u7_save_status.xml](../app/src/main/res/drawable/u7_save_status.xml), [u7_save_error.xml](../app/src/main/res/drawable/u7_save_error.xml) | Viền navy cho phản hồi thường và viền đỏ cho lỗi. |
| [U7_VISUAL_ACCEPTANCE_MATRIX.md](U7_VISUAL_ACCEPTANCE_MATRIX.md), [U7_P4_ACCEPTANCE.md](U7_P4_ACCEPTANCE.md) | Bổ sung ca chuyển tiếp P8–P9 và báo cáo P4. |

Đã so SHA-256 trước và sau của 59 file local P0–P3. Có 58 file khớp toàn bộ, phần nội dung cũ của Matrix khớp từng byte và tám ca Save được nối ở cuối. Tám HTML Design Master và APK G5-P5 cũng khớp. APK G5-P5 giữ SHA-256 `8c915791fd91b467021680d2f479001d8b22c51851f054b708ed1625bdb01095`. Toàn bộ thay đổi P4 nằm local trên `main`.

## View ID và binding

Kiểu trước/sau khớp **15/15** trong XML và trong layout đã đóng gói, đối chiếu bằng AAPT2.

| View ID | Kiểu trước/sau | Binding hoặc vai trò |
| --- | --- | --- |
| `gps_status` | TextView | Nhãn GPS mặc định, lúc chờ, kết quả và lỗi. |
| `btn_capture_gps` | MaterialButton | Listener xin quyền hoặc yêu cầu GPS, khóa khi đang lấy. |
| `layout_place_name` | TextInputLayout | `setError` và xóa lỗi khi tên có nội dung. |
| `input_place_name` | TextInputEditText | Đọc tên, đặt focus khi thiếu và nạp tên lúc sửa. |
| `input_floor` | TextInputEditText | Đọc và nạp tầng. |
| `input_zone` | TextInputEditText | Đọc và nạp khu vực. |
| `input_column` | TextInputEditText | Đọc và nạp thông tin cột/ô đỗ. |
| `input_note` | TextInputEditText | Đọc và nạp ghi chú nhiều dòng. |
| `photo_preview` | ImageView | `PhotoViews.bind` đọc ảnh riêng, vừa khung ảnh. |
| `photo_status` | TextView | Trạng thái ảnh trống, đọc preview và lỗi decode. |
| `photo_error` | TextView | Lỗi do `PhotoDraftViewModel` trả về. |
| `btn_pick_photo` | MaterialButton | Activity Result Picker và nhãn Chọn/Đổi/Đang xử lý. |
| `btn_remove_photo` | MaterialButton | `photoDraft.remove`, chỉ hiện khi có ảnh draft. |
| `btn_save_parking` | MaterialButton | Validation, tạo vị trí hoặc cập nhật. Giữ điều kiện enabled hiện hữu. |
| `save_status` | TextView | Nhắc lưu offline, tải bản ghi, trạng thái ghi và lỗi. |

## Trạng thái form và vòng đời

Bảng ghi nhận mapping đã đối chiếu trong source. Kiểm tra khả năng hiển thị và thao tác trên Android của các trạng thái bên dưới là **NOT_RUN** tại P4.

| ID | Trạng thái | Tín hiệu và cách hiển thị |
| --- | --- | --- |
| U2-01 | Form trống | Trường trống với hint, chấm GPS cam, vùng ảnh trống với icon, CTA xanh và ghi chú dữ liệu lưu trên thiết bị. |
| U2-02 | Thiếu tên | Tên sau khi trim rỗng. Viền đỏ và lỗi tiếng Việt xuất hiện, focus về tên trước khi gọi ghi. |
| U2-03 | Đang lấy GPS | Chấm xanh dương, nhãn chờ và nút GPS disabled cho request hiện tại. Người dùng có thể nhập và lưu thủ công. |
| U2-04 | Có GPS | Chấm xanh lá, tọa độ từ kết quả hiện hữu với độ chính xác nếu có. Nút “LẤY LẠI GPS”. |
| U2-05 | Từ chối quyền | Chấm đỏ, thông báo rõ vẫn có thể lưu thủ công, nút “THỬ LẠI GPS”. |
| U2-06 | GPS thất bại | Chấm đỏ và nhắc kiểm tra định vị hoặc lưu thủ công. Callback bật lại nút GPS. |
| U2-07 | Đang xử lý ảnh | Nhãn “Đang chuẩn bị ảnh...” và nút “ĐANG XỬ LÝ…”. Draft busy khóa chọn/đổi, bỏ và lưu theo điều kiện hiện hữu. |
| U2-08 | Có ảnh | Preview ảnh riêng, viền liền, có nút đổi/bỏ. Khôi phục draft theo ViewModel. |
| U2-09 | Lỗi ảnh | Lỗi nhập ảnh dùng banner viền đỏ. Nếu preview riêng decode thất bại, `PhotoViews` tiếp tục báo ngay trong khung ảnh. Luồng hiện hữu cho phép chọn lại hoặc lưu thủ công. |
| U2-10 | Chỉnh sửa vị trí | Header chế độ sửa, CTA cập nhật và dữ liệu nạp theo ID. `updateDetails` giữ phiên hiện có. |
| U2-11 | Đang tải bản ghi | Trạng thái vàng, CTA disabled “ĐANG TẢI…”. Lỗi đọc hoặc vị trí mất được báo riêng. |
| U2-12 | Đang lưu | CTA disabled “ĐANG LƯU…”, thông báo kiểm tra phiên hoặc đang ghi. Điều kiện `saving` chống nhấn lặp. |
| U2-13 | Lưu thất bại | Viền đỏ và nội dung từ callback. Nhả khóa theo đường lỗi hiện hữu, giữ dữ liệu đã nhập. |
| U2-14 | Lưu thành công | `markSaved` từ callback thành công, Toast hệ thống và điều hướng Home. |
| G5-P1 | Xác nhận chuyển phiên | Dùng dialog hiện hữu. Hủy giải phóng draft đang chờ, xác nhận đi vào `saveActive` và transaction hiện hữu. |

GPS tiếp tục dùng Activity Result quyền và Fused Location. Picker tiếp tục dùng Activity Result và `PhotoDraftViewModel`/private storage. Kết quả GPS đã có vẫn được phục hồi qua Bundle. Room V4, DAO, Repository, Controller, Maps và Navigation nằm ngoài diff P4.

## Kết quả kiểm tra kỹ thuật

| Kiểm tra | Kết quả | Bằng chứng |
| --- | --- | --- |
| Debug APK | **PASS** | `assembleDebug` hoàn tất. AAPT2 đọc manifest và layout đóng gói, minSdk 24, targetSdk 37. |
| Instrumentation APK | **PASS** | `assembleDebugAndroidTest` hoàn tất. AAPT2 đọc manifest instrumentation, runner và minSdk 24. |
| Resource, ID và kiểu View | **PASS** | 8 XML P4 hợp lệ. 15 ID giữ kiểu trong APK. 5 nhãn liên kết với trường. |
| Unit tests tập trung | **PASS** | 6 chạy, 6 đạt, 0 lỗi, 0 bỏ qua. Kết quả từ [JUnit XML](../app/build/test-results/testDebugUnitTest/). |
| Instrumentation runtime | **NOT_RUN** | ADB trống. Các ca Photo Draft, private storage, Picker API 24, cập nhật phiên và chuyển phiên còn chờ thiết bị. APK instrumentation đã được đóng gói. |
| Visual QA và ảnh runtime | **NOT_RUN** | ADB trống và SDK hiện tại không liệt kê AVD. Chưa có ảnh Android P4. Các ca còn lại ở [SAVE-01–SAVE-08](U7_VISUAL_ACCEPTANCE_MATRIX.md#p8p9--ca-chuyển-tiếp-từ-u7-p4-save-parking). |

Lượt build cuối chạy offline trên Gradle 9.6.0, JDK Temurin 25.0.5.1, toolchain source/target Java 17 và SDK 37. Gradle in `BUILD SUCCESSFUL in 15s`, với 68 task (16 thực thi, 52 up to date). Cảnh báo baseline là cú pháp khai báo `namespace` trong Gradle Groovy DSL đã deprecated cho Gradle 10. Không có dependency mới. [Build config](../app/build.gradle)

| Suite JVM | Số ca đạt | Nội dung |
| --- | --- | --- |
| `ParkingSpotTest` | 1/1 | Chuẩn hóa dữ liệu nhập tay. |
| `GpsFixTest` | 3/3 | Hợp lệ tọa độ, tính tùy chọn của GPS và định dạng URI ổn định. |
| `ParkingLifecycleControllerTest` | 2/2 | Hủy chuyển phiên giữ nguyên write count và cho thử lại, callback cũ hoặc View hủy không ghi. |

Chạy lại phạm vi kỹ thuật bằng lệnh sau từ PowerShell.

```powershell
.\gradlew.bat --no-daemon --offline --console=plain --warning-mode all :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest --tests '*ParkingSpotTest' --tests '*GpsFixTest' --tests '*ParkingLifecycleControllerTest.cancelledSwitchNeverWritesAndCanBeRetried' --tests '*ParkingLifecycleControllerTest.obsoleteSwitchAndDestroyedViewDoNotWrite'
```

| APK cục bộ | Bytes | SHA-256 |
| --- | ---: | --- |
| [Debug](../app/build/outputs/apk/debug/app-debug.apk) | 9.436.437 | `10fb5f562ae76d085ddc669241aba53e1eb7d8d3af304ff1cdbef2f6785ae626` |
| [Instrumentation](../app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk) | 430.771 | `8e04dabf7ebcd7b62e901f29d0d279b6d58a791b4e59a98d384300ef95822369` |

## Khác biệt HTML và bàn giao P5

- Android dùng Roboto, nhãn field native, dp/sp, bàn phím và Photo Picker hệ thống. Các nút dùng chiều cao theo nội dung, tối thiểu 48 dp để hỗ trợ font scale. Viewport cuộn dùng cơ chế insets và `adjustResize` hiện hữu. Mức hiển thị thực tế ở 320 dp, font scale 1.0/1.5 và với IME cần xác nhận tại P9.
- Chấm GPS và trạng thái chuẩn bị ảnh là tín hiệu tĩnh, cập nhật theo kết quả thật. Preview dùng ảnh riêng theo draft. Các ví dụ nhập liệu chỉ xuất hiện dưới dạng hint.
- Phản hồi lưu vẫn dùng Toast hệ thống và dialog xác nhận G5 hiện hữu. Các component dialog và phản hồi dùng chung thuộc P7.
- P5 nhận bàn giao luồng History mở Edit cùng ID và luồng trở về Home sau khi cập nhật thành công. Dùng lại resource P1 và tham chiếu `SAVE-04` khi kiểm đường đi History → Save. P8–P9 chạy tám ca Save đã thêm vào Matrix, gồm instrumentation liên quan, ảnh runtime, TalkBack, 320 dp, font scale, keyboard và rotation. [Visual QA Matrix](U7_VISUAL_ACCEPTANCE_MATRIX.md)
