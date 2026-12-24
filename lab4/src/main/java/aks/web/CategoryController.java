package aks.web;

import aks.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CategoryController {
    private final CategoryService categories;

    public CategoryController(CategoryService categories) {
        this.categories = categories;
    }

    @GetMapping("/categories")
    public String list(@RequestParam(required = false) Integer id, Model model) {
        if (id != null) {
            model.addAttribute("category", categories.find(id));
        }
        model.addAttribute("categories", categories.findAll());
        return "categories";
    }

    @PostMapping("/categories")
    public String save(@RequestParam(required = false) Integer id,
                       @RequestParam String name, @RequestParam String description) {
        categories.save(id, name, description);
        return "redirect:/categories";
    }

    @PostMapping("/categories/delete")
    public String delete(@RequestParam int id) {
        if (!categories.delete(id)) {
            return "redirect:/categories?inUse=true";
        }
        return "redirect:/categories";
    }
}
