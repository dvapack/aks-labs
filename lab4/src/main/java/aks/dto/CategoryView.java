package aks.dto;

import aks.model.Category;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "category")
public record CategoryView(Integer id, String name, String description) {
    public CategoryView(Category category) {
        this(category.getId(), category.getName(), category.getDescription());
    }
}
