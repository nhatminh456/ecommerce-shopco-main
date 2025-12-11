package shopco.backend.dto.admin.product;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductVariantDTO {
    private String id;
    private String sku;
    private String attributes; // JSON string (e.g., {"size":"M","color":"Red"})
    private BigDecimal price;
    private BigDecimal salePrice;
    private Integer stockQuantity;
    private Float weight;
    private String barcode;
}
