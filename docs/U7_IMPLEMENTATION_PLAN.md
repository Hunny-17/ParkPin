# ParkPin — Kế hoạch tích hợp Android U7

Baseline main 8b1a8f0ac8a86ed4c5851e89ca1ad5f17ead6a8f. Mỗi phần bàn giao có một phạm vi, điểm vào và cổng kiểm tra riêng. Bắt đầu triển khai sau khi Owner duyệt các quyết định ở cuối tài liệu. [Preflight và bảng ánh xạ](U7_P0_PREFLIGHT.md) · [Visual QA Matrix](U7_VISUAL_ACCEPTANCE_MATRIX.md)

## Phạm vi P1–P10

| Gói | Sở hữu | Bàn giao và cổng ra |
| --- | --- | --- |
| U7-P1 · Nền tảng native | Token màu, kích thước, TextAppearance, shape/outline/shadow, selector enabled/pressed/focus và danh mục logo/icon dùng chung. | Tài nguyên dùng lại trong res/values, drawable và color. Ghép từng màu mặt với màu chữ tương ứng, kiểm tra vector và style bằng bản build nhỏ. Chỉ thay tham chiếu của từng màn ở gói sở hữu. |
| U7-P2 · U0 | Starting theme, icon splash, launcher asset nếu được duyệt, artwork bãi đỗ và loading khởi tạo toàn app. | Splash cold/warm trên API 24/35, kiểm tra safe zone của icon, warm/hot return và luồng Home đầu tiên. Dùng theme và SplashScreen compat trên MainActivity, không tạo Activity chờ. |
| U7-P3 · U4 | Shell Activity, thanh tab, icon U4, nền/insets và tương tác chuyển tab. | Ba tab bằng nhau, một tab active, giữ bottom_nav và các ID menu. Thử Back, chuyển nhanh, IME, restore và điều hướng tới form chỉnh sửa. Đây là gói duy nhất thay shell và insets chung. |
| U7-P4 · U1 + Home G5 | Bố cục hero, minh họa, shortcut, card vị trí/ảnh, card timer và điểm vào Đã lấy xe. | Dùng tài nguyên P1 và shell P3. Giữ ID Home, thứ tự CTA, URL Maps và điểm gọi controller. Kiểm tra các trạng thái thực của Home. Kiểu modal kết thúc thuộc P8. |
| U7-P5 · U2 | Bố cục Save/Edit, nhóm GPS/dữ liệu/ảnh, form field, CTA, khả năng cuộn và focus. | Giữ form ID, listener, Activity Result và PhotoDraftViewModel. Kiểm tra cả thêm mới và edit, tên bắt buộc, bàn phím, chọn ảnh hệ thống và lưu thủ công. |
| U7-P6 · U3 + History G5 | Bố cục Lịch sử, card hai lớp, minh họa rỗng, row actions, ảnh và phiên gần nhất. | Đặt hiện tại toàn chiều ngang, Sửa/Xóa hàng riêng, Chỉ đường khi có GPS. Giữ thứ tự và binding theo spot ID. Kiểm tra PP-VIS-01 ở 320 dp, tên dài, ảnh và nhiều phiên. |
| U7-P7 · U5 | Component và cách render **inline** cho loading/empty/error/success/disabled trong các slot P4–P6. | Ánh xạ 26 mẫu sang trạng thái hiện có. History phân biệt loading/rỗng/lỗi, ảnh giữ dấu hiệu lỗi cục bộ, khóa nút theo callback. Gói này thay binding hiển thị của slot, giữ cấu trúc màn và quy tắc viết dữ liệu đã chốt. |
| U7-P8 · U6 + feedback G5 | Layout/dialog theme, focus/hủy, trạng thái transient và ba dialog app sở hữu như xóa/kết thúc/chuyển. | Giữ positive/negative, ID bản ghi/phiên, callback approve/cancel và bảo vệ thao tác lặp. Các bề mặt hệ thống dùng UI Android. Hai Snackbar thành công đang chờ quyết định Owner. |
| U7-P9 · Khả năng tiếp cận và kích thước | Đo lường giao diện đã tích hợp, test bounds/focus/TalkBack, font scale, locale, reduced motion, xoay, insets và danh sách dài. | Chạy trường hợp biên theo matrix, giao sai lệch cho đúng gói sở hữu để sửa. P9 bàn giao kiểm thử và bằng chứng liên màn, không thiết kế lại component. |
| U7-P10 · Nghiệm thu cuối | Khóa ứng viên, chạy hồi quy UI bị ảnh hưởng, build và đối chiếu APK, báo cáo tổng hợp. | Nguồn, APK và bằng chứng khớp nhau. Chạy API 24, API 35 điện thoại thật, thêm API cao theo CI nếu đã có. Mọi sửa lỗi quay về gói sở hữu rồi kiểm thử lại phạm vi liên quan. |

Thứ tự khuyến nghị là P1 → P2/P3 → P4/P5/P6 → P7/P8 → P9 → P10. Chốt P3 trên cả ba màn hiện tại rồi mới tích hợp từng màn. P4–P6 sở hữu cấu trúc và slot hiển thị. P7 sở hữu nội dung trạng thái inline. P8 sở hữu modal và phản hồi tạm thời. P9/P10 chịu trách nhiệm đo và nghiệm thu.

## Kiến trúc tích hợp đề xuất

1. Giữ MainActivity và ba Fragment hiện hữu, Java/XML và Material/AppCompat làm nền native. Giữ loại View mà Java đang cast. Dùng theme cục bộ hoặc style XML để kiểm soát màu và drawable. Tài nguyên HTML chỉ dùng làm chuẩn đối chiếu nguồn, ứng dụng không nhúng HTML qua WebView.
2. Tách màu mặt và màu chữ. Đưa SVG khóa sang vector native bằng cách giữ hình học, viewBox và lớp màu. Với nguồn có tính năng SVG khó chuyển trực tiếp, chốt phương án chuyển đổi hoặc raster đúng nguồn ở kích thước tối thiểu cần dùng. Kiểm tra shadow không bị parent clip, focus ring và pressed state vẫn rõ.
3. Giữ entry point cho GPS, Maps, Picker, Room, các transaction và callback. P7 có thể thêm biểu diễn trạng thái UI, ví dụ giữ slot lỗi History khác slot rỗng. Nguồn dữ liệu cho trạng thái là callback hoặc ViewModel/controller thật. Dùng test seam có sẵn hoặc fixture kiểm thử cô lập để giữ loading/lỗi đủ lâu cho QA.
4. Giữ thao tác kích hoạt và delete sau bấm nút thật. Khi dựng dialog native, vùng cuộn, focus trap theo modal, Back, tiêu đề, nút xác nhận và callback phải đi cùng nhau. Giữ khả năng định danh nút chuẩn khi test phụ thuộc button1/button2 hoặc điều chỉnh test sang định danh tương đương đã duyệt.
5. Quyền, Photo Picker, DocumentsUI và Maps do hệ điều hành hoặc ứng dụng đích vẽ. QA kiểm tra chuyển giao, quyền và kết quả quay lại ParkPin. Toast hệ thống tiếp tục dùng application context để tránh hồi quy API 24.

## Hợp đồng bảo toàn G1–G5

| Giai đoạn | Hợp đồng giữ | Cách kiểm tra tại U7 |
| --- | --- | --- |
| G1 · Navigation | Ba tab/Fragment, chọn đúng tab dưới chạm nhanh, Back về Home, vòng đời View, không cộng insets hai lần. | NavigationRapidSwitchTest và thao tác thật sau P3/P9. Dùng cả edit từ History và lưu thành công về Home. |
| G2 · Room CRUD | Tên trim/required, metadata tùy chọn, thêm/sửa/xóa đúng spot, restart giữ dữ liệu, trật tự History. | So snapshot Room fixture trước/sau thao tác và restart. Giữ cùng DB V4 và đường migration. |
| G3 · GPS/Maps | Chỉ xin quyền khi bấm GPS. Vẫn nhập/lưu khi chưa có quyền hoặc fix. Tọa độ gửi Maps khớp bản ghi. | So tọa độ trong bộ nhớ, ghi bằng chứng dạng boolean hoặc fixture tổng hợp. Kiểm tra fallback Maps bằng test đã có. |
| G4 · Ảnh | Picker hệ thống và fallback API 24, preview/đổi/bỏ, Back không áp dụng draft, JPEG tồn tại sau restart, thay/xóa dọn file. | Chỉ dùng ảnh QA. Đối chiếu đường dẫn Room và file private. Chạy kiểm thử chọn ảnh và lưu ảnh hiện có đúng phạm vi bị ảnh hưởng. |
| G5 · Phiên | Tối đa một phiên mở, giữ ID/startedAt khi sửa, kết thúc giữ GPS/ảnh, xác nhận chuyển tạo SWITCHED, đặt lại tạo phiên mới, xóa cascade đúng vị trí. Timer chỉ chạy đúng lifecycle, dữ liệu cũ vẫn unknown. | So snapshot trước/sau Cancel, chuyển, restart và xóa. Dùng ParkingTickerLifecycleTest và test controller/DAO nếu lớp liên quan thay đổi. Dùng riêng fixture legacy và trường hợp đồng hồ lùi trên môi trường QA. |

Dữ liệu G1–G5 đã nghiệm thu vẫn làm chuẩn. Với thay đổi trình bày, chạy lại kiểm thử UI bị tác động và luồng giao cắt tương ứng. Nếu build cuối chạm hợp đồng Java hoặc data, chạy thêm test thuộc lớp bị ảnh hưởng và phân loại riêng. [Nghiệm thu tích hợp G5](G5_ACCEPTANCE.md)

## Quyết định kỹ thuật chờ Owner

| ID | Quyết định | Đề xuất để duyệt |
| --- | --- | --- |
| D1 | Splash theo hệ điều hành và vai trò branded loading U0 | Duyệt SplashScreen compat trên MainActivity, nền #42D65B và icon trong safe zone. Chỉ hiện branded loading khi thực sự có tác vụ khởi tạo chặn Home. Với chờ đọc Home, dùng slot U5. Chốt có thay launcher icon cùng P2 hay chỉ dùng logo U0 trong splash và màn hình. |
| D2 | Font và chuyển artwork | Duyệt system sans native với trọng lượng và phân cấp tương đương nguồn Arial, tabular figures cho timer và native vector từ artwork khóa. Nếu cần đúng glyph Arial, Owner cung cấp nguồn font được phép phân phối và xác nhận mức tương đương mới. |
| D3 | Thanh hệ thống theo U4 | Duyệt nội dung/status bar trắng với icon tối. Đề xuất vùng nav inset cùng nền navy và icon hệ thống sáng khi OS hỗ trợ, xác minh ở gesture và 3-button trên API 24/35. Chốt phần tương đương do hệ điều hành quyết định. |
| D4 | Feedback U6 và G5 | Duyệt giữ Toast hệ thống các điểm cần tương thích. Hai Snackbar “Đã đặt hiện tại” và “Đã xóa vị trí” là mẫu đề xuất trong nguồn khóa, chỉ đưa vào P8 nếu Owner chọn. Nếu chọn, chỉ hiện sau callback thành công. Undo nằm ngoài baseline. |
| D5 | Phạm vi kích thước và cổng QA | Duyệt tối thiểu 320 dp, font scale mặc định và 1,3×, lượt kiểm tra chịu tải 2,0× ở các luồng chính, cùng API 24 và điện thoại API 35. Flow hệ thống dùng tiêu chí chức năng và accessibility, còn giao diện ParkPin dùng chuẩn Bold Urban Cartoon. |

Phương án U0 cần xác minh safe zone logo và khác biệt cold/warm/hot khi triển khai. [Android Splash Screen](https://developer.android.com/develop/ui/views/launch/splash-screen)
