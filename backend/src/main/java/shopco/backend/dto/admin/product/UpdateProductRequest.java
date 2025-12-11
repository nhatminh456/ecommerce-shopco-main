package shopco.backend.dto.admin.product;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import shopco.backend.enums.ProductStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProductRequest {
    
    private String name;
    private String slug;
    private String description;
    private String brandId;
    private String categoryId;
    private String defaultImage;
    private String seoMetaTitle;
    private String seoMetaDesc;
    private ProductStatus status;
    
    // Relations
    private List<ProductVariantDTO> variants;
    private List<ProductImageDTO> images;
    private List<String> tagIds;
}
