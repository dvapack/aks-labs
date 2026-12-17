package aks.service;

import aks.dto.ProductView;
import aks.model.Category;
import aks.model.Product;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;
import java.util.List;

@Stateless
public class ProductService {
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    @PersistenceContext
    private EntityManager em;

    public List<ProductView> findAll() {
        return em.createQuery("select p from Product p join fetch p.category order by p.name", Product.class)
                .getResultList().stream()
                .map(ProductView::new)
                .toList();
    }

    public ProductView find(int id) {
        Product product = em.find(Product.class, id);
        return product == null ? null : new ProductView(product);
    }

    public boolean save(Integer id, String name, BigDecimal price, int quantity, int categoryId)
            throws InvalidDataException {
        if (name == null || name.isBlank() || name.length() > 100) {
            throw new InvalidDataException("Проверьте название товара.");
        }
        if (price == null || price.signum() < 0 || price.scale() < 0 || price.scale() > 2
                || price.compareTo(MAX_PRICE) > 0) {
            throw new InvalidDataException("Укажите цену от 0 до " + MAX_PRICE + " с точностью до копеек.");
        }
        if (quantity < 0) {
            throw new InvalidDataException("Остаток не может быть отрицательным.");
        }
        Product product = id == null ? new Product() : em.find(Product.class, id);
        Category category = em.find(Category.class, categoryId);
        if (product == null || category == null) {
            return false;
        }
        product.setName(name.strip());
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setCategory(category);
        if (id == null) {
            em.persist(product);
        }
        return true;
    }

    public void delete(int id) {
        Product product = em.find(Product.class, id);
        if (product != null) {
            em.remove(product);
        }
    }
}
