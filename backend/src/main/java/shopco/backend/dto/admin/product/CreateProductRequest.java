package shopco.backend.dto.admin.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import shopco.backend.enums.ProductStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductRequest {
    
    @NotBlank(message = "Product name is required")
    private String name;
    
    @NotBlank(message = "Slug is required")
    private String slug;
    
    private String description;
    
    private String brandId;
    
    private String categoryId;
    
    private String defaultImage;
    private String seoMetaTitle;
    private String seoMetaDesc;
    
    @NotNull(message = "Status is required")
    private ProductStatus status;
    
    // Relations
    private List<ProductVariantDTO> variants;
    private List<ProductImageDTO> images;
    private List<String> tagIds;
}
