# ParkPin — Roadmap MVP 14 ngày

Các mốc ngày của MVP được giữ để tham chiếu. Trạng thái nghiệm thu dựa trên các báo cáo được liên kết bên dưới.

## Phạm vi
Ứng dụng Android Native hỗ trợ ghi nhớ vị trí đỗ xe và mở điều hướng quay lại. Java + XML, Room/SQLite, Fused Location Provider, Google Maps Intent. Hoạt động offline cho lưu trữ dữ liệu; không có đăng nhập hoặc backend.

## Milestone

| Mốc | Dự kiến | Công việc chính | Trạng thái |
|---|---|---|---|
| `v0.1.1-ui` | Baseline | Home UI tĩnh, các màn Save/History ở XML preview, AGP 9.4.0 | UI Home đã được người dùng chạy và xác nhận trên Emulator API 37.2 |
| `v0.2.0` | Ngày 2–3 | Tạo 3 Fragments, Bottom Navigation hoạt động, sửa cuộn/keyboard | QA 23/11/2026: build sạch JDK 17, Emulator 9/9, Visual/Crash PASS; CI HEAD nghiệm thu xem PR #1 |
| `v0.3.0` | Ngày 4–6 | Room, ParkingEntity/Dao/Repository, tạo/xem/sửa/xóa và lịch sử | G2 QA 23/11/2026: JVM 1/1, instrumentation 5/5, CRUD 10/10, hồi quy 6/6 PASS; CI final HEAD xem PR #2 |
| `v0.4.0` | Ngày 7–10 | Runtime permission, lấy GPS, lưu lat/lng, mở Google Maps | G3 QA 23/11/2026: JVM 4/4, instrumentation 7/7, quyền 7/7, migration APK thật PASS, persistence 8/8, Maps Intent 9/9, hồi quy PASS; CI HEAD cuối xem PR #3 |
| `v0.5.0` | Ngày 11–12 | Photo Picker, ảnh điểm đỗ, trạng thái rỗng/lỗi | G4 đã merge qua PR #4. [Nghiệm thu G4](G4_ACCEPTANCE.md) |
| QA phát hành G1–G4 | Ngày 13–14 | Kiểm thử hồi quy, sửa lỗi, tài liệu và APK debug đã xác minh | [Nghiệm thu phát hành](RELEASE_QA.md) đã PASS, gồm 18/18 ca trên điện thoại thật |
| G5 | Sau MVP | Vòng đời phiên đỗ, Room V4, timer, kết thúc và chuyển phiên | [Nghiệm thu G5](G5_ACCEPTANCE.md) gồm kỹ thuật 10/10, E2E 15/15, điện thoại thật 13/13 ca bắt buộc |
| U7 | Sau G5 | Tích hợp UI Android Native theo Design Master | [Nghiệm thu U7](U7_ACCEPTANCE.md): P8 PASS có ngoại lệ, P9 PASS 7/7 trên API 35 |
| G6 | Sau U7 | Chụp ảnh bằng Camera hệ thống, xem trước và lưu qua luồng ảnh hiện có | [Nghiệm thu G6](G6_ACCEPTANCE.md) |

## Điều kiện nghiệm thu từng giai đoạn

### UI & Navigation
- [x] Home UI render trên Emulator (đã được người dùng xác nhận).
- [x] Điều hướng 3 Fragments đã kiểm thử trên Emulator.
- [x] Cuộn và IME insets đã kiểm thử; sửa lỗi thanh tab cộng lặp insets.
- [x] GitHub Actions assembleDebug HEAD đầu vào thành công; CI commit nghiệm thu xem PR #1.
- [x] Emulator 9/9 và Visual/Crash QA PASS theo [G1_ACCEPTANCE.md](G1_ACCEPTANCE.md), ngày 23/11/2026.

### Local CRUD
- [x] Lưu vị trí bãi xe, tầng, khu, cột, ghi chú.
- [x] Thông tin được giữ sau force-stop và mở lại (đã kiểm thử Emulator).
- [x] Chỉ một điểm đỗ đang hoạt động; điểm cũ vào lịch sử.
- [x] Sửa/xóa điểm đỗ hợp lệ, có dialog xác nhận xóa; xem [G2_ACCEPTANCE.md](G2_ACCEPTANCE.md).

### GPS & tìm đường
- [x] Xin quyền khi cần; từ chối quyền vẫn lưu thủ công — GPS permissions 7/7.
- [x] Có thể lưu tọa độ nếu dịch vụ vị trí khả dụng — GPS persistence 8/8 và migration v1→v2 thực tế PASS.
- [x] Mở Maps đúng tọa độ đã lưu và xử lý thiếu app bản đồ — Maps Intent 9/9, generic fallback qua QA receiver; xem [G3_ACCEPTANCE.md](G3_ACCEPTANCE.md).

### Ảnh & release
- [x] Chọn ảnh, lưu JPEG riêng và photoPath bền vững; thay/bỏ/xóa ảnh dọn đúng file, xem [G4_ACCEPTANCE.md](G4_ACCEPTANCE.md).
- [x] Chạy thử trên emulator và thiết bị thật. [Báo cáo phát hành G1–G4](RELEASE_QA.md) · [Physical QA G5](G5_P6_ACCEPTANCE.md)
- [x] Build APK debug, kiểm tra SHA-256 và ghi báo cáo nghiệm thu G5. [Báo cáo tổng hợp](G5_ACCEPTANCE.md)
- [ ] Demo và phát hành APK theo quyết định của Owner.

## Ngoài phạm vi MVP
Không thêm đăng nhập, Firebase, AI, bản đồ nhúng, hệ thống đặt bãi xe, theo dõi xe thời gian thực hoặc thanh toán.

## Lưu ý về baseline
- Source snapshot này xuất phát từ file `ParkPin_UI_Starter_AGP_9.4.0.zip` đã gửi trong cuộc trò chuyện; **không tự động đồng bộ** các chỉnh sửa nếu bạn đã thay đổi code trên máy.
- Bản ZIP nguồn chưa có `gradle-wrapper.jar`. Nếu cần khôi phục wrapper, xem README.
- Nghiệm thu G1 ngày 23/11/2026 bổ sung build log JDK 17, ảnh và kết quả thao tác Emulator trong `artifacts/g1/`.

## Mốc tích hợp
G1–G4 đã merge vào `main` qua PR #1–#4. Bản nghiệm thu phát hành G1–G4 được ghi tại `be97cc2`. G5 kế thừa baseline thiết kế khóa tại `364ae23` và bổ sung Room V4 cùng vòng đời phiên đỗ. [Nghiệm thu G5](G5_ACCEPTANCE.md)

U7 tích hợp Design System, Splash, Home, Lưu xe, Lịch sử, thanh tab và trạng thái phản hồi lên baseline G5 `8b1a8f0`. Các chuẩn thiết kế U0–U6 và G5-P1 được giữ tại [Design Master](design/README.md). [Báo cáo tổng hợp U7](U7_ACCEPTANCE.md)

G6 bổ sung Camera hệ thống vào màn Lưu xe và chỉnh sửa, dùng cùng quy trình lưu ảnh riêng của G4. [Nghiệm thu G6](G6_ACCEPTANCE.md)
