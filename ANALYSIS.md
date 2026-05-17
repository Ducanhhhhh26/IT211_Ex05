# Phân tích thiết kế Web Service "Thần đèn"

## 1) Mục tiêu nghiệp vụ
- Cung cấp 3 API endpoint đại diện cho 3 loại điều ước khác nhau.
- Tổng số lượt điều ước tối đa là 3 (dùng chung cho tất cả endpoint điều ước).
- Ghi nhận lịch sử các yêu cầu (thành công và bị từ chối).
- Trả lỗi nghiệp vụ rõ ràng bằng JSON với HTTP status phù hợp.

## 2) Thiết kế API

### 2.1 Điều ước 1: Tạo item mới
- **Endpoint:** `POST /api/genie/wishes/items`
- **Ý nghĩa:** Người dùng xin tạo một item.
- **Input JSON:** `{ "name": "..." }`
- **Kết quả thành công:** `200 OK` + dữ liệu item vừa tạo.

### 2.2 Điều ước 2: Cập nhật trạng thái item
- **Endpoint:** `PATCH /api/genie/wishes/items/{id}/status`
- **Ý nghĩa:** Người dùng xin đổi trạng thái item.
- **Input JSON:** `{ "status": "..." }`
- **Kết quả thành công:** `200 OK` + dữ liệu item sau cập nhật.

### 2.3 Điều ước 3: Nhận thông điệp ngẫu nhiên
- **Endpoint:** `GET /api/genie/wishes/fortunes/random`
- **Ý nghĩa:** Người dùng xin một “lời khuyên” ngẫu nhiên.
- **Kết quả thành công:** `200 OK` + chuỗi thông điệp.

### 2.4 Lịch sử điều ước
- **Endpoint:** `GET /api/genie/wishes/history`
- **Ý nghĩa:** Xem lại toàn bộ điều ước đã xử lý.
- **Kết quả:** `200 OK` + danh sách lịch sử + số lượt còn lại.

## 3) Mapping HTTP status
- **200 OK:** Điều ước hợp lệ và được thực hiện thành công.
- **400 Bad Request:** Dữ liệu đầu vào không hợp lệ (thiếu trường, rỗng, id không đúng...).
- **403 Forbidden:** Hết lượt điều ước (điều ước thứ 4 trở đi).

## 4) Quản lý trạng thái và lịch sử
- Dùng biến đếm `wishesUsed` để theo dõi số lượt đã dùng, giới hạn `MAX_WISHES = 3`.
- Trước khi thực thi mỗi điều ước:
  1. Kiểm tra đã hết lượt chưa.
  2. Nếu hết lượt: ghi lịch sử `rejected`, ném lỗi `WishForbiddenException`.
  3. Nếu còn lượt: tăng bộ đếm, tiếp tục xử lý.
- Lịch sử lưu in-memory gồm:
  - Loại điều ước (`wishName`)
  - Chi tiết (`detail`)
  - Trạng thái chấp nhận/từ chối (`accepted`)
  - Thông điệp (`message`)
  - Thời điểm (`timestamp`)

## 5) Xử lý lỗi tập trung
- Dùng `@RestControllerAdvice` để gom xử lý exception:
  - `BadRequestException` -> `400`
  - `WishForbiddenException` -> `403`
- JSON lỗi thống nhất: 
  - `status`
  - `message`
  - `timestamp`

## 6) Đánh giá thiết kế
- Thiết kế rõ ràng theo nghiệp vụ và dễ test thủ công bằng Postman/cURL.
- Dùng in-memory phù hợp yêu cầu bài tập.
- Nếu mở rộng production:
  - Chuyển lịch sử và item sang DB.
  - Thêm xác thực user để giới hạn lượt theo từng tài khoản.
  - Thêm test cho các case biên (hết lượt, dữ liệu thiếu, item không tồn tại).
