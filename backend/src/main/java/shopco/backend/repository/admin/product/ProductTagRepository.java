package shopco.backend.repository.admin.product;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import shopco.backend.model.ProductTag;
import shopco.backend.model.ProductTagId;

@Repository
public interface ProductTagRepository extends JpaRepository<ProductTag, ProductTagId> {
    
    // Find all tags by product ID
    List<ProductTag> findByProductId(String productId);
    
    // Delete all tags by product ID
    void deleteByProductId(String productId);
    
    // Find products by tag ID
    List<ProductTag> findByTagId(String tagId);
    
    // Check if product has specific tag
    @Query("SELECT COUNT(pt) > 0 FROM ProductTag pt WHERE pt.productId = :productId AND pt.tagId = :tagId")
    boolean existsByProductIdAndTagId(@Param("productId") String productId, @Param("tagId") String tagId);
}
