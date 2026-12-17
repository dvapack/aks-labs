package aks.web;

import aks.service.CategoryService;
import aks.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@Controller
public class ProductController {
    private final ProductService products;
    private final CategoryService categories;

    public ProductController(ProductService products, CategoryService categories) {
        this.products = products;
        this.categories = categories;
    }

    @GetMapping({"/", "/products"})
    public String list(@RequestParam(required = false) Integer id, Model model) {
        if (id != null) {
            model.addAttribute("product", products.find(id));
        }
        model.addAttribute("products", products.findAll());
        model.addAttribute("categories", categories.findAll());
        return "products";
    }

    @PostMapping("/products")
    public String save(@RequestParam(required = false) Integer id, @RequestParam String name,
                       @RequestParam BigDecimal price, @RequestParam int quantity,
                       @RequestParam int categoryId) {
        products.save(id, name, price, quantity, categoryId);
        return "redirect:/products";
    }

    @PostMapping("/products/delete")
    public String delete(@RequestParam int id) {
        products.delete(id);
        return "redirect:/products";
    }
}
