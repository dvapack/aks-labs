package aks.service;

import aks.dto.CategoryView;
import aks.dto.ProductView;
import aks.model.Category;
import aks.repository.CategoryRepository;
import aks.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryService {
    private final CategoryRepository categories;
    private final ProductRepository products;

    public CategoryService(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    public List<CategoryView> findAll() {
        return categories.findAll(Sort.by("name")).stream()
                .map(CategoryView::new)
                .toList();
    }

    private Category getCategory(int id) {
        return categories.findById(id).orElseThrow(EntityNotFoundException::new);
    }

    public CategoryView find(int id) {
        return new CategoryView(getCategory(id));
    }

    public List<ProductView> findProducts(int id) {
        return products.findByCategoryOrderByName(getCategory(id)).stream()
                .map(ProductView::new)
                .toList();
    }

    public CategoryView save(Integer id, String name, String description) {
        if (name == null || name.isBlank() || name.length() > 80) {
            throw new InvalidDataException("Укажите название категории длиной до 80 символов.");
        }
        if (description == null || description.length() > 250) {
            throw new InvalidDataException("Описание категории не должно превышать 250 символов.");
        }
        XmlText.check(name);
        XmlText.check(description);
        Category category = id == null ? new Category() : getCategory(id);
        category.setName(name.strip());
        category.setDescription(description.strip());
        if (id == null) {
            categories.save(category);
        }
        return new CategoryView(category);
    }

    public boolean delete(int id) {
        Category category = getCategory(id);
        if (products.existsByCategoryId(id)) {
            return false;
        }
        categories.delete(category);
        return true;
    }
}
