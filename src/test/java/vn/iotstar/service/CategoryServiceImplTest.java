package vn.iotstar.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import vn.iotstar.entity.Category;
import vn.iotstar.repository.CategoryRepository;

@SpringBootTest
class CategoryServiceImplTest {

    @Autowired
    private ICategoryService categoryService;

    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void setUp() {
        categoryRepository.deleteAll();
    }

    @Test
    void saveAndKeepOldIconWhenNewIconBlank() {
        Category c = new Category();
        c.setCategoryName("Gaming");
        c.setIcon("old-icon.png");
        Category saved = categoryService.save(c);

        Category update = new Category();
        update.setCategoryId(saved.getCategoryId());
        update.setCategoryName("Gaming Pro");
        update.setIcon("");
        Category updated = categoryService.save(update);

        assertEquals("Gaming Pro", updated.getCategoryName());
        assertEquals("old-icon.png", updated.getIcon());
    }

    @Test
    void findByCategoryNameContaining_supportsPagination() {
        for (int i = 1; i <= 5; i++) {
            Category c = new Category();
            c.setCategoryName("Category " + i);
            categoryService.save(c);
        }

        Page<Category> page = categoryService.findByCategoryNameContaining("Category", PageRequest.of(0, 2));
        assertEquals(2, page.getContent().size());
        assertEquals(5, page.getTotalElements());

        Optional<Category> found = categoryService.findByCategoryName("Category 3");
        assertTrue(found.isPresent());
    }
}
