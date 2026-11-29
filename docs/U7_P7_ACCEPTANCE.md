# ParkPin U7-P7 · Nghiệm thu UI States, Dialog và Feedback

**TECH PASS · Visual QA NOT_RUN · Instrumentation runtime NOT_RUN** · 30/11/2026.

Baseline `main` tại `8b1a8f0ac8a86ed4c5851e89ca1ad5f17ead6a8f`. Owner duyệt U7-P6 TECH PASS gồm BottomNavigationView hiện hữu, sáu ID giữ kiểu, hai APK đóng gói và minSdk 24. Các kết quả Visual QA/instrumentation runtime còn NOT_RUN giữ ở P8–P9. G5 đã COMPLETE. Đã đọc P0–P6, Implementation Plan, Matrix, U5, U6 và G5-P1 trước khi triển khai. [Preflight](U7_P0_PREFLIGHT.md) · [Kế hoạch](U7_IMPLEMENTATION_PLAN.md) · [P6](U7_P6_ACCEPTANCE.md) · [Ma trận](U7_VISUAL_ACCEPTANCE_MATRIX.md)

## Kiểm kê trước khi chỉnh

| Phân loại | Phần kiểm kê trong P1–P6 | Xử lý P7 |
| --- | --- | --- |
| Đã tích hợp đúng chuẩn | Loading GPS, Empty Home/GPS/ảnh/History, lỗi validation/quyền/GPS/import/lưu/History, GPS có kết quả, ảnh preview, header History active, ba trạng thái nút disabled. | Giữ binding, component và điều kiện thực. |
| Cần chỉnh presentation | Loading Home/Save, đọc preview ảnh, thông báo kết thúc phiên, vị trí các dialog và chuỗi phản hồi hệ thống. | Dùng badge P1 cho loading/error, thêm icon kết thúc, gom Toast dùng application context. |
| Còn thiếu | Hộp thoại U6/G5-P1 có header/record card và hai Snackbar A06. | Dùng một layout xác nhận cho xóa, kết thúc và chuyển phiên. Gắn Snackbar vào callback History thành công. |
| Không áp dụng | Chờ mô phỏng, ảnh/tọa độ mẫu, Undo và mẫu UI thay cho màn hệ thống. | Dữ liệu thật và quyền/Picker hệ thống là nguồn hiện hữu. |

## 26 mẫu U5

ID trong bảng theo thứ tự xuất hiện của U5. Trạng thái chỉ phát sinh từ các nguồn runtime bên dưới. [Design Master U5](design/u5/ParkPin-U5-Bold-Urban-V1.html)

| ID | Mẫu đã khóa | Ánh xạ Android |
| --- | --- | --- |
| U5-01 | Đọc vị trí hiện tại | Home `LOADING`, badge xanh dương, nhãn đang đọc và marker. |
| U5-02 | Đang lấy GPS | Save request vị trí thật, chấm xanh và nhãn đang lấy. Chỉ nút GPS bị khóa bởi thao tác này. |
| U5-03 | Đang chuẩn bị ảnh | `PhotoDraftViewModel.busy`, badge xanh trong khung ảnh, nhãn nút đang xử lý. |
| U5-04 | Đang tải bản ghi sửa | `loadingRecord`, status xanh cùng CTA đang tải. |
| U5-05 | Đang lưu vị trí | `draft.saving`, status xanh lúc kiểm phiên/ghi Room. |
| U5-06 | Đang tải lịch sử | Panel tím U3 và nội dung chờ theo callback Room thật. |
| U5-07 | Đang tải ảnh đã lưu | `PhotoViews.bind`, badge xanh ở slot preview trong viewport. |
| U5-08 | Chưa có vị trí | Home không có active spot sau đọc, card vàng và CTA lưu. |
| U5-09 | Chưa lấy GPS | Save hiển thị chưa lấy GPS và có thể lưu thủ công. |
| U5-10 | Chưa có ảnh | Slot trắng nét đứt, icon máy ảnh và nút chọn ảnh. |
| U5-11 | Lịch sử trống | Callback trả danh sách rỗng, card vàng với minh họa U3 và CTA lưu. |
| U5-12 | Không tải được dữ liệu | Home phase ERROR, card cam và Thử lại khi thiếu snapshot. |
| U5-13 | Thiếu trường bắt buộc | TextInputLayout báo lỗi đỏ cho tên rỗng sau trim. |
| U5-14 | Từ chối quyền GPS | Dot đỏ, nhãn inline và gợi ý lưu thủ công. |
| U5-15 | GPS thất bại | Dot đỏ, thông báo lỗi và hành động Thử lại GPS. |
| U5-16 | Không xử lý được ảnh | `draft.error`, vùng lỗi ảnh có viền đỏ. |
| U5-17 | Lưu thất bại | Thông báo inline viền đỏ, callback nhả khóa và giữ dữ liệu nhập. |
| U5-18 | Lỗi đọc lịch sử | Callback lỗi hiển thị panel cam riêng. |
| U5-19 | Lỗi tải ảnh đã lưu | Nếu decode không thành công, badge cam và nhãn lỗi từ `PhotoViews`. Thẻ vẫn sử dụng được. |
| U5-20 | Đã lấy GPS | Marker xanh và nhãn tọa độ thật có độ chính xác nếu có. |
| U5-21 | Đã chọn ảnh | Preview ảnh riêng, viền liền và hành động đổi/bỏ từ draft thật. |
| U5-22 | Lưu vị trí thành công | Toast hệ thống sau `markSaved` và chuyển về Home theo nghiệp vụ. |
| U5-23 | Vị trí đang đỗ | Header History xanh và nhãn ĐANG ĐỖ. |
| U5-24 | Đợi xử lý ảnh | Nút xám theo trạng thái `busy`. Khóa chọn, bỏ và lưu trong lúc import thật. |
| U5-25 | Đợi bản ghi | Nút xám và nhãn ĐANG TẢI theo `loadingRecord`. |
| U5-26 | Chống lưu lặp | Nút xám và nhãn ĐANG LƯU theo `draft.saving` với guard hiện có. |

## 14 mẫu U6

Các phản hồi hệ thống giữ nội dung tiếng Việt. Hai sự kiện A06 dùng Snackbar có icon check và nút Đóng. [Design Master U6](design/u6/ParkPin-U6-Bold-Urban-V1.html)

| ID | Mẫu đã khóa | Ánh xạ Android |
| --- | --- | --- |
| U6-01 | Xác nhận xóa | `ParkingDialogs.confirmDelete`, header đỏ, tên vị trí trong card vàng và cảnh báo cascade/xóa ảnh. |
| U6-02 | Đã lưu vị trí | Toast hệ thống sau callback lưu, đi Home. |
| U6-03 | Đã cập nhật | Toast hệ thống sau callback cập nhật, đi Home. |
| U6-04 | Chưa có vị trí | Toast khi Tìm xe thiếu active spot. |
| U6-05 | Chưa có GPS | Toast và hướng dẫn sửa vị trí để lấy GPS. |
| U6-06 | Không có bản đồ | Toast từ nhánh Maps Intent thất bại tại Home. |
| U6-07 | Không mở được Picker | Toast từ đường lỗi Activity Result, form thủ công vẫn sử dụng được. |
| U6-08 | Không mở được bản đồ từ History | Toast từ nhánh Maps Intent thất bại ở hàng có GPS. |
| U6-09 | Vị trí không còn tồn tại | History dùng Toast khi callback đặt hiện tại/xóa trả false. Save giữ thông báo inline khi bản ghi mất. |
| U6-10 | Lỗi dữ liệu | History giữ Toast cho thao tác ghi lỗi. Lỗi đọc vẫn có panel riêng. |
| U6-11 | Quyền GPS bị từ chối | Inline U2/U5 sau quyền hệ thống. |
| U6-12 | Toast hệ thống | `ParkingFeedback.toast` luôn dùng application context để giữ sửa lỗi Nougat/API 24. |
| U6-13 | Đã đặt vị trí hiện tại | Snackbar xanh sau `repository.activate` trả true và View còn hiện hành. |
| U6-14 | Đã xóa vị trí | Snackbar xanh sau `repository.delete` trả true và View còn hiện hành. |

## G5-P1 Lifecycle, callback và accessibility

| Trạng thái | Ánh xạ Android |
| --- | --- |
| Xác nhận kết thúc | Header xanh, nút Đã lấy xe xanh. Thao tác xác nhận gọi `controller.end(expectedId)`. Nội dung nêu giữ vị trí, GPS, ảnh và lịch sử. |
| Xác nhận chuyển | Header vàng, CTA xanh. Card tên chỉ rõ vị trí đích. Hủy/Back và xác nhận giữ các callback `cancelSwitch`/`approveSwitch`. |
| Đang kết thúc / chuyển | Giữ disabled và nhãn `ENDING_SESSION`, cùng status chờ của Save theo callback. |
| Lỗi và thử lại | Home báo cam kèm icon. Dùng lại Thử lại đọc hoặc mở lại thao tác kết thúc trên phiên đang đỗ. Save và History giữ phản hồi lỗi khi chuyển phiên thất bại. |
| Thành công | Home hiển thị badge xanh từ controller. History chỉ hiện hai Snackbar A06 theo write callback. Save consume phản hồi một lần từ draft. |
| Phiên legacy hoặc clock lùi | Giữ model thời lượng và nhãn unknown hiện có. |

Dialog native dùng một `AlertDialog` custom content, vùng message/tên cuộn và hàng nút wrap-content với min 48 dp từ P1. Nút xác nhận bị khóa ngay trước khi gọi callback. Nhánh Hủy và cancel hệ thống chỉ gọi callback hủy khi hành động chuyển phiên cần giải phóng trạng thái. Nút Hủy nhận focus bàn phím ban đầu, tiêu đề được đánh dấu heading. Nền trắng có outline và hard-offset shadow navy. [G5-P1](design/g5/ParkPin-G5-P1-Lifecycle-V1.html)

Đối chiếu hai trigger Snackbar xác nhận cả hai nằm trong nhánh `Boolean.TRUE.equals(ok)`, sau guard View và sau khi gọi refresh. Các nhánh false/lỗi vẫn báo lỗi. Snackbar neo trên `bottom_nav` và dùng fade tại vị trí neo. History dự trữ phần chiều cao phủ lên scroll viewport và trả lại padding khi dismiss. View hủy sẽ dismiss Snackbar. Phản hồi thuộc callback tức thời của View, không có state lưu lại qua recreation. Runtime 320 dp, TalkBack, dài dòng, font 1.5, IME, reduced motion và bounds của CTA cần đo tại P8–P9. [Cơ chế neo Snackbar Material](https://github.com/material-components/material-components-android/blob/1.14.0/lib/java/com/google/android/material/snackbar/BaseTransientBottomBar.java)

## Component và file thay đổi

P7 tái sử dụng `Card`, `Badge.Loading/Empty/Success/Error`, button Primary/Secondary/Danger/Disabled, vector check, warning, info, delete và pin, cùng token P1. Thành phần mới là layout xác nhận, shadow dialog, nền Snackbar xanh, chuỗi phản hồi và hai helper cho dialog/feedback. U6 dùng Toast native ở các cảnh báo và thành công Save. HTML mô phỏng bàn phím/hộp thoại hệ thống, bản Android dùng control native.

| File | Phần thay đổi |
| --- | --- |
| [ParkingDialogs.java](../app/src/main/java/com/tranquochuy/parkpin/ui/ParkingDialogs.java), [dialog_parking_confirmation.xml](../app/src/main/res/layout/dialog_parking_confirmation.xml) | Ba hộp thoại với binding header, tên và callback. |
| [ParkingFeedback.java](../app/src/main/java/com/tranquochuy/parkpin/ui/ParkingFeedback.java), [u7_feedback.xml](../app/src/main/res/values/u7_feedback.xml) | Toast application context, Snackbar History và tiếng Việt. |
| [u7_dialog_shadow.xml](../app/src/main/res/drawable/u7_dialog_shadow.xml), [u7_feedback_success.xml](../app/src/main/res/drawable/u7_feedback_success.xml) | Hard-offset shadow, outline và nền. |
| [HomeFragment.java](../app/src/main/java/com/tranquochuy/parkpin/ui/HomeFragment.java), [screen_home.xml](../app/src/main/res/layout/screen_home.xml) | Confirm kết thúc, Toast và hiển thị trạng thái Home. |
| [SaveParkingFragment.java](../app/src/main/java/com/tranquochuy/parkpin/ui/SaveParkingFragment.java), [screen_save_parking.xml](../app/src/main/res/layout/screen_save_parking.xml) | Màu loading thật và Toast. |
| [HistoryFragment.java](../app/src/main/java/com/tranquochuy/parkpin/ui/HistoryFragment.java), [PhotoViews.java](../app/src/main/java/com/tranquochuy/parkpin/photos/PhotoViews.java) | Confirm xóa, feedback sau callback và màu trạng thái decode ảnh. |
| [Visual QA Matrix](U7_VISUAL_ACCEPTANCE_MATRIX.md), [báo cáo P7](U7_P7_ACCEPTANCE.md) | Hàng chờ hợp nhất P8–P9 và kết quả P7. |

Trước P7 có 86 file local từ P0–P6. So hash cho thấy 80 file giữ nguyên từng byte. Phần cũ của Matrix khớp từng byte. Năm file UI hiện hữu nhận đúng thay đổi binding/style ở trên. Cả tám HTML Design Master, APK nghiệm thu G5-P5 và các file Splash/Bottom Navigation khớp với preflight. 52 ID baseline giữ đúng kiểu trong APK. Các ID P1–P6 trong phần chỉnh UI được giữ, dialog thêm ID riêng.

## Kiểm tra kỹ thuật và thiết bị thật

| Cổng | Kết quả | Bằng chứng |
| --- | --- | --- |
| Debug APK và APK instrumentation | **PASS** | `assembleDebug`, `assembleDebugAndroidTest` hoàn tất. AAPT2 xác nhận minSdk 24 của cả hai. |
| XML, View ID, điều kiện callback | **PASS** | AAPT2 đối chiếu 52/52 kiểu ID. Kiểm source cho hai trigger sau true, guard View, hủy và lệnh xác nhận duy nhất. |
| Unit test tập trung | **PASS** | 16/16, 0 fail, 0 skip. Lifecycle 10, Duration 5, ParkingSpot 1. [JUnit XML](../app/build/test-results/testDebugUnitTest/) |
| Visual QA | **NOT_RUN** | ADB thấy điện thoại QA API 35. Cài APK QA riêng bị thiết bị chặn với `INSTALL_FAILED_USER_RESTRICTED`. Chưa có ảnh runtime P7. |
| Instrumentation runtime | **NOT_RUN** | Cùng điều kiện cài APK QA. Đóng gói test đã hoàn tất. |

Đã tạo bản QA ứng dụng `com.tranquochuy.parkpin.u7p7qa` và bản test tương ứng, dùng sandbox dữ liệu riêng. APK chuẩn và các APK nghiệm thu G5 không dùng để ghi đè bản đang cài trên điện thoại. SDK hiện tại không liệt kê AVD. Trong P8, có thể dùng lại APK QA khi Owner cho phép cài qua USB hoặc dùng AVD QA hiện hữu. [Hàng chờ hợp nhất P8–P9](U7_VISUAL_ACCEPTANCE_MATRIX.md#lịch-thực-thi-hợp-nhất-p8p9-sau-u7-p7)

Lượt build chuẩn trả `BUILD SUCCESSFUL in 9s`, 68 task gồm 16 thực thi và 52 up to date. Cảnh báo Gradle `namespace` từ baseline vẫn xuất hiện.

```powershell
.\gradlew.bat --no-daemon --offline --console=plain --warning-mode all :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest --tests '*ParkingLifecycleControllerTest' --tests '*ParkingDurationTest' --tests '*ParkingSpotTest'
```

| APK cục bộ | SHA-256 |
| --- | --- |
| [Debug](../app/build/outputs/apk/debug/app-debug.apk) | `841412b847383975b76121a0cf964bb8613dbed1456b69e422e277c67958d1be` |
| [Instrumentation](../app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk) | `8e04dabf7ebcd7b62e901f29d0d279b6d58a791b4e59a98d384300ef95822369` |
| [Debug API 35 QA riêng](../app/build/u7-p7-qa/app-qa.apk) | `722f08b4bb3bfc5968607afaa52ed3a0998ac384c933a4b8e23d1c91ed5259a7` |
| [Instrumentation API 35 QA riêng](../app/build/u7-p7-qa/instrumentation-qa.apk) | `dd2e7004922f487fe6a7d58b112177bfbbc42ee9a250d7eea0d7af32437b3b52` |

P8–P9 dùng chung ca hình ảnh, instrumentation và smoke khi cùng fixture. Các nhóm V01–V20 và SAVE/HIST tiếp tục là tiêu chí truy vết. **PP-VIS-01 là ca bắt buộc** trên màn hẹp. Thay đổi nằm local tại `main`.
