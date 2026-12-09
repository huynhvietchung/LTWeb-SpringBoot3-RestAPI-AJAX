package vn.iotstar.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminWebController {

    @GetMapping("/")
    public String home() {
        return "redirect:/admin/categories/ajax";
    }

    @GetMapping("/admin/categories/ajax")
    public String categoryAjaxPage() {
        return "admin/category-ajax";
    }

    @GetMapping("/admin/products/ajax")
    public String productAjaxPage() {
        return "admin/product-ajax";
    }
}
