# AI Logistics Incident Reporter

Đây là một ứng dụng Spring Boot mô phỏng một trình báo cáo sự cố hậu cần AI. Nó nhận báo cáo sự cố dưới dạng tin nhắn văn bản thô, xử lý chúng và gửi cảnh báo console cho các sự cố khẩn cấp.

## Tính năng

- Phân tích tin nhắn sự cố thô thành các đối tượng `IncidentReport`.
- Lưu báo cáo sự cố vào cơ sở dữ liệu mô phỏng.
- Kiểm tra mức độ khẩn cấp của sự cố.
- Gửi cảnh báo console cho các sự cố có mức độ khẩn cấp "CAO" hoặc "NGHIÊM TRỌNG".
- Thực hiện thiết kế chịu lỗi để xử lý các lỗi thông báo.

## Cách chạy

1.  Xây dựng dự án bằng cách sử dụng `./gradlew build`.
2.  Chạy ứng dụng bằng cách sử dụng `java -jar build/libs/Session4_B5-0.0.1-SNAPSHOT.jar`.

## Đầu ra mong đợi

Ứng dụng sẽ mô phỏng ba tình huống:

1.  Một sự cố có mức độ khẩn cấp "CAO", sẽ dẫn đến một cảnh báo console thành công.
2.  Một sự cố có mức độ khẩn cấp "THẤP", sẽ không kích hoạt cảnh báo.
3.  Một sự cố có mức độ khẩn cấp "NGHIÊM TRỌNG" mô phỏng một lỗi thông báo.

Đầu ra của console sẽ hiển thị nhật ký cho mỗi tình huống này, thể hiện thiết kế chịu lỗi.

### Trường hợp thành công

*   **Hành động:** Gửi yêu cầu POST đến `http://localhost:8080/api/incidents/process` với nội dung sau:
    `ORDER123,LP123,CAO,Cháy động cơ,2024-07-31T10:00:00Z`

*   **Đầu ra nhật ký mong đợi:**
    ```
    INFO --- [nio-8080-exec-1] c.r.s.service.IncidentETLService         : Lưu sự cố vào cơ sở dữ liệu: ORDER123
    INFO --- [nio-8080-exec-1] c.r.s.service.ConsoleAlertService      : CẢNH BÁO CONSOLE: Đã báo cáo sự cố khẩn cấp: Cháy động cơ
    INFO --- [nio-8080-exec-1] c.r.s.service.IncidentETLService         : Cập nhật sự cố trong cơ sở dữ liệu: ORDER123
    ```

### Trường hợp thất bại

*   **Hành động:** Gửi yêu cầu POST đến `http://localhost:8080/api/incidents/process` với nội dung sau:
    `ORDER789,LP789,NGHIÊM TRỌNG,hỏng phanh,2024-07-31T12:00:00Z`

*   **Đầu ra nhật ký mong đợi:**
    ```
    INFO --- [nio-8080-exec-2] c.r.s.service.IncidentETLService         : Lưu sự cố vào cơ sở dữ liệu: ORDER789
    ERROR --- [nio-8080-exec-2] c.r.s.service.IncidentETLService         : Không thể gửi thông báo cho sự cố: 1
    java.lang.RuntimeException: Lỗi giả lập thiết bị cảnh báo
        at com.res.session4_b5.service.ConsoleAlertService.sendAlert(ConsoleAlertService.java:13)
        ...
    INFO --- [nio-8080-exec-2] c.r.s.service.IncidentETLService         : Cập nhật sự cố trong cơ sở dữ liệu: ORDER789
    ```


ASCII Flow Diagram

    ```
                                +---------------------+
                               |   Raw Message       |
                               +---------------------+
                                        |
                                        v
                               +---------------------+
                               | IncidentETLService  |
                               +---------------------+
                                        |
                                        v
+---------------------------------------------------------------------------------+
|                               Save DB (Phase 1)                                 |
|                     +---------------------------------------+                   |
|                     |     IncidentReport (status=PENDING)   |                   |
|                     +---------------------------------------+                   |
+---------------------------------------------------------------------------------+
|
v
+---------------------+
|   Check Urgency     |
+---------------------+
|               |
(HIGH/CRITICAL)      (LOW/MEDIUM)
|               |
v               v
+---------------------+   +--------------------------+
| ConsoleAlertService |   |  Update Status (Phase 2) |
+---------------------+   | (status=NOT_REQUIRED)    |
|               +--------------------------+
v
+----------------------------------+
|         try-catch block          |
+----------------------------------+
|                            |
(Success)                      (Failure)
|                            |
v                            v
+--------------------------+   +--------------------------+
|  Update Status (Phase 2) |   |  Update Status (Phase 2) |
|    (status=SUCCESS)      |   |     (status=FAILED)      |
+--------------------------+   +--------------------------+
    ```