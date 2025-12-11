package shopco.backend.service.admin.product;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import shopco.backend.dto.admin.product.*;
import shopco.backend.enums.ProductStatus;
import shopco.backend.model.*;
import shopco.backend.repository.admin.product.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductAdminService {
    
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductImageRepository imageRepository;
    private final ProductTagRepository productTagRepository;
    private final TagRepository tagRepository;
    
    /**
     * Get all products with pagination and filters
     */
    public ProductListResponse getAllProducts(
        int page, 
        int size, 
        String sortBy, 
        String sortDir,
        String keyword,
        ProductStatus status,
        String brandId,
        String categoryId
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc") 
            ? Sort.by(sortBy).ascending() 
            : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Product> productPage;
        
        // Apply filters
        if (keyword != null || status != null || brandId != null || categoryId != null) {
            productPage = productRepository.searchWithFilters(keyword, status, brandId, categoryId, pageable);
        } else {
            productPage = productRepository.findAll(pageable);
        }
        
        List<ProductDTO> productDTOs = productPage.getContent().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        
        return new ProductListResponse(
            productDTOs,
            productPage.getTotalElements(),
            productPage.getTotalPages(),
            productPage.getNumber(),
            productPage.getSize()
        );
    }
    
    /**
     * Get single product by ID
     */
    public ProductDTO getProductById(String id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        return convertToDTO(product);
    }
    
    /**
     * Create new product
     */
    @Transactional
    public ProductDTO createProduct(CreateProductRequest request) {
        // Check if slug exists
        if (productRepository.existsBySlug(request.getSlug())) {
            throw new RuntimeException("Product slug already exists: " + request.getSlug());
        }
        
        // Create product entity
        Product product = new Product();
        product.setId(UUID.randomUUID().toString());
        product.setName(request.getName());
        product.setSlug(request.getSlug());
        product.setDescription(request.getDescription());
        product.setBrandId(request.getBrandId());
        product.setCategoryId(request.getCategoryId());
        product.setDefaultImage(request.getDefaultImage());
        product.setSeoMetaTitle(request.getSeoMetaTitle());
        // Save product
        product = productRepository.save(product);
        
        // Save variants
        if (request.getVariants() != null && !request.getVariants().isEmpty()) {
            saveVariants(product.getId(), request.getVariants());
        }
        
        // Save images
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            saveImages(product.getId(), request.getImages());
        }
        
        // Save tags
        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            saveTags(product.getId(), request.getTagIds());
        }
        
        log.info("Product created successfully with id: {}", product.getId());
        return convertToDTO(product);
    }
    
    /**
     * Update existing product
     */
    @Transactional
    public ProductDTO updateProduct(String id, UpdateProductRequest request) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        
        // Check slug uniqueness if changed
        if (request.getSlug() != null && !request.getSlug().equals(product.getSlug())) {
            if (productRepository.existsBySlug(request.getSlug())) {
                throw new RuntimeException("Product slug already exists: " + request.getSlug());
            }
            product.setSlug(request.getSlug());
        }
        
        // Update fields
        if (request.getName() != null) product.setName(request.getName());
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        if (request.getBrandId() != null) product.setBrandId(request.getBrandId());
        if (request.getCategoryId() != null) product.setCategoryId(request.getCategoryId());
        if (request.getDefaultImage() != null) product.setDefaultImage(request.getDefaultImage());
        if (request.getSeoMetaTitle() != null) product.setSeoMetaTitle(request.getSeoMetaTitle());
        if (request.getSeoMetaDesc() != null) product.setSeoMetaDesc(request.getSeoMetaDesc());
        if (request.getStatus() != null) product.setStatus(request.getStatus());
        
        // Save product
        product = productRepository.save(product);
        
        // Update variants
        if (request.getVariants() != null) {
            variantRepository.deleteByProductId(id);
            saveVariants(id, request.getVariants());
        }
        
        // Update images
        if (request.getImages() != null) {
            imageRepository.deleteByProductId(id);
            saveImages(id, request.getImages());
        }
        
        // Update tags
        if (request.getTagIds() != null) {
            productTagRepository.deleteByProductId(id);
            saveTags(id, request.getTagIds());
        }
        
        log.info("Product updated successfully with id: {}", id);
        return convertToDTO(product);
    }
    
    /**
     * Delete product
     */
    @Transactional
    public void deleteProduct(String id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        
        // Delete related data
        variantRepository.deleteByProductId(id);
        imageRepository.deleteByProductId(id);
        productTagRepository.deleteByProductId(id);
        
        // Delete product
        productRepository.deleteById(id);
        log.info("Product deleted successfully with id: {}", id);
    }
    
    /**
     * Bulk delete products
     */
    @Transactional
    public void bulkDeleteProducts(List<String> ids) {
        ids.forEach(this::deleteProduct);
        log.info("Bulk deleted {} products", ids.size());
    }
    
    /**
     * Update product status (Publish/Archived)
     */
    @Transactional
    public ProductDTO updateProductStatus(String id, ProductStatus status) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        
        product.setStatus(status);
        product = productRepository.save(product);
        
        log.info("Product status updated to {} for id: {}", status, id);
        return convertToDTO(product);
    }
    
    /**
     * Bulk update product status
     */
    @Transactional
    public void bulkUpdateStatus(List<String> ids, ProductStatus status) {
        List<Product> products = productRepository.findAllByIdIn(ids);
        products.forEach(product -> product.setStatus(status));
        productRepository.saveAll(products);
        log.info("Bulk updated status to {} for {} products", status, ids.size());
    }
    
    // =================== HELPER METHODS ===================
    
    /**
     * Convert Product entity to ProductDTO
     */
    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setSlug(product.getSlug());
        dto.setDescription(product.getDescription());
        dto.setBrandId(product.getBrandId());
        dto.setCategoryId(product.getCategoryId());
        dto.setDefaultImage(product.getDefaultImage());
        dto.setSeoMetaTitle(product.getSeoMetaTitle());
        dto.setSeoMetaDesc(product.getSeoMetaDesc());
        dto.setStatus(product.getStatus());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        
        // Set brand and category names if available
        if (product.getBrand() != null) {
            dto.setBrandName(product.getBrand().getName());
        }
        if (product.getCategory() != null) {
            dto.setCategoryName(product.getCategory().getName());
        }
        
        // Convert variants
        List<ProductVariant> variants = variantRepository.findByProductId(product.getId());
        dto.setVariants(variants.stream()
            .map(this::convertVariantToDTO)
            .collect(Collectors.toList()));
        
        // Convert images
        List<ProductImage> images = imageRepository.findByProductIdOrderBySortOrderAsc(product.getId());
        dto.setImages(images.stream()
            .map(this::convertImageToDTO)
            .collect(Collectors.toList()));
        
        // Convert tags
        List<ProductTag> productTags = productTagRepository.findByProductId(product.getId());
        dto.setTags(productTags.stream()
            .map(this::convertTagToDTO)
            .collect(Collectors.toList()));
        
        return dto;
    }
    
    private ProductVariantDTO convertVariantToDTO(ProductVariant variant) {
        ProductVariantDTO dto = new ProductVariantDTO();
        dto.setId(variant.getId());
        dto.setSku(variant.getSku());
        dto.setAttributes(variant.getAttributes());
        dto.setPrice(variant.getPrice());
        dto.setSalePrice(variant.getSalePrice());
        dto.setStockQuantity(variant.getStockQuantity());
        dto.setWeight(variant.getWeight());
        dto.setBarcode(variant.getBarcode());
        return dto;
    }
    
    private ProductImageDTO convertImageToDTO(ProductImage image) {
        ProductImageDTO dto = new ProductImageDTO();
        dto.setId(image.getId());
        dto.setVariantId(image.getVariantId());
        dto.setUrl(image.getUrl());
        dto.setAltText(image.getAltText());
        dto.setSortOrder(image.getSortOrder());
        return dto;
    }
    
    private ProductTagDTO convertTagToDTO(ProductTag productTag) {
        ProductTagDTO dto = new ProductTagDTO();
        dto.setTagId(productTag.getTagId());
        if (productTag.getTag() != null) {
            dto.setTagName(productTag.getTag().getName());
            dto.setTagSlug(productTag.getTag().getSlug());
        }
        return dto;
    }
    
    private void saveVariants(String productId, List<ProductVariantDTO> variantDTOs) {
        List<ProductVariant> variants = new ArrayList<>();
        for (ProductVariantDTO dto : variantDTOs) {
            ProductVariant variant = new ProductVariant();
            variant.setId(dto.getId() != null ? dto.getId() : UUID.randomUUID().toString());
            variant.setProductId(productId);
            variant.setSku(dto.getSku());
            variant.setAttributes(dto.getAttributes());
            variant.setPrice(dto.getPrice());
            variant.setSalePrice(dto.getSalePrice());
            variant.setStockQuantity(dto.getStockQuantity());
            variant.setWeight(dto.getWeight());
            variant.setBarcode(dto.getBarcode());
            variants.add(variant);
        }
        variantRepository.saveAll(variants);
    }
    
    private void saveImages(String productId, List<ProductImageDTO> imageDTOs) {
        List<ProductImage> images = new ArrayList<>();
        for (ProductImageDTO dto : imageDTOs) {
            ProductImage image = new ProductImage();
            image.setId(dto.getId() != null ? dto.getId() : UUID.randomUUID().toString());
            image.setProductId(productId);
            image.setVariantId(dto.getVariantId());
            image.setUrl(dto.getUrl());
            image.setAltText(dto.getAltText());
            image.setSortOrder(dto.getSortOrder());
            images.add(image);
        }
        imageRepository.saveAll(images);
    }
    
    private void saveTags(String productId, List<String> tagIds) {
        List<ProductTag> productTags = new ArrayList<>();
        for (String tagId : tagIds) {
            ProductTag productTag = new ProductTag();
            productTag.setProductId(productId);
            productTag.setTagId(tagId);
            productTags.add(productTag);
        }
        productTagRepository.saveAll(productTags);
    }
}
