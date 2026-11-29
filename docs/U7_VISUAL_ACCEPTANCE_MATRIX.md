# ParkPin U7 — Visual QA Matrix

Baseline G5 8b1a8f0ac8a86ed4c5851e89ca1ad5f17ead6a8f. **Trạng thái P0 của mọi ca U7 bên dưới là CHƯA CHẠY.** Các ảnh đã duyệt trong Design Master và ảnh G5 dùng làm chuẩn đối chiếu. Kết quả G5 giữ nguyên phạm vi trước U7. [Thiết kế và ánh xạ](U7_P0_PREFLIGHT.md) · [Kế hoạch P1–P10](U7_IMPLEMENTATION_PLAN.md)

## Cấu hình và cách đo

| Môi trường QA | Tiêu chí áp dụng |
| --- | --- |
| Emulator API 24, môi trường QA riêng | Portrait mặc định và viewport 320 dp. Kiểm tra cold start, insets 3-button, IME, DocsUI/Picker fallback và PP-VIS-01. |
| Điện thoại Android 15 / API 35 được Owner cho phép | Portrait, landscape, gesture và 3-button nếu có. Kiểm tra Splash hệ thống, hệ thống cấp quyền, Picker, GPS/Maps, rotation, Home sau restart. Dùng hồ sơ và ảnh QA riêng. |
| Màn hình nhỏ và cỡ chữ lớn | Bắt buộc theo cấu hình Owner chốt ở D5. Đề xuất mặc định, 1,3× và thử chịu tải 2,0×. Dùng tên tiếng Việt dài, ghi chú nhiều dòng, thời lượng trên 24 giờ, ảnh dọc và ngang. Trở về cấu hình thiết bị ban đầu sau QA. |
| Khả năng tiếp cận | Dấu hiệu text/icon cho trạng thái, vùng chạm tối thiểu 48×48 dp, riêng tab theo U4 tối thiểu 56 dp. Chữ nhỏ tối thiểu 4,5:1, chữ lớn theo ngưỡng 3:1 của hướng dẫn Android. Kiểm tra TalkBack, thứ tự focus, roles, nhãn tiếng Việt và animation off. [Hướng dẫn Android](https://developer.android.com/guide/topics/ui/accessibility/apps) |

Đặt ảnh Android cạnh đúng HTML và cùng trạng thái nội dung. Căn theo chiều rộng vùng app, tách system chrome khỏi vùng so sánh. So màu phẳng, hình học, viền/bóng, khoảng trắng, thứ tự, font và text wrapping. Đo vùng chạm bằng bounds của View hoặc hierarchy. Kiểm tra các hành vi bằng thao tác và snapshot hoặc assertion tương ứng. Ảnh trạng thái hệ thống dùng để xác minh chuyển giao, quyền và kết quả quay lại. Không dùng snapshot Android G5 để đánh PASS Visual U7.

## Các ca chính

| ID | Gói và bề mặt | Fixture / kiểm tra hình ảnh | Điều kiện nghiệp vụ và bằng chứng |
| --- | --- | --- | --- |
| V01 | P1 · Token và component chung | Nền trắng, màu nhận diện, outline và shadow navy, màu semantic đậm. Nút thường/press/focus/disabled và text đúng theo nền. | Chụp mẫu native từng variant. Đo màu, bounds và contrast. Thành phần phụ thuộc Material không đổi màu theo tint mặc định. |
| V02 | P2 · U0 Splash | Cold/warm API 24 và API 35. Logo khóa trong safe zone, nền xanh, chuyển vào nội dung trắng. Hot return không lặp splash. | Đo từ launch đến Home sẵn sàng. Không có splash hai lần, bước chờ giả hoặc khóa Home khi chỉ có truy vấn màn hình. |
| V03 | P2 · U0 Branded loading | Khi có tác vụ khởi tạo thật, đúng logo, tagline, artwork và chấm chờ. So normal/reduced motion. | Bằng chứng nguồn trạng thái chờ và thời điểm thoát. Nếu app mở trực tiếp, xác minh không có branded loading giả và ghi điều kiện áp dụng. |
| V04 | P3 · U4 tabs | Ba tab rộng bằng nhau, label/outline icon rõ, active xanh trên nền navy, tab còn lại chữ/icon trắng. | Mỗi tab hiển thị đúng Fragment. Từ History mở edit, Save thành công về Home. Back, chạm nhanh, xoay và khởi tạo lại giữ chọn đúng. Ảnh portrait/landscape và log trạng thái tab. |
| V05 | P3/P9 · Insets, bàn phím | Cả 3-button và gesture nếu OS hỗ trợ. Status bar trắng trên màn nội dung, nội dung và CTA không bị che hoặc dồn padding. | Mở bàn phím trong tên/ghi chú, cuộn đến Lưu, đóng IME bằng Back, lưu hoặc hủy theo đúng ngữ cảnh. Kiểm tra app quay về từ Picker và Maps. |
| V06 | P4 · U1 Home rỗng và lưu thủ công | Hero xanh, minh họa nguồn có nhãn, card vàng, CTA xanh, shortcut xanh dương/tím và mẹo cam. Ảnh rỗng không hiện sai. | Home Room rỗng mở Lưu xe. Lưu thủ công hiển thị đúng tên/tầng/khu/cột và đi tới edit đúng ID. |
| V07 | P4 · U1 Home có GPS/ảnh | Card nhận biết GPS, ảnh riêng đúng tỉ lệ, tiêu đề tên dài và thông báo đọc ảnh. | Tìm xe giữ phiên. Maps nhận đúng tọa độ của fixture. Kiểm tra file ảnh còn sau force-stop/restart và phản hồi khi chưa có vị trí, GPS hoặc Maps. |
| V08 | P4 · G5 Timer và phiên legacy | Timer vàng, badge và CTA xanh, số tabular không nhảy, trạng thái đang kết thúc/đã kết thúc/lỗi/unknown có nhãn. Kiểm tra 0, 25 giờ, legacy và đồng hồ lùi bằng fixture. | So thời lượng với startedAt. Tái tạo View/restart không tạo phiên mới. Controller dừng khi mất foreground, một ticker khi cần. Thao tác từ snapshot cũ không kết thúc phiên mới. |
| V09 | P5 · U2 form thêm/sửa | Header và nhóm GPS xanh, metadata vàng, ảnh cam, field trắng. Tên thiếu, tên khoảng trắng, lỗi chữ tiếng Việt, focus và tên dài. | Tên bắt buộc duy nhất. Lưu hợp lệ thêm hoặc cập nhật đúng ID. Lỗi ghi giữ draft. Edit giữ startedAt và phiên. |
| V10 | P5 · U2 GPS | Chưa lấy/đang lấy/có kết quả/từ chối/thất bại. Nội dung không tràn và nhãn ứng với trạng thái. | Chỉ xin quyền sau bấm. Khi bị từ chối hoặc đang chờ GPS, người dùng vẫn có thể nhập/lưu thủ công theo hợp đồng. Test GPS thật trên API 35, fixture tổng hợp trên Emulator. |
| V11 | P5 · U2 Photo | Placeholder, preview dọc/ngang, chuẩn bị, lỗi, đổi/bỏ ảnh và lý do khóa Lưu. | API 24 fallback và API 35 Picker. Hủy không đổi ảnh. Sau lưu và restart, hash/file tương ứng còn. Thay/xóa dọn ảnh riêng. |
| V12 | P6 · U3 History | Count tím, header active xanh/inactive vàng, card hai lớp, rỗng có artwork nguồn. Trường Tầng/Khu/Cột, ảnh, Chỉ đường và nhãn xuất hiện đúng trạng thái. | Thứ tự dữ liệu giữ theo DAO. Đặt hiện tại chỉ với inactive, Maps chỉ với tọa độ. Kiểm tra ảnh theo viewport, tên dài, loading ảnh và tập hàng đủ dài để cuộn. |
| V13 | P6/P9 · PP-VIS-01 | 320 dp có tên dài, font scale tăng và nút Đặt hiện tại full-width. Sửa/Xóa hàng riêng. Chữ, viền, shadow và vùng chạm đều nguyên. | Chạm giữa và gần mép dưới của nút khi inactive, xác nhận đúng row và không kích hoạt nút lân cận. Đo bounds thực ≥48×48 dp. Bằng chứng cũ 77×48 dp chỉ áp dụng baseline. [Ảnh baseline](../artifacts/g5-p5/api24/screenshots/PP-VIS-01-after.png) · [Đo baseline](../artifacts/g5-p5/api24/checks.json) |
| V14 | P6 · G5 Phiên gần nhất | Card phiên History có count, bắt đầu/kết thúc, thời lượng, lý do và trạng thái active/legacy/no history. | Tái kích hoạt tạo phiên mới và giữ phiên cũ. Hiển thị đúng USER_ENDED/SWITCHED, không dùng màu thay label. So Room trước/sau. |
| V15 | P7 · U5 trạng thái inline | Kiểm tra 26 mẫu bên dưới với đúng component, màu, chữ và icon. Empty có hành động phù hợp và không xuất hiện thay lỗi. | Tín hiệu từ callback/thao tác thật hoặc test seam giới hạn trong QA. Tránh chụp nhầm trạng thái trước khi tác vụ bắt đầu. Chống lưu lặp và giữ đường thao tác khi GPS đang chạy. |
| V16 | P8 · U6 xác nhận xóa | Header đỏ, body trắng, card tên vị trí vàng. Hủy/Xóa rõ, nội dung dài cuộn được, focus không lọt ra nền. | Negative/Back giữ đúng snapshot. Positive xóa đúng row, các phiên thuộc row và ảnh liên quan. Hai vị trí QA dùng tên phân biệt. |
| V17 | P8 · G5 kết thúc và chuyển | Header kết thúc xanh, header chuyển phiên vàng, CTA xác nhận xanh cho cả hai. Tên vị trí đọc đủ. Lỗi/thành công không đè CTA hoặc thanh tab. | Hủy giữ snapshot. Kết thúc giữ GPS/ảnh và ghi USER_ENDED. Chuyển từ Save hoặc History ghi SWITCHED và chỉ một phiên mở. Kiểm tra chạm lặp, hủy bằng Back và xoay khi callback đang chờ. |
| V18 | P8 · U6 phản hồi | Ánh xạ 14 mẫu bên dưới. Feedback ngắn, dễ thấy song song với khả năng thao tác. Toast/Picker/quyền do Android vẽ. | Không show thành công khi write chưa xong. Lỗi rõ, đúng ngữ cảnh, có thể thử lại nơi đã duyệt. Kiểm tra API 24 không có crash Toast. |
| V19 | P9 · Font, màu và focus | 320 dp, font lớn, tiếng Việt, các nút full labels, TalkBack đọc vai trò và selected state. Kiểm tra modal, bottom nav và reduced motion. | Hành động quan trọng tiếp cận được bằng cuộn/touch/TalkBack. Focus quay lại đúng ngữ cảnh sau đóng dialog. Timer và loading không đọc lặp vô ích. |
| V20 | P10 · Nghiệm thu bản cuối | Bộ ảnh chính của Splash/Home/Save/History/nav, modal/feedback, trạng thái rỗng/lỗi và màn hẹp trên đúng APK. | Chạy lát cắt G1–G5 bị ảnh hưởng, log crash theo package, kiểm tra SHA-256 APK/source, báo kết quả đến mức từng môi trường. [Baseline nghiệp vụ](G5_ACCEPTANCE.md) |

## U5 · 26 mẫu inline gộp theo nhóm

| Nhóm | Mẫu đã khóa và điểm kiểm Android |
| --- | --- |
| Loading · 7 | U1 đọc vị trí. U2 GPS, chuẩn bị ảnh, tải bản ghi edit, ghi Room. U3 tải danh sách và decode ảnh. Xanh dương là tín hiệu chung, panel tải History theo mẫu tím U3. |
| Empty · 4 | U1 chưa có vị trí hiện tại. U2 chưa lấy GPS và chưa chọn ảnh. U3 không có bản ghi trong lịch sử. Phân biệt Home không có phiên mở với History rỗng. |
| Error · 8 | U1 lỗi đọc. U2 thiếu tên, từ chối quyền GPS, lỗi GPS, lỗi ảnh, lưu thất bại. U3 lỗi đọc History, lỗi tải một ảnh. Nội dung còn hợp lệ vẫn sử dụng được theo từng luồng. |
| Success · 4 | U2 đã lấy GPS, đã chọn ảnh, lưu thành công. U3 vị trí đang đỗ. Giữ chuyển về Home sau lưu và xử lý phản hồi transient theo P8. |
| Disabled · 3 | U2 đang chuẩn bị ảnh, đang tải bản ghi, đang ghi Room chống lưu lặp. Xám thép và nhãn/tín hiệu rõ, enable lại theo kết quả thật. |

## U6 · 14 mẫu phản hồi

| Phạm vi | Mẫu và điều kiện |
| --- | --- |
| Modal · 1 | Xác nhận xóa đúng vị trí. Xóa phiên/ảnh theo cảnh báo G5, Hủy để nguyên. |
| Thành công · 2 | Đã lưu vị trí, đã cập nhật. Chỉ hiện sau callback thành công. |
| Warning · 3 | Chưa có vị trí, chưa có GPS, không có ứng dụng bản đồ phù hợp. |
| Lỗi/quyền · 5 | Không mở được Picker, không mở được bản đồ từ History, vị trí đã bị xóa, lỗi dữ liệu, GPS bị từ chối. Inline U5 xử lý trạng thái tại chỗ, P8 chỉ sở hữu phản hồi transient đã khóa. |
| Hệ thống · 1 | Toast hệ thống, kiểm tra tương thích API 24 và hành vi sau khi View đổi. |
| Đề xuất chờ Owner · 2 | Snackbar đã đặt hiện tại, Snackbar đã xóa. Chỉ nghiệm thu khi Owner chọn bật. |

Dialog kết thúc, chuyển phiên và phản hồi vòng đời thuộc delta G5-P1, kiểm tra bổ sung ở V17. Lỗi mô phỏng trong HTML có thể tái hiện bằng fixture QA, không đưa cờ ép lỗi vào bản giao.

## Biểu mẫu bằng chứng và tiêu chí ra

- Mỗi ca lưu ID, commit, APK hash, thiết bị/API, viewport dp, density, font scale, locale, trạng thái và bước tái hiện. Giữ cặp nguồn/ảnh Android và số đo liên quan. Khi có thao tác dữ liệu, ghi Room trước/sau đã lọc và crash log theo package.
- PASS khi quan sát được hình ảnh và hành vi phù hợp. FAIL khi lệch điều kiện. SKIP ghi điều kiện không áp dụng. BLOCKED nêu thiết bị, quyền, fixture hoặc quyết định Owner còn thiếu. Ghi riêng trường hợp chưa chạy.
- Chỉ giữ ảnh và bảng kết quả cần cho đối chiếu, các log đã lọc và APK ứng viên duy nhất. Dùng lại SDK/AVD phù hợp khi có sẵn. Không lưu ảnh cá nhân, tọa độ thật, bản dump thô, cache hoặc bản sao AVD vào repo.
- P9/P10 phải mở các ảnh trước khi ký nhận. Mọi sai lệch về cắt chữ, viền, vùng chạm, trạng thái sai, hoặc thay đổi dữ liệu ngoài thao tác xác nhận đều là lỗi cần xử lý ở gói sở hữu và kiểm tra lại.

## P8–P9 · Ca chuyển tiếp từ U7-P4 Save Parking

Các ca dưới đây ở trạng thái **NOT_RUN** tại P4. Giữ mã V để truy ngược tiêu chí P0. Theo phạm vi thực thi Owner đã duyệt, Save thuộc P4 và History thuộc P5. Dùng Emulator API 24 và API 37 cùng điện thoại QA API 35 khi khả dụng.

| Ca | Gói · Mã V | Cần quan sát trên Android |
| --- | --- | --- |
| SAVE-01 | P8 · V09/V15 | Mở form trống, kiểm tra nhóm xanh dương/vàng/cam và CTA xanh. Nhấn lưu với tên rỗng hoặc chỉ có khoảng trắng, xác nhận lỗi tiếng Việt, focus vào tên và Room giữ nguyên. Lưu thủ công không có GPS/ảnh cả khi offline. |
| SAVE-02 | P8 · V10 | Kiểm tra GPS chưa lấy, đang lấy, thành công, từ chối và lỗi. Chỉ xuất hiện quyền sau thao tác bấm. Xác minh quyền gần đúng khi hệ điều hành hỗ trợ. So tọa độ fixture trên Emulator và kiểm GPS thật trên API 35. Thử nhập và lưu thủ công khi GPS đang chờ hoặc bị từ chối, thử lấy lại sau lỗi. |
| SAVE-03 | P8 · V11/V15/V18 | Kiểm tra vùng ảnh trống, hủy Picker, chọn ảnh QA dọc/ngang, trạng thái chuẩn bị, lỗi đọc ảnh, đổi/bỏ ảnh trước khi lưu. Xác minh CTA được mở lại sau lỗi, draft giữ khi Picker bị hủy, API 24 mở Activity Result fallback, API 37 và thiết bị hỗ trợ mở Picker hệ thống. Sau ghi/restart, đối chiếu file riêng được giữ hoặc dọn theo thao tác. |
| SAVE-04 | P8 · V09/V14 | Mở sửa từ History, quan sát đang đọc bản ghi và khi dữ liệu đã điền. Kiểm tra bản ghi mất hoặc lỗi đọc. Đổi metadata, GPS hoặc ảnh và lưu, đối chiếu đúng ID, thời gian bắt đầu và số phiên. |
| SAVE-05 | P8 · V09/V15/V18 | Làm chậm thao tác ghi trong fixture QA, nhấn Lưu liên tục, xác minh CTA khóa trong lúc chờ. Tái hiện lỗi lưu và thử lại với draft còn nguyên. Chỉ xác nhận thành công sau callback ghi, hiển thị một phản hồi, trở về Home và chỉ có một bản ghi/phiên mới. |
| SAVE-06 | P8 · V17 | Khi có phiên mở, lưu vị trí mới, hủy bằng nút Hủy và Back, đối chiếu Room giữ nguyên. Xác nhận sau đó và kiểm phiên trước kết thúc với `SWITCHED`, chỉ một phiên mới mở và không có bản ghi trùng khi nhấn liên tiếp. |
| SAVE-07 | P9 · V05/V19 | Chiều rộng 320 dp ở font scale 1.0 và 1.5. Kiểm tra dấu tiếng Việt, nhãn dài, Tầng/Khu vực, cặp Đổi/Bỏ ảnh, CTA và trạng thái lỗi. Cuộn tới CTA, đo vùng chạm tối thiểu 48 dp, kiểm chữ, outline, shadow và focus. Dùng TalkBack để xác minh liên kết nhãn với trường, trạng thái đã thông báo đúng ngữ cảnh. |
| SAVE-08 | P9 · V05/V11/V17/V19 | Với IME mở ở Tên và Ghi chú, cuộn tới Lưu rồi đóng IME bằng Back. Kiểm giao diện với điều hướng cử chỉ và ba nút khi có. Xoay dọc/ngang lúc có nội dung nhập, GPS, ảnh nháp, đang xử lý ảnh, đang ghi hoặc chờ xác nhận. So draft, hành vi callback và dữ liệu Room sau mỗi thao tác. |

## P8–P9 · Ca chuyển tiếp từ U7-P5 History

Các ca dưới đây ở trạng thái **NOT_RUN** tại P5. Giữ mã V để truy ngược tiêu chí P0. Sử dụng Emulator API 24 và API 37 cùng thiết bị QA API 35 khi khả dụng.

| Ca | Gói · Mã V | Cần quan sát trên Android |
| --- | --- | --- |
| HIST-01 | P8 · V12/V15 | Tái hiện lần lượt callback trả dữ liệu, trả danh sách rỗng và lỗi đọc. Kiểm panel tải trong lúc chờ thật, panel lỗi riêng và minh họa U3 chỉ khi rỗng. CTA lịch sử rỗng mở Lưu xe. Dữ liệu nhiều hàng khớp thứ tự và count Room. |
| HIST-02 | P8 · V12 | Kiểm card đang đỗ/đã lưu, nhãn kết hợp màu, ba ô tầng/khu/cột, ghi chú và thời điểm lưu. Chỉ vị trí có tọa độ hiện Chỉ đường. So Maps Intent với tọa độ fixture, kể cả đường lỗi không có ứng dụng nhận Intent. |
| HIST-03 | P8 · V14 | Kiểm vị trí có một hoặc nhiều phiên, phiên mở, phiên đã kết thúc, bản ghi chưa có phiên, phiên legacy thiếu giờ bắt đầu. Đối chiếu count, phiên gần nhất, thời điểm, thời lượng và lý do `SWITCHED`/`USER_ENDED` với Room. Kiểm cả 0 giây, phiên trên 24 giờ và thời lượng không xác định. |
| HIST-04 | P8 · V11/V12/V15 | Cuộn danh sách nhiều ảnh QA dọc/ngang, kiểm khung ảnh nếu có đường dẫn, loading và lỗi decode. Theo dõi yêu cầu decode khi vào/ra viewport, thumbnail được giải phóng khi cuộn ra hoặc đổi tab, callback cũ không hiện ảnh ở View đã hủy. |
| HIST-05 | P8 · V14/V17/V18 | Chỉ vị trí đã lưu có Đặt hiện tại. Với phiên mở, thử Hủy, Back, xác nhận và chạm lặp. So số phiên và `SWITCHED`, kiểm phiên trước còn trong Room và vị trí được chọn tạo phiên mới đúng một lần. |
| HIST-06 | P8 · V09/V12/V16 | Mở Sửa từ đúng hàng và cập nhật qua Save. Kiểm Hủy/Xác nhận xóa khi vị trí có nhiều phiên và ảnh QA. Xác nhận cascade và dọn file thuộc đúng vị trí, các vị trí và file khác vẫn còn. |
| HIST-07 | P9 · V13/V19 | PP-VIS-01 tại 320 dp, font scale 1.0 và 1.5 với tên và ghi chú dài, giá trị metadata dài. Kiểm Đặt hiện tại trải hết chiều ngang, chữ được phép xuống dòng, outline/shadow nguyên vẹn, vùng chạm ≥48×48 dp và Sửa/Xóa nằm hàng riêng. Chạm giữa và sát mép dưới đúng nút. |
| HIST-08 | P9 · V04/V12/V19 | Kiểm TalkBack đọc nhãn, giá trị, nút và trạng thái. Cuộn dài, xoay dọc/ngang và đổi tab liên tục. Đo đọc ảnh theo viewport bằng instrumentation hoặc log QA. |

## P8–P9 · Bổ sung tiêu chí U7-P6 Bottom Navigation

**NOT_RUN tại P6.** Dùng lại các mã ca bên dưới với Emulator API 24 và API 37 cùng thiết bị QA API 35 khi khả dụng.

| Ca hiện hữu | Tiêu chí bổ sung |
| --- | --- |
| V04 · Navigation | Chụp cả ba lựa chọn đang active. Đo ba tab chênh tối đa 1 px do làm tròn và vùng chạm tối thiểu 56 dp theo chiều dọc ở 320 dp. Chạy `NavigationRapidSwitchTest` và đối chiếu một tab checked sau các yêu cầu liên tiếp. Bổ sung đường mở Edit từ Home và kiểm chọn lại Lưu xe khi đang sửa, bên cạnh đường từ History và trở về Home sau lưu đã có. |
| V05 / SAVE-08 · System bars và IME | Dùng cùng phiên đo cho gesture và 3-button. Xác nhận status bar trắng với icon tối và vùng navigation navy với icon sáng khi IME đóng. Ở landscape kiểm cả trường hợp navigation nằm cạnh. Khi IME mở, đo đáy app bar sát vùng IME và xác nhận phần inset hệ thống chỉ được trả một lần khi đóng bàn phím. |
| V19 · Nhãn và reduced motion | Ở 320 dp với font scale 1.0 và 1.5, kiểm đủ dấu tiếng Việt và vòng focus vàng cho tab active/inactive. Lặp lại thao tác đổi tab với Remove animations hoặc animator duration scale 0. Xác minh màu/checked cập nhật tức thì và thứ tự focus giữ đúng. |

## Lịch thực thi hợp nhất P8–P9 sau U7-P7

Dùng bảng này làm hàng chờ chính. Các mã V, SAVE và HIST bên trên là tiêu chí và nguồn truy vết. Một ảnh hoặc thao tác được liên kết cho mọi tiêu chí đã quan sát trong cùng lượt. Chỉ lặp ca có khác biệt thực sự theo API, chế độ hệ thống hoặc cấu hình hiển thị. Hai Snackbar A06 đã được duyệt và thuộc V18. Cấu hình Owner duyệt là **320 dp, font scale 1.0 và 1.5**, cùng TalkBack, keyboard, rotation và reduced motion.

| Loại / gói | Môi trường bắt buộc | Mã nguồn và lát cắt chạy một lần |
| --- | --- | --- |
| Visual · P8 · Component, Splash, Home | API 37 là lượt hình ảnh chính. API 24 và 35 thêm cold/warm cho đường Splash khác API. | **V01–V03, V06–V08**. Dùng ảnh Home rỗng, đang đỗ, legacy, sau kết thúc và các clip chuyển Splash. Kiểm branded loading nếu có tác vụ thật. Dùng chung ảnh states cho V15. |
| Visual · P8 · Save và History | API 37 cho trạng thái chính, API 35 cho màn quyền GPS và Picker thật, API 24 cho Picker fallback. | **V09–V12, V14, V15**. `SAVE-01–05` và `HIST-01–04` cung cấp fixture và tiêu chí. Chụp 26 mẫu U5 ở slot liên quan, chia sẻ ảnh list/form với các dòng trên. Trạng thái hiếm cần fixture QA có điều kiện thật. |
| Visual · P8 · Dialog và feedback | API 37 cho đủ ba biến thể dialog và hai Snackbar. API 35 xác nhận trên điện thoại. API 24 bổ sung Toast và dialog với font lớn. | **V16–V18**, `SAVE-06`, `HIST-05–06`. Dùng chung luồng Hủy/Xác nhận cho các dialog xanh khi kết thúc, vàng khi chuyển và đỏ khi xóa. Kiểm card tên vị trí, cảnh báo cascade, lỗi/thử lại, hai Snackbar sau callback và nội dung Toast hệ thống. |
| Visual · P9 · Điều hướng, 320 dp và accessibility | API 24 chạy 320 dp ở 1.0/1.5 và 3-button. API 37 lặp lát cắt gesture, font 1.5, TalkBack/reduced motion. API 35 kiểm IME, system bars và rotation với cấu hình thực của máy. | **V04, V05, V13, V19**, `SAVE-07–08`, `HIST-07–08`. PP-VIS-01 bắt buộc. Dùng chung một lượt màn hẹp cho tên/note dài, tab, nút Đặt hiện tại, dialog và Snackbar. Đo cả vùng chạm, shadow, focus, scroll và CTA. |
| Instrumentation runtime · P8 | API 24 chạy ca tương thích Toast, Picker và khởi động. API 37 chạy lát cắt logic/callback và UI. API 35 chạy test Navigation hoặc bổ sung hạng mục có khác biệt phần cứng khi có APK QA riêng. | **V02, V04, V08, V11, V14, V17–V18**. `Api24CompatibilityTest`, `NavigationRapidSwitchTest`, `ParkingTickerLifecycleTest`, ca liên quan trong `ParkingLifecycleRepositoryTest` và `ParkingPhotoTest`. Ghi test thật, số PASS/FAIL/SKIP và APK SHA. |
| Smoke nghiệp vụ · P8–P9 | API 37 dùng fixture riêng kiểm callback và Room. API 35 dùng cùng luồng chọn lọc với dữ liệu QA, GPS/Maps, ảnh và restart. API 24 chỉ lặp thao tác cần đánh giá tương thích. | **V04–V18** theo các bước tác động. Form offline → lưu/mở lại → edit → hủy/chuyển/kết thúc → đặt hiện tại → hủy/xóa. So phiên trước/sau, một phiên mở, callback lỗi, Toast/Snackbar không lặp và ảnh riêng theo đúng bản ghi. |
| Cổng tích hợp · P10 | Cùng SHA ứng viên cuối. | **V20** tổng hợp và liên kết bằng chứng theo môi trường, chạy lại ca tác động nếu source đổi. |

Ngày 30/11/2026 ADB thấy điện thoại QA API 35. SDK cục bộ không liệt kê AVD. Khi chạy P8, tìm lại AVD QA hiện có hoặc dùng máy QA đã cấu hình API 24/37, và dùng application ID riêng cho điện thoại. Giữ riêng kết quả **Visual**, **instrumentation runtime** và **smoke nghiệp vụ** theo từng môi trường. [Báo cáo P7](U7_P7_ACCEPTANCE.md)

## Kết quả U7-P8 và phần chờ bàn giao

**P8 BLOCKED**. Đã tìm lại và dùng `Medium_Phone` trên `emulator-5562`, Android 17 API 37. API 24 thiếu AVD và system image. API 35 giữ ở P9.

| Loại | Kết quả API 37 | Còn lại |
| --- | --- | --- |
| Visual · V02, V06, V08–V09, V12–V13, V16–V18 | Splash thật, Home rỗng/đang đỗ, form, validation, History, 3 dialog và 2 Snackbar có ảnh. **V13 PP-VIS-01 PASS** ở 320 dp tại font 1.0 và 1.5. **Hai Snackbar PASS sau sửa tint**. | Đối chiếu typography và thứ tự card tên dialog xóa. Cần chạy GPS/Picker, các trạng thái loading/lỗi hiếm, legacy UI, TalkBack, rotation, reduced motion và sysnav 3-button. |
| Instrumentation runtime · V04, V08, V11, V14, V17 | **16/16 PASS** trên APK QA trước sửa tint. | Toast, Picker fallback và instrumentation API 24 BLOCKED. |
| Smoke nghiệp vụ · V04, V06, V09, V14, V16–V18 | Lưu QA, hủy/xác nhận chuyển, đặt hiện tại, kết thúc và xóa đã chạy. Edit mở đúng dòng và cập nhật, còn khác một ký tự so với chuỗi nhập ADB dự kiến. | Đo chính xác chuỗi Edit, GPS/Maps và Picker khi chạy lượt còn thiếu. |

[Báo cáo và ảnh U7-P8](U7_P8_ACCEPTANCE.md)

**Owner Visual Review · 30/11/2026.** Chốt **P8 PASS có ngoại lệ**. API 24 runtime giữ **NOT_RUN** vì thiếu môi trường. Dòng BLOCKED phía trên ghi trạng thái lúc thực thi. P9 giới hạn trong smoke trên điện thoại API 35 với APK P8 sau sửa Snackbar. Các ca chưa thực hiện giữ trạng thái riêng.

**P9 smoke PASS · API 35 · 7/7.** Đã chạy trên APK QA cuối P8 đã sửa Snackbar. Owner đã duyệt kết quả và khác biệt status bar API 35 tại cổng P10. [Tổng hợp U7](U7_ACCEPTANCE.md) [Báo cáo U7-P9](U7_P9_ACCEPTANCE.md)
