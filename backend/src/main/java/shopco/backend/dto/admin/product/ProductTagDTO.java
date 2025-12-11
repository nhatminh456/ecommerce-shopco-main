package shopco.backend.dto.admin.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductTagDTO {
    private String tagId;
    private String tagName;
    private String tagSlug;
}
