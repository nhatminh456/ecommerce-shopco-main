package shopco.backend.repository.admin.product;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import shopco.backend.enums.ProductStatus;
import shopco.backend.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
    
    // Find by slug
    Product findBySlug(String slug);
    
    // Find by status
    Page<Product> findByStatus(ProductStatus status, Pageable pageable);
    
    // Find by brand
    Page<Product> findByBrandId(String brandId, Pageable pageable);
    
    // Find by category
    Page<Product> findByCategoryId(String categoryId, Pageable pageable);
    
    // Search by name
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Product> searchByName(@Param("keyword") String keyword, Pageable pageable);
    
    // Advanced search with filters
    @Query("SELECT p FROM Product p WHERE " +
           "(:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:brandId IS NULL OR p.brandId = :brandId) AND " +
           "(:categoryId IS NULL OR p.categoryId = :categoryId)")
    Page<Product> searchWithFilters(
        @Param("keyword") String keyword,
        @Param("status") ProductStatus status,
        @Param("brandId") String brandId,
        @Param("categoryId") String categoryId,
        Pageable pageable
    );
    
    // Count by status
    long countByStatus(ProductStatus status);
    
    // Check if slug exists
    boolean existsBySlug(String slug);
    
    // Find all by IDs
    List<Product> findAllByIdIn(List<String> ids);
}
