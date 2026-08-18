# crm-incident-defensive-extraction

## 1. Project Structure
```text
crm-incident-defensive-extraction/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── rikkeiacademy/
│   │   │           └── crm/
│   │   │               ├── CrmIncidentApplication.java
│   │   │               ├── dto/
│   │   │               │   └── IncidentExtraction.java
│   │   │               ├── entity/
│   │   │               │   └── IncidentReport.java
│   │   │               ├── repository/
│   │   │               │   └── IncidentReportRepository.java
│   │   │               ├── service/
│   │   │               │   └── IncidentExtractionService.java
│   │   │               └── controller/
│   │   │                   └── IncidentController.java
│   │   └── resources/
│   │       └── application.properties
├── README.md
├── .gitignore
└── pom.xml
```

## 8. Phân tích Phương án 1 vs Phương án 2

| Tiêu chí               | Phương án 1 (Entity trực tiếp) | Phương án 2 (Record DTO trung gian) |
| ---------------------- | ----------------------------- | --------------------- |
| **Separation of Concerns** | Kém - Entity vừa phải làm nhiệm vụ persistence, vừa nhận dữ liệu map từ LLM. | Tốt - DTO chỉ chứa dữ liệu thô, Entity chuyên quản lý logic persistence. |
| **Defensive Programming**  | Yếu hơn - Dữ liệu không đáng tin cậy đi thẳng vào lớp persistence, nguy cơ làm hỏng trạng thái Database. | Tốt - Validation thực hiện tại DTO, chặn dữ liệu rác trước khi Entity nhận được. |
| **LLM kiểm soát ID**       | Có nguy cơ - LLM có thể hallucinate trả về trường `id`, ghi đè bản ghi cũ hoặc lỗi SQL. | Không - DTO không khai báo trường ID, do đó hệ thống không bao giờ đọc trường này từ LLM. |
| **JPA constructor**        | Có ràng buộc - JPA cần `no-args constructor`, dẫn đến rủi ro entity được tạo ở trạng thái null. | DTO không bị - Record DTO không bị bắt buộc phải có no-args constructor. |
| **Auto-generated ID**      | Dễ bị trộn với extraction - Database tự sinh ID có thể xung đột với ID do AI tạo ra. | Entity tự quản lý - ID hoàn toàn được sinh bởi Database. |
| **Nullable field**         | Dễ đưa dữ liệu sai vào Entity, gây lỗi muộn tại SQL layer thay vì phát hiện sớm. | Validate trước tại Service layer bằng Bean Validation (`@NotNull`, `@NotBlank`). |
| **Business validation**    | Khó tách - Cần validate trước khi lưu nhưng dữ liệu đã lỡ chui vào Entity. | Rõ ràng - Validation chạy độc lập trên đối tượng DTO. |
| **Persistence coupling**   | Cao - API AI phải biết cấu trúc của JPA Entity. | Thấp - Hoàn toàn không liên quan. |
| **Test**                   | Khó hơn - Phải mock persistence layer khi test parser. | Dễ hơn - Dễ dàng test logic validation độc lập mà không cần Data JPA. |
| **Evolution**              | Khó - Thay đổi cấu trúc bảng sẽ ảnh hưởng đến prompt LLM. | Dễ - Dễ dàng mapping qua lại nếu AI trả thêm trường mới. |
| **Security**               | Rủi ro hơn - SQL Injection hoặc mass assignment rủi ro từ LLM payload. | An toàn hơn - Data scrubbing tại Mapping layer. |
| **Maintainability**        | Thấp hơn - Code phình to, controller xử lý hỗn hợp. | Cao hơn - Module hóa, dễ bảo trì và đọc hiểu. |

## 9. Phân tích sâu về Defensive Programming

### LLM là nguồn dữ liệu không đáng tin tuyệt đối
LLM (AI) là một thành phần ngoại lai ("untrusted data source"). Khác với client-side validation, LLM có thể tùy ý sinh lỗi format hoặc thiếu field do ảo giác (hallucination). Thiết kế hệ thống phải đặt AI vào hộp đen giới hạn quyền lực: AI Output → DTO Validation → Mapping → Entity.

### Tại sao không dùng Entity làm DTO?
Entity đại diện cho một hàng trong Database, đi kèm với vòng đời Hibernate session. Nếu LLM can thiệp vào vòng đời này (ví dụ: tự đặt giá trị `@Id` hoặc tự set các quan hệ LAZY), hệ thống có thể bị bypass các ràng buộc an ninh và gây sụp đổ Database. "Hàng rào DTO" đứng giữa giúp giải quyết mọi vấn đề data-cleaning trước khi persistence.

### Phân tích Constructor mặc định của JPA
JPA framework dựa vào kỹ thuật reflection và proxy, nó yêu cầu một constructor rỗng (no-arguments) `protected IncidentReport() {}` để Hibernate tự do khởi tạo đối tượng khi lấy ra khỏi DB. Record DTO của Java không bị ép theo rule này, giúp nó trở nên gọn nhẹ và minh bạch.

### Phân tích ID auto-generated và Nullable Fields
Dữ liệu `@Id` và metadata như `@CreatedAt` do hệ thống quản lý. Để LLM nắm quyền điền `@Id` tương đương với việc mở cửa cho Injection. Bằng việc loại bỏ `id` khỏi Record `IncidentExtraction`, ta khóa vĩnh viễn cửa ngõ này. Tương tự, nếu LLM bỏ qua trường bắt buộc (Nullable), Bean Validation `@NotNull` trên Record sẽ chặn lại ngay tại Controller/Service thay vì chờ tới khi Hibernate tung Exception SQL.

---

## 10. Runtime Test

Khởi động hệ thống:
```text
2026-08-18T08:01:24.771+07:00  INFO 4552 --- [crm-incident-defensive-extraction] [           main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port 8080 (http) with context path '/'
2026-08-18T08:01:24.803+07:00  INFO 4552 --- [crm-incident-defensive-extraction] [           main] c.r.crm.CrmIncidentApplication           : Started CrmIncidentApplication in 8.082 seconds (process running for 8.5)
```

Log Insert SQL sau khi request thành công:
```sql
Hibernate: 
    insert 
    into
        incident_reports
        (description, incident_time, incident_type, location, severity, vehicle_plate, id) 
    values
        (?, ?, ?, ?, ?, ?, default)
```

## 11. API Test

### Request/Response Valid
Request:
```bash
Invoke-RestMethod -Uri http://localhost:8080/api/v1/incidents -Method Post -ContentType "application/json; charset=utf-8" -Body '{"vehiclePlate": "51A-12345", "incidentType": "TIRE_DAMAGE", "location": "Km 25 cao toc Ha Noi - Hai Phong", "incidentTime": "2026-08-18T14:30:00", "description": "Xe bi thung lop", "severity": 3}'
```
Response:
```text
id           : 1
vehiclePlate : 51A-12345
incidentType : TIRE_DAMAGE
location     : Km 25 cao toc Ha Noi - Hai Phong
incidentTime : 2026-08-18T14:30:00
description  : Xe bi thung lop
severity     : 3
```

### Request/Response Invalid (Severity = 10, Missing Vehicle Plate)
Request:
```bash
Invoke-RestMethod -Uri http://localhost:8080/api/v1/incidents -Method Post -ContentType "application/json" -Body '{"incidentType": "TIRE_DAMAGE", "location": "Km 25", "incidentTime": "2026-08-18T14:30:00", "description": "", "severity": 10}'
```
Response:
```text
Invoke-RestMethod : The remote server returned an error: (400) Bad Request.
Invalid AI extraction data
```

---

## Kết luận

**Phương án 2 – IncidentExtraction Record DTO → Validate → Mapping → IncidentReport Entity** được chọn làm kiến trúc tối ưu. Phương pháp này tách bạch trách nhiệm rõ ràng, dựng rào cản vững chắc ngăn sự xâm nhập trực tiếp của dữ liệu không đảm bảo từ LLM vào Entity, đảm bảo sự toàn vẹn của ứng dụng và cơ sở dữ liệu.
