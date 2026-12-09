package vn.iotstar.Controller.api;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Path;

import org.hamcrest.Matchers;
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
import vn.iotstar.repository.ProductRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ProductApiControllerTest {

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

    @Autowired
    private ProductRepository productRepository;

    private Category savedCategory;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();

        Category c = new Category();
        c.setCategoryName("Laptop");
        savedCategory = categoryRepository.save(c);
    }

    @Test
    void addGetUpdateSearchAndDeleteProduct_fullLifecycle() throws Exception {
        MockMultipartFile image = new MockMultipartFile(
                "imageFile", "macbook.png", "image/png", "fake-product-img".getBytes());

        // 1. Add Product
        mockMvc.perform(multipart("/api/product/addProduct")
                        .file(image)
                        .param("productName", "MacBook Pro M4")
                        .param("unitPrice", "45000000")
                        .param("discount", "5")
                        .param("description", "Apple Silicon M4")
                        .param("categoryId", String.valueOf(savedCategory.getCategoryId()))
                        .param("quantity", "12")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body.productName", is("MacBook Pro M4")))
                .andExpect(jsonPath("$.body.category.categoryName", is("Laptop")));

        Long productId = productRepository.findByProductName("MacBook Pro M4").orElseThrow().getProductId();
        String savedFilename = productRepository.findById(productId).orElseThrow().getImages();

        // 2. Serve uploaded product image via MediaController
        mockMvc.perform(get("/admin/products/images/" + savedFilename))
                .andExpect(status().isOk());

        // 3. Get all & get single Product
        mockMvc.perform(get("/api/product"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body", hasSize(1)));

        mockMvc.perform(post("/api/product/getProduct")
                        .param("id", String.valueOf(productId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.productName", is("MacBook Pro M4")));

        // 4. Search paginated
        mockMvc.perform(get("/api/product/search")
                        .param("name", "MacBook")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.totalElements", is(1)));

        // 5. Update Product (keeping old image when imageFile is omitted)
        mockMvc.perform(multipart(HttpMethod.PUT, "/api/product/updateProduct")
                        .param("productId", String.valueOf(productId))
                        .param("productName", "MacBook Pro M4 Max")
                        .param("unitPrice", "65000000")
                        .param("discount", "10")
                        .param("description", "Updated M4 Max")
                        .param("categoryId", String.valueOf(savedCategory.getCategoryId()))
                        .param("quantity", "5")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.productName", is("MacBook Pro M4 Max")))
                .andExpect(jsonPath("$.body.images", is(savedFilename)));

        // 6. Delete Product
        mockMvc.perform(delete("/api/product/deleteProduct")
                        .param("productId", String.valueOf(productId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)));
    }

    @Test
    void ajaxWebViews_renderSuccessfully() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categories/ajax"));

        mockMvc.perform(get("/admin/categories/ajax"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Danh sách Category (RESTful API + AJAX)")));

        mockMvc.perform(get("/admin/products/ajax"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Danh sách Product (RESTful API + AJAX)")));
    }
}
