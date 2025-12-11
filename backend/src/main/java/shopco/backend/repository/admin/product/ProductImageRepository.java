package shopco.backend.repository.admin.product;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import shopco.backend.model.ProductImage;

@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, String> {
    
    // Find all images by product ID
    List<ProductImage> findByProductIdOrderBySortOrderAsc(String productId);
    
    // Find all images by variant ID
    List<ProductImage> findByVariantIdOrderBySortOrderAsc(String variantId);
    
    // Delete all images by product ID
    void deleteByProductId(String productId);
    
    // Delete all images by variant ID
    void deleteByVariantId(String variantId);
}
