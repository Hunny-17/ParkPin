# ParkPin U7 · Nghiệm thu tổng hợp

Owner duyệt P8 Visual QA có ngoại lệ và P9 **PASS 7/7** ngày 30/11/2026. P10 gom phần tích hợp đã nghiệm thu thành một commit trên nhánh tích hợp và dùng CI của PR làm cổng merge vào `main`. Baseline G5 là `8b1a8f0ac8a86ed4c5851e89ca1ad5f17ead6a8f`.

## Phạm vi Android Native

| Gói | Nội dung tích hợp |
| --- | --- |
| P0–P1 | Bản đồ thiết kế sang Android, Design System Bold Urban Cartoon, typography, màu, khung viền, bóng đổ, component và vector dùng chung. [Preflight](U7_P0_PREFLIGHT.md) · [Kế hoạch](U7_IMPLEMENTATION_PLAN.md) · [P1](U7_P1_ACCEPTANCE.md) |
| P2–P3 | Splash native, loading theo tác vụ thật, Home với vị trí hiện tại, ảnh và phiên đỗ. [P2](U7_P2_ACCEPTANCE.md) · [P3](U7_P3_ACCEPTANCE.md) |
| P4–P5 | Form Lưu xe/chỉnh sửa, GPS và Photo Picker, thẻ Lịch sử theo phiên, thao tác Đặt hiện tại đủ chữ và vùng chạm ở màn hẹp. [P4](U7_P4_ACCEPTANCE.md) · [P5](U7_P5_ACCEPTANCE.md) |
| P6–P7 | Thanh điều hướng ba tab, insets, trạng thái, dialog và phản hồi thành công. [P6](U7_P6_ACCEPTANCE.md) · [P7](U7_P7_ACCEPTANCE.md) |

Các luồng G1–G5 tiếp tục dùng Room V4, Repository, vòng đời phiên đỗ, GPS, Maps Intent và Photo Picker hiện hữu. Giữ 52 View ID baseline, tám HTML Design Master và application ID chính thức `com.tranquochuy.parkpin`. Application ID `com.tranquochuy.parkpin.u7p7qa` chỉ dùng trên các APK QA cô lập.

## Kết quả và APK

| Môi trường | Kết quả |
| --- | --- |
| P8 · Emulator API 37 | Owner Visual Review **PASS có ngoại lệ**. Instrumentation trọng tâm **16/16 PASS** trước sửa tint. PP-VIS-01 **PASS** ở 320 dp, font scale 1.0 và 1.5. Hai Snackbar **PASS** khi kiểm tra lại trên APK QA đã sửa. [Báo cáo và ảnh P8](U7_P8_ACCEPTANCE.md) |
| P9 · Điện thoại API 35 | **PASS 7/7** trên APK QA cuối P8. Khởi động/ba tab, lưu/GPS/ảnh, Maps, History/chỉnh sửa/đặt hiện tại, timer/kết thúc, dialog/Snackbar và quan sát giao diện. [Báo cáo và ảnh P9](U7_P9_ACCEPTANCE.md) |
| P8–P9 · API 24 runtime | **NOT_RUN** do thiếu môi trường cục bộ. Ngoại lệ đã được Owner duyệt. |

| APK debug | SHA-256 |
| --- | --- |
| Bản chuẩn P8 sau sửa Snackbar | `3adba63e0b5b026459f4258d552fc8959bbcbcbd6a2bd258a30ed46ad890a615` |
| Bản QA P8 sau sửa Snackbar, đã xác minh trên điện thoại P9 | `ecc816f2a3ecf313f538c5c8370ec2fe63d57b402c349c35e6cf1a6d5e66ccd9` |

## Ngoại lệ và bằng chứng

- Owner chấp nhận status bar nền đen với icon sáng trên điện thoại API 35. Nội dung và thao tác chính hiển thị đầy đủ trong lượt smoke.
- Các ca visual chưa thực hiện, gồm branded loading khi có tác vụ thật, trạng thái hiếm, TalkBack và một số tổ hợp rotation/reduced motion, giữ trạng thái trong [ma trận nghiệm thu](U7_VISUAL_ACCEPTANCE_MATRIX.md).
- Git lưu ảnh fixture QA, kết quả đo PP-VIS-01 và log lọc dùng cho báo cáo. APK, log gốc và bằng chứng chẩn đoán tạm được lưu cục bộ. Các đường dẫn cá nhân, số serial điện thoại và tọa độ thật được loại khỏi phần bằng chứng công khai. [Bằng chứng U7](../artifacts/u7/)

G6 là mốc tiếp theo trên [Roadmap](ROADMAP.md).
