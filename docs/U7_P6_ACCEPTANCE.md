# ParkPin U7-P6 · Nghiệm thu Bottom Navigation Native

**TECH PASS · Visual QA NOT_RUN · Instrumentation runtime NOT_RUN** · 30/11/2026.

Baseline `main` tại `8b1a8f0ac8a86ed4c5851e89ca1ad5f17ead6a8f`. Owner duyệt U7-P5 TECH PASS với hai APK build thành công, 8/8 unit test, 15/15 History View ID đúng kiểu và minSdk 24. PP-VIS-01 đạt kiểm tra XML. Visual QA, PP-VIS-01 runtime và instrumentation runtime của P5 giữ NOT_RUN tại P8–P9. G5 đã COMPLETE. Preflight đã đọc các báo cáo P0–P5, ma trận và U4 V1. Working tree có 80 file local từ P0–P5. [Preflight](U7_P0_PREFLIGHT.md) · [Kế hoạch](U7_IMPLEMENTATION_PLAN.md) · [P1](U7_P1_ACCEPTANCE.md) · [P2](U7_P2_ACCEPTANCE.md) · [P3](U7_P3_ACCEPTANCE.md) · [P4](U7_P4_ACCEPTANCE.md) · [P5](U7_P5_ACCEPTANCE.md)

## Ánh xạ U4 sang native

| U4 V1 | Android |
| --- | --- |
| Thanh navy cố định phía dưới | `BottomNavigationView` hiện hữu. Nền `#142438`, elevation 0, dưới vùng nội dung có trọng số trong `LinearLayout`. |
| Ba tab cùng độ rộng | Giữ thứ tự menu, luôn hiện cả ba nhãn, icon trên chữ và tắt thay đổi chiều rộng theo selection. Material chia đều pixel dư và giữ giới hạn chiều rộng native trên màn rộng. |
| Tab chọn xanh, icon/chữ navy | Drawable toàn ô theo `state_checked`. Nền `#42D65B`, bán kính 10 dp và icon/chữ `#142438`. |
| Tab chưa chọn navy, icon/chữ trắng | Nền `#142438` và icon/chữ `#FFFFFF`. Nền dùng chung một selector cho tất cả các tab. |
| Icon và nhãn | Vector P1 `u7_ic_home`, `u7_ic_pin` và `u7_ic_history` ở 24 dp. Nhãn Roboto đậm 12sp từ Label P1, font scaling bật và tối đa hai dòng. |
| Kích thước và focus | Nền tab có khe 6 dp giữa các tab. Thanh dùng minHeight 56 dp và tab dùng padding dọc để chiều cao thích ứng với nhãn. Focus bàn phím thêm viền vàng 2 dp. |
| 120 ms, reduced motion | Theme overlay dành riêng cho thanh đặt thời lượng chuyển tiếp Material ở 120 ms khi framework có thay đổi để animate. Màu checked cập nhật tức thì. P6 dùng cơ chế motion hệ thống, không thêm timer điều hướng. |

Các token P1 được dùng gồm `u7_navy`, `u7_brand_green`, `u7_white`, `u7_traffic_yellow`, `u7_control_corner`, `u7_outline`, TextAppearance Label và ba vector của U4. Tương phản tính từ token là **8,21:1** cho navy/xanh và **15,68:1** cho trắng/navy. Wi-Fi, đồng hồ và thanh gesture trong bản HTML được thay bằng system bars native. Kích thước thật, focus và reduced motion sẽ được đo ở P8–P9. [U4 V1](design/u4/ParkPin-U4-Bold-Urban-V1.html) · [Mã nguồn layout Material 1.14.0](https://github.com/material-components/material-components-android/blob/1.14.0/lib/java/com/google/android/material/bottomnavigation/BottomNavigationMenuView.java) · [Chuyển tiếp Material 1.14.0](https://github.com/material-components/material-components-android/blob/1.14.0/lib/java/com/google/android/material/navigation/NavigationBarMenuView.java)

## File thay đổi

| File | Vai trò |
| --- | --- |
| [activity_main.xml](../app/src/main/res/layout/activity_main.xml) | Nền navy cho root, vùng Fragment trắng và áp style chỉ cho thanh tab. |
| [menu_bottom_navigation.xml](../app/src/main/res/menu/menu_bottom_navigation.xml) | Đổi icon sang vector U4 đã chuẩn hóa tại P1. |
| [selector_bottom_nav.xml](../app/src/main/res/color/selector_bottom_nav.xml) | Màu chữ và icon theo checked. |
| [u7_bottom_nav_item.xml](../app/src/main/res/drawable/u7_bottom_nav_item.xml) | Nền toàn tab, bo góc, khoảng cách và focus. |
| [u7_bottom_navigation.xml](../app/src/main/res/values/u7_bottom_navigation.xml) | Style thanh/tab và theme overlay motion. |
| [MainActivity.java](../app/src/main/java/com/tranquochuy/parkpin/MainActivity.java) | Appearance system bars và phân bổ inset cho root, nội dung, thanh tab. |
| [Visual QA Matrix](U7_VISUAL_ACCEPTANCE_MATRIX.md), [báo cáo P6](U7_P6_ACCEPTANCE.md) | Bổ sung tiêu chí P6 vào các ca hiện hữu và ghi kết quả. |

Đã đối chiếu SHA-256 và xác nhận 78 file local P0–P5 khớp từng byte. MainActivity giữ entry point theme P2 và các khối nghiệp vụ điều hướng. Phần cũ của ma trận khớp từng byte, tiêu chí mới được nối ở cuối. Tám HTML Design Master và APK nghiệm thu G5-P5 khớp hash. APK G5-P5 giữ SHA-256 `8c915791fd91b467021680d2f479001d8b22c51851f054b708ed1625bdb01095`. Thay đổi P6 nằm local trên `main`.

## View ID và trạng thái

| ID | Kiểu trước/sau | Vai trò |
| --- | --- | --- |
| `root_container` | LinearLayout | Root activity và vùng nền navy cạnh navigation khi xoay. |
| `fragment_container` | FrameLayout | Host Fragment và nền trắng dưới status bar. |
| `bottom_nav` | BottomNavigationView | Menu Material, listener chọn tab và state hiện hữu. |
| `nav_home` | MenuItem → item View của Material | Trang chủ → HomeFragment. Mặc định checked khi mở mới. |
| `nav_save` | MenuItem → item View của Material | Lưu xe → SaveParkingFragment, gồm cả Edit. |
| `nav_history` | MenuItem → item View của Material | Lịch sử → HistoryFragment. |

| Tab được chọn | Trang chủ | Lưu xe | Lịch sử |
| --- | --- | --- | --- |
| Trang chủ | Active | Inactive | Inactive |
| Lưu xe / Edit | Inactive | Active | Inactive |
| Lịch sử | Inactive | Inactive | Active |

Icon, chữ và nền dùng cùng trạng thái checked do Material quản lý. Viền focus dùng trạng thái focused độc lập. AAPT2 đọc đủ 6/6 ID và kiểu layout/menu từ APK, gồm đúng kiểu `BottomNavigationView` dùng bởi MainActivity và `NavigationRapidSwitchTest`.

## System bars và inset

- Sau khởi tạo với theme nội dung P2, cửa sổ tiếp tục dùng thiết lập `setDecorFitsSystemWindows(false)` hiện hữu. Nền trắng của host Fragment phủ sau status bar và icon status dùng màu tối.
- Root và thanh tab dùng navy dưới vùng navigation. Khi thanh hệ thống nằm bên cạnh, root giữ phần inset cạnh để nền navy tiếp tục phủ đúng vùng đó. Navigation icon dùng màu sáng. Từ API 29, tắt scrim contrast tự động của 3-button để nền navy do app vẽ hiển thị đúng màu. [Hướng dẫn system bars Android](https://developer.android.com/develop/ui/views/layout/edge-to-edge)
- Root phân bổ inset hệ thống và cutout cho nội dung/tab từ padding gốc. Khi bàn phím chiếm đáy, root dùng phần chiều cao IME và thanh tab bỏ phần đệm system bar ở đáy. Thanh tab dùng lại inset đáy hệ thống khi đóng bàn phím. Listener consume inset một lần, giữ `adjustResize` hiện hữu. Các phép đo gesture/3-button, xoay và IME là NOT_RUN.

## Bảo toàn đường điều hướng

| Đường đi | Đối chiếu source |
| --- | --- |
| Chọn tab và chạm nhanh | Giữ `setOnItemSelectedListener`, `showTab`, hàng đợi theo `requestedFragmentType` và transaction `replace`. |
| Edit từ Home hoặc History | Các Fragment giữ nguyên. `editParking(id)` vẫn check tab Lưu xe và dùng `SaveParkingFragment.forEdit(id)`. |
| Lưu thành công | Callback Save tiếp tục gọi `navigateTo(nav_home)`. |
| Back và mở lại sau rotation | Giữ dispatcher Back, `selected_tab`, Fragment khôi phục và cách sync tab chọn. |
| Dữ liệu form khi đổi tab | Cấu trúc Fragment, điều kiện replace, PhotoDraftViewModel và GPS Bundle giữ nguyên. |

## Kết quả kiểm tra

| Cổng | Kết quả | Bằng chứng |
| --- | --- | --- |
| Debug APK | **PASS** | `assembleDebug` hoàn tất. AAPT2 xác nhận minSdk 24 và đọc layout/menu/selector từ APK. |
| Instrumentation APK | **PASS** | `assembleDebugAndroidTest` hoàn tất. AAPT2 xác nhận minSdk 24 và runner. `NavigationRapidSwitchTest.queuedTabChangesShowMostRecentlySelectedFragment` có trong DEX. |
| XML và điều kiện chọn | **PASS** | Cả 5 XML parse hợp lệ. Màu checked/unselected, 6 ID, thứ tự và Home mặc định khớp. |
| Navigation và inset trong source | **PASS** | Listener, Back, edit, transaction và lưu tab khớp baseline. Đã kiểm đường phân bổ inset và theme P2. |
| Unit test JVM riêng cho tab | **NOT_RUN** | Repo kiểm luồng chọn tab bằng instrumentation Android. Các suite JVM hiện có thuộc nghiệp vụ khác. |
| Instrumentation runtime | **NOT_RUN** | ADB chưa thấy thiết bị. Test chạm nhanh được chuyển sang V04. |
| Visual QA và ảnh thực tế | **NOT_RUN** | ADB trống và SDK hiện tại không liệt kê AVD. Chưa có ảnh Android U7-P6. |

Lượt cuối trả về `BUILD SUCCESSFUL in 12s`, 64 task gồm 13 thực thi và 51 up to date. Cảnh báo baseline về cú pháp `namespace` đã deprecated trong Gradle Groovy DSL vẫn xuất hiện. [Build config](../app/build.gradle)

```powershell
.\gradlew.bat --no-daemon --offline --console=plain --warning-mode all :app:assembleDebug :app:assembleDebugAndroidTest
```

| APK cục bộ | Bytes | SHA-256 |
| --- | ---: | --- |
| [Debug](../app/build/outputs/apk/debug/app-debug.apk) | 9.458.251 | `5201eb9390ba20eaab643164e2b5578e5edea8516c0441e1bf0ac0bacdfcb3f7` |
| [Instrumentation](../app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk) | 430.771 | `8e04dabf7ebcd7b62e901f29d0d279b6d58a791b4e59a98d384300ef95822369` |

## Chuyển tiếp P8–P9 và bàn giao P7

- P8–P9 dùng lại V04, V05, SAVE-08 và V19 cho các ca tab active, luồng điều hướng, 320 dp, font 1.0/1.5, reduced motion, IME, rotation và hai chế độ system navigation. Các tiêu chí đo riêng của P6 đã được nối vào ma trận dưới những mã này. [Visual QA Matrix](U7_VISUAL_ACCEPTANCE_MATRIX.md#p8p9--bổ-sung-tiêu-chí-u7-p6-bottom-navigation)
- P7 nhận thanh tab với ID `bottom_nav` và host `fragment_container` để đối chiếu vị trí Dialog/Feedback. Khi đo Snackbar và phản hồi, kiểm tra chúng không che tab, CTA hoặc vùng system bar/IME.
