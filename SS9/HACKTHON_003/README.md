# BÁO CÁO HACKATHON: PHÂN TÍCH HỆ THỐNG & TÁI CẤU TRÚC MÃ NGUỒN RIKKEI LMS
**Họ và tên:** Bùi Văn Phương  
**Mã số học viên:** RE12345  
**Lớp:** JPN_KS24A  
**Dự án:** Rikkei LMS (E-Learning Platform)

---

## 📋 MỤC LỤC
1. [Nhiệm vụ 1: Đề xuất Giải pháp Công nghệ (Tech Stack)](#nhiệm-vụ-1-đề-xuất-giải-pháp-công-nghệ-tech-stack)
2. [Nhiệm vụ 2: Phân tích Thực thể (Entity Analysis)](#nhiệm-vụ-2-phân-tích-thực-thể-entity-analysis)
3. [Nhiệm vụ 3: Thiết kế Sơ đồ Quan hệ Thực thể (ERD)](#nhiệm-vụ-3-thiết-kế-sơ-đồ-quan-hệ-thực-thể-erd)
4. [Phần 1: Tái cấu trúc mã nguồn EnrollmentService (SOLID Refactoring)](#phần-1-tái-cấu-trúc-mã-nguồn-enrollmentservice-solid-refactoring)
5. [Phần 2: Khắc phục lỗi 500 trong JwtAuthenticationFilter (Security Hardening)](#phần-2-khắc-phục-lỗi-500-trong-jwtauthenticationfilter-security-hardening)

---

## 🛠 Nhiệm vụ 1: Đề xuất Giải pháp Công nghệ (Tech Stack)

### 1. Prompt yêu cầu AI đề xuất Tech Stack
> **Prompt sử dụng:**
> *"Với vai trò là Chuyên viên phân tích hệ thống (System Analyst), hãy đề xuất một bộ Tech Stack toàn diện để phát triển nền tảng E-Learning 'Rikkei LMS'. Các yêu cầu cốt lõi bao gồm: 
> 1. Quản lý người dùng phân quyền (Học viên, Giảng viên, Kiểm duyệt viên).
> 2. Chia sẻ doanh thu (Giảng viên 70%, Nền tảng 30%).
> 3. Khuyến mãi gộp (Giảm 15% tổng bill khi mua từ 2 khóa học trở lên).
> 4. Gói Subscription Pro (Học viên truy cập toàn bộ khóa học cơ bản miễn phí, chỉ trả phí cho khóa nâng cao).
> 5. Theo dõi tiến độ học tập (Đồng bộ liên tục, realtime trạng thái hoàn thành từng video/bài tập trên các thiết bị khác nhau).
> Hãy đặc biệt chú ý đến giải pháp tối ưu hóa việc lưu trữ và đồng bộ tiến độ học tập liên tục (heartbeat) ở quy mô lớn để tránh gây nghẽn Database quan hệ chính. Trình bày chi tiết lý do lựa chọn từng công nghệ trong bộ Tech Stack."*

---

### 2. Tóm tắt Giải pháp Công nghệ được đề xuất
Dựa trên phân tích hệ thống, bộ Tech Stack được đề xuất tối ưu nhất bao gồm:

*   **Frontend:**
    *   **React.js / Next.js (TypeScript):** Hỗ trợ Server-Side Rendering (SSR) và Incremental Static Regeneration (ISR) tối ưu hóa SEO cho các trang bán khóa học công khai, tăng tốc độ tải trang ban đầu.
    *   **Tailwind CSS & Shadcn UI:** Xây dựng giao diện responsive, hiện đại và tối ưu trải nghiệm học tập (UX/UI).
*   **Backend:**
    *   **Spring Boot (Java):** Phù hợp với nền tảng sẵn có của doanh nghiệp, có tính bảo mật cao (Spring Security), xử lý giao dịch mạnh mẽ và dễ mở rộng theo kiến trúc Microservices khi dự án phát triển.
*   **Database (CSDL):**
    *   **CSDL chính (Primary DB): PostgreSQL** – Đảm bảo tính toàn vẹn dữ liệu (ACID) tuyệt đối cho các nghiệp vụ nhạy cảm như Giao dịch thanh toán, Chia sẻ doanh thu, Subscription Pro, và Quản lý người dùng.
    *   **CSDL phụ (In-Memory DB): Redis** – Sử dụng làm Cache và Lưu trữ tiến độ học tập tạm thời (Heartbeat tracking).
*   **Giao thức đồng bộ tiến độ (Realtime Sync Protocol):**
    *   **WebSockets (Socket.io) / Server-Sent Events (SSE):** Duy trì kết nối liên tục giữa client và server để truyền tải vị trí phát video (giây thứ bao nhiêu) và trạng thái bài tập của học viên mà không cần gửi liên tiếp các HTTP Request thông thường.
*   **Hàng đợi thông điệp (Message Queue):**
    *   **RabbitMQ / Apache Kafka:** Xử lý bất đồng bộ các tác vụ nặng (như tính toán chia sẻ doanh thu khi đơn hàng thành công, gửi mail thông báo, đồng bộ tiến độ từ Redis vào PostgreSQL định kỳ).
*   **Lưu trữ Video & Phân phối:**
    *   **AWS S3 + AWS CloudFront (CDN):** Lưu trữ video khóa học bảo mật và phân phối video stream mượt mà với độ trễ thấp trên toàn cầu qua giao thức HLS/DASH. Sử dụng *Signed Cookies/Signed URLs* để ngăn chặn việc tải lậu video.

---

### 3. Lý do thuyết phục khách hàng & Nhận xét phản biện
#### **Lý do giải pháp thuyết phục khách hàng:**
*   **Giải quyết triệt để bài toán "Heartbeat" tiến độ học tập:** Nếu lưu trực tiếp tiến độ học tập vào PostgreSQL sau mỗi 5-10 giây xem video của hàng vạn học viên, PostgreSQL sẽ nhanh chóng bị nghẽn do quá tải I/O (ghi dữ liệu liên tục). 
    *   *Cơ chế giải quyết:* Khi học viên xem video, client gửi vị trí hiện tại lên server qua WebSocket. Server ghi nhận vị trí này vào Redis (tốc độ ghi ~100.000 ops/second). Định kỳ (ví dụ: mỗi 5 phút hoặc khi học viên tắt trình duyệt/pause video), một background worker sẽ lấy dữ liệu từ Redis đồng bộ xuống PostgreSQL (Write-Behind Pattern). Điều này giảm tới **90% tải ghi** cho PostgreSQL.
*   **Hỗ trợ tối đa SEO và chuyển đổi số:** Sử dụng Next.js giúp hệ thống Rikkei LMS có thứ hạng tìm kiếm cao trên Google, thu hút người học tự nhiên.
*   **Tính an toàn tài chính cực cao:** PostgreSQL với cơ chế ACID đảm bảo không xảy ra lỗi trùng lặp giao dịch khi học viên thanh toán hoặc lỗi tính toán doanh thu 70/30 cho giảng viên.

#### **Nhận xét phản biện của System Analyst (Đồng ý hay phản đối? Vì sao?):**
Tôi **hoàn toàn đồng ý** với bộ Tech Stack này vì nó giải quyết tối ưu cả bài toán nghiệp vụ tài chính lẫn bài toán kỹ thuật hiệu năng cao. Tuy nhiên, tôi đề xuất thêm **2 điểm cải tiến quan trọng** để hệ thống hoạt động ổn định nhất:
1.  **Rủi ro mất dữ liệu trên Redis:** Vì dữ liệu tiến độ được lưu tạm trên Redis trước khi đồng bộ về PostgreSQL, nếu Redis server gặp sự cố mất điện/sập đột ngột, học viên sẽ bị mất tiến độ của vài phút trước đó. Do đó, cần cấu hình Redis ở chế độ **AOF (Append Only File)** với tần suất `fsync everysec` để giảm thiểu tối đa rủi ro mất dữ liệu (nếu mất chỉ mất tối đa 1 giây).
2.  **Quản lý tài nguyên WebSocket trên Spring Boot:** Duy trì hàng chục nghìn kết nối WebSocket đồng thời trên Spring Boot (Blocking I/O mặc định) rất tốn RAM và luồng (threads). 
    *   *Giải pháp:* Nên tách riêng phần xử lý WebSocket Heartbeat thành một Microservice siêu nhẹ chạy bằng **Go (Golang)** hoặc **Node.js** để tối ưu hóa tài nguyên kết nối đồng thời (Concurrency), giữ cho Service chính của Spring Boot hoạt động ổn định.

---

## 👥 Nhiệm vụ 2: Phân tích Thực thể (Entity Analysis)

### 1. Prompt yêu cầu AI bóc tách thực thể
> **Prompt sử dụng:**
> *"Dựa trên các nghiệp vụ của Rikkei LMS: Quản lý phân quyền người dùng, chia sẻ doanh thu 70/30 cho giảng viên, khuyến mãi gộp giảm 15% cho hóa đơn từ 2 khóa học trở lên, gói subscription Pro (miễn phí khóa cơ bản, tính phí khóa nâng cao), và đồng bộ tiến độ học tập (video/bài tập). Hãy bóc tách và liệt kê tất cả các thực thể (Entities) cốt lõi của cơ sở dữ liệu cùng các thuộc tính quan trọng của chúng (khóa chính, khóa ngoại, kiểu dữ liệu, mục đích)."*

---

### 2. Danh sách các thực thể (Entities) cốt lõi

| STT | Thực thể (Entity) | Thuộc tính quan trọng (Attributes) | Quan hệ (Relationships) | Mục đích / Nghiệp vụ đáp ứng |
| :--- | :--- | :--- | :--- | :--- |
| 1 | **ROLES** | `id` (PK, int), `role_name` (varchar) | Một-Nhiều với `USERS` | Phân quyền người dùng (STUDENT, INSTRUCTOR, MODERATOR, ADMIN). |
| 2 | **USERS** | `id` (PK, int), `email` (varchar, Unique), `password_hash` (varchar), `full_name` (varchar), `phone_number` (varchar), `role_id` (FK), `is_active` (boolean), `created_at` (datetime) | Nhiều-Một với `ROLES`, Một-Một với `INSTRUCTOR_PROFILES` | Lưu thông tin đăng nhập và thông tin cá nhân cơ bản của toàn bộ người dùng. |
| 3 | **INSTRUCTOR_PROFILES** | `id` (PK, int), `user_id` (FK, Unique), `bio` (text), `payment_info` (varchar), `revenue_share_percentage` (double) | Một-Một với `USERS`, Một-Nhiều với `COURSES`, `REVENUE_SHARES` | Lưu trữ thông tin chuyên sâu của giảng viên để phục vụ việc chia sẻ doanh thu (mặc định 70%). |
| 4 | **SUBSCRIPTION_PACKAGES** | `id` (PK, int), `name` (varchar, Unique), `description` (text), `price` (double), `duration_days` (int) | Một-Nhiều với `STUDENT_SUBSCRIPTIONS` | Định nghĩa thông tin của các gói Subscription (ví dụ: Gói "Pro", giá 199k/tháng). |
| 5 | **STUDENT_SUBSCRIPTIONS** | `id` (PK, int), `student_id` (FK, int), `package_id` (FK, int), `start_date` (datetime), `end_date` (datetime), `status` (varchar) | Nhiều-Một với `USERS` và `SUBSCRIPTION_PACKAGES` | Lưu lịch sử và trạng thái mua gói subscription của học viên để kiểm tra quyền truy cập khóa học cơ bản. |
| 6 | **COURSES** | `id` (PK, int), `title` (varchar), `description` (text), `price` (double), `instructor_id` (FK, int), `level` (varchar), `is_published` (boolean) | Nhiều-Một với `INSTRUCTOR_PROFILES`, Một-Nhiều với `SECTIONS`, `ORDER_ITEMS`, `ENROLLMENTS` | Lưu thông tin khóa học. Thuộc tính `level` (BASIC/ADVANCED) để xác định khóa học nào được miễn phí trong gói Pro. |
| 7 | **SECTIONS** | `id` (PK, int), `course_id` (FK, int), `title` (varchar), `position` (int) | Nhiều-Một với `COURSES`, Một-Nhiều với `LESSONS` | Chia khóa học thành các chương mục để quản lý bài học dễ dàng hơn. |
| 8 | **LESSONS** | `id` (PK, int), `section_id` (FK, int), `title` (varchar), `lesson_type` (varchar), `content_url` (varchar), `duration_seconds` (int), `position` (int) | Nhiều-Một với `SECTIONS`, Một-Nhiều với `LEARNING_PROGRESS` | Bài học cụ thể. Thuộc tính `lesson_type` (VIDEO, QUIZ, ASSIGNMENT) xác định dạng tiến độ học tập cần theo dõi. |
| 9 | **ENROLLMENTS** | `id` (PK, int), `student_id` (FK, int), `course_id` (FK, int), `enrolled_at` (datetime), `status` (varchar) | Nhiều-Một với `USERS` và `COURSES` | Xác định quyền truy cập học tập của một học viên đối với một khóa học (qua mua lẻ hoặc qua Subscription Pro). |
| 10 | **PROMOTIONS** | `id` (PK, int), `code` (varchar, Unique), `discount_type` (varchar), `discount_value` (double), `min_courses_required` (int), `start_date` (datetime), `end_date` (datetime), `is_active` (boolean) | Một-Nhiều với `ORDERS` | Quản lý khuyến mãi. Lưu quy định: mua từ 2 khóa trở lên (`min_courses_required` = 2) được giảm 15% (`discount_value` = 15.0). |
| 11 | **ORDERS** | `id` (PK, int), `student_id` (FK, int), `original_amount` (double), `discount_amount` (double), `final_amount` (double), `payment_status` (varchar), `payment_method` (varchar), `promotion_id` (FK, int) | Nhiều-Một với `USERS` và `PROMOTIONS`, Một-Nhiều với `ORDER_ITEMS` | Quản lý hóa đơn mua khóa học. Áp dụng logic khuyến mãi gộp nếu thỏa mãn điều kiện. |
| 12 | **ORDER_ITEMS** | `id` (PK, int), `order_id` (FK, int), `course_id` (FK, int), `price` (double) | Nhiều-Một với `ORDERS` và `COURSES`, Một-Một với `REVENUE_SHARES` | Chi tiết từng khóa học được mua trong một hóa đơn. Làm căn cứ tính chia sẻ doanh thu cho giảng viên của khóa học đó. |
| 13 | **REVENUE_SHARES** | `id` (PK, int), `order_item_id` (FK, int, Unique), `instructor_id` (FK, int), `instructor_amount` (double), `platform_amount` (double), `status` (varchar) | Một-Một với `ORDER_ITEMS`, Nhiều-Một với `INSTRUCTOR_PROFILES` | Lưu vết chia sẻ doanh thu (Giảng viên 70%, Platform 30%) cho từng item khóa học bán ra thành công. |
| 14 | **LEARNING_PROGRESS** | `id` (PK, int), `student_id` (FK, int), `lesson_id` (FK, int), `last_watched_position` (int), `is_completed` (boolean), `completed_at` (datetime), `updated_at` (datetime) | Nhiều-Một với `USERS` và `LESSONS` | **Tối ưu tiến độ học tập:** Lưu giây cuối cùng đang xem (`last_watched_position`) đối với video và trạng thái hoàn thành để đồng bộ trên mọi thiết bị. |

---

## 📐 Nhiệm vụ 3: Thiết kế Sơ đồ Quan hệ Thực thể (ERD)

### 1. Prompt yêu cầu AI vẽ mã ERD Mermaid
> **Prompt sử dụng:**
> *"Hãy sử dụng các thực thể đã xác định ở Nhiệm vụ 2 để tạo mã sơ đồ thực thể ERD dạng Mermaid hoàn chỉnh. Sơ đồ cần định nghĩa đầy đủ các trường quan trọng (id, email, foreign keys...), chỉ định khóa chính (PK), khóa ngoại (FK) và thiết lập mối quan hệ chính xác giữa các thực thể (1-1, 1-N, N-N qua bảng trung gian) cùng với nhãn mô tả mối quan hệ."*

---

### 2. Mã sơ đồ ERD Mermaid đã sử dụng
```mermaid
erDiagram
    ROLES {
        int id PK
        string role_name
    }
    USERS {
        int id PK
        string email
        string password_hash
        string full_name
        string phone_number
        int role_id FK
        boolean is_active
        datetime created_at
        datetime updated_at
    }
    INSTRUCTOR_PROFILES {
        int id PK
        int user_id FK
        string bio
        string payment_info
        double revenue_share_percentage
        datetime created_at
    }
    SUBSCRIPTION_PACKAGES {
        int id PK
        string name
        string description
        double price
        int duration_days
        datetime created_at
    }
    STUDENT_SUBSCRIPTIONS {
        int id PK
        int student_id FK
        int package_id FK
        datetime start_date
        datetime end_date
        string status
        datetime created_at
    }
    COURSES {
        int id PK
        string title
        string description
        double price
        int instructor_id FK
        string level
        boolean is_published
        datetime created_at
        datetime updated_at
    }
    SECTIONS {
        int id PK
        int course_id FK
        string title
        int position
        datetime created_at
    }
    LESSONS {
        int id PK
        int section_id FK
        string title
        string lesson_type
        string content_url
        int duration_seconds
        int position
        datetime created_at
    }
    ENROLLMENTS {
        int id PK
        int student_id FK
        int course_id FK
        datetime enrolled_at
        string status
    }
    ORDERS {
        int id PK
        int student_id FK
        double original_amount
        double discount_amount
        double final_amount
        string payment_status
        string payment_method
        int promotion_id FK
        datetime created_at
        datetime updated_at
    }
    ORDER_ITEMS {
        int id PK
        int order_id FK
        int course_id FK
        double price
        datetime created_at
    }
    REVENUE_SHARES {
        int id PK
        int order_item_id FK
        int instructor_id FK
        double instructor_amount
        double platform_amount
        string status
        datetime created_at
    }
    PROMOTIONS {
        int id PK
        string code
        string description
        string discount_type
        double discount_value
        int min_courses_required
        datetime start_date
        datetime end_date
        boolean is_active
    }
    LEARNING_PROGRESS {
        int id PK
        int student_id FK
        int lesson_id FK
        int last_watched_position
        boolean is_completed
        datetime completed_at
        datetime updated_at
    }
    ROLES ||--o{ USERS : "has"
    USERS ||--o| INSTRUCTOR_PROFILES : "has"
    USERS ||--o{ STUDENT_SUBSCRIPTIONS : "subscribes"
    SUBSCRIPTION_PACKAGES ||--o{ STUDENT_SUBSCRIPTIONS : "defines"
    INSTRUCTOR_PROFILES ||--o{ COURSES : "creates"
    COURSES ||--o{ SECTIONS : "contains"
    SECTIONS ||--o{ LESSONS : "contains"
    USERS ||--o{ ENROLLMENTS : "has"
    COURSES ||--o{ ENROLLMENTS : "for"
    USERS ||--o{ ORDERS : "places"
    ORDERS ||--o{ ORDER_ITEMS : "contains"
    COURSES ||--o{ ORDER_ITEMS : "in"
    ORDER_ITEMS ||--o| REVENUE_SHARES : "generates"
    INSTRUCTOR_PROFILES ||--o{ REVENUE_SHARES : "earns"
    PROMOTIONS ||--o{ ORDERS : "applies"
    USERS ||--o{ LEARNING_PROGRESS : "tracks"
    LESSONS ||--o{ LEARNING_PROGRESS : "tracked_in"
```

---

### 3. Hình ảnh sơ đồ ERD xuất ra từ AI
Sơ đồ ERD đã được kết xuất thành công và lưu trữ tại đường dẫn dự án: [docs/erd_diagram.png](file:///c:/Users/D365/Documents/BTVN/AI/SS9/HACKTHON_003/docs/erd_diagram.png)

![Sơ đồ ERD Rikkei LMS](docs/erd_diagram.png)

---

## 📐 Phần 1: Tái cấu trúc mã nguồn EnrollmentService (SOLID Refactoring)

### 1. Phân tích mã nguồn ban đầu và vấn đề gặp phải
Mã nguồn ban đầu của lớp `EnrollmentService` vi phạm nghiêm trọng hai nguyên tắc SOLID:
*   **Single Responsibility Principle (SRP):** Lớp này đảm nhận quá nhiều trách nhiệm khác nhau: áp dụng khuyến mãi, xử lý phương thức thanh toán, cấp quyền truy cập học tập, và gửi thông báo. Khi bất kỳ nghiệp vụ nhỏ nào thay đổi (ví dụ: đổi nhà cung cấp cổng thanh toán hoặc thay kênh thông báo), chúng ta đều phải sửa đổi lớp này.
*   **Open/Closed Principle (OCP):** Khi muốn thêm chương trình khuyến mãi mới (ví dụ: `NewYearDiscount`) hoặc phương thức thanh toán mới (ví dụ: `Installment`), chúng ta buộc phải sửa trực tiếp mã nguồn của lớp `EnrollmentService` bằng cách thêm các nhánh logic rẽ `if-else`. Điều này dễ gây lỗi hệ thống cho các tính năng cũ đang chạy ổn định.

### 2. Giải pháp tái cấu trúc áp dụng Strategy Pattern
Chúng tôi đã tách biệt các luồng trách nhiệm độc lập ra khỏi `EnrollmentService` thông qua các **Interfaces** đại diện cho từng loại dịch vụ:
1.  **Thành phần tính khuyến mãi (`DiscountStrategy`):**
    *   Tách biệt logic tính giá sau giảm thành interface `DiscountStrategy` với phương thức `double apply(double price)`.
    *   Các chiến lược khuyến mãi cụ thể như `NoDiscount`, `EarlyBirdDiscount`, và `AlumniDiscount` hiện thực hóa interface này một cách độc lập.
2.  **Thành phần thanh toán (`PaymentMethod`):**
    *   Tách biệt logic thanh toán thành interface `PaymentMethod` với phương thức `void pay(double amount)`.
    *   Các phương thức thanh toán cụ thể như `StripePayment`, `BankTransferPayment`, và `InstallmentPayment` hiện thực hóa interface này.
3.  **Thành phần gửi thông báo (`NotificationService`):**
    *   Định nghĩa interface gửi thông báo `NotificationService`.
    *   Cung cấp hiện thực `EmailNotification` (và dễ dàng mở rộng sang SMS/Telegram sau này).

### 3. Lớp `EnrollmentService` sau khi refactor
Sau khi tái cấu trúc, lớp `EnrollmentService` chỉ còn đóng vai trò **điều phối quy trình** đăng ký khóa học (orchestrator). Nó nhận các chiến lược (strategies) thông qua Constructor Injection và điều phối quy trình đăng ký một cách sạch sẽ:
```java
public class EnrollmentService {
    private DiscountStrategy discountStrategy;
    private PaymentMethod paymentMethod;
    private NotificationService notificationService;

    public EnrollmentService(DiscountStrategy discountStrategy,
                             PaymentMethod paymentMethod,
                             NotificationService notificationService) {
        this.discountStrategy = discountStrategy;
        this.paymentMethod = paymentMethod;
        this.notificationService = notificationService;
    }

    public Enrollment enroll(Student student, Course course) {
        double fee = discountStrategy.apply(course.getPrice());
        paymentMethod.pay(fee);
        student.addAccess(course.getId());
        notificationService.notify(student, course);
        return new Enrollment(student, course, fee);
    }
}
```
**Kết quả:** Khi cần thêm khuyến mãi mới hoặc cổng thanh toán mới, chúng ta hoàn toàn không cần chỉnh sửa bất kỳ dòng mã nào trong lớp `EnrollmentService` (thỏa mãn OCP).

---

## 🛡 Phần 2: Khắc phục lỗi 500 trong JwtAuthenticationFilter (Security Hardening)

### 1. Nguyên nhân gây ra lỗi HTTP Status 500
Trong bộ lọc bảo mật JWT ban đầu, khi một yêu cầu (Request) đi kèm một Token hết hạn (Expired), bị chỉnh sửa (Malformed) hoặc chữ ký không hợp lệ, thư viện `jjwt` sẽ ném ra các ngoại lệ thuộc nhóm `JwtException` (như `ExpiredJwtException`, `SignatureException`) hoặc `IllegalArgumentException` bên trong phương thức `doFilterInternal`.

Vì `OncePerRequestFilter` nằm ngoài phạm vi xử lý của Spring MVC Controller Exception Handler thông thường (`@ControllerAdvice`), các ngoại lệ này không được bắt lại mà trôi thẳng lên Tomcat container. Điều này dẫn đến việc hệ thống trả về mã lỗi mặc định **HTTP Status 500 Internal Server Error** kèm theo thông tin stacktrace chi tiết của hệ thống.
Điều này vi phạm nghiêm trọng tiêu chuẩn bảo mật:
*   Rò rỉ thông tin công nghệ hệ thống (Stacktrace).
*   Không thống nhất chuẩn API response trả về cho client (lỗi xác thực đúng ra phải trả về mã `401 Unauthorized`).

### 2. Giải pháp khắc phục triệt để bằng AuthenticationEntryPoint
Chúng tôi đã áp dụng giải pháp ủy quyền xử lý lỗi cho `AuthenticationEntryPoint` của Spring Security để trả về JSON Response thống nhất:
1.  **Tạo lớp xử lý lỗi tập trung `JwtAuthenticationEntryPoint`:**
    Lớp này hiện thực hóa interface `AuthenticationEntryPoint` để trực tiếp ghi JSON Response lỗi về client một cách tường minh và an toàn:
    ```java
    @Component
    public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
        private final ObjectMapper objectMapper = new ObjectMapper();

        @Override
        public void commence(
                HttpServletRequest request,
                HttpServletResponse response,
                AuthenticationException authException
        ) throws IOException {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());

            Map<String, String> body = Map.of(
                    "error", "MISSING_OR_INVALID_TOKEN",
                    "message", "Missing or invalid Authorization token"
            );

            objectMapper.writeValue(response.getWriter(), body);
        }
    }
    ```
2.  **Sử dụng Try-Catch trong `JwtAuthenticationFilter`:**
    Bọc toàn bộ khối xử lý giải mã JWT trong khối `try-catch`. Khi phát hiện lỗi token, ta xóa sạch context bảo mật hiện tại để đảm bảo an toàn, sau đó ủy quyền phản hồi lỗi qua `AuthenticationEntryPoint`:
    ```java
    @Component
    public class JwtAuthenticationFilter extends OncePerRequestFilter {
        private final String SECRET_KEY = "rikkei_secret_key_super_secure_do_not_share";
        private final AuthenticationEntryPoint authenticationEntryPoint;

        public JwtAuthenticationFilter(AuthenticationEntryPoint authenticationEntryPoint) {
            this.authenticationEntryPoint = authenticationEntryPoint;
        }

        @Override
        protected void doFilterInternal(
                HttpServletRequest request,
                HttpServletResponse response,
                FilterChain filterChain
        ) throws ServletException, IOException {
            String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                authenticationEntryPoint.commence(
                        request,
                        response,
                        new AuthenticationCredentialsNotFoundException("Missing Bearer token")
                );
                return;
            }

            try {
                String token = authHeader.substring(7);
                String username = Jwts.parser()
                        .setSigningKey(SECRET_KEY)
                        .parseClaimsJws(token)
                        .getBody()
                        .getSubject();

                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // set Authentication vào SecurityContext nếu cần thiết
                }
                filterChain.doFilter(request, response);
            } catch (JwtException | IllegalArgumentException ex) {
                SecurityContextHolder.clearContext();
                authenticationEntryPoint.commence(
                        request,
                        response,
                        new BadCredentialsException("Invalid JWT token", ex)
                );
            }
        }
    }
    ```
**Kết quả:** Hệ thống không còn bị sập lỗi 500 khi gặp token không hợp lệ nữa. Thay vào đó, API phản hồi mã lỗi `401 Unauthorized` cực kỳ chuyên nghiệp và an toàn với cấu trúc JSON định trước.
