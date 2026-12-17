package aks.repository;

import aks.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    @Query("select p from Product p join fetch p.category order by p.name")
    List<Product> findAllWithCategory();

    boolean existsByCategoryId(int categoryId);
}
