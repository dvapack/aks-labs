package aks.dto;

import aks.model.Category;

public record CategoryView(Integer id, String name, String description) {
    public CategoryView(Category category) {
        this(category.getId(), category.getName(), category.getDescription());
    }
}
