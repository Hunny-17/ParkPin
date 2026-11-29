# ParkPin — U7-P2 Splash & Loading Integration

**TECH PASS · Visual QA NOT_RUN.** Baseline main 8b1a8f0ac8a86ed4c5851e89ca1ad5f17ead6a8f. Owner đã duyệt Technical PASS của P1. Visual QA P1 giữ NOT_RUN và chuyển sang P8–P9. Preflight xác nhận chưa có triển khai P2. Đã đối chiếu SHA-256 và giữ nguyên 37 file local P0/P1. [Preflight P0](U7_P0_PREFLIGHT.md) · [Kế hoạch](U7_IMPLEMENTATION_PLAN.md) · [Visual QA Matrix](U7_VISUAL_ACCEPTANCE_MATRIX.md) · [Nghiệm thu P1](U7_P1_ACCEPTANCE.md)

## U0 V1.3 → Android Native

| Thành phần khóa | Cách tích hợp | Điều kiện hiển thị và giới hạn |
| --- | --- | --- |
| Splash nền xanh #42D65B và logo ghim/xe | AndroidManifest gán Theme.ParkPin.Starting cho MainActivity. API 24–30 dùng starting-window drawable với nền xanh và logo P1 ở giữa. API 31+ dùng windowSplashScreenBackground và windowSplashScreenAnimatedIcon do Android vẽ. | Hệ điều hành quyết định lúc hiện và rời cửa sổ khởi động. Ở API 31+, icon bọc inset 27% mỗi cạnh để toàn khung logo nằm trong safe area tròn. System Splash chỉ có nền và icon theo U0, với thời lượng tự nhiên của hệ điều hành. [Hướng dẫn Android](https://developer.android.com/develop/ui/views/launch/splash-screen) |
| Chuyển vào nội dung | MainActivity đặt Theme.ParkPin trước super.onCreate rồi chạy đường khởi tạo hiện có. | Không có Activity thứ hai, giữ Splash bằng điều kiện tùy chỉnh, animation xuất cảnh riêng hoặc thao tác đọc dữ liệu mới. Hành vi xoay, restore và chọn Fragment giữ nguyên. |
| System bars trong Splash | Status bar đặt nền xanh với icon tối. Trên API 24–26, navigation bar cấu hình navy để tương phản với icon sáng. Từ API 27, theme cấu hình nền xanh và icon tối. | Android/OEM có thể áp system bars theo edge-to-edge. Khả năng tương phản và chuyển tiếp thực tế cần kiểm tra trên thiết bị. P2 giữ nguyên cấu hình insets và thanh điều hướng của nội dung. |
| Branded loading U0 | Layout native dùng nền xanh, logo P1, chữ navy, wordmark “ParkPin.”, tagline “Đỗ xe. Ghim lại. An tâm đi.”, phố/bãi đỗ U0 và ba chấm vàng viền navy. | Layout đã được đóng gói. Luồng hiện tại chưa có công việc khởi tạo toàn app cần chặn Home, nên MainActivity chưa inflate layout. Chỉ gắn layout khi có công việc khởi tạo thật và tháo ngay khi công việc hoàn tất. |
| Đồ họa và reduced motion | Vector city giữ viewBox 390×244, 21 phần tử hình học, các màu khóa và các đoạn kẻ đứt từ SVG. Ba chấm trang trí tĩnh. Tên, tagline và trạng thái dùng TextView có thể cuộn ở viewport thấp. | Branded loading dùng Sans/Roboto và layout reflow theo Android. Không có animation bắt buộc hay giá trị % giả. Cần mở ảnh và kiểm tra chữ tiếng Việt ở font scale 1.0 và 1.5 khi render. |

Sau khi khởi tạo MainActivity, Home đọc phiên bất đồng bộ qua controller và Repository hiện hữu. Đây là trạng thái của Home, nằm trong phạm vi P3. P2 không đưa truy vấn này ra trước first draw và không gọi lại từ startup. Không có startup timer, sleep, Splash keep-alive hoặc WebView. Giữ Android Java/XML và dùng các theme có qualifier để hỗ trợ API 24 và Android 12+ với **0 dependency mới**. AndroidX cũng ghi nhận có thể đặt theme bằng Activity.setTheme khi ứng dụng không cần instance SplashScreen. [Nguồn U0 V1.3](design/u0/ParkPin-U0-Bold-Urban-V1.3.html) · [Mã nguồn AndroidX SplashScreen](https://android.googlesource.com/platform/frameworks/support/+/HEAD/core/core-splashscreen/src/main/java/androidx/core/splashscreen/SplashScreen.kt)

## Đối chiếu launcher icon

ic_launcher hiện dùng khung navy #15263F, ghim mint #33D5B1 và xe trắng. Logo U0 V1.3 dùng khung vàng #F4C430 có viền/bóng navy #142438, ghim xanh #42D65B và xe vàng có kính xanh dương. P2 dùng drawable riêng cho Splash, tái sử dụng u7_logo. AAPT2 xác nhận application icon vẫn trỏ tới ic_launcher và manifest giữ roundIcon cũ. Đồng bộ launcher với U0 là thay đổi nhận diện riêng cần Owner quyết định nếu muốn thực hiện. [Launcher hiện tại](../app/src/main/res/drawable/ic_launcher.xml) · [Logo U0 native](../app/src/main/res/drawable/u7_logo.xml)

## File thay đổi

| Nhóm | File |
| --- | --- |
| Entry point và theme manifest | app/src/main/AndroidManifest.xml, app/src/main/java/com/tranquochuy/parkpin/MainActivity.java |
| Theme theo API | res/values/u7_starting_theme.xml, res/values-v27/u7_starting_theme.xml, res/values-v31/u7_starting_theme.xml |
| Drawable Splash | res/drawable/u7_splash_window.xml, res/drawable-v31/u7_splash_icon.xml |
| Layout và tài nguyên loading | res/layout/view_u7_branded_loading.xml, res/values/u7_loading_values.xml, res/drawable/u7_loading_city.xml, res/drawable/u7_loading_dots.xml |
| Báo cáo | docs/U7_P2_ACCEPTANCE.md |

Các đường dẫn res nằm dưới app/src/main. P2 có 9 XML mới, 2 file Android đã có được chỉnh riêng phần startup, và báo cáo này. Layout màn hình nghiệp vụ, 52 View ID, dependencies, Design Master và tài liệu/bằng chứng G5 vẫn nguyên. APK nghiệm thu G5-P5 đã được kiểm SHA-256 khớp [manifest nghiệm thu](../artifacts/g5-p5/apk-manifest.json).

## Kết quả kiểm tra

| Hạng mục | Trạng thái | Bằng chứng |
| --- | --- | --- |
| Build debug | **PASS** | Gradle 9.6.0, Temurin 25.0.5.1 hiện hữu, Java source/target 17, compile SDK 37. Lệnh gradlew.bat --no-daemon --offline --console=plain :app:assembleDebug trả exit 0 và BUILD SUCCESSFUL. Lượt cuối có 34 task, gồm 8 đã chạy và 26 up-to-date. Còn cảnh báo Gradle deprecation đã có ở P1. |
| XML, drawable và packaging | **PASS** | 9 XML P2 parse được. AAPT2 xác nhận manifest MainActivity dùng starting theme, APK có theme default/v27/v31, icon API 31+, starting-window drawable, city vector và branded loading layout. |
| Cấu hình API | **PASS kỹ thuật** | AAPT2 xác nhận minSdk 24, targetSdk 37. Kiểm 41 thuộc tính framework theo SDK API database và qualifier. Kiểm tra ban đầu phát hiện windowLightNavigationBar phải ở API 27. Đã chuyển theme từ v26 sang v27, build lại và xác minh cả ba biến thể. |
| Phạm vi và không gọi tải trùng | **PASS** | Diff MainActivity chỉ thêm khôi phục theme trước super.onCreate. Diff manifest chỉ thêm theme cho Activity. 37 file local P0/P1 khớp byte và APK G5 khớp SHA-256. Bằng chứng này xác nhận đường code startup giữ nguyên trừ bước chọn theme. |
| Visual QA và khởi động runtime | **NOT_RUN** | ADB kiểm tra trước và sau build đều không liệt kê thiết bị. Chưa capture ảnh Splash hoặc xác nhận chuyển tiếp, màu system bars, tiếng Việt và nội dung loading trên Android. |

APK debug U7-P2 tại [app-debug.apk](../app/build/outputs/apk/debug/app-debug.apk), **9.397.841 byte**, SHA-256 **056807d5c8f2ef55eaa65867ede23decc9cd7c83ba4c640bfca32cdcf244aafc**. Chưa cài APK lên thiết bị. Working tree giữ thay đổi local trên main.

## Chuyển sang P8–P9

- Emulator API 24, API 37 và điện thoại API 35: cold start, warm start, mở lại app đang chạy, Splash → Home, xoay và khởi tạo lại. Kiểm cùng APK, thu ảnh và logcat theo package. Kiểm không có màn trắng trung gian, Splash lặp hoặc crash.
- Kiểm logo và safe area ở API 31+, nền xanh và tương phản status/navigation bar trên gesture và 3-button khi hệ điều hành hỗ trợ. Kiểm font scale 1.0/1.5 và viewport 320 dp.
- Kiểm branded loading bằng fixture UI cô lập nếu startup chưa có công việc toàn app. Ảnh fixture cần ghi rõ phạm vi, không tính là bằng chứng màn hình này xuất hiện khi chạy app bình thường. Kiểm artwork U0, dấu tiếng Việt, TalkBack, cuộn khi xoay và không có animation bắt buộc.
- Giữ Visual QA P1 ở NOT_RUN đến khi chạy kiểm tra tương ứng trong P8–P9. [Visual QA Matrix](U7_VISUAL_ACCEPTANCE_MATRIX.md)

## Bàn giao P3

P3 nhận MainActivity với điểm chuyển theme ngay trước super.onCreate và có thể áp dụng token P1 vào Home theo U1/G5-P1. Trạng thái Home đang đọc dùng đúng callback hiện hữu tại Home. Giữ các tài nguyên branded loading cho trường hợp khởi tạo toàn app và dùng layout trạng thái màn hình riêng cho Home. Dừng tại P2 để Owner kiểm tra.
