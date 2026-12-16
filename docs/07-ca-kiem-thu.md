# Thiết kế ca kiểm thử — QLTT

> Bộ ca kiểm thử cam kết ở Proposal mục 11.6. Ca kiểm thử **thiết kế từ đặc tả**, không suy ra từ mã nguồn:
> Báo cáo phân tích hệ thống (đặc tả 13 UC: luồng chính, nhánh, quy tắc), Quy định QĐ 207, thiết kế API
> (`docs/02-api.md`, sinh từ file Excel thiết kế) và bảng mã lỗi của báo cáo phân tích. Kết quả mong đợi lấy từ câu
> chữ của đặc tả; mã nguồn chỉ xuất hiện ở cột *Tự động hóa bởi* để truy vết ca nào đã được chạy tự động.
> Cập nhật 16/12/2026.

## 1. Phương pháp

### 1.1 Ca kiểm thử sinh từ đâu

| Tài liệu đặc tả | Sinh ra ca kiểm thử | Mã ca |
|---|---|---|
| Đặc tả UC (báo cáo phân tích mục 2.1–2.13) | Mỗi UC: **1 ca luồng chính** (kiểm hậu điều kiện) + **1 ca cho mỗi nhánh** (3a, 7b…) | `NV-<UC>-<nn>` |
| Quy tắc chung CBR, điều khoản Quy định có con số | Ca **giá trị biên** (hạn mức, 8 tuần, 6 tuần, thưởng 0,5, khoảng rubric) | `NV-…`, `TC-…` |
| Quy định Điều 10, 13–15 (cách tính điểm, công nhận) | Ca tính điểm với **ví dụ tính tay** và **bảng quyết định** 4 điều kiện công nhận | `TC-SC-nn` |
| Thiết kế API: cột *Quyền* của 102 endpoint + quy tắc phân quyền hai lớp | **Ma trận phân quyền**: đúng vai trò / sai vai trò / dữ liệu người khác | `PQ-<#>` |

### 1.2 Kỹ thuật thiết kế

| Kỹ thuật | Áp dụng | Ca tiêu biểu |
|---|---|---|
| Kiểm thử theo use case (luồng chính, nhánh) | 13 UC | mục 3 |
| Phân tích giá trị biên | Khoảng rubric 4,0 / 5,5 / 7,0 / 8,5; đợt 7–8–9 tuần; thưởng 0,5; hạn mức cán bộ | TC-SC-11, TC-DT-01…03, NV-04-05 |
| Phân vùng tương đương | Chương trình Chuẩn với CLC/STEM; người chấm có mặt / vắng mặt | TC-SC-09, TC-SC-04 |
| Bảng quyết định | 4 điều kiện công nhận (Đ15 k3) — mục 1.3 | TC-SC-01, 09, 10 |
| Ví dụ tính tay + ca đối chứng | Ca cho thấy làm sai (không chuẩn hóa CLO7, làm tròn sớm, trung bình cả tổ) ra số khác | TC-SC-02, 03, 12 |
| Kiểm thử hồi quy | Lỗi đã sửa có ca chặn tái phát | TC-KQ-01…04 |

### 1.3 Bảng quyết định — công nhận hoàn thành (Đ15 k3)

| Điều kiện | R1 | R2 | R3 | R4 |
|---|---|---|---|---|
| (a) Có đủ kết quả hai chặng | Đ | Đ | Đ | S |
| (b) CLO1, CLO2 đạt ngưỡng (Mức 1 Chuẩn, Mức 2 CLC/STEM) | Đ | S | S | – |
| (c) Điểm học phần từ Mức 1 | Đ | Đ | Đ | – |
| (d) Đủ minh chứng bắt buộc | Đ | Đ | S | – |
| **Kết luận** | Đạt | Không đạt, lý do (b) | Không đạt, đủ 2 lý do (b)(d) | Dừng tính, báo thiếu phiếu |
| Ca kiểm thử | TC-SC-01 | TC-SC-09 | TC-SC-10 | TC-SC-05, 06 |

Chưa có ca riêng cho nhánh chỉ sai (c); cần bổ sung khi rà lần sau (ví dụ CLO1 = CLO2 = 4,0, CLO khác 3,0 ⇒ HP 3,5).

## 2. Kết quả mong đợi và tiêu chí Pass

**Mẫu một ca:** Mã · Yêu cầu nguồn · Tiền điều kiện · Bước / dữ liệu vào · Kết quả mong đợi · Tự động hóa bởi · Kết quả thực tế.

| Tầng | Ca được tính là **Pass** khi |
|---|---|
| Tính điểm, quy tắc (tự động bằng JUnit) | Mọi giá trị khớp **chính xác** số tính tay (so `BigDecimal` theo giá trị: 7,7 = 7,70); ca lỗi ném đúng mã lỗi của đặc tả |
| Nghiệp vụ qua API | Đúng mã lỗi đặc tả nêu (và HTTP tương ứng ở bảng dưới) · thông báo có trích điều khoản nếu đặc tả yêu cầu · **hậu điều kiện / trạng thái** đúng như đặc tả (ví dụ "hồ sơ về Bản nháp", "không phân công một phần") |
| Phân quyền | Đúng HTTP (403 / 401) và `code`; với 403 **không có dữ liệu** của đối tượng trong phản hồi |

Mã lỗi → HTTP (bảng mã lỗi của báo cáo phân tích, mục 1.4.3):

| HTTP | Mã lỗi |
|---|---|
| 400 | `VALIDATION_ERROR`, `BUSINESS_RULE_VIOLATION` |
| 401 / 403 / 404 | `UNAUTHORIZED` / `ACCESS_DENIED` / `RESOURCE_NOT_FOUND` |
| 409 | `DUPLICATE_RESOURCE`, `RESOURCE_IN_USE`, `RESOURCE_LOCKED`, `QUOTA_EXCEEDED`, `THIEU_PHIEU_DVHD`, `THIEU_PHIEU_GVHD`, `CLO_CHUA_DUOC_DANH_GIA` |
| 413 / 415 / 500 | `FILE_TOO_LARGE` / `UNSUPPORTED_FILE_TYPE` / `INTERNAL_ERROR` |

**Môi trường:** CSDL sạch nạp seed V4 (`docker compose down -v` rồi `up -d`), tài khoản seed mật khẩu `Qltt@2026`.
**Ký hiệu kết quả:** ✅ Pass · ❌ Fail · ⬜ chưa chạy.

## 3. Ca kiểm thử nghiệp vụ theo đặc tả UC

Tiền điều kiện chung: đã đăng nhập đúng vai trò của bước. Cột *Tự động hóa bởi*: ⬜ = chưa tự động, chạy bằng
Postman / giao diện.

### 3.1 UC01 — Quản lý tài khoản (A)

| Mã | Yêu cầu nguồn | Tiền điều kiện | Bước / dữ liệu vào | Kết quả mong đợi | Tự động hóa bởi | KQ |
|---|---|---|---|---|---|---|
| NV-01-01 | UC01 luồng chính, hậu điều kiện | — | Giáo vụ tạo tài khoản sinh viên kèm mã SV mới | Tài khoản và hồ sơ SV cùng được lưu; người dùng đăng nhập được bằng mật khẩu ban đầu | ⬜ | ⬜ |
| NV-01-02 | UC01 nhánh 3a | Đã có tên đăng nhập `sv.an` | Tạo tài khoản trùng `sv.an` | `DUPLICATE_RESOURCE`; không bản ghi nào được tạo | ⬜ | ⬜ |
| NV-01-03 | UC01 nhánh 6a · CBR-05 | Đơn vị đã duyệt | Tạo cán bộ ĐVHD 2 năm kinh nghiệm (biên: 3 năm thì được) | `BUSINESS_RULE_VIOLATION` trích Điều 7 khoản 1 điểm c | ⬜ | ⬜ |
| NV-01-04 | UC01 nhánh 6b · CBR-04 | — | Hạn mức giảng viên 4 và 11 (biên: 5, 10 hợp lệ) | `VALIDATION_ERROR` | ⬜ | ⬜ |
| NV-01-05 | UC01 nhánh 7a | — | Tạo SV có mã SV trùng (ghi hồ sơ mở rộng thất bại) | Hoàn tác cả giao dịch: không còn tài khoản thiếu hồ sơ | ⬜ | ⬜ |
| NV-01-06 | Quy ước bảo mật (đặc tả #1) | — | Sai mật khẩu 5 lần liên tiếp, lần 6 nhập đúng | Lần 5 báo khóa 15 phút; lần 6 vẫn bị từ chối `UNAUTHORIZED` | ⬜ | ⬜ |

### 3.2 UC04 — Đăng ký thực tập và phê duyệt (B)

| Mã | Yêu cầu nguồn | Tiền điều kiện | Bước / dữ liệu vào | Kết quả mong đợi | Tự động hóa bởi | KQ |
|---|---|---|---|---|---|---|
| NV-04-01 | UC04 luồng chính, hậu điều kiện | Đợt đang nhận đăng ký; ĐVHD đã duyệt | SV gửi đăng ký → cán bộ xác nhận → GV được phân công phê duyệt | Hồ sơ lần lượt *Chờ ĐVHD* → *Chờ GVHD* → *Đang thực tập*; khung kế hoạch và bảng tiến độ đủ số tuần được tạo | ⬜ | ⬜ |
| NV-04-02 | UC04 nhánh 6a | — | SV bấm Lưu nháp | Hồ sơ *Bản nháp*, không sinh thông báo | ⬜ | ⬜ |
| NV-04-03 | UC04 nhánh 7a · CBR-01 | SV đã có hồ sơ trong đợt | Tạo hồ sơ thứ hai | Bị chặn (mỗi SV một hồ sơ, Điều 5) | ⬜ | ⬜ |
| NV-04-04 | UC04 nhánh 7b · CBR-03 (biên) | Cán bộ còn đúng 1 chỗ | SV gửi đăng ký chọn cán bộ đó | Gửi được; cán bộ xác nhận xong thì hết chỗ | ⬜ | ⬜ |
| NV-04-05 | UC04 nhánh 7b · CBR-03 | Cán bộ đã nhận đủ hạn mức | SV khác gửi đăng ký chọn cán bộ đó | `QUOTA_EXCEEDED` trích Điều 7 khoản 2 điểm c, gợi ý chọn cán bộ khác; hồ sơ giữ *Bản nháp* | ⬜ | ⬜ |
| NV-04-06 | UC04 nhánh 7c (biên 6 tuần) | — | Thực tập quốc tế khai 5 tuần | `BUSINESS_RULE_VIOLATION` trích Điều 4 khoản 6 | ⬜ | ⬜ |
| NV-04-07 | UC04 nhánh 8a | Hồ sơ *Chờ ĐVHD* | Cán bộ từ chối kèm lý do | Lưu lý do, hồ sơ về *Bản nháp*, SV nhận thông báo | ⬜ | ⬜ |
| NV-04-08 | UC04 nhánh 10a · CBR-03 | Hồ sơ *Chờ GVHD* | GVHD từ chối kèm lý do | Hồ sơ về *Bản nháp*; **bộ đếm của cán bộ giảm 1** (cán bộ nhận thêm được 1 SV) | ⬜ | ⬜ |

### 3.3 UC05 — Phân công GVHD (B)

| Mã | Yêu cầu nguồn | Tiền điều kiện | Bước / dữ liệu vào | Kết quả mong đợi | Tự động hóa bởi | KQ |
|---|---|---|---|---|---|---|
| NV-05-01 | UC05 luồng chính | GV còn ≥ 2 chỗ | Phân công 2 SV cho GV | Mỗi SV có đúng một GVHD; SV và GV nhận thông báo | ⬜ | ⬜ |
| NV-05-02 | UC05 nhánh 4a · CBR-04 | GV đã nhận 4/5 | Phân công cùng lúc 2 SV | `QUOTA_EXCEEDED` kèm số SV còn nhận được (1); **không SV nào được phân công** | ⬜ | ⬜ |

### 3.4 UC08 — Chấm chặng 1, đồng chấm (A)

| Mã | Yêu cầu nguồn | Tiền điều kiện | Bước / dữ liệu vào | Kết quả mong đợi | Tự động hóa bởi | KQ |
|---|---|---|---|---|---|---|
| NV-08-01 | UC08 luồng chính, hậu điều kiện | Chặng 1 đang mở | GVHD và cán bộ mỗi bên nộp phiếu 6 câu | Hai phiếu *Đã nộp*, bị khóa; điểm chặng 1 từng CLO được tính | ⬜ | ⬜ |
| NV-08-02 | UC08 nhánh 3a | — | GV không hướng dẫn SV mở phiếu SV đó; hoặc chấm khi chặng chưa mở | `ACCESS_DENIED`, hiện mốc thời gian của chặng | ⬜ | ⬜ |
| NV-08-03 | UC08 nhánh 8a · CBR-10 (biên) | — | Chọn Mức 3 [7,0; 8,5) nhưng nhập 8,5 | `VALIDATION_ERROR` kèm khoảng hợp lệ | ⬜ | ⬜ |
| NV-08-04 | UC08 nhánh 9a · BR-08.7 | Mới cán bộ nộp | GVHD xem phiếu của cán bộ | **Không xem được** điểm bên kia (`ACCESS_DENIED`); điểm chặng chưa tính | ⬜ | ⬜ |
| NV-08-05 | UC08 nhánh 10a · Đ20 k3 | — | Hai bên lệch > 2,0 ở một CLO | Có cờ cảnh báo lệch cho giáo vụ, **không chặn** | TC-SC-13 | ✅ |
| NV-08-06 | CBR-12 | Phiếu *Đã nộp* | Người chấm sửa phiếu; giáo vụ mở lại có lý do | Sửa bị chặn `RESOURCE_LOCKED`; mở lại thì phiếu sửa được, nhật ký lưu điểm cũ | ⬜ | ⬜ |

### 3.5 UC09 — Tổ đánh giá, chấm chặng 2 (A)

| Mã | Yêu cầu nguồn | Tiền điều kiện | Bước / dữ liệu vào | Kết quả mong đợi | Tự động hóa bởi | KQ |
|---|---|---|---|---|---|---|
| NV-09-01 | UC09 luồng chính · CBR-14 | SV đã có báo cáo đủ xác nhận | Lập tổ 2 GV + cán bộ của từng SV | Tổ được lập; mỗi SV có 3 người chấm | TC-TO-01 | ✅ |
| NV-09-02 | UC09 nhánh 3a (số chẵn) | — | Tổ làm mỗi SV có 4 người chấm | `BUSINESS_RULE_VIOLATION` trích Điều 10 khoản 3 điểm a | TC-TO-02 | ✅ |
| NV-09-03 | UC09 nhánh 3a (< 3) · CBR-14 | — | Tổ chỉ 1 GV + 1 cán bộ | Bị chặn | TC-TO-05 | ✅ |
| NV-09-04 | UC09 nhánh 3b | — | SV trong tổ thiếu cán bộ ĐVHD đã hướng dẫn mình | Bị chặn, nêu tên SV | TC-TO-04 | ✅ |
| NV-09-05 | Đ10 k3 (vắng mặt) | — | Đánh dấu 1 GV vắng làm tổ còn 1 GV; rồi thêm GV thay thế | Vắng: bị chặn; có người thay: hợp lệ | TC-TO-06 | ✅ |
| NV-09-06 | UC09 nhánh 8a · CBR-09 | — | Cán bộ gửi điểm CLO7 qua API | Máy chủ **bỏ qua** giá trị CLO7, ghi nhật ký hệ thống; CLO7 vẫn chỉ tính từ GV | TC-SC-14 (bỏ qua) · ⬜ (nhật ký) | ✅ / ⬜ |
| NV-09-07 | Quy tắc bảo mật · CBR-14 | Cán bộ đơn vị khác ngồi cùng tổ | Cán bộ mở phiếu SV không do mình hướng dẫn | Không chấm, không xem được (`ACCESS_DENIED`) | TC-TO-07 · ⬜ (API) | ✅ / ⬜ |

### 3.6 UC10 — Tính điểm và công nhận (A)

| Mã | Yêu cầu nguồn | Tiền điều kiện | Bước / dữ liệu vào | Kết quả mong đợi | Tự động hóa bởi | KQ |
|---|---|---|---|---|---|---|
| NV-10-01 | UC10 luồng chính · Đ13–15 | Đủ phiếu hai chặng (bộ ví dụ mục 4.1) | Hệ thống tính | 7 CLO = 8,2 · 7,2 · 7,2 · 8,8 · 7,7 · 7,4 · 7,5; HP 7,7 (Mức 3); Đạt | TC-SC-01 | ✅ |
| NV-10-02 | UC10 nhánh 2a · CBR-17 | Chặng 1 thiếu phiếu cán bộ | Tính điểm | Dừng, `THIEU_PHIEU_DVHD` kèm tên chặng | TC-SC-05 | ✅ |
| NV-10-03 | UC10 nhánh 2a + Đ10 k3 | Cán bộ duy nhất của tổ vắng mặt | Tính điểm | Dừng, `THIEU_PHIEU_DVHD` ở chặng 2 | TC-SC-06 | ✅ |
| NV-10-04 | UC10 nhánh 2b · CBR-16 | Thiếu minh chứng "Nhật ký thực tập" | Tính điểm | Đặc tả: dừng, liệt kê minh chứng thiếu — **xem sai lệch SL-02** | TC-SC-10 | ⚠️ |
| NV-10-05 | UC10 nhánh 4a · CBR-23 | CLO7 không có câu hỏi ở chặng nào | Tính điểm | Dừng, `CLO_CHUA_DUOC_DANH_GIA` | TC-SC-07 | ✅ |
| NV-10-06 | UC10 nhánh 8a · CBR-21 (biên) | — | Đề xuất thưởng 0,6 (biên: 0,5 hợp lệ) | `VALIDATION_ERROR` | ⬜ | ⬜ |
| NV-10-07 | CBR-21 (chặn trần) | HP trước thưởng 9,8 | Thưởng 0,5 | HP = 10,0 | TC-SC-08 | ✅ |
| NV-10-08 | UC10 hậu điều kiện | Kết quả đã xác nhận | Giáo vụ công bố | Hồ sơ chuyển *Hoàn thành* / *Không hoàn thành*; SV nhận thông báo | ⬜ | ⬜ |

### 3.7 UC07, UC11, UC12, UC13 — các nhánh chặn quan trọng (B, A)

| Mã | Yêu cầu nguồn | Tiền điều kiện | Bước / dữ liệu vào | Kết quả mong đợi | Tự động hóa bởi | KQ |
|---|---|---|---|---|---|---|
| NV-07-01 | UC07 nhánh 2a · Đ19 k1c | Đã có nhật ký hôm nay | Ghi thêm nhật ký cùng ngày; sửa nhật ký 8 ngày trước | Chặn, nhắc ghi nhật ký hằng ngày (Điều 19 khoản 1 điểm c) | ⬜ | ⬜ |
| NV-07-02 | UC07 nhánh 5a · CBR-24 (biên) | — | Tải tệp 21 MB; tải tệp `.exe` | `FILE_TOO_LARGE`; `UNSUPPORTED_FILE_TYPE` | ⬜ | ⬜ |
| NV-07-03 | UC07 nhánh 8a | Hồ sơ đã chốt điểm | SV xóa minh chứng | `RESOURCE_LOCKED` | ⬜ | ⬜ |
| NV-11-01 | UC11 nhánh 6a · BR-11.4 | Báo cáo đã có xác nhận | SV thay tệp | Chặn, hướng dẫn liên hệ GVHD mở lại | ⬜ | ⬜ |
| NV-12-01 | UC12 nhánh 7a | — | Gửi 08b thiếu tự đánh giá CLO7 | Chặn gửi, chỉ ra CLO còn thiếu | ⬜ | ⬜ |
| NV-12-02 | UC12 · HPself | — | Tự đánh giá Mức 3 cho cả 7 CLO | HPself = 7,8 (điểm giữa khoảng 7,75) | TC-SC-16 | ✅ |
| NV-13-01 | UC13 nhánh 3a · BR-12.5 | Kết quả đã công bố, SV chưa gửi 08b | SV xem kết quả | Không xem được, hướng sang phiếu 08b | ⬜ | ⬜ |
| NV-13-02 | Quy tắc bảo mật UC13 | Đã công bố, đã gửi 08b | SV xem kết quả | Thấy 7 CLO, HP, 4 điều kiện; **không có điểm từng người chấm** | ⬜ | ⬜ |

### 3.8 Sai lệch giữa đặc tả và hệ thống — cần thống nhất

| Mã | Đặc tả nói | Hệ thống làm | Hướng xử lý |
|---|---|---|---|
| SL-01 | UC04 7b: cán bộ "đã nhận đủ **5** sinh viên" | Hạn mức riêng từng cán bộ, mặc định 5 (CBR-03), ví dụ `cb.yen` hạn mức 1 | Không phải lỗi: CBR-03 cho phép đặt riêng. Sửa câu chữ đặc tả thành "đủ hạn mức" |
| SL-02 | UC10 2b: thiếu minh chứng ⇒ **dừng thuật toán** | Vẫn tính điểm, kết luận *Không đạt* với lý do (d) liệt kê minh chứng thiếu | Cần GVHD xác nhận; ghi vào `docs/01-nghiep-vu.md` mục 10 |
| SL-03 | UC09 3a: tổ có số thành viên chẵn hoặc < 3 | Xét **theo từng sinh viên** (số người chấm mỗi SV), theo mẫu TTTN-05 | Đã chọn ở `docs/01-nghiep-vu.md` mục 10.5 |
| SL-04 | UC03: tạo đợt chỉ kiểm ngày kết thúc sau ngày bắt đầu | Thêm ràng buộc đúng 8 tuần (Đ5 k1) | Bổ sung vào đặc tả UC03 |

## 4. Ca kiểm thử tính điểm và quy tắc (thiết kế từ Quy định, chạy tự động)

### 4.1 Dữ liệu dùng chung — cấu hình mặc định của Quy định và ví dụ tính tay

Trọng số chặng 0,3 / 0,7; α = 20, 25, 10, 10, 10, 15, 10; tỷ lệ ĐVHD/GVHD: CLO1–3 30/70, CLO4 70/30, CLO5 40/60,
CLO6 50/50, CLO7 0/100; CLO7 chỉ có ở chặng 2. Rubric: Mức 0 [0; 4) · 1 [4; 5,5) · 2 [5,5; 7) · 3 [7; 8,5) · 4 [8,5; 10].

| Phiếu | CLO1 | CLO2 | CLO3 | CLO4 | CLO5 | CLO6 | CLO7 |
|---|---|---|---|---|---|---|---|
| Chặng 1 — cán bộ ĐVHD | 7,0 | 6,5 | 6,0 | 8,0 | 7,5 | 7,0 | — |
| Chặng 1 — GVHD | 8,0 | 7,0 | 7,0 | 9,0 | 8,0 | 6,0 | — |
| Chặng 2 — GV A (GVHD) | 8 | 7 | 8 | 9 | 8 | 7 | 8 |
| Chặng 2 — GV B | 9 | 8 | 7 | 9 | 7 | 8 | 7 |
| Chặng 2 — cán bộ C | 8 | 7 | 7 | 9 | 8 | 8 | — |

Tính tay CLO1: chặng 1 = 0,3·7,0 + 0,7·8,0 = 7,70 · chặng 2 = 0,3·8 + 0,7·(8+9)/2 = 8,35 · CLO1 = 0,3·7,70 + 0,7·8,35 =
8,155 → **8,2**. HP = Σ αᵢ·CLOᵢ / 100 = 7,65475 → **7,7**.

### 4.2 Danh sách ca

| Mã | Yêu cầu nguồn | Dữ liệu vào | Kết quả mong đợi | Tự động hóa bởi | KQ |
|---|---|---|---|---|---|
| TC-SC-01 | Đ13–15, ví dụ tính tay | Bộ ví dụ 4.1, Chuẩn, đủ minh chứng | CLO1 = 8,155; 7 CLO = 8,2 · 7,2 · 7,2 · 8,8 · 7,7 · 7,4 · 7,5; HP 7,7 Mức 3; nhóm năng lực 7,7 / 7,4 / 8,1; Đạt | `ScoringServiceTest.tinhDiemKhopViDuTinhTay` | ✅ |
| TC-SC-02 | Đ14 k3, chuẩn hóa trọng số chặng | Bộ ví dụ | CLO7 = 0,7·7,5 / 0,7 = 7,5; đối chứng không chuẩn hóa: HP 7,4 | `…clo7ChiCoChang2DuocChuanHoaTrongSo` | ✅ |
| TC-SC-03 | Đ10 k3c · CBR-15 | Bộ ví dụ | CLO1 chặng 2: TB GV 8,5, cán bộ 8 ⇒ 8,35 (không phải (8+9+8)/3) | `…trungBinhTrongNhomTruocKhiApTyLe` | ✅ |
| TC-SC-04 | Đ10 k3 (vắng mặt) | Bộ ví dụ + phiếu 0 điểm của GV vắng | TB GV vẫn 8,5; HP vẫn 7,7 | `…thanhVienVangMatBiLoaiKhoiTrungBinh` | ✅ |
| TC-SC-05 | Đ13 k3 · CBR-17 | Bỏ phiếu cán bộ chặng 1 | `THIEU_PHIEU_DVHD`, nêu "Chặng 1" | `…thieuPhieuDvhdNemLoi` | ✅ |
| TC-SC-06 | Đ10 k3 + Đ13 k3 | Cán bộ duy nhất của tổ vắng | `THIEU_PHIEU_DVHD`, nêu "Chặng 2" | `…vangMatLamTrongNhomDvhdNemLoi` | ✅ |
| TC-SC-07 | Đ11 k2c · CBR-23 | CLO7 không thuộc chặng nào | `CLO_CHUA_DUOC_DANH_GIA`, nêu "CLO7" | `…cloKhongDuocDanhGiaONaoNemLoi` | ✅ |
| TC-SC-08 | Đ18 k4 · CBR-21 | Mọi phiếu 9,8; thưởng 0,5 | HP 10,0 (không phải 10,3), Mức 4 | `…diemThuongBiChanTran10` | ✅ |
| TC-SC-09 | Đ15 k1–2 · CBR-19 | CLO2 = 5,0, CLO khác 7,0; chạy với Chuẩn và CLC/STEM | Chuẩn: Đạt · CLC/STEM: Không đạt, 1 lý do (b) nêu CLO2 | `…nguongDatKhacNhauChoChuanVaClcStem` | ✅ |
| TC-SC-10 | Đ15 k3b, k3d | CLO1 = 3,0, khác 7,0; thiếu "Nhật ký thực tập" | HP 6,2; Không đạt với đủ 2 lý do (b), (d) | `…khongDatTraDuLyDo` | ✅ |
| TC-SC-11 | Đ12, biên rubric | 0 · 3,99 · 4,0 · 5,5 · 7,0 · 8,5 · 10 · 10,1 | Mức 0 · 0 · 1 · 2 · 3 · 4 · 4 · báo lỗi | `…xacDinhMucTaiBienKhoang` | ✅ |
| TC-SC-12 | Đ14 k4a · CBR-18 | CLO1–6 = 7,04; CLO7 = 7,14 | HP 7,05 → 7,1 (làm tròn CLO trước sẽ ra 7,0) | `…lamTronChiOBuocCuoi` | ✅ |
| TC-SC-13 | Đ20 k3 | Mọi phiếu 8,0; cán bộ chặng 1 CLO1 = 5,5 | Cảnh báo lệch ở CLO1 chặng 1; vẫn Đạt | `…canhBaoLechDiemTren2` | ✅ |
| TC-SC-14 | Đ14 k3 · CBR-09 | Cán bộ gửi CLO7 = 0 ở chặng 2 | Giá trị bị bỏ qua; CLO7 vẫn 7,5 | `…diemDvhdChoClo7BiBoQua` | ✅ |
| TC-SC-15 | CBR-23 (cảnh báo) | Bộ ví dụ | Cảnh báo "CLO7 chỉ được đánh giá ở Chặng 2" | `…cloChiMotChangCoCanhBao` | ✅ |
| TC-SC-16 | UC12, HPself | Tự đánh giá Mức 3 cả 7 CLO | Điểm giữa khoảng 7,75 ⇒ HPself 7,8 | `…hpSelfDungDiemGiuaKhoang` | ✅ |
| TC-TO-01…07 | CBR-14, Đ10 k3a | Tổ và SV mẫu (xem NV-09-01…07) | Như NV-09 | `ToDanhGiaThanhPhanTest` (7 ca) | ✅ |
| TC-KQ-01…04 | Đ10 k3, UC10 (lỗi đã sửa) | Đổi GVHD sau khi mở lại phiếu chặng 1 | Phiếu của GVHD cũ không được tính ở chặng 1; vẫn tính ở chặng 2 nếu còn trong tổ | `KetQuaPhieuConDuocTinhTest` (4 ca) | ✅ |
| TC-DT-01…03 | Đ5 k1, Đ15 k4 | Bắt đầu 04/01/2027; kết thúc 21/02, 22/02, 28/02, 01/03 | 8 tuần (22/02–28/02) hợp lệ; 7 và 9 tuần bị chặn khi tạo; sửa đợt cho gia hạn 9 tuần | `DotThucTapThoiLuongTest` (3 ca) | ✅ |
| TC-NL-01…04 | Đ6 k3a (hạn 5 ngày làm việc) | Bắt đầu thứ 2, 5, 6, 7 | Hạn 13/11, 18/11, 19/11, 20/11/2026 | `NgayLamViecUtilsTest` (4 ca) | ✅ |
| TC-HT-01 | Thiết kế CSDL 28 bảng | Khởi động trên MySQL 8 thật | Flyway V1–V5 chạy, entity khớp schema | `CdthQlttApplicationTests` | ✅ |

**Lần chạy gần nhất:** 16/12/2026, `mvnw test` trên máy: 34/34 ca Pass (`ScoringServiceTest` 16 ca trong 0,27 giây);
TC-HT-01 chạy trên CI ở mỗi lần push (job *Backend — biên dịch + test*, xanh).

## 5. Ma trận phân quyền — 102 endpoint

Nguồn: cột *Quyền* của thiết kế API và quy tắc phân quyền hai lớp (vai trò + sở hữu dữ liệu) của báo cáo phân tích.
Mỗi endpoint: **(a)** đúng vai trò → 2xx; **(b)** sai vai trò → `403 ACCESS_DENIED` (endpoint mở cho cả 4 vai trò:
không token → `401 UNAUTHORIZED`); **(c)** đúng vai trò nhưng dữ liệu của người khác → 403, hoặc 200 nhưng chỉ chứa
dữ liệu của mình với endpoint danh sách. Tổng: 102 + 101 + 53 = **256 ca** `PQ-<#>a/b/c`, chạy bằng Postman Collection
Runner; mỗi request có tab *Tests*:

```js
pm.test("403 ACCESS_DENIED, không lộ dữ liệu", () => {
  pm.response.to.have.status(403);
  const b = pm.response.json();
  pm.expect(b.code).to.eql("ACCESS_DENIED");
  pm.expect(b.data).to.be.undefined;
});
```

Viết tắt: GV giảng viên · CB cán bộ ĐVHD · SV sinh viên.

### Xác thực và hồ sơ cá nhân (người phụ trách A)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 1 | `POST /api/auth/login` | Công khai | 200 + JWT | Không áp dụng | Không áp dụng (công khai) | ⬜ |
| 2 | `GET /api/auth/me` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Theo token, không áp dụng | ⬜ |
| 3 | `PUT /api/auth/profile` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Theo token, không áp dụng | ⬜ |
| 4 | `PUT /api/auth/change_password` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Theo token, không áp dụng | ⬜ |

### Quản lý tài khoản (UC01) (người phụ trách A)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 5 | `GET /api/users` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 6 | `GET /api/users/{userId}` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 7 | `POST /api/users` | ADMIN | 201 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 8 | `PUT /api/users/{userId}` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 9 | `PUT /api/users/{userId}/status` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 10 | `PUT /api/users/{userId}/reset_password` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |

### Sinh viên và giảng viên (người phụ trách A)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 11 | `GET /api/students` | ADMIN, GV, CB | 200 | SV ⇒ 403 | GV / CB: 200, chỉ gồm SV mình phụ trách / hướng dẫn | ⬜ |
| 12 | `GET /api/students/{studentId}` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | SV xem SV khác, GV xem SV không phụ trách ⇒ 403 | ⬜ |
| 13 | `PUT /api/students/{studentId}` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 14 | `GET /api/lecturers` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 15 | `GET /api/lecturers/{lecturerId}` | ADMIN, GV | 200 | SV ⇒ 403 | GV xem giảng viên khác ⇒ 403 | ⬜ |
| 16 | `PUT /api/lecturers/{lecturerId}` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |

### Đơn vị hướng dẫn và cán bộ hướng dẫn (UC02) (người phụ trách B)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 17 | `GET /api/host_organizations` | ADMIN, SV | 200 | CB ⇒ 403 | SV: 200, chỉ gồm đơn vị Đã duyệt | ⬜ |
| 18 | `GET /api/host_organizations/{orgId}` | ADMIN, CB, SV | 200 | GV ⇒ 403 | CB xem đơn vị khác ⇒ 403 · SV xem đơn vị chưa duyệt ⇒ 404 | ⬜ |
| 19 | `POST /api/host_organizations` | ADMIN, SV | 201 | CB ⇒ 403 | Dữ liệu dùng chung, không áp dụng | ⬜ |
| 20 | `PUT /api/host_organizations/{orgId}` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 21 | `PUT /api/host_organizations/{orgId}/approval` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 22 | `DELETE /api/host_organizations/{orgId}` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 23 | `GET /api/host_organizations/{orgId}/supervisors` | ADMIN, SV | 200 | CB ⇒ 403 | SV xem cán bộ của đơn vị chưa duyệt ⇒ 404 | ⬜ |
| 24 | `POST /api/host_organizations/{orgId}/supervisors` | ADMIN | 201 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 25 | `PUT /api/supervisors/{supervisorId}` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |

### Đợt thực tập, chặng, CLO và rubric (UC03) (người phụ trách A)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 26 | `GET /api/terms` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Dữ liệu dùng chung, không áp dụng | ⬜ |
| 27 | `GET /api/terms/{termId}` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Dữ liệu dùng chung, không áp dụng | ⬜ |
| 28 | `POST /api/terms` | ADMIN | 201 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 29 | `PUT /api/terms/{termId}` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 30 | `PUT /api/terms/{termId}/status` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 31 | `GET /api/terms/{termId}/stages` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Dữ liệu dùng chung, không áp dụng | ⬜ |
| 32 | `PUT /api/stages/{stageId}/status` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 33 | `GET /api/terms/{termId}/clos` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Dữ liệu dùng chung, không áp dụng | ⬜ |
| 34 | `PUT /api/clos/{cloId}` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 35 | `GET /api/clos/{cloId}/rubric_levels` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Dữ liệu dùng chung, không áp dụng | ⬜ |
| 36 | `PUT /api/rubric_levels/{levelId}` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 37 | `GET /api/stages/{stageId}/questions` | ADMIN, GV, CB | 200 | SV ⇒ 403 | Dữ liệu dùng chung, không áp dụng | ⬜ |
| 38 | `GET /api/required_evidence_types` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Dữ liệu dùng chung, không áp dụng | ⬜ |

### Đăng ký và phê duyệt hồ sơ thực tập (UC04) (người phụ trách B)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 39 | `GET /api/internship_records` | ADMIN, GV, CB | 200 | SV ⇒ 403 | GV / CB: 200, chỉ gồm hồ sơ mình phụ trách / hướng dẫn | ⬜ |
| 40 | `GET /api/internship_records/me` | SV | 200 | CB ⇒ 403 | Theo token, không áp dụng | ⬜ |
| 41 | `GET /api/internship_records/{recordId}` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | SV A gõ id hồ sơ của SV B ⇒ 403 | ⬜ |
| 42 | `POST /api/internship_records` | SV | 201 | CB ⇒ 403 | Hồ sơ gắn với SV theo token, không áp dụng | ⬜ |
| 43 | `PUT /api/internship_records/{recordId}` | SV | 200 | CB ⇒ 403 | SV A sửa hồ sơ của SV B ⇒ 403 | ⬜ |
| 44 | `PUT /api/internship_records/{recordId}/submit` | SV | 200 | CB ⇒ 403 | SV A gửi hồ sơ của SV B ⇒ 403 | ⬜ |
| 45 | `PUT /api/internship_records/{recordId}/host_confirmation` | CB | 200 | SV ⇒ 403 | CB xác nhận hồ sơ không chọn mình ⇒ 403 | ⬜ |
| 46 | `PUT /api/internship_records/{recordId}/lecturer_approval` | GV | 200 | SV ⇒ 403 | GV chưa được phân công hồ sơ ⇒ 403 | ⬜ |
| 47 | `PUT /api/internship_records/{recordId}/status` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |

### Phân công giảng viên hướng dẫn (UC05) (người phụ trách B)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 48 | `GET /api/assignments` | ADMIN, GV, SV | 200 | CB ⇒ 403 | GV / SV: 200, chỉ gồm phân công của mình | ⬜ |
| 49 | `GET /api/assignments/candidates` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 50 | `POST /api/assignments` | ADMIN | 201 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 51 | `PUT /api/assignments/{assignmentId}` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |

### Kế hoạch học tập (UC06) (người phụ trách B)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 52 | `GET /api/internship_records/{recordId}/study_plan` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Người không liên quan hồ sơ ⇒ 403 | ⬜ |
| 53 | `PUT /api/study_plans/{planId}` | SV | 200 | CB ⇒ 403 | SV A sửa kế hoạch của SV B ⇒ 403 | ⬜ |
| 54 | `PUT /api/study_plans/{planId}/submit` | SV | 200 | CB ⇒ 403 | SV A gửi kế hoạch của SV B ⇒ 403 | ⬜ |
| 55 | `PUT /api/study_plans/{planId}/confirmation` | CB, GV | 200 | SV ⇒ 403 | CB / GV không hướng dẫn SV đó ⇒ 403 | ⬜ |
| 56 | `PUT /api/study_plans/{planId}/reopen` | GV | 200 | SV ⇒ 403 | GV không phải GVHD của SV ⇒ 403 | ⬜ |

### Nhật ký, tiến độ tuần và minh chứng (UC07) (người phụ trách B)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 57 | `GET /api/internship_records/{recordId}/logbooks` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Người không liên quan hồ sơ ⇒ 403 | ⬜ |
| 58 | `POST /api/logbooks` | SV | 201 | CB ⇒ 403 | SV A ghi nhật ký vào hồ sơ SV B ⇒ 403 | ⬜ |
| 59 | `PUT /api/logbooks/{logbookId}` | SV | 200 | CB ⇒ 403 | SV A sửa nhật ký của SV B ⇒ 403 | ⬜ |
| 60 | `POST /api/logbooks/reminders` | GV | 200 | SV ⇒ 403 | GV nhắc SV mình không phụ trách ⇒ 403 | ⬜ |
| 61 | `GET /api/internship_records/{recordId}/weekly_progress` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Người không liên quan hồ sơ ⇒ 403 | ⬜ |
| 62 | `PUT /api/weekly_progress/{progressId}` | SV | 200 | CB ⇒ 403 | SV A sửa tiến độ của SV B ⇒ 403 | ⬜ |
| 63 | `PUT /api/weekly_progress/{progressId}/confirmation` | CB | 200 | SV ⇒ 403 | CB không hướng dẫn SV đó ⇒ 403 | ⬜ |
| 64 | `GET /api/internship_records/{recordId}/evidences` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Người không liên quan hồ sơ ⇒ 403 | ⬜ |
| 65 | `GET /api/internship_records/{recordId}/evidences/checklist` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Người không liên quan hồ sơ ⇒ 403 | ⬜ |
| 66 | `POST /api/evidences` | SV | 201 | CB ⇒ 403 | SV A tải minh chứng vào hồ sơ SV B ⇒ 403 | ⬜ |
| 67 | `GET /api/evidences/{evidenceId}/file` | ADMIN, GV, CB, SV | 200 + tệp | Không token ⇒ 401 | Tải tệp minh chứng của SV khác ⇒ 403 | ⬜ |
| 68 | `DELETE /api/evidences/{evidenceId}` | SV | 200 | CB ⇒ 403 | SV A xóa minh chứng của SV B ⇒ 403 | ⬜ |

### Phiếu đánh giá chặng 1 và chặng 2 (UC08, UC09) (người phụ trách A)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 69 | `GET /api/assessments` | ADMIN, GV, CB | 200 | SV ⇒ 403 | GV / CB: 200, chỉ gồm phiếu do mình chấm | ⬜ |
| 70 | `GET /api/assessments/form` | GV, CB | 200 | SV ⇒ 403 | Người không chấm SV đó ⇒ 403 | ⬜ |
| 71 | `GET /api/assessments/{assessmentId}` | ADMIN, GV, CB | 200 | SV ⇒ 403 | Đồng chấm xem phiếu bên kia khi một trong hai chưa nộp ⇒ 403 | ⬜ |
| 72 | `POST /api/assessments` | GV, CB | 201 | SV ⇒ 403 | Người không chấm SV đó ⇒ 403 | ⬜ |
| 73 | `PUT /api/assessments/{assessmentId}` | GV, CB | 200 | SV ⇒ 403 | Sửa phiếu của người chấm khác ⇒ 403 | ⬜ |
| 74 | `PUT /api/assessments/{assessmentId}/submit` | GV, CB | 200 | SV ⇒ 403 | Nộp phiếu của người chấm khác ⇒ 403 | ⬜ |
| 75 | `PUT /api/assessments/{assessmentId}/reopen` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 76 | `GET /api/assessments/deviation_warnings` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |

### Tổ đánh giá cuối kỳ (UC09) (người phụ trách A)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 77 | `GET /api/panels` | ADMIN, GV, CB | 200 | SV ⇒ 403 | GV / CB: 200, chỉ gồm tổ mình là thành viên | ⬜ |
| 78 | `GET /api/panels/{panelId}` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Người / SV không thuộc tổ ⇒ 403 | ⬜ |
| 79 | `POST /api/panels` | ADMIN | 201 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 80 | `PUT /api/panels/{panelId}` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 81 | `PUT /api/panels/{panelId}/members/{memberId}/absence` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |

### Tính điểm, xác nhận và công bố kết quả (UC10) (người phụ trách A)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 82 | `GET /api/results` | ADMIN, GV, CB | 200 | SV ⇒ 403 | GV / CB: 200, chỉ gồm SV của mình | ⬜ |
| 83 | `GET /api/results/{recordId}` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | SV A xem kết quả của SV B ⇒ 403 | ⬜ |
| 84 | `POST /api/results/{recordId}/calculate` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 85 | `PUT /api/results/{recordId}/review` | GV | 200 | SV ⇒ 403 | GV không phải GVHD của SV ⇒ 403 | ⬜ |
| 86 | `PUT /api/results/{recordId}/confirm` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 87 | `PUT /api/results/publish` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 88 | `GET /api/results/{recordId}/export` | ADMIN, GV | 200 + tệp | SV ⇒ 403 | GV không phụ trách SV ⇒ 403 | ⬜ |

### Báo cáo thực tập (UC11) (người phụ trách B)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 89 | `GET /api/internship_records/{recordId}/reports` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Người không liên quan hồ sơ ⇒ 403 | ⬜ |
| 90 | `POST /api/reports` | SV | 201 | CB ⇒ 403 | SV A nộp báo cáo vào hồ sơ SV B ⇒ 403 | ⬜ |
| 91 | `GET /api/reports/{reportId}/file` | ADMIN, GV, CB, SV | 200 + tệp | Không token ⇒ 401 | Tải báo cáo của SV khác ⇒ 403 | ⬜ |
| 92 | `PUT /api/reports/{reportId}/confirmation` | CB, GV | 200 | SV ⇒ 403 | CB / GV không hướng dẫn SV đó ⇒ 403 | ⬜ |
| 93 | `PUT /api/reports/{reportId}/reopen` | GV | 200 | SV ⇒ 403 | GV không phải GVHD của SV ⇒ 403 | ⬜ |

### Phản hồi và tự đánh giá (UC12) (người phụ trách B)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 94 | `GET /api/internship_records/{recordId}/feedbacks` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Người không liên quan hồ sơ ⇒ 403 | ⬜ |
| 95 | `POST /api/feedbacks/self_score_preview` | SV | 200 | CB ⇒ 403 | SV A xem trước HPself trên hồ sơ SV B ⇒ 403 | ⬜ |
| 96 | `POST /api/feedbacks` | CB, SV | 201 | GV ⇒ 403 | CB không hướng dẫn SV gửi 08a ⇒ 403 | ⬜ |
| 97 | `GET /api/feedbacks/{feedbackId}/self_awareness` | SV, GV | 200 | CB ⇒ 403 | GV không phải GVHD của SV ⇒ 403 | ⬜ |

### Thống kê, nhật ký hệ thống và thông báo (UC13) (người phụ trách A)

| # | Endpoint | Được phép | (a) Đúng vai trò | (b) Sai vai trò | (c) Dữ liệu người khác | KQ |
|---|---|---|---|---|---|---|
| 98 | `GET /api/statistics/{reportType}` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 99 | `GET /api/statistics/{reportType}/export` | ADMIN | 200 + tệp | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 100 | `GET /api/audit_logs` | ADMIN | 200 | SV ⇒ 403 | Chỉ ADMIN, không áp dụng | ⬜ |
| 101 | `GET /api/notifications` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Theo token: 200, chỉ thông báo của mình | ⬜ |
| 102 | `PUT /api/notifications/{notificationId}/read` | ADMIN, GV, CB, SV | 200 | Không token ⇒ 401 | Đánh dấu thông báo của người khác ⇒ 403 | ⬜ |

## 6. Tổng hợp và việc còn lại

| Phần | Số ca | Tự động | Kết quả |
|---|---|---|---|
| Tính điểm và quy tắc (mục 4) | 35 | JUnit, chạy ở mỗi lần push | 35/35 ✅ |
| Nghiệp vụ theo UC (mục 3) | 45 | 15 ca có JUnit tương ứng | 12 ✅ · 2 một phần · 1 ⚠️ sai lệch · 30 ⬜ |
| Phân quyền (mục 5) | 256 | Postman | ⬜ |
| Hồi quy giao diện (ngoài repo) | 691 lượt kiểm, 17 màn | Script trình duyệt | 0 lỗi (20/11–14/12/2026) |

Việc tiếp theo: (1) thêm thư mục ca 403 vào Postman, chạy Runner, điền cột KQ mục 3 và 5; (2) chốt SL-02 với GVHD;
(3) bổ sung ca cho điều kiện (c) ở bảng quyết định 1.3.
