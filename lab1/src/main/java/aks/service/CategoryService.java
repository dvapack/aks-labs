package aks.service;

import aks.dto.CategoryView;
import aks.model.Category;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@Stateless
public class CategoryService {
    @PersistenceContext
    private EntityManager em;

    public List<CategoryView> findAll() {
        return em.createQuery("select c from Category c order by c.name", Category.class)
                .getResultList().stream()
                .map(CategoryView::new)
                .toList();
    }

    public CategoryView find(int id) {
        Category category = em.find(Category.class, id);
        return category == null ? null : new CategoryView(category);
    }

    public boolean save(Integer id, String name, String description)
            throws InvalidDataException {
        if (name == null || name.isBlank() || name.length() > 80
                || description == null || description.length() > 250) {
            throw new InvalidDataException("Проверьте название и описание категории.");
        }
        Category category = id == null ? new Category() : em.find(Category.class, id);
        if (category == null) {
            return false;
        }
        category.setName(name.strip());
        category.setDescription(description.strip());
        if (id == null) {
            em.persist(category);
        }
        return true;
    }

    public boolean delete(int id) {
        Category category = em.find(Category.class, id);
        if (category == null) {
            return true;
        }
        long count = em.createQuery("select count(p) from Product p where p.category.id = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult();
        if (count > 0) {
            return false;
        }
        em.remove(category);
        return true;
    }
}
