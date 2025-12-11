package shopco.backend.dto.admin.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private boolean success;
    private String message;
    private ProductDTO product;
    
    public ProductResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
}
