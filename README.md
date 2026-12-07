# LTWeb - Spring Boot 3 RESTful API, Swagger 3 & AJAX

**Thông tin sinh viên:**
- **Họ và tên:** Huỳnh Viết Chung
- **MSSV:** 24110009
- **Môn học:** Lập trình Web (WEBPR330479)

## Nội dung đã hoàn thành (Mục 2 & Mục 3)
- Cấu hình Spring Boot 3 với JPA, Validation, Lombok, Commons IO, File Upload và **Swagger 3** (`springdoc-openapi-starter-webmvc-ui`).
- Xây dựng Entity `Category` và `Product` với quan hệ `@OneToMany` / `@ManyToOne`.
- Xây dựng `CategoryRepository` và `ProductRepository` hỗ trợ tìm kiếm và phân trang (`Pageable`).
- Xây dựng tầng Service (`ICategoryService`, `CategoryServiceImpl`, `IStorageService`, `FileSystemStorageServiceImpl`).
- Xây dựng `Response` wrapper chuẩn cho REST API.
- Xây dựng `CategoryAPIController` (`/api/category`) với đầy đủ các endpoint CRUD:
  - `GET /api/category` — Lấy danh sách tất cả Category
  - `POST /api/category/getCategory?id=...` — Lấy chi tiết Category theo ID
  - `POST /api/category/addCategory` — Thêm mới Category (kèm upload icon `MultipartFile`)
  - `PUT /api/category/updateCategory` — Cập nhật Category (kèm upload icon tùy chọn)
  - `DELETE /api/category/deleteCategory?categoryId=...` — Xóa Category theo ID
- Kiểm thử với JUnit 5 & MockMvc (`CategoryAPIControllerTest`, `CategoryServiceImplTest`).

## Chạy ứng dụng
```bash
./mvnw spring-boot:run
```
- Swagger UI: `http://localhost:8082/swagger-ui/index.html`
- H2 Console: `http://localhost:8082/h2-console`

## Nội dung tiếp theo (Mục 4)
- API CRUD cho `Product` và giao diện AJAX (jQuery + Bootstrap 5 Modal).
