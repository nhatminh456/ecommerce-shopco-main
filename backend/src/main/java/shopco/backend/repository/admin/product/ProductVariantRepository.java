package shopco.backend.repository.admin.product;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import shopco.backend.model.ProductVariant;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, String> {
    
    // Find all variants by product ID
    List<ProductVariant> findByProductId(String productId);
    
    // Find variant by SKU
    ProductVariant findBySku(String sku);
    
    // Check if SKU exists
    boolean existsBySku(String sku);
    
    // Delete all variants by product ID
    void deleteByProductId(String productId);
    
    // Count variants by product ID
    long countByProductId(String productId);
}
