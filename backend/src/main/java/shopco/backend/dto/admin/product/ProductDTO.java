package shopco.backend.dto.admin.product;

import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import shopco.backend.enums.ProductStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private String id;
    private String name;
    private String slug;
    private String description;
    
    // Brand & Category
    private String brandId;
    private String brandName;
    private String categoryId;
    private String categoryName;
    
    // Images
    private String defaultImage;
    private List<ProductImageDTO> images;
    
    // SEO
    private String seoMetaTitle;
    private String seoMetaDesc;
    
    // Status
    private ProductStatus status;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Relations
    private List<ProductVariantDTO> variants;
    private List<ProductTagDTO> tags;
}
