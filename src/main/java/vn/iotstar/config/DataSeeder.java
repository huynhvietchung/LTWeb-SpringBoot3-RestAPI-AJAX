package vn.iotstar.config;

import java.sql.Timestamp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Configuration
@Profile("!test")
public class DataSeeder {

    @Bean
    CommandLineRunner seedSampleData(CategoryRepository categoryRepository, ProductRepository productRepository) {
        return args -> {
            if (categoryRepository.count() > 0) {
                return;
            }

            Category laptop = new Category(null, "Laptop & Macbook", null, null);
            Category phone = new Category(null, "Điện thoại thông minh", null, null);
            Category accessory = new Category(null, "Phụ kiện công nghệ", null, null);

            laptop = categoryRepository.save(laptop);
            phone = categoryRepository.save(phone);
            accessory = categoryRepository.save(accessory);

            Timestamp now = new Timestamp(System.currentTimeMillis());

            productRepository.save(new Product(null, "MacBook Air M3 13 inch", 15, 27990000, null,
                    "Chip Apple M3, RAM 16GB, SSD 256GB", 5.0, now, (short) 1, laptop));
            productRepository.save(new Product(null, "ASUS ROG Strix G16", 8, 34990000, null,
                    "Intel Core i7-13650HX, RTX 4060, Màn 165Hz", 10.0, now, (short) 1, laptop));
            productRepository.save(new Product(null, "iPhone 16 Pro Max 256GB", 20, 33990000, null,
                    "Titan Tự Nhiên, Chip A18 Pro", 3.0, now, (short) 1, phone));
            productRepository.save(new Product(null, "Chuột Logitech MX Master 3S", 35, 2490000, null,
                    "Chuột không dây Quiet Click, cảm biến 8000 DPI", 12.0, now, (short) 1, accessory));
        };
    }
}
