package shopco.backend.dto.admin.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductImageDTO {
    private String id;
    private String variantId; // null if it's product default image
    private String url;
    private String altText;
    private Integer sortOrder;
}
