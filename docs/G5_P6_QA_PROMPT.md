# ParkPin — G5-P6 Physical Device QA

## Baseline

- Repository Hunny-17/ParkPin, branch `main`, HEAD `364ae23d90715e5bdbda387882d35b598b41c9ff`. Giữ các thay đổi G5 local đã nghiệm thu.
- Dùng APK `artifacts/g5-p5/parkpin-g5-p5-debug.apk` với SHA-256 `8c915791fd91b467021680d2f479001d8b22c51851f054b708ed1625bdb01095`. Đối chiếu source fingerprint và thông tin ký trong `artifacts/g5-p5/apk-manifest.json`.
- Thiết bị dự kiến `<serial-QA>`, model `23021RAAEG`. Chỉ định `-s <serial-QA>` cho mọi lệnh tác động lên thiết bị.

## P6-01 — Preflight và cài đặt

1. Xác minh SHA-256 APK, thiết bị ở trạng thái `device`, Android/API, ABI, dung lượng trống và package ParkPin đang cài.
2. Với package đã cài, kiểm tra chữ ký và versionCode để xác nhận có thể cập nhật tại chỗ. Dùng `adb install -r` khi tương thích. Với package chưa cài, kiểm thử fresh install. Nếu ADB bị chặn bởi xác nhận USB hoặc chữ ký khác, ghi BLOCKED và yêu cầu đúng thao tác Owner cần thực hiện.
3. Bảo toàn dữ liệu hiện có. Giữ nguyên dữ liệu ứng dụng trên thiết bị bằng cách tránh `pm clear`, uninstall, ghi trực tiếp DB và cấp quyền qua ADB. Nếu có phiên hoặc dữ liệu thật, thực hiện các luồng ghi trong hồ sơ QA biệt lập đã được Owner cho phép. Chỉ đọc những gì cần để xác nhận nâng cấp và tính toàn vẹn, che thông tin cá nhân trước khi lưu bằng chứng.
4. Xác minh hash `base.apk` sau cài đặt nếu ADB cho phép đọc file. Ghi rõ cơ sở xác minh và giới hạn nếu không đọc được.

## P6-02 — Kiểm thử trên điện thoại thật

- Cài đặt, khởi chạy, Home/Lịch sử rỗng trên môi trường QA, ba tab, Back, validation tên và lưu thủ công offline.
- Thử GPS khi từ chối và khi cấp quyền, mở Maps từ vị trí QA và đối chiếu tọa độ tại máy. Lưu kết quả khớp tọa độ thay cho tọa độ thật trong repository.
- Dùng ảnh QA riêng với Photo Picker. Kiểm tra preview, lưu, sửa, bỏ ảnh, giữ ảnh sau force-stop và dọn file của bản ghi QA đã xóa.
- Lưu A, kiểm tra bộ đếm, sửa A mà giữ ID và giờ bắt đầu, thử hủy kết thúc, rồi kết thúc A. Đặt lại A làm hiện tại, lưu B và xác nhận chuyển. Kiểm tra lịch sử của A và B và trạng thái sau restart. Kết thúc B, xác nhận xóa A, kiểm tra B và ảnh B còn nguyên.
- Kiểm tra chạm lặp, background/foreground, xoay, chuyển tab nhanh, bàn phím, các dialog và nút Đặt hiện tại trên màn hình thật. Kiểm tra log crash theo phạm vi ứng dụng.
- Nếu có dữ liệu V3 QA biệt lập, kiểm tra nâng cấp tại chỗ và phiên legacy. Đánh SKIP nếu thiết bị hiện tại không có fixture V3 phù hợp và dẫn kết quả nâng cấp trên emulator từ G5-P5. Giữ nguyên dữ liệu người dùng hiện có.

## P6-03 — Bằng chứng và kết luận

Lưu `docs/G5_P6_ACCEPTANCE.md` và `artifacts/g5-p6/` với thông tin thiết bị, hash APK, kết quả PASS/FAIL/SKIP/BLOCKED cho từng ca, ảnh QA đã mở kiểm tra, log đã lọc và bằng chứng dữ liệu QA. Phân biệt kết quả điện thoại với kết quả emulator. Chỉ kết luận nghiệm thu thiết bị khi các ca bắt buộc chạy đạt.

Dừng tại báo cáo local. Giữ `main` và toàn bộ thay đổi local, không phát hành APK hoặc cập nhật GitHub.
