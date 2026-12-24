package aks.web;

import aks.dto.Categories;
import aks.dto.CategoryView;
import aks.dto.Products;
import aks.dto.ProductView;
import aks.service.CategoryService;
import aks.web.ApiErrorHandler.ApiError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/categories", produces = {"application/json", "application/xml"})
public class CategoryRestController {
    private final CategoryService categories;

    public CategoryRestController(CategoryService categories) {
        this.categories = categories;
    }

    @GetMapping(produces = "application/json")
    public List<CategoryView> list() {
        return categories.findAll();
    }

    @GetMapping(produces = "application/xml")
    public Categories listXml() {
        return new Categories(categories.findAll());
    }

    @GetMapping("/{id}")
    public CategoryView find(@PathVariable int id) {
        return categories.find(id);
    }

    @GetMapping(value = "/{id}/products", produces = "application/json")
    public List<ProductView> products(@PathVariable int id) {
        return categories.findProducts(id);
    }

    @GetMapping(value = "/{id}/products", produces = "application/xml")
    public Products productsXml(@PathVariable int id) {
        return new Products(categories.findProducts(id));
    }

    @PostMapping
    public ResponseEntity<CategoryView> create(@RequestBody CategoryView category) {
        CategoryView created = categories.save(null, category.name(), category.description());
        return ResponseEntity.created(URI.create("/api/categories/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public CategoryView update(@PathVariable int id, @RequestBody CategoryView category) {
        return categories.save(id, category.name(), category.description());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiError> delete(@PathVariable int id) {
        if (!categories.delete(id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError("В категории есть товары."));
        }
        return ResponseEntity.noContent().build();
    }
}
