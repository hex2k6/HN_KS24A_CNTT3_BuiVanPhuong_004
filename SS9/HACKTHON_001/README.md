# Quá trình giao tiếp với AI để tái cấu trúc hệ thống ghi danh khóa học

## Bước 1: Phân tích mã nguồn ban đầu

Trước tiên, tôi cung cấp đoạn mã nguồn của lớp `EnrollmentService` cho AI để phân tích. AI xác định rằng lớp này đang đảm nhiệm nhiều trách nhiệm cùng lúc, bao gồm:

* Tính học phí và áp dụng khuyến mãi.
* Xử lý phương thức thanh toán.
* Cấp quyền truy cập khóa học cho học viên.
* Gửi thông báo chào mừng.

Việc gộp nhiều chức năng trong một phương thức khiến mã nguồn vi phạm nguyên tắc **Single Responsibility Principle (SRP)** và **Open/Closed Principle (OCP)** của SOLID.

---

## Bước 2: Xác định các vấn đề cần cải thiện

Sau khi phân tích, tôi tiếp tục đưa ra yêu cầu rằng hệ thống phải cho phép:

* Thêm một loại khuyến mãi mới mà không sửa mã nguồn cũ.
* Thêm phương thức thanh toán mới (ví dụ: Trả góp) mà không sửa phương thức `enroll()`.
* Thay đổi hình thức thông báo (Email, SMS, Telegram...) mà không ảnh hưởng đến logic ghi danh.

AI phân tích và kết luận rằng phần mã hiện tại phụ thuộc quá nhiều vào các câu lệnh `if...else`, khiến mỗi lần mở rộng đều phải sửa trực tiếp lớp `EnrollmentService`.

---

## Bước 3: Bóc tách các thành phần độc lập

Dựa trên yêu cầu mở rộng, AI đề xuất chia hệ thống thành các thành phần độc lập bằng cách sử dụng các interface.

### Thành phần tính khuyến mãi

Tạo interface `DiscountStrategy` để mỗi chương trình khuyến mãi trở thành một lớp riêng như:

* `NoDiscount`
* `EarlyBirdDiscount`
* `AlumniDiscount`
* `NewYearDiscount`

Việc này giúp bổ sung chương trình khuyến mãi mới mà không cần sửa lớp dịch vụ.

---

### Thành phần thanh toán

AI tiếp tục tách logic thanh toán thành interface `PaymentMethod`.

Các phương thức thanh toán như:

* `StripePayment`
* `BankTransferPayment`
* `InstallmentPayment`

đều triển khai cùng một interface, giúp dễ dàng bổ sung thêm ví điện tử hoặc cổng thanh toán mới.

---

### Thành phần thông báo

Logic gửi thông báo cũng được tách thành interface `NotificationService`.

Các lớp triển khai gồm:

* `EmailNotification`
* `SmsNotification`
* `TelegramNotification`

Nhờ vậy, khi thay đổi hình thức thông báo chỉ cần thêm lớp mới thay vì sửa mã nguồn hiện có.

---

## Bước 4: Thiết kế lại EnrollmentService

Sau khi các chức năng được tách riêng, AI hướng dẫn sửa lớp `EnrollmentService` để lớp này chỉ còn điều phối quy trình ghi danh.

Quy trình xử lý gồm:

1. Tính học phí thông qua `DiscountStrategy`.
2. Thanh toán thông qua `PaymentMethod`.
3. Cấp quyền học cho học viên.
4. Gửi thông báo bằng `NotificationService`.
5. Trả về đối tượng `Enrollment`.

Lớp `EnrollmentService` không còn chứa các câu lệnh `if...else` để lựa chọn khuyến mãi hay phương thức thanh toán.

---

## Bước 5: Tổ chức lại cấu trúc package

Sau đó, tôi yêu cầu AI đề xuất cấu trúc thư mục phù hợp.

AI đề xuất chia project thành các package riêng:

* `model`
* `service`
* `discount`
* `payment`
* `notification`
* `factory`

Việc phân chia này giúp mã nguồn rõ ràng, dễ tìm kiếm, dễ bảo trì và thuận tiện khi phát triển thêm chức năng.

---

## Bước 6: Đánh giá kết quả

Sau quá trình trao đổi với AI, hệ thống được cải thiện theo các tiêu chí sau:

* Mỗi lớp chỉ đảm nhiệm một trách nhiệm duy nhất.
* Có thể mở rộng chương trình khuyến mãi bằng cách thêm lớp mới.
* Có thể bổ sung phương thức thanh toán mới mà không sửa `EnrollmentService`.
* Có thể thay đổi hình thức thông báo mà không ảnh hưởng đến logic ghi danh.
* Mã nguồn tuân thủ các nguyên tắc SOLID, đặc biệt là SRP, OCP, LSP, ISP và DIP.
* Cấu trúc package rõ ràng, giúp hệ thống dễ bảo trì và dễ mở rộng trong tương lai.

Thông qua quá trình trao đổi từng bước với AI, tôi không chỉ hoàn thiện mã nguồn mà còn hiểu rõ cách áp dụng các nguyên tắc thiết kế hướng đối tượng để xây dựng một hệ thống linh hoạt, giảm sự phụ thuộc giữa các thành phần và hạn chế việc sửa đổi mã nguồn cũ khi phát sinh yêu cầu mới.
