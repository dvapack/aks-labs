package aks.service;

import aks.dto.ProductView;
import aks.messaging.Outbox;
import aks.model.Category;
import aks.model.Product;
import aks.repository.CategoryRepository;
import aks.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ProductService {
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final Outbox outbox;

    public ProductService(ProductRepository products, CategoryRepository categories, Outbox outbox) {
        this.outbox = outbox;
        this.products = products;
        this.categories = categories;
    }

    public List<ProductView> findAll() {
        return products.findAllWithCategory().stream()
                .map(ProductView::new)
                .toList();
    }

    private Product getProduct(int id) {
        return products.findById(id).orElseThrow(EntityNotFoundException::new);
    }

    public ProductView find(int id) {
        return new ProductView(getProduct(id));
    }

    public ProductView save(Integer id, String name, BigDecimal price, Integer quantity, Integer categoryId) {
        if (name == null || name.isBlank() || name.length() > 100) {
            throw new InvalidDataException("Укажите название товара длиной до 100 символов.");
        }
        if (price == null || price.signum() < 0 || price.scale() < 0 || price.scale() > 2
                || price.compareTo(MAX_PRICE) > 0) {
            throw new InvalidDataException("Укажите цену от 0 до " + MAX_PRICE + " с точностью до копеек.");
        }
        if (quantity == null || quantity < 0) {
            throw new InvalidDataException("Укажите неотрицательный остаток.");
        }
        if (categoryId == null) {
            throw new InvalidDataException("Выберите категорию.");
        }
        XmlText.check(name);
        Product product = id == null ? new Product() : getProduct(id);
        Category category = categories.findById(categoryId).orElseThrow(EntityNotFoundException::new);
        Integer previousQuantity = id == null ? null : product.getQuantity();
        product.setName(name.strip());
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setCategory(category);
        if (id == null) {
            products.save(product);
        }
        ProductView view = new ProductView(product);
        outbox.add(id == null ? "INSERT" : "UPDATE", "Product", view, previousQuantity);
        return view;
    }

    public void delete(int id) {
        Product product = getProduct(id);
        outbox.add("DELETE", "Product", new ProductView(product), null);
        products.delete(product);
    }
}
