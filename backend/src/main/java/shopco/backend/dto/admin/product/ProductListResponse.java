package shopco.backend.dto.admin.product;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductListResponse {
    private List<ProductDTO> products;
    private long totalElements;
    private int totalPages;
    private int currentPage;
    private int pageSize;
}
