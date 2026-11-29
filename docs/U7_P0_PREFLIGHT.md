# ParkPin U7-P0 — Design Master Audit & Android Integration Preflight

**Hoàn tất kiểm kê nguồn và lập kế hoạch ngày 30/11/2026.** Baseline local là main tại 8b1a8f0ac8a86ed4c5851e89ca1ad5f17ead6a8f. Trước khi bắt đầu, working tree sạch và ba tài liệu U7-P0 chưa tồn tại trong workspace hoặc lịch sử Git đang có. G5-P7 đã PASS. Phiên bản Android U7 chưa được triển khai. [Nghiệm thu G5](G5_ACCEPTANCE.md)

## Nguồn chuẩn

Đã đọc toàn bộ tám HTML, gồm CSS, SVG, bộ mẫu trạng thái và nội dung màn hình nhúng trong U4, U5, U6 và G5-P1. SHA-256 bên dưới lấy từ byte trong Git. Bản checkout Windows chỉ khác xuống dòng CRLF. Cây thiết kế trên HEAD khớp chính xác commit khóa G5-P1.

| Gói đã khóa | Nguồn | SHA-256 trong Git |
| --- | --- | --- |
| U0 V1.3 · Splash/Loading | [HTML](design/u0/ParkPin-U0-Bold-Urban-V1.3.html) | d452738e4f78f419af5807b47f311b66899a9d46ac3b72966e739eda96ac0e97 |
| U1 V1.2 · Home | [HTML](design/u1/ParkPin-U1-Bold-Urban-V1.2.html) | be5e0bc0244ea5e3c7bd6e2b6c75571ccc3426ec6e7e510ddef8737e3d78f180 |
| U2 V1 · Save/Edit | [HTML](design/u2/ParkPin-U2-Bold-Urban-V1.html) | aeb4c1f7ff1e3e2cb9e723151be6c60cd448870d9821bdae796ca49a3af8412c |
| U3 V1 · History | [HTML](design/u3/ParkPin-U3-Bold-Urban-V1.html) | 3228c06fb4708fbd1940b3691d9e8b1f47fe84efa8ce1f5e26c6fcd49fcd3dc5 |
| U4 V1 · Bottom Navigation | [HTML](design/u4/ParkPin-U4-Bold-Urban-V1.html) | 20b2a503e7ae1b237ddbb25f6aefbd7741acf3430e318ed48a8d688773982fda |
| U5 V1 · UI States | [HTML](design/u5/ParkPin-U5-Bold-Urban-V1.html) | 57cdebadcd2aecfb28807fd3b214808ff222afa503b4368eaf44bcd095ed8d80 |
| U6 V1 · Dialog/Feedback | [HTML](design/u6/ParkPin-U6-Bold-Urban-V1.html) | c23e365c5490bcc84c87a751952d00c80c0c1f69505ca73c9ca47f832bdcc6dc |
| G5-P1 V1 · Lifecycle delta | [HTML](design/g5/ParkPin-G5-P1-Lifecycle-V1.html) | 8b413f4b9c6ac18d0970ba83102baa7fd1a84491dab4214c38d9f9605af9452d |

U0–U3 sở hữu nhận diện và bố cục tương ứng. Dùng U4 cho thanh tab trên cả ba màn hình, U5 cho trạng thái inline và U6 cho dialog/phản hồi. G5-P1 bổ sung timer, phiên gần nhất và xác nhận kết thúc/chuyển phiên trên các bề mặt đó. Nút đổi trạng thái mẫu, khung điện thoại, thanh hệ thống giả, iframe và dữ liệu mô phỏng thuộc môi trường duyệt HTML. Android sẽ dùng Java/XML và tài nguyên native. [Design Master](design/README.md) · [Phạm vi G5-P1](design/g5/README.md)

## Design System trích xuất

| Token | Giá trị | Vai trò trong nguồn khóa |
| --- | --- | --- |
| Paper | #FFFFFF | Nền nội dung và form field. Thanh trạng thái trong mẫu U1–U4 dùng nền trắng. |
| Ink | #142438 | Outline, chữ chính, bóng cứng, nền Bottom Navigation. |
| Brand green | #42D65B | Splash/Loading U0, phần ghim logo, hero, CTA, tab active và trạng thái thành công. |
| Traffic yellow | #F4C430 | Nền logo, vị trí hiện tại U1, form U2, header vị trí đã lưu U3, timer G5, warning. |
| Urban blue | #2563EB | Tìm xe, GPS U2, Chỉ đường U3, chỉ báo loading chung. |
| Royal purple | #7048C6 | Shortcut Lịch sử, tổng số vị trí, panel tải Lịch sử của U3. |
| Burnt orange | #E87524 | Mẹo Home, nhóm ảnh và cảnh báo/lỗi dạng panel. |
| Error red | #C92A2A | Lỗi, xóa, header và nút xác nhận xóa. U2 dùng #991B1B cho viền invalid và #7A1111 cho phần thông báo lỗi tương ứng. |
| Steel | #B1B8C0 | Điều khiển bị vô hiệu hóa ở U2/U5/G5, chữ navy, shadow tắt. |
| Deep green / sand | #056044 / #D9CBB4 | Các lớp minh họa đô thị và mặt đường theo SVG nguồn. |

| Thuộc tính | Chi tiết trong HTML | Hướng chuyển sang Android |
| --- | --- | --- |
| Typography | Arial, system-ui, sans-serif. Nội dung trong khung ứng dụng dùng heading đậm 900, headline Home 29 px, Save/History 28 px, title nhóm form 17 px, body/chú thích khoảng 10–14 px. Timer 26–41 px, số tabular, biến thể unknown 21 px. Nhãn tab 12 px, đậm 800, preview hẹp 11 px. | Quy đổi theo phân cấp sang sp và kiểm tra cỡ chữ cùng dấu tiếng Việt. Đề xuất system sans đậm tương ứng, chốt lựa chọn font với Owner trước triển khai. Dùng số tabular và kiểm tra giờ trên 24. |
| Outline, góc, bóng | Panel U1/U3 có outline 2,5 px, radius 17 px, hard shadow lệch 3×4 px. Nút phổ biến dùng outline 2 px, radius 9–13 px và bóng 2×2 hoặc 3×4 px. Dialog U6 dùng 3 px, radius 16 px, bóng 5×5 px. | Đề xuất shape/layer-list có khoảng dành cho bóng lệch màu đặc. Kiểm tra bounds cuộn, clip và vùng chạm cùng lúc. |
| Icon | Logo U0 là symbol SVG 150×150 kết hợp ghim và xe. U1–U3 có car, pin, arrow, navigation, history, plus, info, target, camera, check, edit, trash. U4 khóa riêng ba icon house/pin/history 24 px nét bo. U6 dùng trash/check/warning/close/info. | Tái sử dụng hình học từ SVG khóa, ưu tiên VectorDrawable với viewBox tương ứng. Tách icon trạng thái tab khỏi minh họa. Icon trang trí bỏ khỏi thứ tự focus. |
| Minh họa | U0 city/parking 390×244. U1 bãi đỗ đô thị 320×142 có nhãn minh họa. U3 có minh họa bãi trống. Các ảnh bãi xe trong U1–U3 là mẫu duyệt. | Đưa hình minh họa khóa vào drawable theo gói sở hữu. Ảnh chỗ đỗ thực tiếp tục đến từ PhotoStorage. |
| Motion và semantic | U0 có pop/jump và ba dấu chờ vàng. U4 đổi trạng thái 120 ms, tab đều, bo 10 px, vùng chạm min 56 px. Loading/disabled có nhãn hoặc icon. U6 dùng scrim navy cho modal. | Đề xuất giảm hoặc tắt chuyển động trang trí khi người dùng yêu cầu. Loading theo callback/tác vụ thật. Phần nội dung và các tab giữ màu đặc. |

Các cặp chữ đề xuất từ token khóa cho text nhỏ đạt tương phản tính toán: navy/trắng 15,68:1, navy/xanh 8,21:1, navy/vàng 9,55:1, navy/cam 5,23:1, navy/xám thép 7,83:1, trắng/xanh dương 5,17:1, trắng/tím 6,12:1 và trắng/đỏ 5,46:1. Đo lại màu render sau tích hợp, đặc biệt khi Material áp tint. [Android Accessibility](https://developer.android.com/guide/topics/ui/accessibility/apps)

## Ánh xạ thiết kế với Android và business state

Các ID liệt kê là ID hiện có ở baseline. Giữ ID, loại View mà Java đang cast, listener và hợp đồng callback khi đổi bố cục. Tài nguyên mới trong kế hoạch đều là đề xuất.

| Thiết kế / component | Resource và View ID Android hiện có | Nguồn trạng thái | Khoảng cách cần xử lý |
| --- | --- | --- | --- |
| U0 · System splash và loading nhận diện | AndroidManifest.xml, Theme.ParkPin, ic_launcher.xml, MainActivity.onCreate, root_container | Khởi chạy cold/warm và app sẵn sàng. Loading truy vấn cụ thể thuộc U5. | Launcher vector hiện có khác logo khóa. Chưa có starting theme/logo U0 và artwork loading theo U0. |
| U4 · Thanh tab dùng chung | activity_main.xml, menu_bottom_navigation.xml, selector_bottom_nav.xml. root_container, fragment_container, bottom_nav, nav_home, nav_save, nav_history | MainActivity xử lý tab đã chọn, Back, edit, rotation, insets và yêu cầu tab đang chờ. | Material hiện có nền sáng, icon mờ và indicator tím. Cần navy, indicator xanh và icon outline U4. |
| U1 · Hero, logo, bản đồ minh họa, shortcut | screen_home.xml, bg_logo.xml, bg_map_preview.xml. btn_save_parking_mock, card_find_car, card_open_history | HomeFragment mở Save, History hoặc MapsNavigation từ GPS đã lưu. | Hero xanh, ảnh đô thị khóa, màu shortcut và shadow chưa được áp dụng. Nhãn minh họa phải rõ. |
| U1 · Card vị trí và ảnh | card_current_parking, home_spot_name, home_spot_details, home_spot_time, home_spot_gps, home_photo, home_photo_status | HomeFragment nhận ActiveParking, đọc ảnh qua PhotoViews. Rỗng, thủ công, GPS/ảnh, lỗi/tải. | Card trắng/tint nhạt hiện tại. Giữ đường sửa theo ID và trạng thái rỗng riêng với lỗi đọc. |
| G5-P1 · Timer và kết thúc | home_parking_session, home_session_duration, home_session_start, btn_end_parking_session, home_lifecycle_notice, btn_retry_parking_session. bg_parking_timer.xml | ParkingLifecycleController: đang đọc, đang đỗ, legacy, đang kết thúc, đã kết thúc, lỗi/thử lại. | Đã có vàng #F4C430 và hành vi G5. Cần badge, outline, bóng, vị trí CTA và hiển thị unknown theo HTML. |
| U2 · Form Save/Edit | screen_save_parking.xml. layout_place_name, input_place_name, input_floor, input_zone, input_column, input_note, btn_save_parking, save_status | SaveParkingFragment. Form mới hoặc editId, validation tên, tải bản ghi, ghi Room, callback thành công/lỗi. | Phân nhóm bố cục hiện tại lệch các card GPS xanh, dữ liệu vàng và ảnh cam. Nút lưu đang cao cố định 56 dp, cần reflow khi font lớn. |
| U2 · GPS | gps_status, btn_capture_gps | Quyền fine/coarse, Fused Location, pendingRequest, trạng thái quyền/bận/thành công/lỗi, GPS có sẵn khi edit. | Cần khung trạng thái và chỉ báo có nhãn. Chỉ yêu cầu quyền khi người dùng nhấn GPS. |
| U2 · Ảnh | photo_preview, photo_status, photo_error, btn_pick_photo, btn_remove_photo, bg_photo_placeholder.xml | PhotoDraftViewModel và PhotoViews. Empty, chuẩn bị, ảnh, lỗi, thay, bỏ, cancel. | Cần card cam, placeholder trắng và feedback inline. Giữ Picker hệ thống và ảnh riêng đã nghiệm thu. |
| U3 · Lịch sử, rỗng, đang tải, lỗi | screen_history.xml. history_count, history_empty, history_list | HistoryFragment gọi getHistoryEntries, phân biệt danh sách rỗng sau callback và lỗi. | Hiện dùng history_empty để render cả lỗi. Cần panel tải/rỗng/lỗi có nội dung riêng. |
| U3 · Card và hành động | item_parking_spot.xml. item_name, item_status, item_details, item_note, item_time, item_photo, item_photo_status, item_edit, item_activate, item_delete, item_map | ParkingHistoryEntry, active flag, GPS/photoPath. Ảnh tải theo viewport. Đặt hiện tại, sửa/xóa/chỉ đường giữ nguyên hành vi. | Cần card hai lớp, header active xanh/lưu vàng. Hiện Sửa/Đặt hiện tại/Xóa cùng một hàng. U3 dùng Đặt hiện tại toàn chiều ngang, Sửa và Xóa trên hàng riêng. |
| G5-P1 · Phiên gần nhất | item_session_summary | ParkingHistoryEntry.latestSession/sessionCount, ParkingDuration và ParkingSessionText. Không có phiên, active, đóng, legacy unknown, USER_ENDED/SWITCHED. | Hiện là TextView nhiều dòng. Ánh xạ sang nhóm native có count, thời điểm, thời lượng và lý do. Nếu bổ sung subview, giữ ID và tương thích call site/QA. |
| U5 · Trạng thái inline | home_lifecycle_notice, history_count, history_empty, item_photo_status, gps_status, photo_status, photo_error, save_status, layout_place_name | Callback Room, Activity Result, trạng thái ảnh, ghi dữ liệu và tính hợp lệ của form. | Chuẩn hóa cách hiển thị ở P7, gồm 26 mẫu. Mỗi trạng thái lấy tín hiệu từ tác vụ và dữ liệu thật. |
| U6/G5-P1 · Dialog và feedback transient | HomeFragment, ParkingDialogs, HistoryFragment, SaveParkingFragment. AlertDialog dùng các nút button1/button2, Toast dùng application context | Xác nhận/hủy xóa, kết thúc, chuyển từ Save/History, callback thành công, thiếu GPS/Maps, lỗi Picker và dữ liệu. | Cần appearance native theo nguồn khóa, phân màu thao tác xóa và kết thúc. Hoạt động phải giữ đúng ID bản ghi hoặc phiên và giữ Cancel/Back. |

## Bằng chứng, giới hạn và quyết định

- Đã mở kiểm tra các ảnh G5 đang có. Home nền xám với minh họa bản đồ nhạt, form GPS dùng tông cũ, lịch sử có ba nút cùng hàng, tab có indicator Material và dialog kết thúc kiểu AppCompat mặc định. Ảnh PP-VIS-01 xác nhận bản G5 hiện tại từng đạt ở 320 dp. Đổi bố cục U3 cần nghiệm thu lại ca này. [Home](../artifacts/g5-p6/screenshots/home-after-cleanup.png) · [Save GPS deny](../artifacts/g5-p6/screenshots/gps-denied.png) · [History](../artifacts/g5-p6/screenshots/history-multiple.png) · [Dialog local hiện có](../artifacts/g5-p6/screenshots/end-dialog.png) · [PP-VIS-01](../artifacts/g5-p5/api24/screenshots/PP-VIS-01-after.png)
- Trình duyệt trong ứng dụng giới hạn URL file cục bộ. Phần đối chiếu Design Master dựa trên HTML/CSS/SVG đã đọc và ảnh Android G5 có sẵn. ADB không thấy emulator hoặc điện thoại trong preflight. Chưa thực hiện so sánh hai ảnh cùng viewport hay Visual QA native U7. Các ca đó nằm trong matrix.
- APK nghiệm thu local còn nguyên với SHA-256 8c915791fd91b467021680d2f479001d8b22c51851f054b708ed1625bdb01095. P0 không build, không chạy lại G5, không sửa Android hoặc Design Master.
- Các quyết định chờ Owner nằm ở cuối [Kế hoạch U7](U7_IMPLEMENTATION_PLAN.md). Tiêu chí và cách xác minh được ghi trong [Visual QA Matrix](U7_VISUAL_ACCEPTANCE_MATRIX.md).
