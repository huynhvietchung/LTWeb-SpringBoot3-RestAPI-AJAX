# LTWeb - Spring Boot 3 RESTful API, Swagger 3 & AJAX

**Thông tin sinh viên:**
- **Họ và tên:** Huỳnh Viết Chung
- **MSSV:** 24110009
- **Môn học:** Lập trình Web (WEBPR330479)

## Nội dung đã hoàn thành (Mục 2, Mục 3 & Mục 4)
1. **Cấu hình Spring Boot 3 & Swagger 3:**
   - JPA, Validation, Thymeleaf, Lombok, Commons IO, File Upload và **Swagger 3** (`springdoc-openapi-starter-webmvc-ui`).
2. **RESTful API Category (`/api/category`):**
   - `GET /api/category` — Lấy danh sách tất cả Category
   - `GET /api/category/search?name=...&page=0&size=10` — Tìm kiếm Category có phân trang
   - `POST /api/category/getCategory?id=...` — Lấy chi tiết Category theo ID
   - `POST /api/category/addCategory` — Thêm mới Category (kèm upload icon `MultipartFile`)
   - `PUT /api/category/updateCategory` — Cập nhật Category (kèm upload icon tùy chọn)
   - `DELETE /api/category/deleteCategory?categoryId=...` — Xóa Category theo ID
3. **RESTful API Product (`/api/product`):**
   - `GET /api/product` — Lấy danh sách tất cả Product (kèm thông tin Category)
   - `GET /api/product/search?name=...&page=0&size=10` — Tìm kiếm Product có phân trang
   - `POST /api/product/getProduct?id=...` — Lấy chi tiết Product theo ID
   - `POST /api/product/addProduct` — Thêm mới Product (kèm upload ảnh `MultipartFile`)
   - `PUT /api/product/updateProduct` — Cập nhật Product
   - `DELETE /api/product/deleteProduct?productId=...` — Xóa Product theo ID
4. **Giao diện AJAX (jQuery + Bootstrap 5 Modal):**
   - Trang CRUD Category AJAX: `http://localhost:8082/admin/categories/ajax`
   - Trang CRUD Product AJAX: `http://localhost:8082/admin/products/ajax`
   - Phục vụ ảnh upload: `/admin/categories/images/{filename}`, `/admin/products/images/{filename}`

## Chạy ứng dụng
```bash
./mvnw spring-boot:run
```
- Giao diện Category AJAX: `http://localhost:8082/admin/categories/ajax`
- Giao diện Product AJAX: `http://localhost:8082/admin/products/ajax`
- Swagger 3 UI: `http://localhost:8082/swagger-ui/index.html`
- H2 Console: `http://localhost:8082/h2-console`
