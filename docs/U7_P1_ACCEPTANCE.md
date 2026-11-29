# ParkPin — U7-P1 Design System & Components

**PASS kỹ thuật. Visual QA NOT_RUN.** Baseline main 8b1a8f0ac8a86ed4c5851e89ca1ad5f17ead6a8f. Trước khi triển khai, workspace chỉ có ba tài liệu P0 chưa commit. G5 đã COMPLETE. Thứ tự P2–P7 và cấu hình QA dưới đây theo phê duyệt mới nhất của Owner. [Preflight P0](U7_P0_PREFLIGHT.md) · [Kế hoạch P0](U7_IMPLEMENTATION_PLAN.md) · [Visual QA Matrix P0](U7_VISUAL_ACCEPTANCE_MATRIX.md)

## Owner Approval A01–A08

| ID | Nội dung đã duyệt |
| --- | --- |
| A01 | Splash native theo U0 V1.3. Chỉ hiển thị loading khi có tác vụ thật. |
| A02 | Giữ launcher icon ở P1. Đối chiếu lại launcher ở P2. |
| A03 | Android Sans/Roboto, giữ phân cấp chữ và hỗ trợ tiếng Việt. |
| A04 | Dùng artwork từ SVG khóa. VectorDrawable ưu tiên, PNG lossless khi cần giữ hình học. |
| A05 | System bars đồng bộ màu màn hình và có tương phản rõ. Áp dụng khi tích hợp bề mặt liên quan. |
| A06 | Hai Snackbar “Đã đặt hiện tại” và “Đã xóa vị trí” thuộc P7, hiện sau ghi thành công. Không Undo hoặc phản hồi trùng. |
| A07 | QA U7 trên Emulator API 24, Emulator API 37 và điện thoại thật API 35. |
| A08 | QA ở 320 dp, font scale 1.0 và 1.5, TalkBack, bàn phím và xoay màn hình. |

## Token và component

| Resource | Nguồn khóa | Tài nguyên native |
| --- | --- | --- |
| u7_colors.xml | U0–U6 và G5-P1 | Green #42D65B, navy #142438, white #FFFFFF, yellow #F4C430, blue #2563EB, purple #7048C6, orange #E87524, red #C92A2A, steel #B1B8C0. Bổ sung placeholder #465369, viền invalid #991B1B và chữ hỗ trợ lỗi #7A1111 từ U2. |
| u7_typography.xml | U1–U4, U6 và G5-P1 | TextAppearance.ParkPin.U7 gồm Heading 28sp, Section 17sp, Body 14sp, Label 12sp, Caption 11sp, Button 14sp, Timer 40sp và TimerUnknown 21sp. Dùng Sans/Roboto, biến thể đậm, và tính năng OpenType tnum cho timer. |
| u7_dimens.xml, u7_components.xml | Panel U1/U3, form U2, nút U6, trạng thái U5 và timer G5-P1 | Viền panel 2,5dp và góc 17dp. Viền control 2dp, focus input 3dp, góc control 10dp và badge 7dp. Nút có kích thước chạm tối thiểu 48dp theo style. Shadow cứng dùng navy lệch 3×4dp cho card và 2×2dp cho control. |
| Card và LayeredCard | U1/U3 panel | Widget.ParkPin.U7.Card cho MaterialCardView với outline native. LayeredCard dùng u7_card_layered trên native container để có bóng lệch. Không gán drawable của LayeredCard trực tiếp cho MaterialCardView quản lý background riêng. |
| Button Primary, Secondary, Danger, Disabled | U1–U3, U5, U6, G5-P1 | MaterialButton opt-in. Selector có trạng thái thường, nhấn và disabled. Nhấn bỏ bóng lệch. Focus có viền tương phản hai lớp. Chữ và icon của Danger chuyển từ trắng sang navy khi disabled. |
| TextInput và TextInputEditText | U2 | Field trắng, outline navy, focus xanh dương, viền và chữ báo lỗi đúng token U2. Binding validation vẫn do gói Save quản lý. |
| Badge, icon container và Progress | U3, U5 và G5-P1 | Badge Success xanh lá, Empty vàng, Loading xanh dương, Error cam, mỗi badge dùng màu chữ tương ứng. Panel dùng LayeredCard và nhãn riêng. Icon container vàng viền navy. Progress có tint xanh dương và dùng khi có công việc thật. |

Đã tính 10 cặp tương phản từ màu nguồn. Tỷ lệ từ **5,17:1 đến 15,68:1**, gồm navy trên xanh lá 8,21:1, trắng trên đỏ 5,46:1 và trắng trên xanh dương 5,17:1. Kết quả này là phép tính token. Lần render cần kiểm tra thêm tint, độ đậm và tỷ lệ thực. [Hướng dẫn khả năng tiếp cận Android](https://developer.android.com/guide/topics/ui/accessibility/apps)

## Inventory asset

| Nguồn | VectorDrawable đã thêm hoặc điểm bàn giao |
| --- | --- |
| U0 logo, viewBox 150×150 | u7_logo. Ghim, xe, lớp nền và bóng giữ thứ tự hình học SVG. Launcher icon hiện hành chưa đổi. |
| U1, viewBox 24×24 | u7_ic_car, u7_ic_arrow, u7_ic_directions, u7_ic_plus. |
| U2 và U3, viewBox 24×24 | u7_ic_gps, u7_ic_camera, u7_ic_edit. |
| U4, viewBox 24×24 | u7_ic_home, u7_ic_pin, u7_ic_history. Áp dụng vào thanh tab ở P6. |
| U6, viewBox 24×24 | u7_ic_delete, u7_ic_check, u7_ic_warning, u7_ic_close, u7_ic_info. |
| Minh họa theo màn hình | P2 nhận city/parking U0, P3 nhận bãi đỗ có nhãn minh họa U1 và P5 nhận Empty History U3. P1 giữ nguyên artwork trong HTML nguồn. Ảnh mẫu của HTML dùng để đối chiếu thiết kế. |

Vector giữ viewBox, đường SVG, vị trí/cỡ các hình, màu từng lớp và kiểu cap/join. Circle và rounded rect được mô tả bằng lệnh arc native. Icon đơn sắc dùng navy cho currentColor mặc định, gói tích hợp áp tint theo ngữ cảnh. P1 chưa cần PNG. Theme AppCompat/Material hiện hữu chỉ nhận các style mới khi màn hình tham chiếu rõ ràng. [MaterialButton và background tùy chỉnh](https://github.com/material-components/material-components-android/blob/master/lib/java/com/google/android/material/button/MaterialButton.java)

## Danh sách file P1

Thêm **33 XML** dưới app/src/main/res và báo cáo này. Các file Android đã có, tám HTML, APK G5-P5, manifest và launcher icon giữ nguyên.

| Nhóm | File |
| --- | --- |
| values · 4 | u7_colors.xml, u7_dimens.xml, u7_typography.xml, u7_components.xml |
| color · 2 | u7_danger_button_text.xml, u7_input_outline.xml |
| drawable component · 11 | u7_card_layered.xml, u7_icon_container.xml, u7_button_primary.xml, u7_button_secondary.xml, u7_button_danger.xml, u7_button_disabled.xml, u7_button_focus.xml, u7_badge_success.xml, u7_badge_empty.xml, u7_badge_loading.xml, u7_badge_error.xml |
| drawable vector · 16 | u7_logo.xml và 15 icon u7_ic_* trong bảng inventory |
| docs · 1 | U7_P1_ACCEPTANCE.md |

## Nghiệm thu

| Hạng mục | Trạng thái | Bằng chứng |
| --- | --- | --- |
| Debug build | **PASS** | Gradle 9.6.0, JDK hiện hữu Temurin 25.0.5.1, source/target Java 17, SDK 37. Lệnh gradlew.bat --no-daemon --offline --console=plain :app:assembleDebug trả exit 0, BUILD SUCCESSFUL, 34 task: 8 chạy, 26 up-to-date. Gradle ghi cảnh báo deprecation cho Gradle 10. |
| Parse XML và AAPT2 link | **PASS** | 33 XML hợp lệ. Đối chiếu bảng tài nguyên APK có 24 style, 14 color, 10 dimen và 27 drawable U7. |
| Min SDK | **PASS kỹ thuật** | AAPT2 xác nhận minSdk 24 và targetSdk 37. 46 thuộc tính framework dùng trực tiếp trong XML được kiểm qua Android SDK API database. Mức cao nhất trong tập là API 21. |
| Kiểm thử resource P1 | **PASS** | So 12 token, 10 cặp tương phản, cấu trúc selector nút và nội dung của cả 16 vector với nguồn SVG. Xác minh tnum đã được link cho Timer và 52 View ID P0 vẫn còn nguyên. |
| Typeface, tiếng Việt và trạng thái tương tác runtime | **NOT_RUN** | Đã kiểm cấu hình font hệ thống, kích thước sp và phân cấp trong resource. ADB chưa thấy Emulator hoặc điện thoại. Chưa có ảnh render, xác minh glyph hoặc đo font scale và vùng chạm runtime. |
| Visual QA API 24 / API 37 / API 35 | **NOT_RUN** | Không có thiết bị ADB đang kết nối. Các style P1 chưa được gắn vào màn hình nghiệp vụ. |

APK debug P1 được tạo tại app/build/outputs/apk/debug/app-debug.apk, **9.387.197 byte**. SHA-256 **a6f35b6f47799034a0e6be88b3dbb7110ac25e036cec616b5ab23efe00a98fd3**. APK này dùng để xác minh link resource. APK nghiệm thu G5 vẫn là bản đã ghi riêng trong [manifest G5-P5](../artifacts/g5-p5/apk-manifest.json).

## Bàn giao P2–P7

| Gói | Điểm bàn giao |
| --- | --- |
| P2 · Splash & Loading | u7_logo, u7_brand_green, typography native và artwork U0. Đối chiếu launcher, safe zone và system bars khi tích hợp. |
| P3 · Home | Card, LayeredCard, nút, icon shortcut, timer và minh họa U1. Giữ toàn bộ ID Home. |
| P4 · Save | TextInput, validation, badge, Progress, camera/GPS và nút Lưu. Gắn vào form sau khi kiểm tra IME và các slot trạng thái. |
| P5 · History | LayeredCard, badge, nút hành động, icon và card phiên. Kiểm tra PP-VIS-01 ở 320 dp với font scale Owner đã duyệt. |
| P6 · Bottom Navigation | Ba vector U4, màu navy/xanh/trắng và label. Xử lý insets và system bars theo màn hình, giữ các ID tab. |
| P7 · Dialog, Feedback & UI States | Primitive tải/rỗng/lỗi, button xác nhận, icon U6 và hai Snackbar đã duyệt. Dùng callback thành công làm thời điểm phát feedback. |
