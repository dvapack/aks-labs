package aks.dto;

import aks.model.Product;

import java.math.BigDecimal;

public record ProductView(Integer id, String name, BigDecimal price, int quantity,
                          Integer categoryId, String categoryName) {
    public ProductView(Product product) {
        this(product.getId(), product.getName(), product.getPrice(), product.getQuantity(),
                product.getCategory().getId(), product.getCategory().getName());
    }
}
