package shopco.backend.controller.admin.product;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import shopco.backend.dto.admin.product.*;
import shopco.backend.enums.ProductStatus;
import shopco.backend.service.admin.product.ProductAdminService;

@RestController
@RequestMapping("/admin/products")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"}, allowCredentials = "false")
public class ProductAdminController {
    
    private final ProductAdminService productAdminService;
    
    /**
     * GET /admin/products - Get all products with pagination and filters
     */
    @GetMapping
    public ResponseEntity<ProductListResponse> getAllProducts(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "desc") String sortDir,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) ProductStatus status,
        @RequestParam(required = false) String brandId,
        @RequestParam(required = false) String categoryId
    ) {
        log.info("GET /admin/products - page: {}, size: {}, keyword: {}, status: {}", 
            page, size, keyword, status);
        
        ProductListResponse response = productAdminService.getAllProducts(
            page, size, sortBy, sortDir, keyword, status, brandId, categoryId
        );
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * GET /admin/products/{id} - Get single product by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable String id) {
        log.info("GET /admin/products/{}", id);
        
        try {
            ProductDTO product = productAdminService.getProductById(id);
            return ResponseEntity.ok(new ProductResponse(true, "Product retrieved successfully", product));
        } catch (RuntimeException e) {
            log.error("Error getting product: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ProductResponse(false, e.getMessage()));
        }
    }
    
    /**
     * POST /admin/products - Create new product
     */
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        log.info("POST /admin/products - Creating product: {}", request.getName());
        
        try {
            ProductDTO product = productAdminService.createProduct(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ProductResponse(true, "Product created successfully", product));
        } catch (RuntimeException e) {
            log.error("Error creating product: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ProductResponse(false, e.getMessage()));
        }
    }
    
    /**
     * PUT /admin/products/{id} - Update existing product
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
        @PathVariable String id,
        @Valid @RequestBody UpdateProductRequest request
    ) {
        log.info("PUT /admin/products/{} - Updating product", id);
        
        try {
            ProductDTO product = productAdminService.updateProduct(id, request);
            return ResponseEntity.ok(new ProductResponse(true, "Product updated successfully", product));
        } catch (RuntimeException e) {
            log.error("Error updating product: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ProductResponse(false, e.getMessage()));
        }
    }
    
    /**
     * DELETE /admin/products/{id} - Delete single product
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteProduct(@PathVariable String id) {
        log.info("DELETE /admin/products/{}", id);
        
        try {
            productAdminService.deleteProduct(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Product deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            log.error("Error deleting product: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * POST /admin/products/bulk-delete - Delete multiple products
     */
    @PostMapping("/bulk-delete")
    public ResponseEntity<Map<String, Object>> bulkDeleteProducts(@RequestBody List<String> ids) {
        log.info("POST /admin/products/bulk-delete - Deleting {} products", ids.size());
        
        try {
            productAdminService.bulkDeleteProducts(ids);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", ids.size() + " products deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            log.error("Error in bulk delete: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * PATCH /admin/products/{id}/status - Update product status
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<ProductResponse> updateProductStatus(
        @PathVariable String id,
        @RequestParam ProductStatus status
    ) {
        log.info("PATCH /admin/products/{}/status - New status: {}", id, status);
        
        try {
            ProductDTO product = productAdminService.updateProductStatus(id, status);
            return ResponseEntity.ok(new ProductResponse(true, "Product status updated successfully", product));
        } catch (RuntimeException e) {
            log.error("Error updating product status: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ProductResponse(false, e.getMessage()));
        }
    }
    
    /**
     * POST /admin/products/bulk-status - Update status for multiple products
     */
    @PostMapping("/bulk-status")
    public ResponseEntity<Map<String, Object>> bulkUpdateStatus(
        @RequestParam ProductStatus status,
        @RequestBody List<String> ids
    ) {
        log.info("POST /admin/products/bulk-status - Updating status to {} for {} products", 
            status, ids.size());
        
        try {
            productAdminService.bulkUpdateStatus(ids, status);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", ids.size() + " products updated to " + status);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            log.error("Error in bulk status update: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * POST /admin/products/{id}/publish - Publish product
     */
    @PostMapping("/{id}/publish")
    public ResponseEntity<ProductResponse> publishProduct(@PathVariable String id) {
        log.info("POST /admin/products/{}/publish", id);
        return updateProductStatus(id, ProductStatus.PUBLISHED);
    }
    
    /**
     * POST /admin/products/{id}/archive - Archive product
     */
    @PostMapping("/{id}/archive")
    public ResponseEntity<ProductResponse> archiveProduct(@PathVariable String id) {
        log.info("POST /admin/products/{}/archive", id);
        return updateProductStatus(id, ProductStatus.ARCHIVED);
    }
}
