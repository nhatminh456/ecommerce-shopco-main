package shopco.backend.service.admin.product;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import shopco.backend.dto.admin.product.*;
import shopco.backend.enums.ProductStatus;
import shopco.backend.model.*;
import shopco.backend.repository.admin.product.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Product Admin Service Tests")
class ProductAdminServiceTest {

    @Mock
    private ProductRepository productRepository;
    
    @Mock
    private ProductVariantRepository variantRepository;
    
    @Mock
    private ProductImageRepository imageRepository;
    
    @Mock
    private ProductTagRepository productTagRepository;
    
    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private ProductAdminService productAdminService;

    private CreateProductRequest validRequest;
    private Product mockProduct;

    @BeforeEach
    void setUp() {
        // Setup valid request
        validRequest = new CreateProductRequest();
        validRequest.setName("Ao Thun Nike");
        validRequest.setSlug("ao-thun-nike");
        validRequest.setDescription("Ao thun cao cap");
        validRequest.setBrandId("brand-001");
        validRequest.setCategoryId("cat-001");
        validRequest.setStatus(ProductStatus.DRAFT);
        
        // Add variants
        ProductVariantDTO variant = new ProductVariantDTO();
        variant.setSku("NIKE-M-WHITE");
        variant.setAttributes("{\"size\":\"M\",\"color\":\"White\"}");
        variant.setPrice(new BigDecimal("500000.00"));
        variant.setStockQuantity(100);
        validRequest.setVariants(List.of(variant));
        
        // Setup mock Product
        mockProduct = new Product();
        mockProduct.setId("prod-001");
        mockProduct.setName("Ao Thun Nike");
        mockProduct.setSlug("ao-thun-nike");
        mockProduct.setStatus(ProductStatus.DRAFT);
    }

    // =================== CREATE PRODUCT TESTS ===================

    @Test
    @DisplayName("Tạo sản phẩm thành công khi dữ liệu hợp lệ")
    void createProduct_shouldSuccess_whenDataIsValid() {
        // Given
        when(productRepository.existsBySlug(validRequest.getSlug())).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(mockProduct);
        
        // When
        ProductDTO result = productAdminService.createProduct(validRequest);
        
        // Then
        assertNotNull(result);
        assertEquals("Ao Thun Nike", result.getName());
        verify(productRepository).existsBySlug(validRequest.getSlug());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Ném ngoại lệ khi slug đã tồn tại")
    void createProduct_shouldThrowException_whenSlugAlreadyExists() {
        // Given
        when(productRepository.existsBySlug(validRequest.getSlug())).thenReturn(true);
        
        // When & Then
        assertThrows(RuntimeException.class, () -> {
            productAdminService.createProduct(validRequest);
        });
        
        verify(productRepository).existsBySlug(validRequest.getSlug());
        verify(productRepository, never()).save(any());
    }

    // =================== UPDATE PRODUCT TESTS ===================

    @Test
    @DisplayName("Cập nhật sản phẩm thành công")
    void updateProduct_shouldSuccess_whenDataIsValid() {
        // Given
        String productId = "prod-001";
        UpdateProductRequest updateRequest = new UpdateProductRequest();
        updateRequest.setName("Ao Thun Nike Updated");
        updateRequest.setDescription("Mo ta moi");
        updateRequest.setStatus(ProductStatus.PUBLISHED);
        
        when(productRepository.findById(productId)).thenReturn(Optional.of(mockProduct));
        when(productRepository.save(any(Product.class))).thenReturn(mockProduct);
        
        // When
        ProductDTO result = productAdminService.updateProduct(productId, updateRequest);
        
        // Then
        assertNotNull(result);
        verify(productRepository).findById(productId);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Ném ngoại lệ khi sản phẩm không tồn tại")
    void updateProduct_shouldThrowException_whenProductNotFound() {
        // Given
        String productId = "non-existent";
        UpdateProductRequest updateRequest = new UpdateProductRequest();
        when(productRepository.findById(productId)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(RuntimeException.class, () -> {
            productAdminService.updateProduct(productId, updateRequest);
        });
        
        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any());
    }

    // =================== DELETE PRODUCT TESTS ===================

    @Test
    @DisplayName("Xóa sản phẩm thành công")
    void deleteProduct_shouldSuccess_whenProductExists() {
        // Given
        String productId = "prod-001";
        when(productRepository.existsById(productId)).thenReturn(true);
        
        // When
        productAdminService.deleteProduct(productId);
        
        // Then
        verify(productRepository).existsById(productId);
        verify(productRepository).deleteById(productId);
    }

    @Test
    @DisplayName("Ném ngoại lệ khi xóa sản phẩm không tồn tại")
    void deleteProduct_shouldThrowException_whenProductNotFound() {
        // Given
        String productId = "non-existent";
        when(productRepository.existsById(productId)).thenReturn(false);
        
        // When & Then
        assertThrows(RuntimeException.class, () -> {
            productAdminService.deleteProduct(productId);
        });
        
        verify(productRepository).existsById(productId);
        verify(productRepository, never()).deleteById(any());
    }

    // =================== SEARCH/FILTER TESTS ===================

    @Test
    @DisplayName("Tìm kiếm sản phẩm theo từ khóa")
    void getAllProducts_shouldReturnFilteredProducts_whenKeywordProvided() {
        // Given
        String keyword = "Nike";
        List<Product> products = List.of(mockProduct);
        Page<Product> productPage = new PageImpl<>(products);
        
        when(productRepository.searchWithFilters(eq(keyword), isNull(), isNull(), isNull(), any(PageRequest.class)))
            .thenReturn(productPage);
        
        // When
        ProductListResponse result = productAdminService.getAllProducts(0, 10, "createdAt", "desc", keyword, null, null, null);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(productRepository).searchWithFilters(eq(keyword), isNull(), isNull(), isNull(), any(PageRequest.class));
    }

    @Test
    @DisplayName("Lọc sản phẩm theo trạng thái PUBLISHED")
    void getAllProducts_shouldReturnPublishedProducts_whenStatusFilter() {
        // Given
        ProductStatus status = ProductStatus.PUBLISHED;
        mockProduct.setStatus(status);
        List<Product> products = List.of(mockProduct);
        Page<Product> productPage = new PageImpl<>(products);
        
        when(productRepository.searchWithFilters(isNull(), eq(status), isNull(), isNull(), any(PageRequest.class)))
            .thenReturn(productPage);
        
        // When
        ProductListResponse result = productAdminService.getAllProducts(0, 10, "createdAt", "desc", null, status, null, null);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(productRepository).searchWithFilters(isNull(), eq(status), isNull(), isNull(), any(PageRequest.class));
    }

    // =================== BULK OPERATIONS TESTS ===================

    @Test
    @DisplayName("Xóa nhiều sản phẩm thành công")
    void bulkDeleteProducts_shouldSuccess_whenAllProductsExist() {
        // Given
        List<String> productIds = List.of("prod-001", "prod-002", "prod-003");
        
        // Mock existsById cho từng product
        when(productRepository.existsById(anyString())).thenReturn(true);
        
        // When
        productAdminService.bulkDeleteProducts(productIds);
        
        // Then
        verify(productRepository, times(productIds.size())).existsById(anyString());
        verify(productRepository, times(productIds.size())).deleteById(anyString());
    }

    @Test
    @DisplayName("Cập nhật trạng thái hàng loạt thành công")
    void bulkUpdateStatus_shouldSuccess_whenAllProductsExist() {
        // Given
        List<String> productIds = List.of("prod-001", "prod-002");
        ProductStatus newStatus = ProductStatus.PUBLISHED;
        
        List<Product> products = new ArrayList<>();
        for (String id : productIds) {
            Product p = new Product();
            p.setId(id);
            p.setStatus(ProductStatus.DRAFT);
            products.add(p);
        }
        
        when(productRepository.findAllByIdIn(productIds)).thenReturn(products);
        
        // When
        productAdminService.bulkUpdateStatus(productIds, newStatus);
        
        // Then
        verify(productRepository).findAllByIdIn(productIds);
        verify(productRepository).saveAll(products);
    }
}
