# ParkPin U7-P5 · Nghiệm thu History Native

**TECH PASS · Visual QA NOT_RUN** · 30/11/2026 · `main` tại `8b1a8f0ac8a86ed4c5851e89ca1ad5f17ead6a8f`.

Owner duyệt U7-P4 TECH PASS với 14 trạng thái U2, 15 View ID đúng kiểu, 6/6 unit test, hai APK build thành công và minSdk 24. Instrumentation runtime và Visual QA P4 giữ NOT_RUN trong ma trận P8–P9. G5 đã COMPLETE. Preflight đã đọc các báo cáo P0–P4 và hai Design Master liên quan. Working tree có 69 file local từ P0–P4 và chưa có triển khai P5. [Preflight](U7_P0_PREFLIGHT.md) · [Kế hoạch U7](U7_IMPLEMENTATION_PLAN.md) · [P1](U7_P1_ACCEPTANCE.md) · [P2](U7_P2_ACCEPTANCE.md) · [P3](U7_P3_ACCEPTANCE.md) · [P4](U7_P4_ACCEPTANCE.md)

## Ánh xạ U3 V1 và G5-P1

| Thiết kế | Android Native |
| --- | --- |
| U3 · Header và tổng số vị trí | Nền trắng `#FFFFFF`, nhãn tím, logo U0, panel đếm tím `#7048C6` với biểu tượng lịch sử trên nền vàng và chữ trắng. Tổng số lấy từ danh sách callback Room. |
| U3 · Card hai lớp | Panel ngoài giữ hard shadow lệch 3 dp ngang và 4 dp dọc. Viền navy `#142438` ôm phần header và body trắng. Header xanh `#42D65B` có nhãn “ĐANG ĐỖ”, header vàng `#F4C430` có nhãn “ĐÃ LƯU”. Tầng, khu và cột nằm trong ba ô cùng khung. Ghi chú và thời điểm tạo bản ghi nằm dưới metadata. |
| U3 · Ảnh | Ảnh riêng vừa trong khung, dải nhãn cam `#E87524`, thông báo tải và lỗi đặt trong khung. Khung chỉ hiện khi có đường dẫn ảnh. |
| U3 · Hành động | Đặt hiện tại màu xanh và full-width. Chỉ đường màu xanh dương `#2563EB` với chữ/icon trắng. Sửa và Xóa nằm hàng riêng, Xóa giữ nền trắng với chữ/icon đỏ `#C92A2A`. |
| U3 · Trạng thái danh sách | Panel đọc tím, panel lỗi cam và panel rỗng vàng có minh họa bãi đỗ trống chuyển trực tiếp từ SVG U3. CTA rỗng mở tab Lưu xe qua `MainActivity.navigateTo`. |
| G5-P1 · Phiên gần nhất | Khung navy bên dưới ngày lưu. Header có nhãn phiên và số phiên. Màu xanh dành cho phiên mở, vàng cho phiên đóng có giờ bắt đầu và cam cho dữ liệu cũ thiếu giờ bắt đầu hoặc chưa ghi phiên. Chi tiết lấy thời điểm, thời lượng và lý do từ dữ liệu thật. |
| G5-P1 · Đặt hiện tại | Giữ đường gọi `prepareSwitch`, dialog, hủy và callback `repository.activate`. Refresh History sau callback thành công. |

Dùng lại token màu P1, `u7_dimens`, `Card`, `LayeredCard`, `Badge`, `IconContainer`, button Secondary/Primary, drawable focus/disabled và TextAppearance Heading/Section/Body/Label/Caption/TimerUnknown. Vector dùng lại gồm logo, pin, history, info, plus, check, directions, edit và delete. Vector khóa và minh họa rỗng mới lấy từ SVG U3. [U3 V1](design/u3/ParkPin-U3-Bold-Urban-V1.html) · [G5-P1](design/g5/ParkPin-G5-P1-Lifecycle-V1.html)

## File thay đổi

| File | Vai trò |
| --- | --- |
| [screen_history.xml](../app/src/main/res/layout/screen_history.xml) | Header, đếm vị trí, các panel trạng thái và vùng danh sách. |
| [item_parking_spot.xml](../app/src/main/res/layout/item_parking_spot.xml) | Card hai lớp, metadata, phiên gần nhất, ảnh và hàng nút. |
| [HistoryFragment.java](../app/src/main/java/com/tranquochuy/parkpin/ui/HistoryFragment.java) | Binding panel, trạng thái header, dữ liệu từng ô, phiên và vùng ảnh. |
| [u7_history.xml](../app/src/main/res/values/u7_history.xml) | Style và chuỗi tiếng Việt dành riêng cho History. |
| [u7_history_outline.xml](../app/src/main/res/drawable/u7_history_outline.xml), [u7_history_row_header.xml](../app/src/main/res/drawable/u7_history_row_header.xml), [u7_history_label.xml](../app/src/main/res/drawable/u7_history_label.xml), [u7_history_map_action.xml](../app/src/main/res/drawable/u7_history_map_action.xml) | Viền, header theo trạng thái, nhãn và nút Chỉ đường. |
| [u7_history_empty_art.xml](../app/src/main/res/drawable/u7_history_empty_art.xml), [u7_history_lock.xml](../app/src/main/res/drawable/u7_history_lock.xml) | Minh họa lịch sử rỗng và biểu tượng lưu trên máy từ U3. |
| [U7_VISUAL_ACCEPTANCE_MATRIX.md](U7_VISUAL_ACCEPTANCE_MATRIX.md), [U7_P5_ACCEPTANCE.md](U7_P5_ACCEPTANCE.md) | Tám ca chuyển tiếp P8–P9 và báo cáo này. |

Đối chiếu SHA-256 trước/sau cho thấy 68 file local P0–P4 giống từng byte. Nội dung cũ của ma trận gồm tám ca Save khớp từng byte, phần History được nối ở cuối. Tám HTML Design Master và APK G5-P5 khớp SHA-256. APK G5-P5 giữ hash `8c915791fd91b467021680d2f479001d8b22c51851f054b708ed1625bdb01095`. Các thay đổi P5 nằm local trên `main`.

## View ID và binding

**15/15 ID gốc** giữ đúng kiểu trong XML và layout đóng gói theo AAPT2. Ba ID thuộc màn hình, 12 ID thuộc thẻ.

| ID hiện hữu | Kiểu trước/sau | Binding |
| --- | --- | --- |
| `history_count` | TextView | Tổng số bản ghi hoặc nhãn đang tải/lỗi. |
| `history_empty` | TextView | Tiêu đề rỗng trong panel rỗng U3. |
| `history_list` | LinearLayout | Thêm các thẻ theo thứ tự callback. |
| `item_name` | TextView | Tên vị trí, chiều cao theo nội dung. |
| `item_status` | TextView | Nhãn đang đỗ/đã lưu theo `spot.active`. |
| `item_details` | TextView | Giá trị tầng. Khu/cột được tách sang hai TextView có nhãn riêng. |
| `item_note` | TextView | Ghi chú chỉ hiện khi có nội dung, xuống dòng theo nội dung. |
| `item_time` | TextView | Thời điểm tạo bản ghi theo định dạng ngày giờ hiện hữu. |
| `item_photo` | ImageView | Preview 140 dp, thuộc slot viewport hiện hữu. |
| `item_photo_status` | TextView | Trạng thái tải/lỗi từ `PhotoViews`. |
| `item_edit` | MaterialButton | Gọi `editParking(spot.id)`. |
| `item_activate` | MaterialButton | Chỉ hiện ở bản ghi inactive, listener theo ID bản ghi. |
| `item_delete` | MaterialButton | Dialog xóa và callback xóa theo ID hiện hữu. |
| `item_map` | MaterialButton | Chỉ hiện khi `hasCoordinates()`, dùng tọa độ của bản ghi. |
| `item_session_summary` | TextView | Chi tiết bắt đầu/kết thúc hoặc ghi chú dữ liệu cũ. Số phiên, thời lượng và lý do có view riêng. |

## Bảng trạng thái và kiểm tra bảo toàn

| Trạng thái | Nguồn và biểu diễn đã đối chiếu |
| --- | --- |
| Đang tải | Khi vào màn hình hoặc refresh sau ghi. Panel tím chờ callback thực. |
| Có dữ liệu | Callback thành công có bản ghi. Count khớp kích thước danh sách, inflate theo thứ tự trả về. |
| Lịch sử trống | Callback thành công với danh sách rỗng. Count 0, minh họa U3 và CTA Lưu vị trí. |
| Lỗi đọc | Callback lỗi hiển thị panel lỗi riêng và dọn View/ảnh cũ. Nội dung lỗi người dùng theo U3. |
| Active / inactive | Header xanh/vàng và nhãn chữ. Nút Đặt hiện tại chỉ hiện khi inactive. |
| Có / thiếu tọa độ | Chỉ đường theo `hasCoordinates()`, mở bằng `MapsNavigation.open` hiện hữu. |
| Có / thiếu ảnh | Chỉ vị trí có `photoPath` tạo preview slot và hiện dải cam. |
| Đang tải ảnh / lỗi ảnh | `PhotoViews.bind` đặt thông báo trong khung. Nội dung khác và thao tác của card vẫn hiển thị. |
| Tên, metadata và ghi chú dài | Các TextView dùng chiều cao theo nội dung, nhóm metadata dùng trọng số cột. |
| Phiên đang mở | `openSlot == 1`, hiển thị bắt đầu, chưa kết thúc và thời lượng tại lần đọc UI. |
| Phiên đã đóng | Số phiên và phiên gần nhất theo `ParkingHistoryEntry`. Thời lượng theo `endedAt`. Lý do lấy từ `SWITCHED`, `USER_ENDED` hoặc “Không rõ”. |
| Dữ liệu cũ | Thiếu bản ghi phiên thì hiển thị “Dữ liệu cũ chưa ghi phiên”. Thiếu `startedAt` thì ghi rõ dữ liệu cũ và thời lượng chưa rõ. |

- **Vòng đời phiên:** tiếp tục dùng cùng một truy vấn `getHistoryEntries`, không thêm query từng hàng. `ParkingDuration` và `ParkingSessionText` định dạng thời gian thật, gồm 0 giây và trên 24 giờ. Kiểm diff xác nhận đường `activate` giữ nguyên. Kiểm listener Edit, Maps, Delete và callback xác nhận theo ID. Cascade xóa giữ nguyên theo Room V4.
- **Ảnh.** Đối chiếu vùng viewport và toàn bộ `onDestroyView` cho thấy giữ nguyên listener cuộn/layout, `getGlobalVisibleRect`, `PhotoViews.bind(..., 320)`, clear khi ra viewport và clear khi hủy View. Cơ chế token chống callback cũ thuộc `PhotoViews` hiện hữu.
- **PP-VIS-01:** kiểm tra XML đạt với chiều ngang `match_parent`, chiều cao `wrap_content`, tối thiểu 48 dp từ P1, `singleLine=false`, `ellipsize=@null`, nút Sửa/Xóa có parent hàng riêng. Cỡ chữ dùng Button TextAppearance P1. Đo chữ, viền, shadow và vùng chạm trên Android ở 320 dp là **NOT_RUN**.

## Kiểm tra kỹ thuật

| Kiểm tra | Kết quả | Bằng chứng |
| --- | --- | --- |
| Debug APK | **PASS** | `assembleDebug` hoàn tất. AAPT2 đọc hai layout History và xác nhận minSdk 24. |
| Instrumentation APK | **PASS** | `assembleDebugAndroidTest` hoàn tất. AAPT2 xác nhận runner và minSdk 24. |
| Resource XML, ID, điều kiện hành động | **PASS** | 9 XML P5 parse được. 15 ID gốc khớp kiểu trong APK. Kiểm source điều kiện active, GPS và luồng ảnh. |
| Unit test tập trung | **PASS** | 8 chạy, 8 đạt, 0 lỗi, 0 bỏ qua. [JUnit XML](../app/build/test-results/testDebugUnitTest/) |
| Instrumentation runtime | **NOT_RUN** | ADB không thấy thiết bị. Các ca liên quan trong `ParkingLifecycleRepositoryTest`, `ParkingPhotoTest` và kiểm tra UI thực chuyển sang P8–P9. |
| Visual QA, PP-VIS-01 runtime và ảnh | **NOT_RUN** | ADB trống và SDK hiện tại không liệt kê AVD. Chưa có ảnh runtime P5. [Ma trận HIST-01–HIST-08](U7_VISUAL_ACCEPTANCE_MATRIX.md#p8p9--ca-chuyển-tiếp-từ-u7-p5-history) |

| Unit test | Số ca đạt | Nội dung |
| --- | ---: | --- |
| `ParkingDurationTest` | 5/5 | Thời lượng mở, đóng, 0, legacy, lùi đồng hồ và trên 24 giờ. |
| `ParkingLifecycleControllerTest` | 2/2 | Hủy chuyển phiên và thử lại, từ chối callback cũ hoặc View đã hủy. |
| `GpsFixTest` | 1/1 | Định dạng tọa độ trong URI Maps độc lập locale. |

Lượt build offline cuối trả về `BUILD SUCCESSFUL in 13s`, 68 task với 15 thực thi và 53 up to date. Cảnh báo baseline về cú pháp `namespace` trong Gradle Groovy DSL cho Gradle 10 vẫn xuất hiện. [Build config](../app/build.gradle)

```powershell
.\gradlew.bat --no-daemon --offline --console=plain --warning-mode all :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest --tests '*ParkingDurationTest' --tests '*GpsFixTest.navigationUriUsesLocaleIndependentDecimalPoint' --tests '*ParkingLifecycleControllerTest.cancelledSwitchNeverWritesAndCanBeRetried' --tests '*ParkingLifecycleControllerTest.obsoleteSwitchAndDestroyedViewDoNotWrite'
```

| APK cục bộ | Bytes | SHA-256 |
| --- | ---: | --- |
| [Debug](../app/build/outputs/apk/debug/app-debug.apk) | 9.457.322 | `f5fdbad4c7a32f6fb811a77a51bcdd8a25138f25da2eda6111795978cecc0a57` |
| [Instrumentation](../app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk) | 430.771 | `8e04dabf7ebcd7b62e901f29d0d279b6d58a791b4e59a98d384300ef95822369` |

## Khác biệt native và bàn giao P6

- Roboto, dp/sp và scroll native thay cho font CSS và khung điện thoại của HTML. Loading dùng icon và chữ tĩnh theo callback, còn ảnh riêng giữ `fitCenter` và cơ chế tải theo viewport. Phiên mở trong History tính thời lượng tại lần bind, giữ cơ chế ticker hiện tại của Home.
- P6 nhận bàn giao History trong vùng nội dung hiện có của MainActivity. Kiểm lại vùng cuộn hàng cuối, tab History/Lưu xe khi mở Edit từ một hàng hoặc CTA rỗng, Back và xoay màn sau khi tích hợp Bottom Navigation. Dialog và Snackbar dùng chung thuộc P7. Các ca runtime còn lại giữ ở P8–P9. [Visual QA Matrix](U7_VISUAL_ACCEPTANCE_MATRIX.md)
