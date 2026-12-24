package aks.dto;

import aks.model.Product;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.math.BigDecimal;

@JacksonXmlRootElement(localName = "product")
public record ProductView(Integer id, String name, BigDecimal price, Integer quantity,
                          Integer categoryId, String categoryName) {
    public ProductView(Product product) {
        this(product.getId(), product.getName(), product.getPrice(), product.getQuantity(),
                product.getCategory().getId(), product.getCategory().getName());
    }
}
