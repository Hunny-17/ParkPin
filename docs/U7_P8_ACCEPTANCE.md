# ParkPin U7-P8 · Nghiệm thu tích hợp

**Kết luận PASS có ngoại lệ theo Owner Visual Review** · 30/11/2026. PP-VIS-01 đạt trên Emulator API 37 ở 320 dp. Owner chấp nhận API 24 runtime **NOT_RUN** do thiếu môi trường và cho tiếp tục P9. Các kết quả kỹ thuật, ảnh và ca chưa thực hiện bên dưới giữ nguyên giá trị chứng cứ.

Baseline `main` tại `8b1a8f0ac8a86ed4c5851e89ca1ad5f17ead6a8f`. Owner đã duyệt P7 TECH PASS. Đã đọc lại P0–P7 và đối chiếu tám HTML Design Master với Git. Vòng P8 dùng ảnh đã render và các phép đo Android thực tế. [P7](U7_P7_ACCEPTANCE.md) · [Ma trận](U7_VISUAL_ACCEPTANCE_MATRIX.md)

## Môi trường và APK

- **API 37 PASS cho các ca đã nêu.** `Medium_Phone`, Emulator 37.2.12.0, `emulator-5562`, Android 17 API 37 x86_64. Boot AVD hiện hữu ở chế độ read-only, xác nhận fingerprint ADB của máy chủ trên máy ảo. APK QA dùng application ID `com.tranquochuy.parkpin.u7p7qa` riêng. Màn hình mặc định 1080×2400 ở 420 dpi. Đã khôi phục override kích thước, font scale và IME sau phép đo. Emulator được giữ chạy theo yêu cầu Owner. [Thông số](../artifacts/u7/p8/device-api37.txt) · [Boot log đã lọc](../artifacts/u7/p8/emulator-api37-summary.txt)
- **API 24 NOT_RUN theo ngoại lệ Owner.** Lúc thực thi P8, môi trường bị chặn vì thiếu system image và AVD cũ. Toast API 24, Picker fallback và instrumentation tương thích chưa chạy. [Kiểm kê](../artifacts/u7/p8/emulator-inventory-public.txt)
- **API 35 bàn giao P9.** ADB nhận điện thoại QA API 35. P8 chỉ đọc API level và dùng APK trên Emulator.
- **Design Master đã render.** Chrome cục bộ tạo 21 ảnh từ tám HTML khóa qua HTTP loopback. Đã mở kiểm tra ảnh đại diện của cả tám master. Lượt render hoàn tất cung cấp ảnh bên dưới. Phiên render bị treo được kết thúc riêng. [Danh mục ảnh HTML](../artifacts/u7/p8/design/index.json)

| APK | SHA-256 và phạm vi chứng cứ |
| --- | --- |
| APK QA trước sửa tint | `722f08b4bb3bfc5968607afaa52ed3a0998ac384c933a4b8e23d1c91ed5259a7` · APK đã chạy 16 ca instrumentation và smoke. |
| APK instrumentation QA đã chạy | `dd2e7004922f487fe6a7d58b112177bfbbc42ee9a250d7eea0d7af32437b3b52` · 16/16 PASS trên API 37. |
| APK QA sau sửa tint | `ecc816f2a3ecf313f538c5c8370ec2fe63d57b402c349c35e6cf1a6d5e66ccd9` · Retest hai Snackbar. |
| APK debug chuẩn sau sửa tint | `3adba63e0b5b026459f4258d552fc8959bbcbcbd6a2bd258a30ed46ad890a615` · Build cuối SUCCESS. |
| APK instrumentation chuẩn | `8e04dabf7ebcd7b62e901f29d0d279b6d58a791b4e59a98d384300ef95822369` · Đóng gói thành công. |

Build offline xác nhận APK P7 khớp working tree trước sửa. Fingerprint 145 file input trước P8 là `0fcd1bf993dc9695cbdb2c3246b94f101187247e56905eb3ad3c060f90cd958f`. Sau sửa, build hai APK chuẩn thành công. 52 ID baseline tiếp tục giữ kiểu trong AAPT2. [Build trước](../artifacts/u7/p8/build-before.txt) · [Build cuối](../artifacts/u7/p8/build-final.txt)

## Ca đã chạy và phần còn thiếu

“Một phần” ghi rõ nội dung đạt và phần chưa chạy trong cùng mã ma trận.

| Mã | API 37 | Kết quả và giới hạn |
| --- | --- | --- |
| V01 · Token/component | Một phần | Kiểm ảnh nền, thẻ, outline, bóng, nút và màu ngữ nghĩa. Độ đậm tiêu đề chờ Owner xem ảnh. |
| V02 · Splash | PASS cho cold và trở lại task | Cold Splash xanh `#42D65B` có logo U0. Cold start 2.069 ms, quay lại task 206 ms, Home hiển thị. [Ảnh Splash](../artifacts/u7/p8/android-api37/splash-cold.png) · [Ảnh Home khi quay lại](../artifacts/u7/p8/android-api37/home-warm.png) · [Thời gian ADB](../artifacts/u7/p8/startup-api37-public.txt) |
| V03 · Branded loading | NOT_RUN | Lượt mở app dùng Splash hệ thống. Chưa quan sát tác vụ khởi tạo đủ điều kiện hiển thị branded loading. |
| V04 · Navigation | Một phần | Chọn đủ ba tab, lưu về Home và Edit mở từ History. `NavigationRapidSwitchTest` PASS. Kiểm rotation toàn luồng còn NOT_RUN. |
| V05 · Insets/IME | Một phần | Ảnh Save thực tế cho thấy bàn phím và tab cùng lúc, trường tên còn thấy. Chưa đo hết thao tác cuộn tới CTA tại font 1.5 và 3-button. [Ảnh IME](../artifacts/u7/p8/android-api37/save-ime-a.png) |
| V06 · Home | PASS cho rỗng và thủ công | Home rỗng đúng trạng thái. Lưu vị trí QA, hiện tên và timer. [Rỗng](../artifacts/u7/p8/android-api37/home-empty.png) · [Đang đỗ](../artifacts/u7/p8/android-api37/home-active.png) |
| V07 · GPS/ảnh/Home | NOT_RUN visual | Ca repository giữ GPS/ảnh PASS. Chưa chạy lưu GPS/ảnh qua UI và Maps Intent. |
| V08 · Timer | Một phần | Timer hiện trên Home, `ParkingTickerLifecycleTest` PASS, kết thúc phiên cập nhật đúng Home. Legacy, đồng hồ lùi và trạng thái lỗi UI còn NOT_RUN. [Timer](../artifacts/u7/p8/android-api37/home-session.png) · [Đã kết thúc](../artifacts/u7/p8/android-api37/home-ended.png) |
| V09 · Save/Edit | Một phần | Form trống, validation và lưu thủ công PASS. Edit mở đúng dòng, đổi tên và trở về Home. Chuỗi ADB cuối hiển thị “Da ua” thay vì “Da sua”, nên kiểm tra khớp chuỗi chính xác chưa đạt. Chưa tái hiện lỗi ghi trên UI. [Form](../artifacts/u7/p8/android-api37/save-form.png) · [Validation](../artifacts/u7/p8/android-api37/save-validation.png) · [Edit](../artifacts/u7/p8/android-api37/save-edit.png) |
| V10 · GPS | NOT_RUN | Chưa thao tác cấp/từ chối quyền và xác minh kết quả GPS trên UI. |
| V11 · Photo Picker | Một phần | Hai ca instrumentation về viewport/ảnh riêng PASS. Picker, đổi/bỏ ảnh và các trạng thái xử lý ảnh trên UI còn NOT_RUN. |
| V12 · History | Một phần | Artwork rỗng, active/inactive, count và hành động theo trạng thái đã quan sát. Loading/error History chưa tái hiện. [Rỗng](../artifacts/u7/p8/android-api37/history-empty.png) · [Có dữ liệu](../artifacts/u7/p8/android-api37/pp-vis-01-final-font-1.0.png) |
| V13 · PP-VIS-01 | **PASS** | Runtime 320 dp, font 1.0 và 1.5. Nút full-width, đủ chữ, viền và bóng. Sửa/Xóa riêng hàng. |
| V14 · Lịch sử phiên | Một phần | UI đọc phiên gần nhất, thời lượng, số phiên và lý do. Các test repository PASS. Chưa chụp fixture legacy trong Android. |
| V15 · Trạng thái U5 | Một phần | Empty, validation và success đã quan sát. Loading/lỗi nguồn dữ liệu và trạng thái disabled có thời gian ngắn vẫn còn ca NOT_RUN. |
| V16 · Xóa | PASS hành vi chính | Dialog đỏ, nút Hủy giữ đúng bản ghi và Xóa cập nhật count. Card tên nằm dưới cảnh báo trên Android, khác thứ tự trong U6. [Dialog xóa](../artifacts/u7/p8/android-api37/dialog-delete.png) |
| V17 · Kết thúc/chuyển | PASS hành vi chính | Hai biến thể dialog hiện đúng tên. Hủy rồi xác nhận và quan sát phiên đổi/kết thúc. Chưa thử xoay khi đang có dialog. [Kết thúc](../artifacts/u7/p8/android-api37/dialog-end.png) · [Chuyển](../artifacts/u7/p8/android-api37/switch-cancel.png) · [Tên dài ở 320 dp](../artifacts/u7/p8/android-api37/switch-narrow-long.png) |
| V18 · Feedback | PASS cho hai Snackbar sau sửa | Hai thông báo thực về Đặt hiện tại và Xóa có nền xanh, chữ đọc được, nằm trên thanh tab và không che nút. Toast API 24 NOT_RUN theo ngoại lệ Owner. Các biến thể lỗi/Toast còn lại NOT_RUN. |
| V19 · Accessibility | Một phần | Đo PP-VIS-01, kiểm font 1.0/1.5 và đọc dialog tiếng Việt dài ở 320 dp. TalkBack, reduced motion và rotation riêng còn NOT_RUN. |
| V20 · Tích hợp cuối | NOT_RUN | Thuộc P10. |

## PP-VIS-01 và hồi quy trọng tâm

| Font scale | Kích thước nút | Bằng chứng |
| --- | --- | --- |
| 1.0 | 264,38 × 48,00 dp | [Ảnh Android](../artifacts/u7/p8/android-api37/pp-vis-01-final-font-1.0.png) |
| 1.5 | 264,38 × 49,52 dp | [Ảnh Android](../artifacts/u7/p8/android-api37/pp-vis-01-final-font-1.5.png) |

Đã mở hai ảnh và kiểm bounds bằng ADB trên viewport 840 px / 420 dpi. Cạnh trái/phải của nút Đặt hiện tại khớp hai cạnh ngoài của hàng Sửa/Xóa. Hai nút dưới bắt đầu sau đáy nút Đặt hiện tại. Tên dài xuống dòng, nhãn nút hiện đủ. Đã xác nhận thao tác chuyển đúng vị trí QA từ form tên dài ở 320 dp. [Bounds](../artifacts/u7/p8/pp-vis-01-final.json) · [History tên dài trong HTML](../artifacts/u7/p8/design/u3-long.png)

Instrumentation API 37 đạt **16/16** trong 13,547 giây. Bao gồm NavigationRapidSwitch (1), ticker (1), repository lifecycle (12) và ảnh (2). Chạy trên APK trước sửa tint và giữ nguyên log. Retest sửa tint chỉ chạy hai thao tác trực tiếp trên APK sau sửa. Smoke xác nhận lưu A/B, chuyển, đặt hiện tại, kết thúc và xóa dữ liệu QA. Hai lần smoke dừng do harness gửi Back khi IME chưa mở và dùng truth-value của phần tử XML. Các bước tương ứng đã được tiếp tục. [Instrumentation log](../artifacts/u7/p8/instrumentation-api37.txt) · [Smoke](../artifacts/u7/p8/smoke-api37.jsonl)

## Đối chiếu ảnh và lỗi

| Bề mặt | Design Master | Android |
| --- | --- | --- |
| U0 · Splash | [Splash](../artifacts/u7/p8/design/u0-splash.png) · [Loading](../artifacts/u7/p8/design/u0-loading.png) | [Splash thật](../artifacts/u7/p8/android-api37/splash-cold.png) |
| U1 · Home | [Home rỗng](../artifacts/u7/p8/design/u1-empty.png) | [Home rỗng](../artifacts/u7/p8/android-api37/home-empty.png) |
| U2 · Save | [Form](../artifacts/u7/p8/design/u2-form.png) · [Validation](../artifacts/u7/p8/design/u2-validation.png) | [Form](../artifacts/u7/p8/android-api37/save-form.png) · [Validation](../artifacts/u7/p8/android-api37/save-validation.png) |
| U3 · History | [Lịch sử rỗng](../artifacts/u7/p8/design/u3-empty.png) · [Tên dài](../artifacts/u7/p8/design/u3-long.png) | [Lịch sử rỗng](../artifacts/u7/p8/android-api37/history-empty.png) · [Có dữ liệu 320 dp](../artifacts/u7/p8/android-api37/pp-vis-01-final-font-1.0.png) |
| U4 · Navigation | [Tab History](../artifacts/u7/p8/design/u4-tabs.png) | [Home chọn](../artifacts/u7/p8/android-api37/home-empty.png) · [Save chọn](../artifacts/u7/p8/android-api37/save-form.png) · [History chọn](../artifacts/u7/p8/android-api37/history-empty.png) |
| U5 · States | [Tổng quan U5](../artifacts/u7/p8/design/u5-states.png) | [Validation](../artifacts/u7/p8/android-api37/save-validation.png) · [Thành công kết thúc](../artifacts/u7/p8/android-api37/home-ended.png) |
| U6 · Dialog/Feedback | [Xóa](../artifacts/u7/p8/design/u6-delete.png) · [Đặt hiện tại](../artifacts/u7/p8/design/u6-activated.png) · [Xóa thành công](../artifacts/u7/p8/design/u6-deleted.png) | [Dialog xóa](../artifacts/u7/p8/android-api37/dialog-delete.png) · [Đặt hiện tại trước sửa](../artifacts/u7/p8/android-api37/snackbar-activated.png) · [Xóa trước sửa](../artifacts/u7/p8/android-api37/snackbar-deleted.png) |
| G5-P1 · Lifecycle | [Đang đỗ](../artifacts/u7/p8/design/g5-active.png) · [Đã kết thúc](../artifacts/u7/p8/design/g5-ended.png) | [Dialog kết thúc](../artifacts/u7/p8/android-api37/dialog-end.png) · [Dialog chuyển](../artifacts/u7/p8/android-api37/switch-cancel.png) |

- **P8-01 · Snackbar khó đọc — đã sửa.** Cả hai ảnh trước sửa có nền xám tối do tint Material phủ lên drawable xanh, trong khi chữ vẫn navy. Bỏ tint ở `ParkingFeedback` trước khi đặt drawable U7. Cả hai ảnh retest trên APK cuối cho thấy nền xanh, chữ navy đọc rõ và thanh tab vẫn hiện đầy đủ. [Đặt hiện tại sau sửa](../artifacts/u7/p8/android-api37/snackbar-activated-after.png) · [Xóa sau sửa](../artifacts/u7/p8/android-api37/snackbar-deleted-after.png) · [Retest log](../artifacts/u7/p8/snackbar-retest.txt)
- **P8-02 · Độ đậm.** Tiêu đề Home và Save trên Android trông mảnh hơn mẫu U1/U2. Hai dòng `android:textStyle=bold` từng là thử nghiệm cho Heading/Button dựa trên ảnh thật. Đã hoàn tác thử nghiệm và đối chiếu SHA của `u7_typography.xml` với P7. Owner có thể xem ảnh để quyết định có cần chỉnh ở lượt kế tiếp.
- **P8-03 · Thứ tự card tên trong dialog xóa.** U6 đặt card tên trên phần cảnh báo, Android hiện đặt dưới. Tên, cảnh báo và hai hành động đều đọc được trong ảnh; giữ làm mục đối chiếu cho Owner.

## Bàn giao

Thay đổi sản phẩm P8 gồm một dòng bỏ tint trong `ParkingFeedback.java`. Báo cáo và ma trận cập nhật cùng ảnh/log mới. Log crash của Emulator chưa ghi nhận tiến trình ParkPin QA crash trong các luồng đã chạy. Thay đổi giữ local trên `main`. [ParkingFeedback.java](../app/src/main/java/com/tranquochuy/parkpin/ui/ParkingFeedback.java) · [Bằng chứng P8](../artifacts/u7/p8/) · [Crash log đã lọc](../artifacts/u7/p8/app-crash-api37.txt)

P9 nhận lượt smoke đã thu hẹp trên điện thoại API 35 theo yêu cầu mới của Owner. Các ca runtime còn thiếu giữ kết quả đã ghi. Ngoại lệ API 24 được chấp nhận tại cổng P8. [Ma trận P8–P9](U7_VISUAL_ACCEPTANCE_MATRIX.md)
