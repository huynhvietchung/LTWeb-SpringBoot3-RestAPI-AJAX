package vn.iotstar.Controller.api;

import java.sql.Timestamp;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.ProductModel;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;
import vn.iotstar.service.IStorageService;

@RestController
@RequestMapping(path = "/api/product")
@Tag(name = "Product API", description = "Các API CRUD quản lý sản phẩm (Product)")
public class ProductApiController {

    @Autowired
    private IProductService productService;

    @Autowired
    private ICategoryService categoryService;

    @Autowired
    private IStorageService storageService;

    @Operation(summary = "Lấy danh sách tất cả Product")
    @GetMapping
    public ResponseEntity<?> getAllProduct() {
        return new ResponseEntity<>(new Response(true, "Thành công", productService.findAll()), HttpStatus.OK);
    }

    @Operation(summary = "Tìm kiếm Product theo tên có phân trang")
    @GetMapping(path = "/search")
    public ResponseEntity<?> searchProduct(
            @RequestParam(value = "name", defaultValue = "") String name,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return new ResponseEntity<>(
                new Response(true, "Thành công",
                        productService.findByProductNameContaining(name, PageRequest.of(page, size))),
                HttpStatus.OK);
    }

    @Operation(summary = "Lấy chi tiết Product theo ID")
    @PostMapping(path = "/getProduct")
    public ResponseEntity<?> getProduct(@Validated @RequestParam("id") Long id) {
        Optional<Product> product = productService.findById(id);
        if (product.isPresent()) {
            return new ResponseEntity<>(new Response(true, "Thành công", product.get()), HttpStatus.OK);
        }
        return new ResponseEntity<>(new Response(false, "Không tìm thấy Product", null), HttpStatus.NOT_FOUND);
    }

    @Operation(summary = "Thêm mới Product (hỗ trợ upload ảnh)")
    @PostMapping(path = "/addProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addProduct(
            @Validated @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile productImages,
            @Validated @RequestParam("unitPrice") Double productPrice,
            @Validated @RequestParam("discount") Double promotionalPrice,
            @Validated @RequestParam("description") String productDescription,
            @Validated @RequestParam("categoryId") Long categoryId,
            @Validated @RequestParam("quantity") Integer quantity,
            @Validated @RequestParam("status") Short status) {
        Optional<Product> optProduct = productService.findByProductName(productName);
        if (optProduct.isPresent()) {
            return new ResponseEntity<>(
                    new Response(false, "Sản phẩm này đã tồn tại trong hệ thống", optProduct.get()),
                    HttpStatus.BAD_REQUEST);
        }

        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return new ResponseEntity<>(
                    new Response(false, "Không tìm thấy Category tương ứng", null),
                    HttpStatus.BAD_REQUEST);
        }

        ProductModel proModel = new ProductModel();
        proModel.setProductName(productName);
        proModel.setUnitPrice(productPrice);
        proModel.setDiscount(promotionalPrice);
        proModel.setDescription(productDescription);
        proModel.setCategoryId(categoryId);
        proModel.setQuantity(quantity);
        proModel.setStatus(status);
        proModel.setImageFile(productImages);

        Product product = new Product();
        BeanUtils.copyProperties(proModel, product);
        product.setCategory(optCategory.get());

        if (productImages != null && !productImages.isEmpty()) {
            String uuString = UUID.randomUUID().toString();
            product.setImages(storageService.getSorageFilename(productImages, uuString));
            storageService.store(productImages, product.getImages());
        }

        product.setCreateDate(new Timestamp(System.currentTimeMillis()));
        Product saved = productService.save(product);
        return new ResponseEntity<>(new Response(true, "Thêm Thành công", saved), HttpStatus.OK);
    }

    @Operation(summary = "Cập nhật thông tin Product")
    @PutMapping(path = "/updateProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateProduct(
            @Validated @RequestParam("productId") Long productId,
            @Validated @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile productImages,
            @Validated @RequestParam("unitPrice") Double productPrice,
            @Validated @RequestParam("discount") Double promotionalPrice,
            @Validated @RequestParam("description") String productDescription,
            @Validated @RequestParam("categoryId") Long categoryId,
            @Validated @RequestParam("quantity") Integer quantity,
            @Validated @RequestParam("status") Short status) {
        Optional<Product> optProduct = productService.findById(productId);
        if (optProduct.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Không tìm thấy Product", null), HttpStatus.BAD_REQUEST);
        }

        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return new ResponseEntity<>(
                    new Response(false, "Không tìm thấy Category tương ứng", null),
                    HttpStatus.BAD_REQUEST);
        }

        Product existing = optProduct.get();
        existing.setProductName(productName);
        existing.setUnitPrice(productPrice);
        existing.setDiscount(promotionalPrice);
        existing.setDescription(productDescription);
        existing.setQuantity(quantity);
        existing.setStatus(status);
        existing.setCategory(optCategory.get());

        if (productImages != null && !productImages.isEmpty()) {
            String uuString = UUID.randomUUID().toString();
            existing.setImages(storageService.getSorageFilename(productImages, uuString));
            storageService.store(productImages, existing.getImages());
        }

        Product saved = productService.save(existing);
        return new ResponseEntity<>(new Response(true, "Cập nhật Thành công", saved), HttpStatus.OK);
    }

    @Operation(summary = "Xóa Product theo ID")
    @DeleteMapping(path = "/deleteProduct")
    public ResponseEntity<?> deleteProduct(@Validated @RequestParam("productId") Long productId) {
        Optional<Product> optProduct = productService.findById(productId);
        if (optProduct.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Không tìm thấy Product", null), HttpStatus.BAD_REQUEST);
        }
        productService.delete(optProduct.get());
        return new ResponseEntity<>(new Response(true, "Xóa Thành công", optProduct.get()), HttpStatus.OK);
    }
}
