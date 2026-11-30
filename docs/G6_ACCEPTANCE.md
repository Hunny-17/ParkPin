# ParkPin G6 · Nghiệm thu Camera

Baseline `9bacb34f7966a056162abadd5f7c9715fae88b65`. G6 bổ sung **Chụp ảnh** màu xanh thương hiệu cạnh **Chọn ảnh** trong màn Lưu xe và chỉnh sửa. **Bỏ ảnh** vẫn hiện khi có ảnh đã chọn.

## Tích hợp

- AndroidX `TakePicture` mở Camera hệ thống. `FileProvider` cấp URI theo `${applicationId}.camera` cho từng tệp trong thư mục cache `parking_capture/`. Manifest giữ các quyền hiện có.
- `PhotoDraftViewModel` giữ tệp chờ và trạng thái import qua `SavedStateHandle`. Khi Camera trả ảnh thành công, `PhotoStorage` nhập JPEG riêng với cạnh dài tối đa 1600 px và giới hạn ảnh nguồn 20 MB.
- Hủy hoặc lỗi giữ ảnh hiện tại. Ảnh tạm được dọn sau import hoặc khi hủy/lỗi. Ảnh chính thức được cập nhật khi lưu vị trí. Room V4 và các luồng GPS, Maps, History và Parking Lifecycle giữ nguyên.

## Kiểm tra ngày 30/11/2026

- Build APK debug QA và APK instrumentation **PASS**. Unit test **19 PASS**, 0 lỗi, 0 skip.
- APK QA dùng `com.tranquochuy.parkpin.g6qa`, version `0.6.0-g6-dev` (6). SHA-256 `d220a52e75bb84d8f8ba8302ec901ac64eb9720f54391622d63f311b89f90515`.
- Thiết bị thật `23021RAAEG`, Android 15/API 35. Cài bản G6 QA cạnh bản ParkPin đã có. Dùng bản ghi `QA G6 Camera` và album fixture `ParkPin-G6-QA`.
- `CameraCaptureTest` kiểm tra tệp chờ sau khi khôi phục ViewModel, hủy và nhánh lỗi mở Camera. Ca import kiểm chứng chuẩn JPEG, cạnh dài tối đa 1600 px và dọn tệp tạm. Nhánh lỗi được mô phỏng trong instrumentation, giữ nguyên ứng dụng Camera trên điện thoại.

| Smoke trên điện thoại API 35 | Kết quả |
| --- | --- |
| 1. Mở Camera, chụp và hiện preview | **PASS**. Camera hệ thống nhận thao tác chụp và trả ảnh về preview trong ParkPin. |
| 2. Lưu vị trí có ảnh vừa chụp | **PASS**. Home hiện vị trí QA, có đúng một JPEG trong thư mục ảnh riêng và thư mục chụp tạm rỗng. |
| 3. Mở lại ứng dụng và kiểm ảnh | **PASS**. Force-stop và mở lại vẫn thấy vị trí và ảnh trên Home. SHA-256 JPEG riêng giữ nguyên. |
| 4. Chụp ảnh thay thế khi chỉnh sửa | **PASS**. Tệp đã lưu còn trong lúc xem preview. Sau khi cập nhật, vị trí dùng JPEG mới và JPEG cũ được dọn. |
| 5. Hủy chụp, giữ ảnh hiện tại | **PASS**. Back từ Camera giữ preview và tệp ảnh hiện tại. Tệp tạm được dọn. |
| 6. Photo Picker và Bỏ ảnh | **PASS**. Chọn fixture, xem preview, bỏ ảnh và lưu. Tệp riêng được dọn, vị trí QA còn trên Home. [Album QA](../artifacts/g6/physical/04-picker-qa-album.png) · [Preview](../artifacts/g6/physical/05-picker-preview.png) · [Home sau Bỏ ảnh](../artifacts/g6/physical/06-home-photo-removed.png) |

**Smoke trên thiết bị thật PASS 6/6.** Ảnh có khung hình Camera thật được giữ cục bộ. Ảnh trong Git dùng fixture hoặc vị trí QA không kèm ảnh.

APK demo được build từ `main` sau tích hợp, với application ID `com.tranquochuy.parkpin` và chữ ký debug hiện có. SHA nguồn và SHA-256 APK được ghi cùng bản bàn giao.
