# QLTT — Hệ thống Quản lý Thực tập tốt nghiệp (HUCE)

[![CI/CD](https://github.com/HoangGiaBaoo/CDTH-QLTT/actions/workflows/ci-cd.yml/badge.svg)](https://github.com/HoangGiaBaoo/CDTH-QLTT/actions/workflows/ci-cd.yml)

Hệ thống số hóa toàn bộ quy trình **Thực tập tốt nghiệp (TTTN)** của Trường Đại học Xây dựng Hà Nội theo *Quy định
Tổ chức và Đánh giá TTTN* kèm **QĐ 207/QĐ-ĐHXDHN** (23/01/2026). Phạm vi gồm đăng ký đơn vị thực tập, phân công giảng
viên hướng dẫn, kế hoạch – nhật ký – tiến độ – minh chứng, chấm hai chặng theo 7 chuẩn đầu ra (CLO), rồi **tự tính điểm
học phần**, xét công nhận, công bố kết quả và thống kê.

Đồ án môn **Chuyên đề Tổng hợp**, Nhóm 29, GVHD **Phạm Hữu Tùng**.

| | |
|---|---|
| Bản chạy thật | http://221.121.0.89 (tự cập nhật sau mỗi lần push `main`) |
| Tài khoản thử | `giaovu` / `Qltt@2026`; các tài khoản khác ở [mục 4](#4-tài-khoản-demo) |
| Quy mô | 13 use case · 102 endpoint REST · 28 bảng · 4 vai trò · 19 màn hình nghiệp vụ |
| Công nghệ | Spring Boot 4.1.1 · Java 21 · MySQL 8 · Flyway · JWT · React 18 + TypeScript + Vite |

---

## Mục lục

1. [Giới thiệu](#1-giới-thiệu)
2. [Công nghệ và kiến trúc](#2-công-nghệ-và-kiến-trúc)
3. [Cài đặt và chạy trên máy](#3-cài-đặt-và-chạy-trên-máy)
4. [Tài khoản demo](#4-tài-khoản-demo)
5. [Hướng dẫn sử dụng theo vai trò](#5-hướng-dẫn-sử-dụng-theo-vai-trò)
6. [Vòng đời một hồ sơ thực tập](#6-vòng-đời-một-hồ-sơ-thực-tập)
7. [Cách hệ thống tính điểm](#7-cách-hệ-thống-tính-điểm)
8. [API REST](#8-api-rest)
9. [Cơ sở dữ liệu và migration](#9-cơ-sở-dữ-liệu-và-migration)
10. [Cấu trúc mã nguồn](#10-cấu-trúc-mã-nguồn)
11. [Kiểm thử](#11-kiểm-thử)
12. [Kịch bản demo](#12-kịch-bản-demo)
13. [Triển khai và CI/CD](#13-triển-khai-và-cicd)
14. [Quy ước phát triển](#14-quy-ước-phát-triển)
15. [Xử lý sự cố thường gặp](#15-xử-lý-sự-cố-thường-gặp)
16. [Tài liệu dự án](#16-tài-liệu-dự-án)
17. [Nhóm thực hiện](#17-nhóm-thực-hiện)

---

## 1. Giới thiệu

### 1.1. Bài toán

Học phần TTTN có 8 tín chỉ, kéo dài 8 tuần ở học kỳ cuối. Mỗi sinh viên được **hai bên đồng chấm**: giảng viên hướng dẫn
(GVHD) của Trường và cán bộ hướng dẫn tại đơn vị hướng dẫn (ĐVHD). Việc chấm diễn ra ở **hai chặng**: chặng 1 ở tuần 4,
chiếm 30%; chặng 2 cuối kỳ do Tổ đánh giá chấm, chiếm 70%. Điểm chấm trên **7 chuẩn đầu ra (CLO)**, mỗi CLO có trọng số α
và **tỷ lệ đồng chấm riêng**. Hệ thống thay chuỗi biểu mẫu giấy TTTN-01 → TTTN-08b, **tự tính điểm** theo Điều 14 và xét
công nhận theo Điều 15 của Quy định.

| Biểu mẫu | Nội dung | Trên hệ thống |
|---|---|---|
| TTTN-01 | Phiếu đăng ký thực tập | Đăng ký thực tập (sinh viên) |
| TTTN-02 | Kế hoạch học tập | Kế hoạch học tập |
| TTTN-03 | Bảng theo dõi tiến độ tuần | Tiến độ tuần |
| TTTN-04 | Phiếu đánh giá chặng 1 (6 câu) | Phiếu đánh giá › chặng 1 |
| TTTN-05 | Phiếu đánh giá chặng 2 (7 CLO) | Phiếu đánh giá › chặng 2 |
| TTTN-06 | Báo cáo thực tập | Báo cáo TTTN-06 |
| TTTN-07 | Bảng tổng hợp kết quả | Kết quả học phần (xuất Word) |
| TTTN-08a / 08b | Phản hồi của ĐVHD / tự đánh giá của sinh viên | Phản hồi |

### 1.2. Bốn vai trò

| Vai trò (`VaiTro`) | Ai | Việc chính |
|---|---|---|
| `ADMIN` | Giáo vụ Khoa, kiêm quản trị | Tài khoản, ĐVHD, đợt thực tập và cấu hình chấm, phân công GVHD, lập Tổ đánh giá, mở lại phiếu, xác nhận và công bố kết quả, thống kê, nhật ký hệ thống |
| `GIANG_VIEN` | Giảng viên | Làm GVHD cho sinh viên được phân công, làm thành viên Tổ đánh giá. Duyệt hồ sơ, xác nhận kế hoạch và báo cáo, chấm hai chặng, rà TTTN-07, đề xuất điểm thưởng |
| `CAN_BO_DVHD` | Cán bộ tại đơn vị tiếp nhận | Xác nhận tiếp nhận, xác nhận kế hoạch và tiến độ tuần, chấm hai chặng (trừ CLO7), gửi phiếu 08a |
| `SINH_VIEN` | Sinh viên năm cuối | Đăng ký, lập kế hoạch, ghi nhật ký, cập nhật tiến độ, nộp minh chứng và báo cáo, gửi phiếu 08b, tra cứu kết quả |

Ngoài bốn vai trò còn có **tác vụ tự động** của hệ thống: mở chặng theo lịch (00:05 hằng ngày), tự tính điểm khi đủ phiếu,
sinh thông báo trong ứng dụng.

**Phân quyền hai lớp**, lớp nào cũng bắt buộc:
1. **Vai trò**: mỗi endpoint chỉ mở cho các vai trò ghi ở cột *Quyền* trong `docs/02-api.md` (`@PreAuthorize`).
2. **Sở hữu dữ liệu**: kiểm ở tầng service. Sinh viên chỉ thấy hồ sơ của mình. Giảng viên chỉ thấy sinh viên mình hướng
   dẫn, ở chặng 2 thêm sinh viên trong tổ mình. Cán bộ ĐVHD chỉ thấy sinh viên mình hướng dẫn. Giáo vụ thấy toàn bộ. Gõ
   thẳng id của người khác lên thanh địa chỉ hay Postman đều nhận `403 ACCESS_DENIED`.

### 1.3. Phạm vi chức năng: 13 use case

| UC | Chức năng | Endpoint | Màn hình |
|---|---|---|---|
| Nền tảng | Đăng nhập JWT, hồ sơ cá nhân, đổi mật khẩu | #1–#4 | Đăng nhập, SCR-06 |
| UC01 | Quản lý tài khoản, sinh viên, giảng viên | #5–#16 | SCR-03 |
| UC02 | Đơn vị hướng dẫn và cán bộ hướng dẫn | #17–#25 | SCR-07/08 |
| UC03 | Đợt thực tập, chặng, CLO, rubric, câu hỏi | #26–#38 | SCR-09/10 |
| UC04 | Đăng ký và phê duyệt hồ sơ thực tập | #39–#47 | SCR-11, SCR-12 |
| UC05 | Phân công giảng viên hướng dẫn | #48–#51 | SCR-13 |
| UC06 | Kế hoạch học tập | #52–#56 | SCR-14 |
| UC07 | Nhật ký, tiến độ tuần, minh chứng | #57–#68 | SCR-15, SCR-16, SCR-17 |
| **UC08** | **Phiếu đánh giá chặng 1** | #69–#76 | SCR-18 |
| **UC09** | **Tổ đánh giá và chấm chặng 2** | #77–#81 (+ #69–#76) | SCR-19, SCR-20 |
| **UC10** | **Tính điểm, xác nhận, công bố, xuất TTTN-07** | #82–#88 | SCR-21 |
| UC11 | Báo cáo thực tập | #89–#93 | SCR-22 |
| UC12 | Phản hồi 08a, tự đánh giá 08b | #94–#97 | SCR-23 |
| UC13 | Tra cứu kết quả, thống kê, nhật ký hệ thống, thông báo | #98–#102 | SCR-24, SCR-25, chuông thông báo |

UC08, UC09 và UC10 là **lõi đánh giá**, không cắt trong mọi tình huống.

**Ngoài phạm vi**: QA cấp Trường (CAPA, PDCA, RACI), khiếu nại và xử lý vi phạm, bảo hiểm và công tác phí, ghi hình (chỉ
lưu đường dẫn), SSO, đồng bộ CSDL đào tạo, ứng dụng di động, gửi email/SMS (thông báo chỉ hiện trong ứng dụng).

---

## 2. Công nghệ và kiến trúc

### 2.1. Công nghệ

| Tầng | Thành phần | Phiên bản |
|---|---|---|
| Backend | Java (Eclipse Temurin) | 21 |
| | Spring Boot: Web MVC, Data JPA, Security, Validation | 4.1.1 |
| | Flyway + MySQL Connector/J | theo Spring Boot |
| | JJWT (JWT HS256, hạn 8 giờ) | 0.12.6 |
| | springdoc-openapi (Swagger UI, chỉ bật ở profile `dev`) | 3.0.0 |
| | Apache POI (xuất Word TTTN-07, Excel thống kê) | 5.4.1 |
| | Lombok | theo Spring Boot |
| CSDL | MySQL, `utf8mb4_unicode_ci`, múi giờ +07:00 | 8.0 |
| Frontend | React + React Router | 18.3 / 6.28 |
| | TypeScript, Vite | 5.6 / 6.0 |
| | axios, lucide-react (biểu tượng); CSS thuần, không thư viện UI | 1.7 / 0.468 |
| Hạ tầng | Docker Compose, GitHub Actions, GHCR, Nginx, VPS Ubuntu 24.04 | |

### 2.2. Kiến trúc

```
                    ┌────────────────────────────────────────────┐
  Trình duyệt ────► │ React SPA (frontend/)                      │
                    │  axios client duy nhất, gắn Bearer <JWT>   │
                    └───────────────┬────────────────────────────┘
                                    │  /api/...  (JSON ApiResponse)
     Phát triển:  Vite :5173 ───────┤
     Sản phẩm:    Nginx :80 ────────┤  (Nginx chuyển /api/ sang backend ⇒ cùng địa chỉ, không CORS)
                                    ▼
                    ┌────────────────────────────────────────────┐
                    │ Spring Boot :8080 (src/main/java)          │
                    │  JwtAuthFilter → Controller (@PreAuthorize)│
                    │  → Service (sở hữu dữ liệu, @Transactional)│
                    │  → service/scoring (Java thuần, tính điểm) │
                    │  → Repository (JPA)                        │
                    └───────┬─────────────────────────┬──────────┘
                            ▼                         ▼
                 MySQL 8 :3306 (Flyway V1–V5)   uploads/ (tệp minh chứng, báo cáo;
                                                chỉ tải qua API có kiểm quyền)
```

Backend là **REST thuần**, không render giao diện. Frontend là ứng dụng một trang, tự sinh menu và route theo vai trò từ
`frontend/src/menu.ts`.

---

## 3. Cài đặt và chạy trên máy

### 3.1. Yêu cầu

| Cần cài | Ghi chú |
|---|---|
| **JDK 21** | Khuyên dùng Eclipse Temurin 21. Không cần cài Maven vì repo có sẵn `mvnw` |
| **Docker Desktop** | Chạy MySQL 8 bằng `docker-compose.yml`. Muốn dùng MySQL cài sẵn thì xem [3.6](#36-dùng-mysql-cài-sẵn-thay-cho-docker) |
| **Node.js 22 LTS** (≥ 20) + npm | Cho frontend; CI dùng Node 22 |
| Git | |
| *(tùy chọn)* Python 3 | Chỉ khi sinh lại hoặc kiểm chứng dữ liệu mẫu trong `scripts/seed/` |

Các cổng cần trống: **3306** (MySQL), **8080** (backend), **5173** (frontend).

### 3.2. Chạy nhanh

**PowerShell (Windows):**

```powershell
git clone https://github.com/HoangGiaBaoo/CDTH-QLTT.git
cd CDTH-QLTT
docker compose up -d                  # MySQL 8; lần đầu tải image mất vài phút
.\mvnw.cmd spring-boot:run            # backend :8080; Flyway tự tạo bảng và nạp dữ liệu mẫu
```

Mở **cửa sổ terminal thứ hai** cho frontend:

```powershell
npm --prefix frontend install         # chỉ cần lần đầu
npm --prefix frontend run dev         # giao diện :5173
```

**Git Bash / macOS / Linux:** dùng `./mvnw spring-boot:run` thay cho `.\mvnw.cmd spring-boot:run`; các lệnh còn lại giữ nguyên.

Mở **http://localhost:5173** và đăng nhập `giaovu` / `Qltt@2026`.

### 3.3. Từng bước chi tiết

**Bước 1: MySQL**

```powershell
docker compose up -d
docker compose ps                     # đợi cột STATUS báo (healthy)
```

| Thông số | Giá trị |
|---|---|
| Container | `qltt-mysql` |
| CSDL / người dùng / mật khẩu | `qltt` / `qltt` / `qltt` (root: `root`) |
| Bảng mã, múi giờ | `utf8mb4_unicode_ci`, `+07:00` |
| Dữ liệu | volume Docker `qltt-mysql-data` (giữ lại qua các lần tắt bật) |

**Bước 2: Backend**

```powershell
.\mvnw.cmd spring-boot:run
```

- Profile mặc định là `dev`: có sẵn khóa JWT dùng thử, bật Swagger, log `DEBUG` cho package `org.example.cdthqltt`.
- Lần chạy đầu, Flyway chạy `V1` → `V5` để tạo 28 bảng, nạp cấu hình chấm mẫu, tài khoản demo và dữ liệu kịch bản.
  Backend sẵn sàng khi log có dòng `Started CdthQlttApplication`.
- Kiểm nhanh: `curl -i http://localhost:8080/api/auth/me` phải trả **401** kèm JSON
  `{"success":false,"code":"UNAUTHORIZED",...}`.
- Swagger UI: **http://localhost:8080/swagger-ui.html**. Bấm *Authorize*, dán token lấy từ `POST /api/auth/login`.

**Bước 3: Frontend**

```powershell
npm --prefix frontend install
npm --prefix frontend run dev
```

- Cổng **5173 là cố định** (`strictPort`), vì backend chỉ mở CORS cho `http://localhost:5173`.
- Frontend mặc định gọi `http://localhost:8080/api`. Nếu backend chạy cổng khác, chép `frontend/.env.example` thành
  `frontend/.env.local` rồi sửa `VITE_API_URL`.
- Các lệnh khác:

| Lệnh | Tác dụng |
|---|---|
| `npm --prefix frontend run typecheck` | Chỉ kiểm kiểu TypeScript |
| `npm --prefix frontend run build` | Kiểm kiểu + build ra `frontend/dist/` (CI chạy lệnh này) |
| `npm --prefix frontend run preview` | Xem thử bản build |

**Bước 4: Đăng nhập**

Ở chế độ `npm run dev`, trang đăng nhập có **nút điền nhanh** 4 tài khoản mẫu (giáo vụ, giảng viên, cán bộ, sinh viên).
Bản build sản phẩm không có các nút này.

### 3.4. Chạy trong IntelliJ IDEA

1. *File › Open* thư mục repo, IntelliJ tự nhận dự án Maven. Đặt *Project SDK* = 21.
2. Nếu IntelliJ báo thiếu getter/setter: *Settings › Build › Compiler › Annotation Processors* → *Enable annotation
   processing* (Lombok).
3. Bật MySQL (`docker compose up -d`) rồi chạy lớp `org.example.cdthqltt.CdthQlttApplication`.
4. Biến môi trường (nếu cần) đặt ở *Run Configuration › Environment variables*.
5. Frontend chạy bằng terminal tích hợp: `npm --prefix frontend run dev`.

### 3.5. Cấu hình và biến môi trường

Cấu hình nằm ở `src/main/resources/application.yml` (chung) và `application-dev.yml` (máy phát triển). Mọi giá trị nhạy
cảm đọc từ biến môi trường:

| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` | `prod`: tắt Swagger, bắt buộc có `JWT_SECRET` |
| `DB_HOST` | `localhost` | Máy chạy MySQL (cổng 3306 cố định trong URL) |
| `DB_USER` / `DB_PASSWORD` | `qltt` / `qltt` | Tài khoản MySQL |
| `JWT_SECRET` | profile `dev` có chuỗi dùng thử | Khóa ký JWT HS256, **dài ít nhất 32 byte**, không thì backend không khởi động |
| `STORAGE_DIR` | `./uploads` | Thư mục lưu tệp tải lên (tên tệp sinh ngẫu nhiên `uuid.ext`) |
| `CORS_ORIGIN` | `http://localhost:5173` | Origin duy nhất được gọi API từ trình duyệt |
| `VITE_API_URL` *(frontend)* | `http://localhost:8080/api` | Địa chỉ API, đặt trong `frontend/.env.local` |

Tham số kỹ thuật trong `application.yml`:

| Khóa | Giá trị | Căn cứ |
|---|---|---|
| `app.auth.so-lan-sai-toi-da` | 5 | Sai mật khẩu 5 lần liên tiếp thì khóa |
| `app.auth.thoi-gian-khoa-phut` | 15 | Khóa 15 phút |
| `app.jwt.expiration-hours` | 8 | Hạn token |
| `spring.servlet.multipart.max-file-size` | 20MB | CBR-24 |
| `spring.jpa.hibernate.ddl-auto` | `validate` | Schema chỉ do Flyway quản lý |

> **Cấu hình chấm điểm không nằm trong file cấu hình.** Trọng số chặng 30/70, trọng số α, tỷ lệ đồng chấm, khoảng rubric
> và hạn mức hướng dẫn đều lưu trong CSDL **theo từng đợt**, và chỉ sửa được trên màn *Đợt thực tập* (Quy định được rà
> soát định kỳ, Điều 26). Trong mã nguồn không có con số nào viết cứng; chỉ có migration seed chứa giá trị mặc định.

Muốn ghi đè cấu hình trên máy mình thì tạo `src/main/resources/application-<tên>.local.yml`. Các tệp `*.local.yml` và
`.env` đã nằm trong `.gitignore`.

### 3.6. Dùng MySQL cài sẵn thay cho Docker

Tạo CSDL và người dùng giống `docker-compose.yml`:

```sql
CREATE DATABASE qltt CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'qltt'@'localhost' IDENTIFIED BY 'qltt';
GRANT ALL PRIVILEGES ON qltt.* TO 'qltt'@'localhost';
```

Đặt múi giờ máy chủ MySQL là `+07:00` (hoặc để nguyên, vì kết nối JDBC đã ép `Asia/Ho_Chi_Minh`). MySQL phải chạy ở cổng 3306.
Nếu dùng cổng khác, truyền thẳng URL khi chạy:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.datasource.url=jdbc:mysql://localhost:3307/qltt"
```

### 3.7. Làm sạch, xem và dừng CSDL

| Việc | Lệnh |
|---|---|
| Dừng MySQL, **giữ** dữ liệu | `docker compose stop` |
| **Làm sạch toàn bộ** (xóa dữ liệu, Flyway nạp lại V1–V5 lần chạy backend kế tiếp) | `docker compose down -v` rồi `docker compose up -d` |
| Xóa tệp đã tải lên | Xóa thư mục `uploads/` ở gốc repo |
| Mở dòng lệnh MySQL | `docker exec -it qltt-mysql mysql -uqltt -pqltt qltt` |
| Kết nối bằng công cụ đồ họa (DBeaver, IntelliJ Database) | `localhost:3306`, CSDL `qltt`, `qltt` / `qltt` |

`down -v` không đảo ngược được. Mỗi lần tập demo xong nên làm sạch lại, vì bước 1 của kịch bản tạo đợt mới.

---

## 4. Tài khoản demo

**Mọi tài khoản seed dùng mật khẩu `Qltt@2026`.** Trong CSDL chỉ lưu chuỗi BCrypt. Tên đơn vị và tên người là hư cấu;
email của đơn vị có đuôi `.test`.

### 4.1. Giáo vụ và giảng viên

| Tài khoản | Họ tên | Ghi chú |
|---|---|---|
| `giaovu` | Nguyễn Thị Giáo Vụ | ADMIN (không có tài khoản tên `admin`) |
| `gv.tung` | Phạm Hữu Tùng | Giảng viên, hạn mức 8 sinh viên |
| `gv.lan` | Trần Thị Lan | Giảng viên, hạn mức 8 |
| `gv.minh` | Lê Quang Minh | Giảng viên, hạn mức 6 |
| `gv.hoa` | Đỗ Thu Hoà | Giảng viên, hạn mức 5, đang hướng dẫn 4 (dùng để demo vượt hạn mức) |

### 4.2. Cán bộ hướng dẫn tại ĐVHD

| Tài khoản | Họ tên | Đơn vị | Ghi chú |
|---|---|---|---|
| `cb.son` | Ngô Thanh Sơn | Sao Mai | Thành viên Tổ đánh giá của `sv.an` |
| `cb.trang` | Lý Thu Trang | Sao Mai | |
| `cb.quang` | Đinh Văn Quang | Hồng Hà | Đã nộp phiếu chặng 1 cho `sv.binh` |
| `cb.yen` | Phan Hải Yến | Hồng Hà | **Hạn mức 1 sinh viên** (demo chặn vượt hạn mức) |
| `cb.duc` | Tạ Minh Đức | Viện Thăng Long | Có hồ sơ `sv.dung` chờ xác nhận |
| `cb.phuong` | Lưu Thị Phương | Bình Minh | Đơn vị **chờ duyệt**, tài khoản **chưa kích hoạt**; chỉ dùng được sau khi giáo vụ phê duyệt đơn vị |

### 4.3. Sinh viên đợt `TTTN-2026-HK1` (đang thực hiện)

| Tài khoản | Họ tên | Trạng thái dựng sẵn |
|---|---|---|
| `sv.khanh` | Bùi Quốc Khánh | Dùng để đăng ký trực tiếp trên đợt mới tạo (demo bước 3) |
| `sv.linh` | Đặng Mỹ Linh | Như trên (CLC/STEM) |
| `sv.dung` | Phạm Thị Dung | Chờ ĐVHD xác nhận (cán bộ `cb.duc`) |
| `sv.giang` | Hoàng Văn Giang | Chờ phân công GVHD |
| `sv.mai` | Lương Thị Mai | Chờ phân công GVHD |
| `sv.ha` | Vũ Thu Hà | Đã phân `gv.lan`, chờ GVHD duyệt |
| `sv.cuong` | Lê Mạnh Cường | Đang thực tập: kế hoạch đã khóa, có nhật ký, tuần 8 chưa xác nhận |
| `sv.binh` | Trần Thị Bình | Chặng 1: cán bộ đã nộp, `gv.lan` mới lưu nháp |
| `sv.nga`, `sv.phat`, `sv.quan`, `sv.thu` | | Đang thực tập, chưa có Tổ (demo lập Tổ đánh giá) |
| `sv.an` | Nguyễn Văn An | Chờ đánh giá cuối kỳ: hai giảng viên của tổ đã nộp chặng 2, `cb.son` chưa nộp; có 08a, **chưa có 08b** |

### 4.4. Sinh viên đợt `TTTN-2025-HK2` (đã kết thúc, đã công bố)

Mười ca mẫu phủ các tình huống tính điểm; dùng để xem kết quả và thống kê:

| Tài khoản | Tình huống | HP | Kết luận |
|---|---|---|---|
| `sv.nam` | Ví dụ tính tay chuẩn (CLO 8,2 · 7,2 · 7,2 · 8,8 · 7,7 · 7,4 · 7,5) | 7,7 | Đạt |
| `sv.oanh` | Điểm thưởng 0,3 đẩy từ Mức 3 lên Mức 4 | 8,6 | Đạt |
| `sv.phong` | CLO2 = 3,0 (Mức 0) | 5,9 | Không đạt (b) |
| `sv.quyen` | CLC/STEM, CLO2 = 5,0 (Mức 1 < ngưỡng Mức 2) | 6,9 | Không đạt (b) |
| `sv.tai` | Chương trình Chuẩn, cùng CLO2 = 5,0 (đối chứng) | 6,9 | Đạt |
| `sv.uyen` | CLC/STEM giỏi | 9,1 | Đạt |
| `sv.vinh` | Hình thức nghiên cứu, thiếu *Sản phẩm nghiên cứu* | 7,7 | Không đạt (d) |
| `sv.xuan` | Thành viên tổ vắng (phiếu bị loại), có người thay | 7,0 | Đạt |
| `sv.thao` | HP Mức 1, vừa đủ | 4,7 | Đạt |
| `sv.toan` | HP < 4, CLO1 và CLO2 Mức 0 | 3,4 | Không đạt (b) + (c) |

Mỗi người dùng chỉ nên đăng nhập ở **một phiên trình duyệt riêng** (xem [mục 15](#15-xử-lý-sự-cố-thường-gặp)).

---

## 5. Hướng dẫn sử dụng theo vai trò

Giao diện chung: **menu trái** đổi theo vai trò. Trên thanh trên có **chuông thông báo**: số đỏ là việc mới, bấm vào thông
báo là mở đúng màn cần xử lý. Trang **Tổng quan** có các ô dẫn nhanh tới từng chức năng. Mọi thông báo lỗi hiện nguyên
văn tiếng Việt từ backend, lỗi nghiệp vụ có trích điều khoản của Quy định.

### 5.1. Giáo vụ (`ADMIN`)

| Menu | Làm được gì |
|---|---|
| **Tài khoản** | Tạo sinh viên / giảng viên / cán bộ kèm hồ sơ mở rộng trong một giao dịch. Mật khẩu ban đầu **chỉ hiện một lần**. Sửa thông tin, đổi chương trình đào tạo (Chuẩn / CLC-STEM, quyết định ngưỡng đạt CLO1–CLO2), đặt hạn mức GVHD (5–10), đặt lại mật khẩu, vô hiệu hóa / kích hoạt. Hệ thống không xóa tài khoản và chặn vô hiệu hóa người đang hướng dẫn |
| **Đơn vị hướng dẫn** | Thêm đơn vị, thêm cán bộ (≥ 3 năm kinh nghiệm), **phê duyệt** (kích hoạt tài khoản cán bộ trong cùng giao dịch), từ chối, loại khỏi danh mục. Xử lý đơn vị do sinh viên đề xuất |
| **Đợt thực tập** | Tạo đợt **đúng 8 tuần**. Hệ thống tự sinh 2 chặng và nhân bản 7 CLO, 35 mức rubric, 13 câu hỏi từ cấu hình mẫu. Sửa α, tỷ lệ đồng chấm, mô tả rubric (bị khóa khi đã có phiếu nộp). Chuyển trạng thái đợt; mở / đóng chặng thủ công |
| **Hồ sơ thực tập** | Xem mọi hồ sơ, lọc theo trạng thái, theo dõi kế hoạch / nhật ký / tiến độ / minh chứng / báo cáo của từng sinh viên. Chuyển hồ sơ sang *Gián đoạn* hoặc khôi phục (Đ15 k4) |
| **Phân công GVHD** | Tích nhiều sinh viên, chọn một giảng viên, phân công cả lô **trong một giao dịch**: vượt hạn mức thì không ai được phân. Đổi GVHD kèm lý do (bị chặn khi GV cũ đã nộp phiếu) |
| **Giám sát phiếu chấm** | Tiến độ chấm theo đợt / chặng, **mở lại phiếu** đã nộp (bắt buộc lý do, ghi nhật ký điểm cũ), cảnh báo hai bên lệch > 2,0 điểm |
| **Tổ đánh giá** | Thành lập tổ; bảng kiểm thành phần **theo từng sinh viên** báo ✓/✗ ngay khi chọn. Đặt giờ, địa điểm. Đánh dấu thành viên vắng mặt và bổ sung người thay |
| **Kết quả học phần** | Bảng TTTN-07 toàn đợt, **Tính lại**, **Xác nhận** (duyệt điểm thưởng), **Công bố**; xuất TTTN-07 ra Word |
| **Thống kê** | RP-01 kết quả toàn đợt · RP-02 tỷ lệ đạt từng CLO (mục tiêu ≥ 90%) · RP-03 tiến độ chấm · RP-04 minh chứng · RP-05 chỉ số tự nhận thức · RP-06 phản hồi 08b (ẩn danh); xuất Excel |
| **Hồ sơ cá nhân** | Sửa họ tên, email, điện thoại; đổi mật khẩu |

### 5.2. Giảng viên (`GIANG_VIEN`)

| Menu | Làm được gì |
|---|---|
| **Sinh viên hướng dẫn** | Danh sách sinh viên mình là GVHD. Mở một sinh viên để **phê duyệt / từ chối** hồ sơ đã được phân công (phê duyệt sinh khung kế hoạch và bảng tiến độ 8 tuần). Ở khối *Theo dõi thực tập*: xác nhận hoặc mở lại kế hoạch, xem nhật ký và **nhắc ghi nhật ký**, xem tiến độ và minh chứng, **xác nhận / mở lại báo cáo**, xem phản hồi |
| **Phiếu đánh giá** | Chặng 1: chấm 6 câu cho sinh viên mình hướng dẫn. Chặng 2: chấm 7 CLO cho sinh viên trong tổ. Chọn mức rubric rồi nhập điểm trong khoảng của mức, viết nhận xét chung, **Nộp phiếu** (nộp xong bị khóa). Chưa thấy điểm của bên kia cho tới khi cả hai cùng nộp |
| **Tổ đánh giá** | Xem các tổ mình tham gia: thành viên, sinh viên, giờ và địa điểm |
| **Kết quả học phần** | Rà TTTN-07 của sinh viên mình, nhập nhận xét, **đề xuất điểm thưởng** (≤ 0,5); xuất Word |
| **Hồ sơ cá nhân** | Như trên |

### 5.3. Cán bộ ĐVHD (`CAN_BO_DVHD`)

| Menu | Làm được gì |
|---|---|
| **Sinh viên hướng dẫn** | **Xác nhận tiếp nhận / từ chối** (kèm lý do) sinh viên đăng ký vào mình. Ở khối *Theo dõi thực tập*: xác nhận kế hoạch, **xác nhận từng dòng tiến độ tuần** hoặc yêu cầu bổ sung, xác nhận báo cáo, **gửi phiếu phản hồi 08a** |
| **Phiếu đánh giá** | Chấm chặng 1 và chặng 2 cho **chính sinh viên mình hướng dẫn**. Ô **CLO7 bị khóa** (chỉ GVHD chấm CLO7; backend cũng bỏ giá trị này và ghi nhật ký nếu bị gửi lên) |
| **Tổ đánh giá** | Xem tổ mình tham gia; chỉ chấm và xem được sinh viên mình hướng dẫn |
| **Kết quả học phần** | Xem kết quả của sinh viên mình |
| **Hồ sơ cá nhân** | Như trên |

### 5.4. Sinh viên (`SINH_VIEN`)

| Menu | Làm được gì |
|---|---|
| **Đăng ký thực tập** | Chọn hình thức (doanh nghiệp, nghiên cứu, khởi nghiệp, cộng đồng, nội bộ, quốc tế ≥ 6 tuần), đơn vị đã duyệt, cán bộ còn hạn mức, nhập đề tài → **Lưu nháp** → tích cam kết → **Gửi đăng ký**. Chưa có đơn vị thì bấm *Đề xuất đơn vị mới*. Thanh bước cho biết hồ sơ đang ở đâu; bị trả về thì sửa và gửi lại |
| **Kế hoạch học tập** | Điền 8 dòng tuần + dòng Tổng kết (mục tiêu, kết quả mong đợi, minh chứng) và gửi trong **5 ngày làm việc** (quá hạn vẫn nộp được, gắn nhãn *Nộp muộn*). Có đủ xác nhận của cán bộ và GVHD thì kế hoạch bị khóa |
| **Nhật ký thực tập** | Mỗi ngày một bản ghi; sửa được trong 7 ngày gần nhất |
| **Tiến độ tuần** | Cập nhật công việc, kết quả, % hoàn thành 0–100; dòng đã được cán bộ xác nhận thì bị khóa |
| **Minh chứng** | Tải lên tệp pdf, doc, docx, xls, xlsx, jpg, png, mp4, tối đa 20 MB. Bảng **Đủ / Thiếu** đối chiếu với danh mục bắt buộc của hình thức thực tập (Điều 4). Kế hoạch, nhật ký, báo cáo, 08a/08b do hệ thống tự ghi nhận, không phải tải lại |
| **Báo cáo TTTN-06** | Nộp pdf / docx ≤ 20 MB. Mỗi lần nộp là một phiên bản mới, không ghi đè. Báo cáo được cán bộ và GVHD xác nhận thì hồ sơ chuyển *Chờ đánh giá cuối kỳ* |
| **Phản hồi 08b** | Đánh giá mức hài lòng, tự đánh giá 7 CLO (xem thử **HPself**), trả lời câu tự luận. **Phải gửi 08b mới xem được kết quả** |
| **Kết quả của tôi** | Hiện khi kết quả **đã công bố** và đã gửi 08b: điểm 7 CLO, HP, mức, biểu đồ, 4 điều kiện công nhận, chỉ số tự nhận thức. Không hiển thị điểm của từng người chấm |
| **Hồ sơ cá nhân** | Như trên. Đổi mật khẩu xong bị đăng xuất, token cũ không dùng được nữa |

---

## 6. Vòng đời một hồ sơ thực tập

### 6.1. Luồng chính

| # | Ai | Việc | Trạng thái hồ sơ sau đó |
|---|---|---|---|
| 1 | Giáo vụ | Tạo đợt 8 tuần, kiểm Σα = 100, mở nhận đăng ký | — |
| 2 | Giáo vụ | Phê duyệt ĐVHD ⇒ kích hoạt tài khoản cán bộ | — |
| 3 | Sinh viên | Tạo hồ sơ, lưu nháp | `NHAP` |
| 4 | Sinh viên | Gửi đăng ký (kiểm một hồ sơ / đợt, hạn mức cán bộ ≤ 5, quốc tế ≥ 6 tuần) | `CHO_DVHD` |
| 5 | Cán bộ ĐVHD | Xác nhận tiếp nhận (tăng bộ đếm hạn mức) / từ chối ⇒ về `NHAP` | `CHO_GVHD` |
| 6 | Giáo vụ | Phân công GVHD (cả lô, hạn mức 5–10) | `CHO_GVHD` |
| 7 | GVHD | Phê duyệt ⇒ sinh kế hoạch (8 tuần + tổng kết) và bảng tiến độ 8 tuần / từ chối ⇒ về `NHAP`, giảm bộ đếm cán bộ | `DANG_THUC_TAP` |
| 8 | Sinh viên, cán bộ, GVHD | Kế hoạch, nhật ký, tiến độ tuần, minh chứng | `DANG_THUC_TAP` |
| 9 | Hệ thống | **Đầu tuần 4: mở chặng 1 (30%)**; GVHD và cán bộ mỗi người một phiếu 6 câu | `DANG_THUC_TAP` |
| 10 | Sinh viên → cán bộ → GVHD | Nộp báo cáo, đủ hai xác nhận | `CHO_DANH_GIA` |
| 11 | Giáo vụ | Lập Tổ đánh giá | `CHO_DANH_GIA` |
| 12 | Hệ thống | **Sau ngày kết thúc và đã nộp báo cáo: mở chặng 2 (70%)**; mỗi người chấm của sinh viên chấm 7 CLO | `CHO_DANH_GIA` |
| 13 | Hệ thống | **Đủ phiếu ⇒ tự tính điểm** | kết quả `DA_TINH` |
| 14 | Sinh viên / cán bộ | Gửi 08b / 08a | |
| 15 | GVHD | Rà TTTN-07, đề xuất điểm thưởng | |
| 16 | Giáo vụ | Xác nhận → Công bố | `HOAN_THANH` / `KHONG_HOAN_THANH` |

### 6.2. Máy trạng thái

```
Hồ sơ (TrangThaiHoSo)
  NHAP ──gửi──► CHO_DVHD ──ĐVHD xác nhận──► CHO_GVHD ──GVHD phê duyệt──► DANG_THUC_TAP
   ▲              │ từ chối (lý do)            │ từ chối (lý do, giảm đếm cán bộ)
   └──────────────┴────────────────────────────┘
  DANG_THUC_TAP ──báo cáo đủ 2 xác nhận──► CHO_DANH_GIA ──công bố──► HOAN_THANH | KHONG_HOAN_THANH
  (ADMIN) trạng thái đang chạy ◄──► GIAN_DOAN   (bất khả kháng, Đ15 k4)

Đợt          KHOI_TAO → DANG_NHAN_DANG_KY → DANG_THUC_HIEN → DA_KET_THUC
Chặng        CHUA_MO → DANG_MO → DA_DONG → DA_TONG_HOP
Phiếu        NHAP → DA_NOP ;  (ADMIN, có lý do) DA_NOP → MO_LAI → nộp lại → DA_NOP
Kết quả      CHUA_TINH → DA_TINH → DA_XAC_NHAN → DA_CONG_BO   (mở lại phiếu ⇒ về CHUA_TINH, tự tính lại)
ĐVHD         CHO_DUYET → DA_DUYET | TU_CHOI | DA_LOAI          (DA_LOAI chỉ chặn đăng ký mới)
Kế hoạch     NHAP → CHO_XAC_NHAN → DA_KHOA                     (GVHD mở lại được)
```

### 6.3. Tổ đánh giá chấm theo từng sinh viên

Một tổ chấm một **nhóm** sinh viên có thể đến từ nhiều đơn vị. **Người chấm chặng 2 của một sinh viên** gồm mọi giảng
viên không vắng mặt của tổ, cộng **cán bộ đã hướng dẫn chính sinh viên đó**. Cán bộ của đơn vị khác ngồi cùng tổ không
chấm và không xem sinh viên đó. Mẫu TTTN-05 in 3 bản cho mỗi sinh viên: GVHD, ủy viên đánh giá, cán bộ hướng dẫn.

Điều kiện kiểm khi lập tổ (Đ10 k3a), xét cho từng sinh viên:
- nhóm giảng viên ≥ 2 người và có GVHD của sinh viên;
- số người chấm (số giảng viên + 1 cán bộ) là **số lẻ, ≥ 3**;
- sinh viên có cán bộ của mình trong tổ;
- cán bộ nào trong tổ cũng hướng dẫn ít nhất một sinh viên của tổ.

---

## 7. Cách hệ thống tính điểm

Logic tính điểm nằm ở `service/scoring/ScoringService` và là **Java thuần**: không phụ thuộc Spring, không gọi CSDL. Mọi
điểm, trọng số, tỷ lệ dùng `BigDecimal`, cột CSDL là `DECIMAL`. Chỉ **làm tròn 0,1 (HALF_UP) ở bước cuối**.

### 7.1. Cấu hình mặc định (nhân bản riêng cho từng đợt)

| CLO | Tên | α (%) | ĐVHD / GVHD (%) | Nhóm năng lực | Câu chặng 1 | Chặng 2 |
|---|---|---|---|---|---|---|
| CLO1 | Áp dụng kiến thức chuyên môn | 20 | 30 / 70 | Kiến thức | C1 | ✓ |
| CLO2 | Phân tích và giải quyết vấn đề | 25 | 30 / 70 | Kiến thức | C4 | ✓ |
| CLO3 | Giao tiếp và trình bày | 10 | 30 / 70 | Kỹ năng | C6 | ✓ |
| CLO4 | Đạo đức nghề nghiệp và an toàn lao động | 10 | 70 / 30 | Thái độ | C2 | ✓ |
| CLO5 | Làm việc nhóm và phối hợp | 10 | 40 / 60 | Kỹ năng | C3 | ✓ |
| CLO6 | Sử dụng công cụ kỹ thuật, phần mềm | 15 | 50 / 50 | Kỹ năng | C5 | ✓ |
| CLO7 | Đánh giá tự thân, phát triển nghề nghiệp | 10 | 0 / 100 | Thái độ | — | ✓ (chỉ GVHD) |

Trọng số chặng: chặng 1 = 0,3, chặng 2 = 0,7. Rubric 5 mức (khoảng cố định, Khoa chỉ sửa mô tả hành vi):

| Mức | 0 | 1 | 2 | 3 | 4 |
|---|---|---|---|---|---|
| Khoảng điểm | [0; 4) | [4; 5,5) | [5,5; 7) | [7; 8,5) | [8,5; 10] |
| Điểm giữa (dùng cho HPself) | 2,00 | 4,75 | 6,25 | 7,75 | 9,25 |

### 7.2. Thuật toán (Điều 13–15)

1. **Trung bình trong nhóm trước**: với mỗi chặng *k* và mỗi CLO *i*, lấy trung bình các phiếu `DA_NOP` của nhóm ĐVHD
   (D̄) và của nhóm GVHD (Ḡ). Phiếu của thành viên vắng mặt bị loại.
2. **Áp tỷ lệ đồng chấm**: `S(i,k) = r_dvhd(i)·D̄ + r_gvhd(i)·Ḡ`. Nhóm có tỷ lệ > 0 mà không có phiếu ⇒ lỗi
   `THIEU_PHIEU_DVHD` / `THIEU_PHIEU_GVHD`.
3. **Gộp chặng có chuẩn hóa**: `CLO(i) = Σ w(k)·S(i,k) / Σ w(k)`, chỉ cộng trên các chặng **có đánh giá CLO đó**. CLO7 chỉ
   có ở chặng 2 nên `CLO7 = S(7,2)`, **không phải** `0,7 × S(7,2)`. CLO không được chấm ở chặng nào ⇒ `CLO_CHUA_DUOC_DANH_GIA`.
4. **Điểm học phần**: `HP = Σ α(i)·CLO(i) / 100 + điểm thưởng` (thưởng ≤ 0,5), chặn trần 10,0, làm tròn 0,1.
5. **Quy đổi mức** cho từng CLO và cho HP theo bảng rubric.
6. **Xét công nhận**: Đạt khi thỏa **cả bốn** điều kiện:
   - (a) tham gia đủ 2 chặng;
   - (b) CLO1 **và** CLO2 ≥ ngưỡng: Mức 1 với chương trình Chuẩn, **Mức 2** với CLC/STEM;
   - (c) HP ≥ Mức 1;
   - (d) đủ minh chứng bắt buộc theo hình thức thực tập.

   Không đạt thì luôn trả **danh sách đầy đủ lý do**.
7. **Nhóm năng lực** (TTTN-07 mục IV): Kiến thức = TB(CLO1, CLO2) · Kỹ năng = TB(CLO3, CLO5, CLO6) · Thái độ = TB(CLO4, CLO7).

Cảnh báo phụ: hai bên lệch nhau > 2,0 điểm ở cùng CLO, cùng chặng thì giáo vụ nhận cảnh báo (chỉ cảnh báo, không chặn).

### 7.3. Ví dụ tính tay (khớp ca `tinhDiemKhopViDuTinhTay`, sinh viên `sv.nam` / `sv.an`)

```
CLO1:  S(1,1) = 7,70   S(1,2) = 8,35
       CLO1 = 0,3 × 7,70 + 0,7 × 8,35 = 2,310 + 5,845 = 8,155   → hiển thị 8,2
CLO7:  chỉ có chặng 2  ⇒  CLO7 = S(7,2) = 7,5                   (không chuẩn hóa sẽ ra HP 7,4 — sai)
HP  =  Σ α·CLO / 100 tính trên CLO đầy đủ (chưa làm tròn) = 7,65475 → 7,7 (Mức 3)
Kết luận: Đạt (đủ 2 chặng, CLO1 Mức 3, CLO2 Mức 3, HP Mức 3, đủ minh chứng)
```

### 7.4. Các quyết định khi Quy định chưa nói rõ

| Vấn đề | Đang chọn |
|---|---|
| Quy đổi mức dùng điểm đã làm tròn hay điểm đầy đủ? | Điểm **đã làm tròn** (là điểm sinh viên nhìn thấy) |
| HP tính từ CLO đầy đủ hay CLO đã làm tròn? | Từ **CLO đầy đủ**, chỉ làm tròn ở bước cuối |
| Nhóm năng lực: TB cộng hay có trọng số? | **TB cộng** (TTTN-07 ghi "điểm trung bình nhóm") |
| Điều kiện (c) có nâng lên Mức 2 cho CLC/STEM? | **Không**; chỉ điều kiện (b) phân biệt chương trình |
| "5 ngày làm việc" có trừ ngày lễ? | Chỉ trừ thứ 7, chủ nhật |

Danh sách đầy đủ: `docs/01-nghiep-vu.md` mục 10.

---

## 8. API REST

### 8.1. Quy ước chung

- Gốc: `http://localhost:8080/api` (bản chạy thật: `http://221.121.0.89/api`).
- URL tiếng Anh, `snake_case`, đúng `docs/02-api.md` (ví dụ `/api/internship_records/{record_id}/submit`).
- Mọi endpoint trừ `POST /api/auth/login` cần header `Authorization: Bearer <JWT>`. Token có hạn 8 giờ.
- Mọi phản hồi, kể cả 401/403 sinh ra ở bộ lọc bảo mật, có **cùng một vỏ JSON**:

```json
{ "success": true,  "code": "OK", "message": "…", "data": { … } }
{ "success": false, "code": "QUOTA_EXCEEDED",
  "message": "Cán bộ Phan Hải Yến đã nhận đủ 1 sinh viên, vui lòng chọn cán bộ khác (Điều 7 khoản 2 điểm c)" }
{ "success": false, "code": "VALIDATION_ERROR", "message": "Dữ liệu nhập không hợp lệ",
  "errors": [ { "truong": "matKhauMoi", "thongDiep": "Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số" } ] }
```

Trường rỗng được bỏ khỏi JSON. `message` là tiếng Việt có dấu, hiển thị thẳng được lên giao diện; lỗi nghiệp vụ (`BUSINESS_RULE_VIOLATION`,
`QUOTA_EXCEEDED`…) có trích điều khoản.

### 8.2. Thử nhanh bằng dòng lệnh

**Git Bash / Linux:**

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"tenDangNhap":"giaovu","matKhau":"Qltt@2026"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')

curl -s http://localhost:8080/api/auth/me    -H "Authorization: Bearer $TOKEN"
curl -s http://localhost:8080/api/terms      -H "Authorization: Bearer $TOKEN"
```

**PowerShell:**

```powershell
$dn = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/login `
      -ContentType 'application/json' -Body '{"tenDangNhap":"giaovu","matKhau":"Qltt@2026"}'
$h  = @{ Authorization = "Bearer $($dn.data.token)" }
Invoke-RestMethod -Uri http://localhost:8080/api/auth/me -Headers $h
```

Phản hồi đăng nhập có `data.token`, `data.hetHan` (thời điểm hết hạn) và `data.nguoiDung` (thông tin, vai trò).

> Thử API trên CSDL dev sẽ làm thay đổi dữ liệu demo. Thử xong thì làm sạch lại ([3.7](#37-làm-sạch-xem-và-dừng-csdl)).

### 8.3. 15 mã lỗi

| Mã | HTTP | Khi nào |
|---|---|---|
| `VALIDATION_ERROR` | 400 | Dữ liệu vào không hợp lệ (kèm `errors` theo từng trường) |
| `BUSINESS_RULE_VIOLATION` | 400 | Vi phạm quy tắc nghiệp vụ, thông điệp kèm điều khoản |
| `UNAUTHORIZED` | 401 | Chưa đăng nhập, token sai / hết hạn / thuộc tài khoản bị vô hiệu hóa |
| `ACCESS_DENIED` | 403 | Sai vai trò, hoặc đúng vai trò nhưng không sở hữu dữ liệu |
| `RESOURCE_NOT_FOUND` | 404 | Không tìm thấy |
| `DUPLICATE_RESOURCE` | 409 | Trùng dữ liệu duy nhất |
| `RESOURCE_IN_USE` | 409 | Đang được tham chiếu, không xóa được |
| `RESOURCE_LOCKED` | 409 | Đã khóa, cần mở lại trước khi sửa |
| `QUOTA_EXCEEDED` | 409 | Vượt hạn mức GVHD / cán bộ ĐVHD |
| `THIEU_PHIEU_DVHD` | 409 | Thiếu phiếu của ĐVHD ở một chặng |
| `THIEU_PHIEU_GVHD` | 409 | Thiếu phiếu của GVHD ở một chặng |
| `CLO_CHUA_DUOC_DANH_GIA` | 409 | Một CLO không được chấm ở chặng nào |
| `FILE_TOO_LARGE` | 413 | Tệp > 20 MB |
| `UNSUPPORTED_FILE_TYPE` | 415 | Sai định dạng (kiểm cả đuôi tệp lẫn content-type) |
| `INTERNAL_ERROR` | 500 | Lỗi không xác định |

### 8.4. Nhóm endpoint

Danh sách đủ 102 endpoint kèm quyền và mô tả ở **`docs/02-api.md`**; khi chạy profile `dev` có thể xem trên Swagger.

| Nhóm | Endpoint | Đường dẫn chính |
|---|---|---|
| Xác thực, hồ sơ cá nhân | #1–#4 | `/api/auth/login`, `/me`, `/profile`, `/change_password` |
| Tài khoản | #5–#10 | `/api/users` |
| Sinh viên, giảng viên | #11–#16 | `/api/students`, `/api/lecturers` |
| ĐVHD, cán bộ | #17–#25 | `/api/host_organizations`, `/api/supervisors` |
| Đợt, chặng, CLO, rubric | #26–#38 | `/api/terms`, `/api/stages`, `/api/clos`, `/api/rubric_levels`, `/api/required_evidence_types` |
| Hồ sơ thực tập | #39–#47 | `/api/internship_records` |
| Phân công GVHD | #48–#51 | `/api/assignments` |
| Kế hoạch học tập | #52–#56 | `/api/study_plans` |
| Nhật ký, tiến độ, minh chứng | #57–#68 | `/api/logbooks`, `/api/weekly_progress`, `/api/evidences` |
| Phiếu đánh giá | #69–#76 | `/api/assessments` |
| Tổ đánh giá | #77–#81 | `/api/panels` |
| Kết quả học phần | #82–#88 | `/api/results` (`/calculate`, `/review`, `/confirm`, `/publish`, `/export`) |
| Báo cáo | #89–#93 | `/api/reports` |
| Phản hồi | #94–#97 | `/api/feedbacks` |
| Thống kê, nhật ký, thông báo | #98–#102 | `/api/statistics`, `/api/audit_logs`, `/api/notifications` |

### 8.5. Tệp tải lên và tải xuống

- Gửi bằng `multipart/form-data`, tối đa **20 MB**. Minh chứng nhận pdf, doc, docx, xls, xlsx, jpg, png, mp4; báo cáo chỉ
  nhận pdf, docx.
- Tệp lưu với **tên sinh ngẫu nhiên** trong `STORAGE_DIR`; tên gốc chỉ lưu trong CSDL. Thư mục `uploads/` không được phục vụ
  tĩnh: chỉ tải được qua `GET /api/evidences/{id}/file` (#67) và `GET /api/reports/{id}/file` (#91), đều có kiểm quyền.
- Xuất tệp: TTTN-07 dạng Word (#88), thống kê dạng Excel (#99).

---

## 9. Cơ sở dữ liệu và migration

### 9.1. 28 bảng trong 5 nhóm

Đặc tả từng cột ở **`docs/03-csdl.md`**. Tên bảng và cột là tiếng Việt không dấu, `snake_case`.

| Nhóm | Bảng |
|---|---|
| Người dùng, danh mục | `nguoi_dung`, `don_vi_huong_dan`, `sinh_vien`, `giang_vien`, `can_bo_dvhd` |
| Đợt và chuẩn đầu ra | `dot_thuc_tap`, `chang_danh_gia`, `chuan_dau_ra`, `muc_rubric`, `cau_hoi_danh_gia`, `loai_minh_chung_bat_buoc` |
| Quá trình thực tập | `ho_so_thuc_tap`, `phan_cong_gvhd`, `ke_hoach_hoc_tap`, `muc_ke_hoach`, `nhat_ky_thuc_tap`, `tien_do_tuan`, `minh_chung` |
| Đánh giá và kết quả | `to_danh_gia`, `to_danh_gia_ho_so`, `thanh_vien_to_danh_gia`, `phieu_danh_gia`, `diem_clo_chi_tiet`, `ket_qua_hoc_phan`, `bao_cao_thuc_tap`, `phan_hoi` |
| Hệ thống | `nhat_ky_he_thong`, `thong_bao` |

### 9.2. Migration Flyway (`src/main/resources/db/migration/`)

| Tệp | Nội dung |
|---|---|
| `V1__schema.sql` | Toàn bộ 28 bảng, khóa, ràng buộc duy nhất |
| `V2__seed_cau_hinh_mau.sql` | Đợt mẫu ẩn `MAU-QD207`: 7 CLO, 35 mức rubric, 13 câu hỏi, danh mục minh chứng bắt buộc. Tạo đợt mới là nhân bản từ đây |
| `V3__seed_tai_khoan_demo.sql` | Giáo vụ, 4 giảng viên, 8 sinh viên K67 |
| `V4__seed_kich_ban_demo.sql` | ĐVHD và cán bộ, đợt `TTTN-2025-HK2` (10 ca đã công bố), đợt `TTTN-2026-HK1` (dữ liệu dựng sẵn cho từng bước demo) |
| `V5__to_danh_gia_cham_theo_tung_sinh_vien.sql` | Sửa dữ liệu Tổ đánh giá theo nguyên tắc chấm theo từng sinh viên |

**Quy tắc bắt buộc:**
- **Không bao giờ sửa migration đã có.** CSDL trên VPS sống lâu dài; sửa tệp cũ thì Flyway báo sai checksum và backend
  không khởi động. Đổi schema hoặc dữ liệu bằng tệp mới `V6__mo_ta.sql`, `V7__…`.
- `ddl-auto=validate`: entity lệch schema thì backend dừng ngay khi khởi động.
- Dữ liệu đã phát sinh điểm chỉ **xóa mềm** (`da_xoa`, đổi trạng thái); điểm lưu `DECIMAL`; trạng thái lưu chuỗi enum.

### 9.3. Sinh và kiểm chứng dữ liệu mẫu

`V4` được sinh bằng `scripts/seed/gen_v4.py`. Script có bộ tính điểm `Decimal` sao từ `ScoringService` và tự assert kết
luận của từng ca. `scripts/seed/verify_v4.py` gọi chính API Java để tính lại và so từng cột với seed. Cách chạy ghi ở đầu
mỗi script. Luôn chạy trên **CSDL thử riêng** (script từ chối chạy trên CSDL `qltt`). V4 đã merge nên không sinh đè nữa.

---

## 10. Cấu trúc mã nguồn

```
CDTH-QLTT/
├── docker-compose.yml            MySQL 8 cho máy phát triển
├── Dockerfile                    Image backend (dùng khi triển khai)
├── pom.xml, mvnw, mvnw.cmd       Maven wrapper — không cần cài Maven
├── src/main/java/org/example/cdthqltt/
│   ├── CdthQlttApplication.java  Điểm khởi động
│   ├── common/                   ApiResponse, ErrorCode (15 mã), BusinessException, GlobalExceptionHandler
│   ├── config/                   SecurityConfig, CORS, OpenAPI, cấu hình lưu trữ
│   ├── security/                 JwtService, JwtAuthFilter, CurrentUser, SecurityUtils
│   ├── entity/  entity/enums/    28 entity tiếng Việt không dấu (HoSoThucTap, PhieuDanhGia…) + enum trạng thái
│   ├── repository/               Spring Data JPA
│   ├── dto/<module>/             record Request / Response theo module (auth, record, assessment, result…)
│   ├── service/                  Nghiệp vụ + kiểm quyền sở hữu + @Transactional (mỗi UC một service chính)
│   ├── service/scoring/          ScoringService, RubricUtils — Java thuần, không Spring, không CSDL
│   ├── service/storage/          FileStorageService — kiểm đuôi + content-type, tên uuid
│   ├── service/export/           Xuất Word TTTN-07, Excel thống kê (Apache POI)
│   ├── scheduler/                MoChangScheduler — mở chặng theo lịch, 00:05 hằng ngày
│   ├── util/                     NgayLamViecUtils (5 ngày làm việc)…
│   └── controller/               18 controller mỏng: @Valid → service → ApiResponse
├── src/main/resources/
│   ├── application.yml, application-dev.yml
│   └── db/migration/             V1 … V5
├── src/test/java/…               JUnit 5 (xem mục 11)
├── frontend/
│   ├── Dockerfile, nginx.conf    Image frontend: build Vite rồi phục vụ bằng Nginx
│   ├── .env.example              Mẫu VITE_API_URL
│   └── src/
│       ├── api/                  client.ts (axios DUY NHẤT, chuẩn hóa lỗi ApiError) + một tệp mỗi module
│       ├── auth/                 AuthContext (JWT trong localStorage), RequireRole (chặn route theo vai trò)
│       ├── components/           StatusBadge, ErrorAlert, ConfirmDialog, NotificationBell, RubricLevelPicker…
│       ├── layouts/              AppLayout (menu trái + chuông), AuthLayout
│       ├── pages/<module>/       Các màn SCR-xx
│       ├── types/                Kiểu TypeScript khớp DTO backend
│       ├── utils/                format (7,7 · dd/MM/yyyy), nhãn enum, tải tệp
│       ├── menu.ts               Danh mục màn hình theo 4 vai trò — App sinh route + menu từ đây
│       └── styles.css            CSS toàn ứng dụng, biến màu ở :root
├── deploy/                       docker-compose.prod.yml, deploy.sh, known_hosts (dùng cho VPS)
├── scripts/seed/                 gen_v4.py, verify_v4.py
├── .github/workflows/ci-cd.yml   CI/CD
└── docs/                         Tài liệu (mục 16)
```

---

## 11. Kiểm thử

Mục tiêu không phải % phủ code. Kiểm thử cần chứng minh hai điều: **bộ máy tính điểm đúng Quy định** và **ma trận phân
quyền không có lỗ hổng**.

### 11.1. Lệnh chạy

```powershell
docker compose up -d                                    # CdthQlttApplicationTests cần MySQL thật
.\mvnw.cmd test                                         # toàn bộ
.\mvnw.cmd test "-Dtest=ScoringServiceTest"             # chỉ bộ tính điểm — không cần MySQL, chạy < 1 giây
```

Git Bash: `./mvnw test`, `./mvnw test -Dtest=ScoringServiceTest`. Báo cáo chi tiết ở `target/surefire-reports/`.

### 11.2. Các lớp test (35 ca)

| Lớp | Số ca | Kiểm gì |
|---|---|---|
| `service/scoring/ScoringServiceTest` | 16 | Thuật toán tính điểm, dữ liệu tính tay ghi trong comment |
| `service/ToDanhGiaThanhPhanTest` | 7 | Thành phần Tổ đánh giá theo từng sinh viên |
| `service/KetQuaPhieuConDuocTinhTest` | 4 | Phiếu nào còn được tính khi đổi GVHD, thành viên vắng / không thuộc tổ |
| `util/NgayLamViecUtilsTest` | 4 | Hạn 5 ngày làm việc khi bắt đầu thứ 2, 5, 6, 7 |
| `service/DotThucTapThoiLuongTest` | 3 | Đợt đúng 8 tuần; cho gia hạn, không cho rút ngắn |
| `CdthQlttApplicationTests` | 1 | Ứng dụng khởi động được, Flyway nạp V1–V5 sạch, entity khớp schema |

Các ca của `ScoringServiceTest`:

| Ca | Kiểm |
|---|---|
| `tinhDiemKhopViDuTinhTay` | Ví dụ chuẩn: CLO1 = 8,2 … HP = 7,7, Đạt |
| `clo7ChiCoChang2DuocChuanHoaTrongSo` | CLO7 = S₇,₂ chứ không phải 0,7 × S₇,₂ |
| `trungBinhTrongNhomTruocKhiApTyLe` | Tổ có 2 GV + 1 ĐVHD: lấy trung bình nhóm GV trước, không chia đều cho 3 người |
| `thanhVienVangMatBiLoaiKhoiTrungBinh` | Phiếu của người vắng không vào phép tính |
| `thieuPhieuDvhdNemLoi` | Chặng 1 thiếu phiếu ĐVHD ⇒ `THIEU_PHIEU_DVHD` |
| `vangMatLamTrongNhomDvhdNemLoi` | Cán bộ duy nhất vắng ⇒ `THIEU_PHIEU_DVHD` |
| `cloKhongDuocDanhGiaONaoNemLoi` | Bỏ CLO7 ở chặng 2 ⇒ `CLO_CHUA_DUOC_DANH_GIA` |
| `diemThuongBiChanTran10` | HP 9,8 + thưởng 0,5 ⇒ 10,0 |
| `nguongDatKhacNhauChoChuanVaClcStem` | Cùng CLO2 = 5,0: Chuẩn đạt, CLC/STEM không đạt |
| `khongDatTraDuLyDo` | Thiếu minh chứng + CLO1 Mức 0 ⇒ trả đủ 2 lý do |
| `xacDinhMucTaiBienKhoang` | 3,99→0 · 4,0→1 · 5,5→2 · 7,0→3 · 8,5→4 · 10→4 |
| `lamTronChiOBuocCuoi` | Làm tròn CLO trước rồi mới tính HP sẽ ra kết quả khác |
| `canhBaoLechDiemTren2` | Hai bên lệch > 2,0 ⇒ có cảnh báo |
| `diemDvhdChoClo7BiBoQua` | Cán bộ gửi điểm CLO7 ⇒ bị bỏ qua |
| `cloChiMotChangCoCanhBao` | CLO chỉ được chấm một lần ⇒ cảnh báo (vẫn tính) |
| `hpSelfDungDiemGiuaKhoang` | HPself dùng điểm giữa khoảng của mức tự đánh giá |

### 11.3. Kiểm thử phân quyền

Mỗi endpoint được kiểm theo ma trận 4 vai trò: **đúng vai trò → 2xx**, **sai vai trò → 403**. Endpoint "chỉ xem của mình"
thêm ca **đúng vai trò nhưng dữ liệu của người khác → 403**. Bộ Postman collection theo 4 vai trò đang được hoàn thiện.
Thử tay nhanh:

| Thử | Kết quả đúng |
|---|---|
| Đăng nhập `sv.an`, mở `/records/<id của sinh viên khác>` | Không có quyền (403) |
| `cb.son` mở `/host-orgs` | Trang 403 |
| Giảng viên mở phiếu của cán bộ khi mình chưa nộp | 403 cho tới khi cả hai cùng nộp |
| `cb.quang` mở hồ sơ sinh viên của đơn vị khác trong cùng tổ | 403 |
| Đổi mật khẩu rồi gọi API bằng token cũ | 401 |
| Sai mật khẩu 5 lần | Khóa 15 phút, thông báo không nói rõ sai tên hay sai mật khẩu |

### 11.4. CI

Mỗi push và pull request đều chạy `./mvnw test` trên MySQL 8 thật, kèm `npm run build` (kiểm kiểu + build) cho frontend.
Test đỏ thì không build image và không triển khai.

---

## 12. Kịch bản demo

Kịch bản đầy đủ từng cú bấm, kèm câu nói cho từng bước: **`docs/06-kich-ban-demo.md`** (khoảng 12–15 phút).

### 12.1. Chuẩn bị (trước giờ demo 15 phút)

1. Bật Docker Desktop, làm sạch CSDL: `docker compose down -v` → `docker compose up -d`.
2. `.\mvnw.cmd spring-boot:run`, đợi dòng `Started CdthQlttApplication`.
3. `npm --prefix frontend run dev`, mở http://localhost:5173. Hoặc dùng bản chạy thật http://221.121.0.89.
4. Mỗi vai trò một **phiên trình duyệt tách biệt**: Edge thường · Edge InPrivate · Chrome thường · Chrome ẩn danh (hoặc
   mỗi vai trò một profile). Đăng nhập sẵn giáo vụ, giảng viên, cán bộ, sinh viên.
5. Chạy sẵn `.\mvnw.cmd test "-Dtest=ScoringServiceTest"` để mở ra khi được hỏi về độ chính xác của điểm.

### 12.2. 12 bước

| # | Vai trò | Thao tác | Điểm cần nói |
|---|---|---|---|
| 1 | `giaovu` | Tạo đợt `TTTN-2027-HK1` → tự sinh 2 chặng, 7 CLO, 35 mức, 13 câu → mở nhận đăng ký | Cấu hình chấm đọc từ CSDL của đợt, không viết cứng |
| 2 | `giaovu` | Phê duyệt ĐVHD *Bình Minh* → hiện tài khoản `cb.phuong` + mật khẩu ban đầu | Duyệt + kích hoạt tài khoản trong một giao dịch |
| 3 | `sv.linh`, `sv.khanh`, `cb.yen` | Linh lưu nháp; Khánh gửi, `cb.yen` xác nhận; Linh gửi ⇒ bị chặn vượt hạn mức | Hạn mức đếm động, chỉ tính khi cán bộ đã xác nhận |
| 4 | `cb.duc` | Bấm chuông → xác nhận tiếp nhận `sv.dung` | Hồ sơ sang chờ GVHD, giáo vụ nhận thông báo |
| 5 | `giaovu` | Phân công Giang + Mai cho Đỗ Thu Hoà (4/5) ⇒ cả lô bị hủy; chọn Lê Quang Minh ⇒ được | Một giao dịch cho cả lô |
| 6 | `gv.lan` | Phê duyệt Vũ Thu Hà ⇒ sinh 9 dòng kế hoạch + 8 dòng tiến độ | |
| 7 | `sv.cuong` | Ghi nhật ký, tải minh chứng, xem bảng Đủ / Thiếu | Minh chứng hệ thống tự ghi nhận |
| 8 | `gv.lan` | Mở phiếu chặng 1 của Trần Thị Bình: không thấy điểm cán bộ → nộp ⇒ giờ mới thấy | Chặn ở service, không chỉ ẩn trên giao diện |
| 9 | `giaovu` | Lập Tổ đánh giá; thêm người thứ 4 ⇒ ✗ số chẵn; bỏ ra ⇒ ✓ | Chấm theo từng sinh viên, Đ10 k3a |
| 10 | `sv.an`, `cb.son` | An gửi 08b trước; `cb.son` chấm chặng 2 (CLO7 bị khóa) 8·7·7·9·8·8 → nộp ⇒ tự tính điểm | Cán bộ không chấm CLO7 |
| 11 | `giaovu`, `gv.tung` | TTTN-07 của An: HP 7,7, Đạt; đối chiếu tờ tính tay; đề xuất thưởng → xác nhận → công bố → xuất Word | Chuẩn hóa CLO7, làm tròn bước cuối |
| 12 | `sv.an`, `giaovu` | Sinh viên xem kết quả (không có điểm từng người chấm); giáo vụ xem thống kê, xuất Excel | |

Nếu quên bước 08b, kết quả của An ra *Không đạt (d)*. Khi đó cho sinh viên gửi 08b, màn TTTN-07 báo dữ liệu đã đổi, bấm
**Tính lại** sẽ ra Đạt.

---

## 13. Triển khai và CI/CD

Chi tiết vận hành: **`docs/05-trien-khai.md`**.

### 13.1. Luồng tự động (`.github/workflows/ci-cd.yml`)

```
push main ─┬─ backend-test     ./mvnw test trên MySQL 8 thật
           └─ frontend-build   npm ci + tsc + vite build
                     │ cả hai xanh
                     ▼
               images          build 2 image, đẩy lên GHCR (tag latest + mã commit)
                     │
                     ▼
               deploy          SSH vào VPS → VPS đang chạy bản mới hơn thì bỏ qua
                               → chép docker-compose + deploy.sh → kéo image backend + frontend (thử lại tối đa 3 lần)
                               → up -d → đợi /api/auth/me trả 401 (đã sẵn sàng)
```

- Pull request chỉ chạy hai job đầu, không triển khai.
- Hai lần push sát nhau không làm VPS lùi về bản cũ: commit cũ tới lượt deploy sau commit mới sẽ được bỏ qua.
- Commit **chỉ đổi tài liệu** (`docs/**`, `*.md`) không kích hoạt CI/CD.
- Push lên `main` mất khoảng 5–8 phút mới lên VPS; backend gián đoạn khoảng 30–60 giây. **Đang demo thì đừng push.**
- Có thể chạy lại triển khai mà không cần commit: GitHub › Actions › CI/CD › *Run workflow*.

### 13.2. Trên VPS

| Container | Vai trò |
|---|---|
| `frontend` | Nginx cổng 80: trả bản build React, chuyển `/api/` sang backend, giới hạn tải lên 21 MB và trả `FILE_TOO_LARGE` dạng JSON |
| `backend` | Profile `prod` (tắt Swagger), `-Xmx448m`, tệp tải lên ở volume `uploads` |
| `mysql` | MySQL 8, **không mở cổng 3306 ra ngoài**, dữ liệu ở volume `mysql-data` |

Bí mật (mật khẩu MySQL, `JWT_SECRET`) nằm trong `~/qltt/.env` trên VPS và được sinh ngẫu nhiên tại chỗ; repo và GitHub
không chứa bí mật này. Trên GitHub chỉ có secret `VPS_SSH_KEY`.

```bash
ssh deploy@221.121.0.89
cd ~/qltt
docker compose ps                                   # trạng thái
docker compose logs -f backend                      # log
cat .ban-dang-chay                                  # đang chạy commit nào
IMAGE_TAG=<mã commit cũ> docker compose up -d       # quay về bản cũ
```

> CSDL trên VPS đang giữ dữ liệu demo đã chuẩn bị riêng (các mốc đợt `TTTN-2026-HK1` được dời cho khớp ngày demo), nên
> **không** làm sạch VPS bằng `docker compose down -v`.

### 13.3. Chạy bản sản phẩm trên máy bằng Docker

Dùng để thử đúng cấu hình như trên VPS (Nginx + backend `prod` + MySQL):

```bash
docker build -t ghcr.io/hoanggiabaoo/cdth-qltt-backend:local .
docker build -t ghcr.io/hoanggiabaoo/cdth-qltt-frontend:local frontend

mkdir -p ~/qltt-local && cp deploy/docker-compose.prod.yml ~/qltt-local/docker-compose.yml
cd ~/qltt-local
cat > .env <<EOF
MYSQL_ROOT_PASSWORD=$(openssl rand -hex 16)
DB_PASSWORD=$(openssl rand -hex 16)
JWT_SECRET=$(openssl rand -base64 48)
PUBLIC_ORIGIN=http://localhost
IMAGE_TAG=local
EOF
docker compose up -d                                # mở http://localhost (cổng 80 phải trống)
```

---

## 14. Quy ước phát triển

### 14.1. Năm điều không thương lượng

| Quy tắc | Vì sao |
|---|---|
| Điểm, trọng số, tỷ lệ dùng **`BigDecimal`**, không `double` / `float` | `double` làm 8,15 thành 8,1 thay vì 8,2; CSDL cũng là `DECIMAL` |
| **Không viết cứng cấu hình chấm** (30/70, α, tỷ lệ đồng chấm, rubric, hạn mức) | Quy định được cập nhật định kỳ (Đ26); mọi giá trị đọc từ CSDL của đợt |
| **Kiểm quyền sở hữu ở service**, không chỉ `@PreAuthorize` | Ngăn sinh viên A đọc hồ sơ sinh viên B bằng cách gõ id |
| Thao tác ghi nhiều bảng nằm trong **một `@Transactional`** | Tạo tài khoản + hồ sơ, phân công cả lô, phê duyệt ĐVHD + tạo tài khoản: hỏng giữa chừng thì hoàn tác hết |
| **Không xóa vật lý** dữ liệu đã phát sinh điểm | Đ16 k1; chuyển trạng thái hoặc `da_xoa = true` |

Thêm:
- `BigDecimal` tạo từ chuỗi (`new BigDecimal("0.3")`). Phép chia luôn kèm `MathContext.DECIMAL64`. Chỉ làm tròn ở bước
  cuối bằng `setScale(1, RoundingMode.HALF_UP)`. So sánh bằng `compareTo`.
- Mọi thay đổi ảnh hưởng điểm đều ghi `nhat_ky_he_thong`: nộp / mở lại phiếu, tính lại (HP trước/sau), đổi GVHD, sửa trọng
  số, điểm thưởng, xác nhận, công bố.
- Controller mỏng: `@Valid` → service → `ApiResponse`. **Không trả entity** ra ngoài; luôn map sang DTO `record` (không lộ
  `matKhauHash`, `soLanSai`, `khoaDen`).

### 14.2. Đặt tên

Thiết kế (class diagram, CSDL) dùng **tiếng Việt không dấu**, API dùng **tiếng Anh**. Giữ như vậy để đối chiếu một–một với
tài liệu thiết kế.

| Đối tượng | Quy ước | Ví dụ |
|---|---|---|
| Bảng, cột | `snake_case` tiếng Việt, đúng `docs/03-csdl.md` | `ho_so_thuc_tap`, `trong_so_alpha` |
| Entity, field | PascalCase / camelCase tiếng Việt, đúng `Class_Diagram.pdf` | `HoSoThucTap.trongSoAlpha` |
| Enum | Đúng tên thiết kế, `@Enumerated(EnumType.STRING)` | `TrangThaiHoSo.CHO_DVHD` |
| Service, method nghiệp vụ | Tiếng Việt như class diagram | `HoSoThucTapService.guiDangKy()` |
| URL | Tiếng Anh `snake_case`, đúng `docs/02-api.md` | `/api/internship_records/{record_id}/submit` |
| DTO | `record` trong `dto/<module>/`, hậu tố `Request` / `Response` | `GuiDangKyRequest` |
| Comment | Tiếng Việt có dấu, trả lời **vì sao**, trích điều khoản | `// Đ15 k3b: chỉ CLO1, CLO2 là điều kiện công nhận` |
| Thông điệp lỗi | Tiếng Việt có dấu, lỗi nghiệp vụ kèm điều khoản, không ghi mã nội bộ | `… (Điều 7 khoản 2 điểm c)` |

### 14.3. Frontend

- Gọi API **chỉ qua** `frontend/src/api/client.ts`, mỗi module một tệp `api/<module>.ts`, mỗi endpoint một hàm.
- Lỗi chuẩn hóa thành `ApiError(code, message, errors)`; component hiển thị nguyên văn `message`, lỗi trường gắn dưới từng ô.
  Giao diện không tự kiểm quy tắc nghiệp vụ, backend mới là nơi quyết định.
- Gặp 401 (trừ lúc đăng nhập) thì xóa token và quay về `/login?hetPhien=1`.
- Thêm màn mới: khai báo ở `menu.ts` (mục trên menu) hoặc `TRANG_CON` trong `App.tsx` (trang con); kiểu ở
  `types/<module>.ts` khớp DTO; CSS thêm thành một khối có tiêu đề ở cuối `styles.css`.
- Hiển thị số kiểu Việt Nam: `7,7`, ngày `dd/MM/yyyy`. Chữ hiển thị không chứa mã nội bộ (UC, CBR, số endpoint).

### 14.4. Git

- `main` luôn biên dịch và chạy được. **Mỗi push lên `main` là một lần triển khai** (trừ commit chỉ đổi tài liệu).
- Trước khi push: `.\mvnw.cmd compile` (đụng `service/scoring/` thì chạy `test`), đụng frontend thì
  `npm --prefix frontend run build`.
- Commit theo **Conventional Commits, tiếng Anh**, subject viết mệnh lệnh, chữ thường, ≤ 72 ký tự, mã UC / CBR / endpoint
  để trong ngoặc cuối:

```
feat(assessment): hide the other grader's scores until both have submitted (UC08)
fix(scoring): normalize stage weights for CLOs assessed in one stage only (CBR-18)
build(db): add V6 migration for evidence type codes
```

| Type | Khi nào |
|---|---|
| `feat` / `fix` / `refactor` / `test` | Chức năng mới / sửa lỗi / đổi cấu trúc / test |
| `docs` | Chỉ `docs/` hoặc comment |
| `build` | `pom.xml`, `application*.yml`, `docker-compose.yml`, `package.json`, migration |
| `chore` | `.gitignore`, dọn dẹp |

Scope trùng tên module: `auth` `user` `host-org` `term` `record` `assignment` `study-plan` `logbook` `progress` `evidence`
`assessment` `panel` `scoring` `result` `report` `feedback` `stats` `audit` `notification` `db` `ui`.

**Không commit**: `target/`, `frontend/node_modules/`, `frontend/dist/`, `uploads/`, `.env`, `*.local.yml`, mật khẩu hoặc
JWT secret thật, tệp Office tạm `~$*`.

### 14.5. Hoàn thành một endpoint nghĩa là

Biên dịch được · chạy đúng với vai trò đúng **và** bị chặn với vai trò sai · mọi nhánh lỗi trong đặc tả UC trả đúng mã lỗi ·
ghi nhật ký / gửi thông báo nếu đặc tả yêu cầu · có màn hình gọi được.

---

## 15. Xử lý sự cố thường gặp

| Hiện tượng | Nguyên nhân và cách xử lý |
|---|---|
| `docker compose up` báo `port 3306 is already allocated` / `bind: Only one usage of each socket address` | Máy đã có MySQL cài sẵn chiếm cổng 3306. Dừng dịch vụ đó (PowerShell quyền admin: `Get-Service *mysql*` rồi `Stop-Service MySQL80`), hoặc dùng luôn MySQL đó theo [3.6](#36-dùng-mysql-cài-sẵn-thay-cho-docker) |
| Backend báo `Communications link failure` / `Connection refused` | MySQL chưa chạy hoặc chưa *healthy*. Kiểm `docker compose ps`, đợi vài giây rồi chạy lại |
| `Access denied for user 'qltt'` | Volume cũ được tạo với mật khẩu khác. `docker compose down -v` rồi `up -d` (mất dữ liệu dev) |
| `FlywayValidateException … checksum mismatch` | Có migration cũ bị sửa. Hoàn tác tệp đó (`git checkout -- src/main/resources/db/migration/`). Trên máy dev có thể `down -v` để nạp lại từ đầu |
| `Schema-validation: missing table / wrong column type` | Entity lệch schema. Thêm migration mới, không bật `ddl-auto=update` |
| `app.jwt.secret phải dài ít nhất 32 byte` | Chạy profile khác `dev` mà chưa đặt `JWT_SECRET`, hoặc chuỗi quá ngắn |
| Trình duyệt báo lỗi **CORS** | Frontend không chạy ở `http://localhost:5173`, hoặc backend đặt `CORS_ORIGIN` khác |
| `Port 5173 is already in use` | Một Vite khác đang chạy. Tắt nó đi (`strictPort` không tự đổi cổng vì CORS chỉ mở cho 5173) |
| Giao diện báo "Không kết nối được máy chủ" | Backend chưa chạy hoặc `VITE_API_URL` sai cổng. Sửa `frontend/.env.local` rồi khởi động lại `npm run dev` |
| Đăng nhập người thứ hai làm người thứ nhất **bị đổi tên** | Token lưu trong `localStorage`, mọi tab và mọi cửa sổ ẩn danh **của cùng một trình duyệt** dùng chung một chỗ lưu. Mỗi vai trò dùng một trình duyệt hoặc một profile riêng |
| Đăng nhập báo tài khoản bị khóa | Sai mật khẩu 5 lần ⇒ khóa 15 phút. Đợi hết thời gian, hoặc trên CSDL dev: `UPDATE nguoi_dung SET so_lan_sai = 0, khoa_den = NULL WHERE ten_dang_nhap = '…';` |
| `cb.phuong` không đăng nhập được | Đúng thiết kế: đơn vị Bình Minh chưa được duyệt nên tài khoản chưa kích hoạt. Giáo vụ phê duyệt đơn vị trước |
| Tải tệp báo `FILE_TOO_LARGE` / `UNSUPPORTED_FILE_TYPE` | Tệp > 20 MB, hoặc sai định dạng. Đổi đuôi `.exe` thành `.pdf` cũng bị chặn vì content-type không khớp |
| Sinh viên không thấy kết quả | Kết quả chưa được **công bố**, hoặc sinh viên chưa gửi **phiếu 08b** |
| Chặng không tự mở | Lịch mở chặng chạy 00:05 hằng ngày. Giáo vụ có thể mở thủ công trong *Đợt thực tập* (hệ thống vẫn kiểm điều kiện mở) |
| IntelliJ báo lỗi getter/setter không tồn tại | Bật *Annotation processing* (Lombok), xem [3.4](#34-chạy-trong-intellij-idea) |
| `./mvnw: Permission denied` (Git Bash / Linux) | `chmod +x mvnw`, hoặc chạy `sh mvnw …` |
| `CdthQlttApplicationTests` lỗi khi `mvnw test` | Chưa bật MySQL. `docker compose up -d` rồi chạy lại; riêng `ScoringServiceTest` không cần MySQL |

---

## 16. Tài liệu dự án

| Tệp | Nội dung |
|---|---|
| `docs/01-nghiep-vu.md` | Bản rút gọn nghiệp vụ: 24 quy tắc CBR, 15 mã lỗi, máy trạng thái, cấu hình CLO, minh chứng, điểm mấu chốt từng UC, **điểm cần xác nhận** |
| `docs/02-api.md` | Đặc tả 102 endpoint (sinh từ Excel thiết kế, không sửa tay) |
| `docs/03-csdl.md` | Đặc tả 28 bảng (sinh từ Excel thiết kế, không sửa tay) |
| `docs/04-ke-hoach.md` | Phân công hai người, cấu trúc mã nguồn, hợp đồng hàm, lịch 6 tuần, thứ tự cắt khi chậm |
| `docs/05-trien-khai.md` | CI/CD, VPS, vận hành bản chạy thật |
| `docs/06-kich-ban-demo.md` | Kịch bản demo 12 bước theo từng cú bấm, câu hỏi thử trực tiếp |
| `docs/07-ca-kiem-thu.md` | Thiết kế ca kiểm thử từ đặc tả: ca theo UC, ca tính điểm, ma trận phân quyền 102 endpoint, kết quả chạy |
| `docs/TIEN-DO.md` | Tiến độ hiện tại, việc tiếp theo, ghi chú bàn giao từng màn |

Tài liệu gốc trong `docs/tai-lieu-goc/`. **Khi bản tóm tắt mâu thuẫn với tài liệu gốc thì tài liệu gốc thắng.**

| Tệp | Nội dung |
|---|---|
| `Quy định Tổ chức và Đánh giá TTTN HUCE_kèm QĐ207_ 23012026.pdf` | Quy định gốc, nguồn của mọi điều khoản được trích |
| `PROJECT-PROPOSAL-QuanLyThucTap-HUCE.docx` | Đề xuất đề tài |
| `BAO-CAO-PHAN-TICH-HE-THONG-QLTT-v1.0.docx` | Báo cáo phân tích: đặc tả 13 UC (luồng chính, nhánh, quy tắc) |
| `QLTT-ThietKe-API-CSDL.xlsx` | Thiết kế API và CSDL (nguồn sinh `docs/02`, `docs/03`) |
| `Class_Diagram.pdf` | Biểu đồ lớp (nguồn tên entity, field, enum) |

---

## 17. Nhóm thực hiện

Nhóm 29, học phần Chuyên đề Tổng hợp, Trường Đại học Xây dựng Hà Nội. GVHD: **Phạm Hữu Tùng**.

| Thành viên | Phụ trách |
|---|---|
| **Hoàng Gia Bảo** (A) | Nền tảng (bảo mật JWT, `ApiResponse`, 15 mã lỗi, nhật ký hệ thống, thông báo) · UC01 tài khoản · UC03 đợt và cấu hình chấm · **UC08, UC09, UC10 lõi đánh giá và tính điểm** · UC13 thống kê · CI/CD |
| **Trần Đức Văn** (B) | Khung frontend · UC02 ĐVHD · UC04 đăng ký · UC05 phân công · UC06 kế hoạch · UC07 nhật ký, tiến độ, minh chứng · UC11 báo cáo · UC12 phản hồi · dữ liệu mẫu V4 |

Mỗi người làm cả backend lẫn màn hình của các UC mình phụ trách. Phân công chi tiết theo endpoint, bảng và màn hình ở
`docs/04-ke-hoach.md` mục 2.
