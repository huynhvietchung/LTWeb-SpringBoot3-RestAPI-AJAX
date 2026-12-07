package vn.iotstar.Controller.api;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import vn.iotstar.entity.Category;
import vn.iotstar.repository.CategoryRepository;

@SpringBootTest
@AutoConfigureMockMvc
class CategoryAPIControllerTest {

    @TempDir
    static Path tempUploadDir;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("storage.location", () -> tempUploadDir.toAbsolutePath().toString());
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void setUp() {
        categoryRepository.deleteAll();
    }

    @Test
    void getAllCategory_returnsAllCategories() throws Exception {
        Category c1 = new Category();
        c1.setCategoryName("Quần áo Nam");
        categoryRepository.save(c1);

        Category c2 = new Category();
        c2.setCategoryName("Quần áo Nữ");
        categoryRepository.save(c2);

        mockMvc.perform(get("/api/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.message", is("Thành công")))
                .andExpect(jsonPath("$.body", hasSize(2)));
    }

    @Test
    void getCategory_whenFound_returnsCategory() throws Exception {
        Category saved = new Category();
        saved.setCategoryName("Điện thoại");
        saved = categoryRepository.save(saved);

        mockMvc.perform(post("/api/category/getCategory")
                        .param("id", String.valueOf(saved.getCategoryId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body.categoryName", is("Điện thoại")));
    }

    @Test
    void getCategory_whenNotFound_returnsNotFound() throws Exception {
        mockMvc.perform(post("/api/category/getCategory")
                        .param("id", "9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(false)))
                .andExpect(jsonPath("$.message", is("Thất bại")));
    }

    @Test
    void addCategory_withMultipartIcon_savesAndReturnsOk() throws Exception {
        MockMultipartFile icon = new MockMultipartFile(
                "icon", "laptop.png", "image/png", "fake-image-content".getBytes());

        mockMvc.perform(multipart("/api/category/addCategory")
                        .file(icon)
                        .param("categoryName", "Laptop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.message", is("Thêm Thành công")))
                .andExpect(jsonPath("$.body.categoryName", is("Laptop")));
    }

    @Test
    void addCategory_whenDuplicateName_returnsBadRequest() throws Exception {
        Category existing = new Category();
        existing.setCategoryName("Laptop");
        categoryRepository.save(existing);

        MockMultipartFile icon = new MockMultipartFile(
                "icon", "laptop.png", "image/png", "fake-image-content".getBytes());

        mockMvc.perform(multipart("/api/category/addCategory")
                        .file(icon)
                        .param("categoryName", "Laptop"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(false)));
    }

    @Test
    void updateCategory_whenFound_updatesNameAndIcon() throws Exception {
        Category existing = new Category();
        existing.setCategoryName("Phụ kiện");
        existing = categoryRepository.save(existing);

        MockMultipartFile newIcon = new MockMultipartFile(
                "icon", "acc.png", "image/png", "updated-image".getBytes());

        mockMvc.perform(multipart(HttpMethod.PUT, "/api/category/updateCategory")
                        .file(newIcon)
                        .param("categoryId", String.valueOf(existing.getCategoryId()))
                        .param("categoryName", "Phụ kiện Gaming"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.message", is("Cập nhật Thành công")))
                .andExpect(jsonPath("$.body.categoryName", is("Phụ kiện Gaming")));
    }

    @Test
    void deleteCategory_whenFound_deletesSuccessfully() throws Exception {
        Category existing = new Category();
        existing.setCategoryName("Tạm thời");
        existing = categoryRepository.save(existing);

        mockMvc.perform(delete("/api/category/deleteCategory")
                        .param("categoryId", String.valueOf(existing.getCategoryId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.message", is("Xóa Thành công")));
    }

    @Test
    void swaggerOpenApiDocs_isAccessible() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }

    @Test
    void searchCategory_returnsPagedResults() throws Exception {
        Category c1 = new Category();
        c1.setCategoryName("Laptop Gaming");
        categoryRepository.save(c1);

        Category c2 = new Category();
        c2.setCategoryName("Laptop Văn Phòng");
        categoryRepository.save(c2);

        mockMvc.perform(get("/api/category/search")
                        .param("name", "Laptop")
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body.content", hasSize(1)))
                .andExpect(jsonPath("$.body.totalElements", is(2)));
    }
}
