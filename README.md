# ParkPin — Android Native

Ứng dụng Android ghi nhớ nơi đỗ xe và theo dõi phiên đỗ. G1–G5 đã tích hợp vào `main`. G5 bổ sung vòng đời phiên đỗ và Room V4. U7 áp dụng giao diện Android Native theo Design Master đã duyệt. GPS và ảnh đều tùy chọn khi lưu vị trí.

## Tech stack
- Java 17 + XML + AndroidX AppCompat/Fragment
- Room 2.8.5, lưu trữ offline, repository bất đồng bộ và migration tại chỗ V1 → V2 → V3 → V4
- AndroidX Photo Picker, ảnh JPEG riêng trên thiết bị; AndroidX ExifInterface 1.4.2
- Google Play services location 21.4.0 cho GPS một lần khi người dùng yêu cầu
- AGP 9.4.0, Gradle Wrapper 9.6.0
- Compile/Target SDK 37, Min SDK 24
- Package `com.tranquochuy.parkpin`

## Chạy trên Android Studio
Clone repository, mở thư mục gốc ParkPin bằng Android Studio. Chọn Gradle JDK 17, cài SDK Platform 37, Sync và Run.

```bat
gradlew.bat :app:assembleDebug
```

macOS/Linux: `./gradlew :app:assembleDebug`.

Wrapper scripts/JAR được lấy từ nguồn chính thức `gradle/gradle` tag `v9.6.0`.

## G1 đã triển khai
- `MainActivity` có Fragment container và Bottom Navigation cố định.
- `HomeFragment`: CTA Lưu xe, shortcut Lịch sử, thông báo chưa có tìm xe.
- G1 ban đầu có form Save và History mẫu; G2 đã thay bằng Room và dữ liệu thực trên thiết bị.
- Giữ lựa chọn tab khi xoay màn hình, xử lý Back từ tab phụ về Home.
- Insets cho màn hình edge-to-edge và bàn phím, mỗi màn cuộn độc lập.
- `.gitignore` và Android CI build `assembleDebug`.

## G3 đã nghiệm thu Emulator (23/11/2026)
- Quyền coarse/fine location chỉ yêu cầu khi nhấn **LẤY GPS**; từ chối vẫn lưu thủ công.
- GPS lưu tùy chọn vào Room và không được dùng để thay thông tin tầng/khu/cột.
- Nếu có GPS, **Tìm xe** mở app Maps bên ngoài; không có app Maps sẽ thông báo phù hợp.
- [Báo cáo nghiệm thu G3](docs/G3_ACCEPTANCE.md): JVM 4/4, instrumentation 7/7, GPS permissions 7/7, migration APK thật PASS, GPS persistence 8/8, Maps Intent 9/9, CRUD 10/10 và hồi quy 6/6 PASS.
- [Bằng chứng thực tế](artifacts/g3/): ảnh đã mở kiểm tra, UI Automator, Room snapshots, Intent activity và logcat. Generic geo fallback dùng receiver QA riêng; không tuyên bố đã tính được tuyến lái xe hoặc chạy thiết bị vật lý.
- [PR #3](https://github.com/Hunny-17/ParkPin/pull/3) đã merge theo yêu cầu người dùng; [CI main tại merge SHA SUCCESS](https://github.com/Hunny-17/ParkPin/actions/runs/45159706681).

## G4 Photo Picker và ảnh điểm đỗ

- Chọn một ảnh tùy chọn bằng trình chọn ảnh hệ thống, xem trước, đổi hoặc bỏ ảnh.
- Nhấn Lưu để áp dụng; hủy hoặc Back giữ ảnh đã lưu. Home và History hiển thị ảnh.
- Bản sao ảnh riêng vẫn tồn tại sau restart hoặc xóa ảnh nguồn; thay/xóa ảnh dọn file không còn dùng.
- Nguồn tối đa 20 MB, ảnh chuẩn hóa JPEG cạnh dài tối đa 1600 px; không cần quyền đọc toàn bộ thư viện ảnh.
- [Nghiệm thu G4](docs/G4_ACCEPTANCE.md): JVM 4/4, instrumentation 16/16, UI ảnh/GPS/Maps 16/16, migration APK thật, CRUD 10/10 và hồi quy 6/6 PASS. Lint 0 errors/108 warnings; phạm vi API và giới hạn ghi trong báo cáo.
- G4 đã merge vào `main` qua [PR #4](https://github.com/Hunny-17/ParkPin/pull/4). Bản G1–G4 đã đạt [nghiệm thu phát hành trên điện thoại thật](docs/RELEASE_QA.md). [Bằng chứng G4](artifacts/g4/) · [Thiết kế và vòng đời ảnh](docs/G4_DESIGN.md)

## G5 Vòng đời phiên đỗ

- Home hiển thị thời lượng phiên đang mở. **Đã lấy xe** kết thúc phiên và giữ vị trí, GPS và ảnh.
- **Đặt hiện tại** mở phiên mới tại vị trí đã lưu. Khi xác nhận chuyển, phiên trước được kết thúc và lưu trong lịch sử.
- Lịch sử hiển thị số phiên và phiên gần nhất. Xóa vị trí sau xác nhận sẽ xóa các phiên liên quan và ảnh riêng của vị trí đó.
- Nghiệm thu tích hợp gồm 10/10 nhóm kỹ thuật, 15/15 bước nghiệp vụ và 13/13 ca bắt buộc trên điện thoại thật. [Báo cáo tổng hợp G5](docs/G5_ACCEPTANCE.md)

## U7 Tích hợp giao diện Android Native

- Design System Bold Urban Cartoon dùng chung cho Splash, Home, Lưu xe, Lịch sử, thanh tab, dialog và phản hồi. Giao diện giữ các luồng Room V4, GPS, Maps, Photo Picker và vòng đời phiên đỗ.
- P8 được Owner duyệt với PP-VIS-01 đạt ở 320 dp tại font scale 1.0 và 1.5. Hai Snackbar được kiểm tra lại sau sửa tint. P9 đạt 7/7 ca smoke trên điện thoại API 35.
- Owner duyệt khác biệt status bar trên API 35 và ngoại lệ runtime API 24 **NOT_RUN** trong đợt QA U7. [Nghiệm thu U7](docs/U7_ACCEPTANCE.md) · [Ảnh và bằng chứng](artifacts/u7/)

## G6 Camera hệ thống

- Trong màn Lưu xe hoặc chỉnh sửa, chọn **Chụp ảnh** hoặc **Chọn ảnh** để thêm ảnh tùy chọn. Xem trước, đổi hoặc bỏ ảnh trước khi lưu vị trí.
- Camera hệ thống ghi ảnh vào tệp tạm riêng. ParkPin chuẩn hóa JPEG theo cùng quy trình với Photo Picker và giữ ảnh hiện tại nếu hủy chụp hoặc Camera gặp lỗi. [Nghiệm thu G6](docs/G6_ACCEPTANCE.md)

## Trạng thái / tài liệu
- [Roadmap MVP 14 ngày](docs/ROADMAP.md)
- [Checklist nghiệm thu G1](docs/G1_ACCEPTANCE.md)
- [Nghiệm thu G2](docs/G2_ACCEPTANCE.md): clean build PASS, JVM 1/1, instrumentation 5/5, CRUD 10/10 và hồi quy 6/6 trên Emulator ngày 23/11/2026. [Bằng chứng](artifacts/g2/). G2 đã merge ngày 23/11/2026.
- [Nghiệm thu G3](docs/G3_ACCEPTANCE.md): GPS, nâng cấp Room v1→v2, Maps Intent và hồi quy G1/G2 trên bản sao AVD Medium_Phone riêng, không xóa dữ liệu AVD gốc.
- [Roadmap và trạng thái nghiệm thu](docs/ROADMAP.md).

**QA G1 ngày 23/11/2026:** Build sạch JDK 17 PASS; Emulator API 37.2 **9/9 PASS**; Visual và Crash/Regression PASS. Đã sửa lỗi Bottom Navigation cộng lặp keyboard insets. [`artifacts/g1/`](artifacts/g1/) có ảnh thật, build log và script ADB chạy lại. CI commit nghiệm thu và trạng thái Ready for Review được cập nhật trên [PR #1](https://github.com/Hunny-17/ParkPin/pull/1) sau push; chỉ merge khi CI HEAD mới SUCCESS.
