# ParkPin — U7-P3 Home Native UI Integration

**TECH PASS · Visual QA NOT_RUN.** Baseline main 8b1a8f0ac8a86ed4c5851e89ca1ad5f17ead6a8f. Owner đã duyệt P2 Technical PASS. Visual QA P1–P2 giữ NOT_RUN và chuyển sang P8–P9. Đã đối chiếu 49 file local P0–P2 theo SHA-256 và xác nhận chúng giữ nguyên. G5 đã COMPLETE. [Preflight P0](U7_P0_PREFLIGHT.md) · [Kế hoạch P0](U7_IMPLEMENTATION_PLAN.md) · [Visual QA Matrix](U7_VISUAL_ACCEPTANCE_MATRIX.md) · [P1](U7_P1_ACCEPTANCE.md) · [P2](U7_P2_ACCEPTANCE.md)

## Ánh xạ thiết kế sang Android

| Nguồn khóa | Bàn giao native |
| --- | --- |
| U1 V1.2 · Trang và nhận diện | Home dùng nền trắng #FFFFFF. Header giữ logo U0, tên ParkPin, tagline và dấu P xanh dương. Hero xanh #42D65B, chữ navy #142438. |
| U1 · Minh họa và CTA | Vector giữ viewBox 320×142 và 21 thành phần từ SVG bãi đỗ. Vạch đứt chuyển thành đoạn path tương đương. Nhãn “VỊ TRÍ MINH HỌA” và “Không phải bản đồ thực” luôn hiện. CTA Lưu dùng nút xanh và icon Plus. |
| U1 · Card vị trí/ảnh | Card vị trí vàng #F4C430, icon xe trên nền xanh, outline và bóng lệch navy. Ảnh do PhotoViews đọc từ đường dẫn lưu trong snapshot. Vùng ảnh màu cam và có caption cho ảnh thật. |
| U1 · Thao tác nhanh và mẹo | Hai shortcut theo bố cục nguồn, Tìm xe xanh dương #2563EB và Lịch sử tím #7048C6, dùng chữ trắng. Mẹo nhỏ dùng nền cam #E87524 và chữ/icon navy. |
| G5-P1 · Phiên đỗ | Card timer vàng, nhãn ĐANG ĐỖ xanh, số tabular, nhãn giờ/phút/giây và thời điểm bắt đầu. CTA ĐÃ LẤY XE xanh. Khi kết thúc, phiên được cập nhật qua đúng callback cũ. |
| U1/G5-P1 · Trạng thái | Card dùng màu cam khi đọc lỗi mà chưa có snapshot. Trạng thái tải, lỗi, kết thúc và chưa có phiên đều có chữ. Vùng phản hồi hiện hữu dùng badge P1 theo kết quả controller. |

Áp dụng P1 TextAppearance Heading, Section, Label, Caption, Timer và TimerUnknown, MaterialCardView Card, Primary/Secondary Button, các Badge, IconContainer và token màu/viền/bóng. Dùng lại u7_logo và các vector u7_ic_car, u7_ic_arrow, u7_ic_plus, u7_ic_directions, u7_ic_history, u7_ic_check, u7_ic_info. Dùng chung màu sand/deep green của artwork P2 để giữ các màu nguyên bản trong vector U1. [Design Master U1](design/u1/ParkPin-U1-Bold-Urban-V1.2.html) · [G5-P1](design/g5/ParkPin-G5-P1-Lifecycle-V1.html)

## View ID và binding

Đã đối chiếu **16/16 ID Home** với XML baseline và APK. Kiểu View giữ nguyên. Cả 22 tham chiếu View ID trong Java đều khớp Home hoặc menu hiện hữu.

| ID baseline | Kiểu View | Binding và hành vi |
| --- | --- | --- |
| card_current_parking | MaterialCardView | Có ID vị trí thì mở đúng bản ghi để sửa. Khi trống, mở Lưu xe. Khóa trong đang đọc hoặc đang kết thúc như baseline. |
| home_spot_name, home_spot_details, home_spot_time, home_spot_gps | TextView | Hiển thị tên, metadata, mốc phiên và trạng thái GPS từ cùng snapshot. |
| home_parking_session | LinearLayout | Chỉ hiện khi controller có phiên mở. |
| home_session_duration, home_session_start | TextView | Dùng duration đã tính và startedAt. Ẩn đơn vị khi thời lượng chưa rõ. |
| btn_end_parking_session | MaterialButton | Giữ dialog hiện hữu và ID phiên dự kiến. Đang kết thúc hiển thị trạng thái disabled. |
| home_lifecycle_notice | TextView | Render thông báo controller khi đã có kết quả, với live region polite. |
| btn_retry_parking_session | MaterialButton | Giữ controller.retryRead và điều kiện hiển thị khi có lỗi nhưng chưa có snapshot. Khi kết thúc thất bại và phiên còn mở, người dùng có thể thử lại bằng ĐÃ LẤY XE. |
| home_photo, home_photo_status | ImageView, TextView | Giữ PhotoViews.bind, hiển thị tải/lỗi ảnh. Không có đường dẫn thì ẩn panel ảnh. |
| btn_save_parking_mock | MaterialButton | Giữ mở nav_save. |
| card_find_car, card_open_history | MaterialCardView | Giữ MapsNavigation và đường mở nav_history. |

Bốn ID mới chỉ hỗ trợ trình bày Home gồm home_photo_panel, home_spot_marker, home_session_units và home_session_hint. Lifecycle observer, listener lưu/sửa/Maps/Lịch sử và callback xác nhận kết thúc giống baseline. Chỉ có một ParkingLifecycleController cho mỗi vòng đời View, sử dụng ticker có sẵn.

## Trạng thái Home

| Trạng thái | Nguồn và hiển thị |
| --- | --- |
| Đang đọc lần đầu | LOADING với snapshot rỗng. Hiện “Đang tải dữ liệu…” và chấm xanh dương. Ẩn giờ, ảnh và timer. |
| Đang đọc lại | LOADING với snapshot trước đó. Giữ dữ liệu đã đọc trong lúc chờ và khóa tương tác trên card hiện tại cùng nút kết thúc. |
| Lỗi đọc chưa có snapshot | ERROR với snapshot rỗng. Card cam, nhãn lỗi, phản hồi controller và nút Thử lại. |
| Chưa có vị trí hoặc không có phiên đang hoạt động | NO_ACTIVE_SESSION. Hiện “Chưa có vị trí đang đỗ”, CTA lưu, trạng thái GPS trống và ẩn timer/ảnh. Cùng một cách hiển thị khi Room không có phiên mở. |
| Vị trí thủ công hoặc có GPS | Tên và metadata đọc từ ParkingSpot. Trạng thái GPS dùng hasCoordinates. Chỉ dùng tọa độ đã lưu khi mở Maps. |
| Có ảnh | Hiện vùng ảnh khi snapshot có photoPath. PhotoViews quản lý tải và thông báo lỗi. Khi ảnh lỗi, thông tin vị trí vẫn hiện. |
| Đang có phiên | Dùng duration từ controller và ParkingSessionText. 0 ms là thời lượng 00:00:00 hợp lệ. |
| Phiên cũ hoặc thời lượng chưa xác định | StartedAt null giữ nhãn legacy. Duration null hiện “Chưa rõ thời lượng” và ẩn dòng đơn vị. Đồng hồ lùi sử dụng quy tắc hiện hữu. |
| Đang kết thúc | ENDING_SESSION. Giữ thời lượng vừa hiển thị, khóa CTA, đổi chữ thành “ĐANG KẾT THÚC…” và hiện dòng đang lưu. |
| Đã kết thúc | NO_ACTIVE_SESSION sau callback và đọc lại. Card timer biến mất, thông báo thành công giữ nội dung controller. |
| Kết thúc thất bại hoặc phiên đã đổi | ERROR. Giữ snapshot hợp lệ nếu có và hiển thị thông báo lỗi. Cho phép thử lại theo đúng đường đã nghiệm thu G5. |

## File thay đổi và khác biệt native

| Nhóm | File |
| --- | --- |
| Bố cục và binding Home | app/src/main/res/layout/screen_home.xml, app/src/main/java/com/tranquochuy/parkpin/ui/HomeFragment.java |
| Chuỗi và style nội bộ Home | app/src/main/res/values/u7_home.xml |
| Drawable Home | u7_home_map.xml, u7_home_map_label.xml, u7_home_panel_shadow.xml, u7_home_spot_icon.xml, u7_home_stamp.xml, u7_home_state_dot.xml trong app/src/main/res/drawable |
| Báo cáo | docs/U7_P3_ACCEPTANCE.md |

Android dùng dp/sp, text tự xuống dòng và tap/focus native. Root Home cuộn dọc, giữ chỗ cho shadow lệch 3×4 dp. Mốc trên card vị trí lấy startedAt của phiên để khớp G5-P1. Ảnh hiển thị từ bản ghi thật và caption dành cho ảnh thật. Điều hướng đáy, system bars của shell và dialog dùng theme hiện hữu đến gói tương ứng. Không có dữ liệu mẫu, timer thứ hai hoặc độ trễ mô phỏng.

## Kết quả kiểm tra

| Hạng mục | Trạng thái | Bằng chứng |
| --- | --- | --- |
| Build debug và APK instrumentation | **PASS** | Gradle offline, assembleDebug và assembleDebugAndroidTest thành công. Lượt cuối có 68 task, 9 chạy, 59 up-to-date. Còn cảnh báo Gradle deprecation từ baseline. |
| Resource, XML và minSdk | **PASS** | AAPT2 link và xác minh Home, vector U1, 16 ID gốc trong APK. MinSdk 24, targetSdk 37. Kiểm màu card, visibility ban đầu, phân loại View và liên kết binding. |
| Unit test hiện hữu liên quan | **PASS · 16/16** | ParkingLifecycleControllerTest 10, ParkingDurationTest 5 và ca URI Maps độc lập locale trong GpsFixTest 1. Tổng 0 FAIL, 0 error, 0 skipped. |
| Android instrumentation Home | **NOT_RUN** | APK test đã đóng gói. ParkingTickerLifecycleTest cần ADB để kiểm View thật, pause/resume và hủy View. |
| Visual QA API 24/37/35 · 320 dp, font 1.0/1.5 | **NOT_RUN** | ADB không liệt kê thiết bị trước và sau build. Chưa có ảnh runtime P3. |
| Phạm vi P3 | **PASS** | P0–P2 giữ nguyên byte. Room/Repository/DAO, Controller, GPS/Picker/Maps, Navigation, Splash, 8 HTML và APK nghiệm thu G5 khớp baseline hoặc trạng thái P2. |

APK debug P3 tại [app-debug.apk](../app/build/outputs/apk/debug/app-debug.apk), **9.416.418 byte**, SHA-256 **2b8c655a49497c6c6975daf5ec1566456a46701a777dba03c315e694e3bf56fb**. Lượt kiểm chỉ chạy nhóm JVM liên quan đến Home. Các kết quả G5 trước đó giữ nguyên phạm vi chứng cứ.

## Chuyển sang P8–P9 và bàn giao P4

- Trên Emulator API 24/37 và điện thoại API 35, mở Home rỗng, vị trí thủ công, có GPS/ảnh, timer đang chạy, legacy, đang kết thúc, sau kết thúc và lỗi/thử lại. Chụp và kiểm ảnh thực tế theo trạng thái.
- Tại 320 dp và font scale 1.0/1.5, kiểm tên dài, timer trên 24 giờ, cuộn, đầy đủ chữ, viền và bóng, không tràn ngang. Kiểm TalkBack, xoay và ParkingTickerLifecycleTest để xác minh ticker không cập nhật View đã hủy.
- P4 nhận CTA Lưu và đường sửa từ Home với ID và callback gốc. Dùng tài nguyên form, validation, ảnh và trạng thái P1 trên màn Save. Các trạng thái/dialog/feedback dùng chung vẫn thuộc P7.

Toàn bộ thay đổi giữ local trên main. Dừng ở P3 để Owner kiểm tra.
