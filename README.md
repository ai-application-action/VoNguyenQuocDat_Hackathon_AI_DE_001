# Báo Cáo Hackathon & Lịch Sử Prompt

## Thông Tin Sinh Viên
- **Họ và tên:** Võ Nguyễn Quốc Đạt
- **Lớp:** HCM-K24-CNTT1
- **Mã đề:** ĐỀ 001

---

## Cấu Trúc Thư Mục Dự Án
Dự án được tổ chức theo cấu trúc chuẩn hóa dưới đây:

```text
VoNguyenQuocDat_Hakathon_AI_DE_001
├── src/
│   ├── refactoring/          # Code OrderService đã được tái cấu trúc (Phần 1)
│   │   ├── model/            # Các thực thể dữ liệu (User, Item, Cart, Order)
│   │   ├── strategy/         # Các interface & class tính Voucher, Payment
│   │   ├── notification/     # Các phương thức gửi thông báo (Email, SMS)
│   │   └── OrderService.java # Lớp xử lý checkout cốt lõi sau khi tái cấu trúc
│   └── security/             # Code JwtAuthenticationFilter đã sửa lỗi 500 (Phần 2)
│       ├── JwtAuthenticationFilter.java
│       └── GlobalExceptionHandler.java
├── docs/
│   └── erd_diagram.png       # Hình ảnh sơ đồ ERD xuất ra từ AI (Phần 3)
├── README.md                 # Báo cáo chi tiết & Lịch sử Prompt sử dụng AI
└── .gitignore                # Cấu hình bỏ qua các file build/IDE (.class, .idea)
```

---

## Nội Dung Báo Cáo Chi Tiết

### Phần 1: Tái Cấu Trúc Lớp `OrderService` (Mục tiêu Kỹ thuật & Tối ưu OCP/DIP)

#### 1. Mục tiêu kỹ thuật
- Áp dụng **Open/Closed Principle (OCP)** và **Dependency Inversion Principle (DIP)**.
- Tách biệt logic tính toán giảm giá (Voucher) và kết nối cổng thanh toán (Payment) thành các chiến lược riêng biệt thông qua **Strategy Pattern**.
- Tránh hardcode các Strategy trong Factory bằng cách cài đặt cơ chế **Registry** động (Dynamic Registration), cho phép đăng ký thêm Strategy mới mà không cần chỉnh sửa code của Factory hay Service chính.
- Sử dụng **Dependency Injection (DI)** thông qua Constructor để đưa interface thông báo `NotificationService` vào lớp `OrderService`.

#### 2. Phân tích lỗi AI ở lần sinh code đầu tiên & Cách khắc phục
- **Lỗi của AI**: Trong lần đầu tiên thiết kế Factory, AI đã dùng khối lệnh static (`static {}`) để khởi tạo cứng (hardcode) danh sách các Strategy:

  ```java
  static {
      strategies.put("MOMO", new MomoPaymentStrategy());
      strategies.put("VNPAY", new VnPayPaymentStrategy());
  }
  ```
  Điều này làm hạn chế khả năng mở rộng. Nếu có thêm cổng thanh toán mới (như ZaloPay, ApplePay), chúng ta buộc phải sửa trực tiếp lớp `PaymentStrategyFactory`, vi phạm OCP.
- **Cách khắc phục**: Em đã yêu cầu AI bổ sung phương thức đăng ký động tại runtime:

  ```java
  public static void register(String key, PaymentStrategy strategy) {
      strategies.put(key.toUpperCase(), strategy);
  }
  ```
  Nhờ đó, khi hệ thống mở rộng, ta chỉ cần gọi `PaymentStrategyFactory.register("ZALOPAY", new ZaloPayPaymentStrategy())` tại điểm cấu hình ứng dụng mà không cần chạm vào lõi Factory hay `OrderService`.

#### 3. Lịch sử Prompt (Prompt Chain)
- **Prompt 1**: *"Hãy phân tích file `OrderService.java` cũ. Chỉ ra các điểm vi phạm nguyên tắc thiết kế SOLID và giải thích tại sao."*
- **Prompt 2**: *"Hãy đề xuất giải pháp tái cấu trúc lớp `OrderService` này. Sử dụng Strategy Pattern cho Payment và Voucher. Sử dụng Dependency Injection cho Notification Service để có thể dễ dàng đổi từ gửi Email sang SMS."*
- **Prompt 3**: *"Code Factory của bạn đang bị hardcode các implementation cụ thể ở static block. Hãy viết lại các Factory hỗ trợ phương thức register động để tuân thủ 100% nguyên lý Open/Closed (OCP)."*

---

### Phần 2: Khắc Phục Lỗi 500 Tại `JwtAuthenticationFilter`

#### 1. Mục tiêu kỹ thuật
- Bắt lỗi xác thực JWT một cách tập trung tại tầng Security Filter và trả về mã lỗi HTTP 401 Unauthorized thay vì làm crash hệ thống gây lỗi 500.
- Trả về định dạng JSON thống nhất: `{"error": "AUTH_FAILED", "message": "..."}`.

#### 2. Phân tích nguyên nhân lỗi 500
- **Nguyên nhân**: Lớp `OncePerRequestFilter` nằm ngoài ngữ cảnh (context) xử lý của Spring MVC DispatcherServlet (Servlet Filter chain chạy trước DispatcherServlet). Do đó, các Class chứa annotation `@ControllerAdvice` hay `@ExceptionHandler` thông thường sẽ không thể bắt được các Exception ném ra tại đây.
- Khi JWT bị hết hạn (`ExpiredJwtException`), phương thức `parseClaimsJws()` ném ngoại lệ lên Servlet Container. Do không có cơ chế bắt lỗi ở tầng filter, Servlet Container mặc định xem đây là lỗi hệ thống chưa được xử lý và trả về HTTP 500 Internal Server Error.

#### 3. Tại sao không nên dùng `try-catch` đơn thuần ghi phản hồi thủ công trong Filter?
- **Vi phạm SRP (Single Responsibility Principle)**: Lớp Filter vừa phải làm nhiệm vụ kiểm tra Token, vừa phải gánh thêm logic chuyển đổi Object sang JSON bằng ObjectMapper, cấu hình HTTP header (`Content-Type`, `CharacterEncoding`) để ghi trực tiếp xuống Response.
- **Trùng lặp mã nguồn**: Nếu hệ thống có nhiều filter bảo mật khác nhau (ví dụ: CorsFilter, CustomAuthFilter), ta sẽ phải lặp lại đoạn code try-catch ghi đè response ở khắp mọi nơi.
- **Khó tích hợp với chuẩn định dạng lỗi chung**: Không tận dụng được sức mạnh xử lý lỗi tập trung của `@ControllerAdvice`, làm cho phản hồi lỗi của hệ thống không nhất quán giữa tầng Filter và tầng Controller.
- **Giải pháp tối ưu**: Sử dụng `HandlerExceptionResolver` để chuyển tiếp (forward) các Exception từ Filter trực tiếp vào bộ xử lý ngoại lệ tập trung của Spring MVC, giúp tận dụng hoàn toàn `@ControllerAdvice` để trả về JSON định dạng chuẩn.

#### 4. Lịch sử Prompt (Prompt Chain)
- **Prompt 1**: *"Spring Boot Webapp của tôi gặp lỗi 500 khi dùng token JWT hết hạn, thay vì trả về 401. Log lỗi là: `io.jsonwebtoken.ExpiredJwtException: JWT expired`. Tại sao @ControllerAdvice của tôi không hoạt động với lỗi này?"*
- **Prompt 2**: *"Hãy sửa lại code `JwtAuthenticationFilter` để giải quyết triệt để lỗi 500 bằng cách tích hợp HandlerExceptionResolver, đồng thời viết một file GlobalExceptionHandler mẫu để trả về JSON dạng: `{\"error\": \"AUTH_FAILED\", \"message\": \"...\"}`."*

---

### Phần 3: Phân Tích Và Thiết Kế Hệ Thống "Rikkei Logistics"

#### Nhiệm vụ 1: Đề xuất Giải pháp Công nghệ (Tech Stack)

##### 1. Prompt yêu cầu AI:
> *"Tôi muốn xây dựng ứng dụng giao hàng siêu tốc 'Rikkei Logistics' gồm Mobile App cho khách hàng/tài xế, Web Admin cho điều phối viên. Hệ thống yêu cầu quản lý phân quyền (Khách hàng VIP/thường, tài xế, admin), tính phí vận chuyển phức tạp (khoảng cách, khối lượng, VIP, voucher) và theo dõi tracking đơn hàng thời gian thực. Hãy đề xuất một bộ Tech Stack đầy đủ và giải thích lý do thuyết phục khách hàng."*

##### 2. Tóm tắt giải pháp công nghệ đề xuất:
- **Backend (API & Business Logic)**: **Java Spring Boot**. Tận dụng Spring Security + JWT để phân quyền 3 vai trò (Admin, Driver, Customer) một cách bảo mật.
- **Real-time Tracking**: Sử dụng **WebSocket** kết hợp **Redis Cache** (để cập nhật tọa độ liên tục mà không gây nghẽn database) và **Google Maps API** để hiển thị vị trí tài xế.
- **Database**: **PostgreSQL** làm CSDL quan hệ chính (quản lý giao dịch thanh toán, người dùng, hóa đơn với tính toàn vẹn dữ liệu cao).
- **Web Admin (Điều phối viên)**: **ReactJS + TailwindCSS**, giao diện SPA mượt mà, hỗ trợ tốt cho việc tích hợp bản đồ theo dõi đơn hàng thời gian thực.
- **Mobile App (Khách hàng & Tài xế)**: **Flutter** giúp phát triển ứng dụng đa nền tảng (iOS & Android) nhanh chóng bằng một codebase duy nhất, tối ưu hiệu năng render bản đồ.

##### 3. Nhận xét phản biện của Sinh viên:
- **Đồng ý**: Spring Boot là sự lựa chọn hợp lý vì đây là hệ thống Logistics lớn cần độ ổn định, tính toán nghiệp vụ thanh toán, giảm giá phức tạp (áp dụng cấu trúc OOP/Design Patterns chặt chẽ). Việc chọn Redis làm cache trung gian cho tọa độ GPS tài xế là hoàn toàn đúng đắn để giải quyết bài toán hiệu năng đọc/ghi tọa độ liên tục mỗi vài giây.
- **Phản biện/Bổ sung**: Nên bổ sung thêm **MongoDB** hoặc một giải pháp CSDL dạng NoSQL/Document để lưu trữ lịch sử hành trình chi tiết của các đơn hàng (Route History Logs). Lượng dữ liệu định vị địa lý (GPS logs) phát sinh hàng ngày là rất lớn và có tính chất phi cấu trúc. Nếu cố lưu vào PostgreSQL sẽ làm phình to bảng dữ liệu và giảm tốc độ truy vấn các giao dịch quan trọng.

---

#### Nhiệm vụ 2: Phân tích Thực thể (Entity Analysis)

##### 1. Prompt yêu cầu AI:
> *"Hãy bóc tách nghiệp vụ Rikkei Logistics để xác định các thực thể (Entities) cốt lõi của Database và các thuộc tính quan trọng của chúng."*

##### 2. Danh sách Entities:
1. **Users** (Người dùng):
   - `id` (Long, PK): Khóa chính
   - `fullName` (String): Tên người dùng
   - `email` (String, Unique): Email đăng nhập
   - `password` (String): Mật khẩu đã mã hóa
   - `role` (Enum: `CUSTOMER`, `DRIVER`, `ADMIN`): Vai trò người dùng
   - `customerTier` (Enum: `VIP`, `REGULAR`): Phân cấp khách hàng
   - `status` (String): Trạng thái tài khoản (ACTIVE, LOCKED)
   - `createdAt` (Timestamp)
2. **Orders** (Đơn hàng):
   - `id` (Long, PK): Khóa chính
   - `customerId` (Long, FK references Users): Người đặt hàng
   - `driverId` (Long, FK references Users, Nullable): Tài xế nhận đơn
   - `status` (Enum: `PENDING`, `ASSIGNED`, `DELIVERING`, `DELIVERED`, `CANCELLED`): Trạng thái đơn hàng
   - `distanceKm` (Double): Quãng đường giao hàng
   - `packageWeightKg` (Double): Trọng lượng hàng hóa
   - `basePrice` (BigDecimal): Phí quãng đường gốc
   - `weightFee` (BigDecimal): Phụ phí trọng lượng
   - `discountAmount` (BigDecimal): Số tiền được giảm giá
   - `finalPrice` (BigDecimal): Tổng tiền thanh toán cuối cùng
   - `voucherCode` (String, Nullable): Mã voucher áp dụng
   - `pickupAddress` (String): Địa chỉ lấy hàng
   - `deliveryAddress` (String): Địa chỉ giao hàng
   - `createdAt` (Timestamp)
   - `updatedAt` (Timestamp)
3. **TrackingLogs** (Nhật ký hành trình):
   - `id` (Long, PK): Khóa chính
   - `orderId` (Long, FK references Orders): Thuộc đơn hàng nào
   - `status` (String): Trạng thái tại thời điểm cập nhật
   - `latitude` (Double): Vĩ độ GPS
   - `longitude` (Double): Kinh độ GPS
   - `notes` (String, Nullable): Ghi chú (Ví dụ: "Hàng đã đến bưu cục HN")
   - `timestamp` (Timestamp): Thời gian ghi nhật ký
4. **Vouchers** (Mã giảm giá):
   - `id` (Long, PK): Khóa chính
   - `code` (String, Unique): Mã voucher
   - `discountAmount` (BigDecimal): Mức giảm giá
   - `maxDiscount` (BigDecimal): Giới hạn giảm giá tối đa
   - `minOrderValue` (BigDecimal): Giá trị đơn hàng tối thiểu để áp dụng
   - `isActive` (Boolean): Trạng thái kích hoạt
   - `expirationDate` (Timestamp): Ngày hết hạn

---

#### Nhiệm vụ 3: Thiết kế Sơ đồ quan hệ thực thể (ERD)

##### 1. Prompt yêu cầu AI:
> *"Hãy viết mã Mermaid để thiết kế sơ đồ quan hệ thực thể (ERD) kết nối các bảng: Users, Orders, TrackingLogs, Vouchers dựa trên phân tích ở trên."*

##### 2. Mã Mermaid đã sử dụng để vẽ sơ đồ:
```mermaid
erDiagram
    USERS {
        Long id PK
        String fullName
        String email UK
        String password
        String role "CUSTOMER | DRIVER | ADMIN"
        String customerTier "REGULAR | VIP"
        String status "ACTIVE | LOCKED"
        Timestamp createdAt
    }
    ORDERS {
        Long id PK
        Long customerId FK
        Long driverId FK
        String status "PENDING | ASSIGNED | DELIVERING | DELIVERED | CANCELLED"
        Double distanceKm
        Double packageWeightKg
        BigDecimal basePrice
        BigDecimal weightFee
        BigDecimal discountAmount
        BigDecimal finalPrice
        String voucherCode
        String pickupAddress
        String deliveryAddress
        Timestamp createdAt
        Timestamp updatedAt
    }
    TRACKING_LOGS {
        Long id PK
        Long orderId FK
        String status
        Double latitude
        Double longitude
        String notes
        Timestamp timestamp
    }
    VOUCHERS {
        Long id PK
        String code UK
        BigDecimal discountAmount
        BigDecimal maxDiscount
        BigDecimal minOrderValue
        Boolean isActive
        Timestamp expirationDate
    }
    
    USERS ||--o{ ORDERS : "places / delivers"
    ORDERS ||--o{ TRACKING_LOGS : "has"
    ORDERS }o--o| VOUCHERS : "applies"
```

##### 3. Hình ảnh sơ đồ ERD hoàn chỉnh:
Hình ảnh sơ đồ ERD [docs/erd_diagram.png](file:///d:/AI%20APP/VoNguyenQuocDat_Hakathon_AI_DE_001/docs/erd_diagram.png)