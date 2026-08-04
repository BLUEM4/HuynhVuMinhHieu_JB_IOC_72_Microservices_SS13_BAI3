# Bài 3 - Stateless Authentication Flow với Spring Security

Repo độc lập, kế thừa toàn bộ code từ Bài 1+2 (đăng ký + JWT), bổ sung endpoint
**đăng nhập** với xác thực Stateless đúng chuẩn (không tạo Session).

⚠️ **Lưu ý về port:** giống Bài 1+2, `identity-service` chạy ở **port 8090** thay vì
8080 (do máy có giới hạn không dùng được port 8080).

## Cấu trúc
```
bai3-identity-login/
├── docker-compose.yml       (PostgreSQL)
└── identity-service/        (Spring Boot, Java 21, Gradle, port 8090)
```

## 1. Khởi động Database & ứng dụng
```bash
docker-compose up -d
```
Mở `identity-service` bằng IntelliJ (Gradle project), chạy `IdentityServiceApplication`.

## 2. Chuẩn bị: đăng ký 1 tài khoản test (nếu DB đang trống)
```
POST http://localhost:8090/api/auth/register
Content-Type: application/json

{
  "username": "hieu123",
  "password": "matkhau123",
  "role": "USER"
}
```

## 3. Test đăng nhập - Trường hợp ĐÚNG thông tin
```
POST http://localhost:8090/api/auth/login
Content-Type: application/json

{
  "username": "hieu123",
  "password": "matkhau123"
}
```
Kết quả mong đợi: **200 OK**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer"
}
```

## 4. Test đăng nhập - Trường hợp SAI mật khẩu
```
POST http://localhost:8090/api/auth/login
Content-Type: application/json

{
  "username": "hieu123",
  "password": "sai-mat-khau"
}
```
Kết quả mong đợi: **401 Unauthorized**
```json
{
  "status": 401,
  "message": "Bad credentials"
}
```

## 5. Test đăng nhập - Trường hợp username KHÔNG tồn tại
```
POST http://localhost:8090/api/auth/login
Content-Type: application/json

{
  "username": "khong-ton-tai",
  "password": "bat-ky"
}
```
Kết quả mong đợi: **cũng 401 Unauthorized với message y hệt "Bad credentials"**
— không được tiết lộ là do "không tìm thấy user" (nguyên tắc bảo mật thông tin,
tránh kẻ tấn công dò được username nào tồn tại trong hệ thống).

## 6. Kiểm chứng không sinh Session
```bash
docker exec -it postgres-identity psql -U postgres -d identity_db -c "\dt"
```
Không có bảng nào lưu session (Spring Security STATELESS không tạo `HttpSession`
hay `JSESSIONID`). Mỗi request login đều độc lập — gọi lại API `login` lần nữa vẫn
phải gửi đủ username/password, không có cơ chế "nhớ đăng nhập" ở tầng Server.

## Ghi chú kỹ thuật
- `SecurityConfig`: thêm `sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))`.
- `AuthService.login()`: dùng `passwordEncoder.matches(rawPassword, hashedPassword)`
  để đối soát — **không bao giờ** dùng `==` hay `.equals()` để so sánh mật khẩu.
- Cả 2 trường hợp lỗi (sai mật khẩu / không tìm thấy user) đều ném cùng 1 exception
  `BadCredentialsException("Bad credentials")`, được `GlobalExceptionHandler` bắt và
  trả về **cùng 1 thông báo chung chung** — đúng nguyên tắc bảo mật, không lộ thông
  tin về sự tồn tại của tài khoản.
- Kiến trúc phân tầng rõ ràng: `AuthController` (nhận request, không chứa logic
  nghiệp vụ) → `AuthService` (toàn bộ logic xác thực) → `UserRepository` (truy vấn DB).
