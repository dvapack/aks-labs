package aks.web;

import aks.dto.Products;
import aks.dto.ProductView;
import aks.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/products", produces = {"application/json", "application/xml"})
public class ProductRestController {
    public record ProductInput(String name, BigDecimal price, Integer quantity, Integer categoryId) {}

    private final ProductService products;

    public ProductRestController(ProductService products) {
        this.products = products;
    }

    @GetMapping(produces = "application/json")
    public List<ProductView> list() {
        return products.findAll();
    }

    @GetMapping(produces = "application/xml")
    public Products listXml() {
        return new Products(products.findAll());
    }

    @GetMapping("/{id}")
    public ProductView find(@PathVariable int id) {
        return products.find(id);
    }

    @PostMapping
    public ResponseEntity<ProductView> create(@RequestBody ProductInput product) {
        ProductView created = products.save(null, product.name(), product.price(), product.quantity(), product.categoryId());
        return ResponseEntity.created(URI.create("/api/products/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public ProductView update(@PathVariable int id, @RequestBody ProductInput product) {
        return products.save(id, product.name(), product.price(), product.quantity(), product.categoryId());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        products.delete(id);
    }
}
