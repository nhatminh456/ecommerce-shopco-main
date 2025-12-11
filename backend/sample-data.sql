-- Sample data cho ShopCo E-commerce
USE shopco;

-- 1. Thêm Brands
INSERT INTO brand (id, name, slug, description, created_at, updated_at) VALUES
('brand-001', 'Nike', 'nike', 'Thương hiệu thể thao hàng đầu thế giới', NOW(), NOW()),
('brand-002', 'Adidas', 'adidas', 'Thương hiệu thể thao nổi tiếng từ Đức', NOW(), NOW()),
('brand-003', 'Uniqlo', 'uniqlo', 'Thời trang Nhật Bản chất lượng cao', NOW(), NOW()),
('brand-004', 'Zara', 'zara', 'Thời trang Tây Ban Nha hiện đại', NOW(), NOW()),
('brand-005', 'H&M', 'h-and-m', 'Thời trang Thụy Điển phong cách trẻ trung', NOW(), NOW());

-- 2. Thêm Categories
INSERT INTO category (id, name, slug, description, parent_id, created_at, updated_at) VALUES
('cat-001', 'Áo Nam', 'ao-nam', 'Các loại áo dành cho nam', NULL, NOW(), NOW()),
('cat-002', 'Quần Nam', 'quan-nam', 'Các loại quần dành cho nam', NULL, NOW(), NOW()),
('cat-003', 'Áo Nữ', 'ao-nu', 'Các loại áo dành cho nữ', NULL, NOW(), NOW()),
('cat-004', 'Quần Nữ', 'quan-nu', 'Các loại quần dành cho nữ', NULL, NOW(), NOW()),
('cat-005', 'Phụ Kiện', 'phu-kien', 'Phụ kiện thời trang', NULL, NOW(), NOW()),
('cat-006', 'Áo Thun Nam', 'ao-thun-nam', 'Áo thun nam các loại', 'cat-001', NOW(), NOW()),
('cat-007', 'Áo Sơ Mi Nam', 'ao-so-mi-nam', 'Áo sơ mi nam công sở', 'cat-001', NOW(), NOW());

-- 3. Thêm Tags
INSERT INTO tag (id, name, slug) VALUES
('tag-001', 'Hot Sale', 'hot-sale'),
('tag-002', 'New Arrival', 'new-arrival'),
('tag-003', 'Best Seller', 'best-seller'),
('tag-004', 'Limited Edition', 'limited-edition'),
('tag-005', 'Sale Off 50%', 'sale-off-50');

-- 4. Thêm Products
INSERT INTO product (id, name, slug, description, default_image, brand_id, category_id, status, seo_meta_title, seo_meta_desc, created_at, updated_at) VALUES
('prod-001', 'Áo Thun Nike Sportswear', 'ao-thun-nike-sportswear', 
 'Áo thun Nike Sportswear chất liệu cotton cao cấp, thoáng mát, phù hợp cho hoạt động thể thao và đời thường. Thiết kế trẻ trung, năng động.',
 'https://via.placeholder.com/500?text=Nike+Tshirt', 'brand-001', 'cat-006', 'PUBLISHED',
 'Áo Thun Nike Sportswear - Chính Hãng', 'Mua áo thun Nike Sportswear chính hãng, giá tốt', NOW(), NOW()),

('prod-002', 'Áo Thun Adidas Essentials', 'ao-thun-adidas-essentials',
 'Áo thun Adidas Essentials với logo 3 sọc đặc trưng. Chất liệu cotton mềm mại, form dáng regular fit thoải mái.',
 'https://via.placeholder.com/500?text=Adidas+Tshirt', 'brand-002', 'cat-006', 'PUBLISHED',
 'Áo Thun Adidas Essentials - Chính Hãng', 'Áo thun Adidas Essentials chất lượng cao', NOW(), NOW()),

('prod-003', 'Áo Sơ Mi Uniqlo Oxford', 'ao-so-mi-uniqlo-oxford',
 'Áo sơ mi Uniqlo Oxford chất vải Oxford cao cấp, dày dặn. Phù hợp cho môi trường công sở lẫn đi chơi. Nhiều màu sắc lựa chọn.',
 'https://via.placeholder.com/500?text=Uniqlo+Shirt', 'brand-003', 'cat-007', 'PUBLISHED',
 'Áo Sơ Mi Uniqlo Oxford Nam - Chính Hãng', 'Áo sơ mi Uniqlo Oxford form đẹp, giá tốt', NOW(), NOW()),

('prod-004', 'Quần Jeans Zara Slim Fit', 'quan-jeans-zara-slim-fit',
 'Quần jeans Zara slim fit ôm vừa vặn, tôn dáng. Chất denim co giãn nhẹ, thoải mái khi mặc. Màu xanh đậm cổ điển.',
 'https://via.placeholder.com/500?text=Zara+Jeans', 'brand-004', 'cat-002', 'PUBLISHED',
 'Quần Jeans Zara Slim Fit Nam', 'Quần jeans Zara slim fit chất lượng', NOW(), NOW()),

('prod-005', 'Áo Hoodie H&M Basic', 'ao-hoodie-hm-basic',
 'Áo hoodie H&M Basic với thiết kế đơn giản, màu sắc trung tính. Chất nỉ dày dặn, giữ ấm tốt. Phù hợp mặc vào mùa thu đông.',
 'https://via.placeholder.com/500?text=HM+Hoodie', 'brand-005', 'cat-001', 'PUBLISHED',
 'Áo Hoodie H&M Basic Unisex', 'Áo hoodie H&M basic giá rẻ', NOW(), NOW()),

('prod-006', 'Áo Thun Nike Dri-FIT', 'ao-thun-nike-dri-fit',
 'Áo thun Nike Dri-FIT với công nghệ thấm hút mồ hôi, giữ cơ thể khô ráo. Lý tưởng cho tập gym và chạy bộ.',
 'https://via.placeholder.com/500?text=Nike+Dri-FIT', 'brand-001', 'cat-006', 'PUBLISHED',
 'Áo Thun Nike Dri-FIT Thể Thao', 'Áo thun thể thao Nike Dri-FIT chính hãng', NOW(), NOW()),

('prod-007', 'Áo Polo Uniqlo Dry Pique', 'ao-polo-uniqlo-dry-pique',
 'Áo polo Uniqlo Dry Pique với vải pique thấm hút tốt. Form áo regular fit, cổ áo cứng cáp. Thích hợp đi làm và dạo phố.',
 'https://via.placeholder.com/500?text=Uniqlo+Polo', 'brand-003', 'cat-001', 'PUBLISHED',
 'Áo Polo Uniqlo Dry Pique Nam', 'Áo polo Uniqlo nam đẹp giá tốt', NOW(), NOW()),

('prod-008', 'Quần Kaki Zara Regular Fit', 'quan-kaki-zara-regular-fit',
 'Quần kaki Zara regular fit thoải mái, dễ phối đồ. Chất vải kaki mềm mại, không nhăn. Nhiều size từ S đến XXL.',
 'https://via.placeholder.com/500?text=Zara+Khaki', 'brand-004', 'cat-002', 'DRAFT',
 'Quần Kaki Zara Regular Fit Nam', 'Quần kaki Zara chất lượng cao', NOW(), NOW());

-- 5. Thêm Product Variants
INSERT INTO product_variant (id, product_id, sku, attributes, price, sale_price, stock_quantity, barcode, weight) VALUES
-- Nike Sportswear
('var-001-m-black', 'prod-001', 'NIKE-SPORT-M-BLACK', '{"size":"M","color":"Black"}', 450000.00, 399000.00, 50, '1234567890001', 0.2),
('var-001-l-black', 'prod-001', 'NIKE-SPORT-L-BLACK', '{"size":"L","color":"Black"}', 450000.00, 399000.00, 45, '1234567890002', 0.22),
('var-001-xl-black', 'prod-001', 'NIKE-SPORT-XL-BLACK', '{"size":"XL","color":"Black"}', 450000.00, 399000.00, 30, '1234567890003', 0.25),
('var-001-m-white', 'prod-001', 'NIKE-SPORT-M-WHITE', '{"size":"M","color":"White"}', 450000.00, 399000.00, 40, '1234567890004', 0.2),
('var-001-l-white', 'prod-001', 'NIKE-SPORT-L-WHITE', '{"size":"L","color":"White"}', 450000.00, 399000.00, 35, '1234567890005', 0.22),

-- Adidas Essentials
('var-002-m-navy', 'prod-002', 'ADIDAS-ESS-M-NAVY', '{"size":"M","color":"Navy"}', 420000.00, 379000.00, 60, '1234567890011', 0.2),
('var-002-l-navy', 'prod-002', 'ADIDAS-ESS-L-NAVY', '{"size":"L","color":"Navy"}', 420000.00, 379000.00, 55, '1234567890012', 0.22),
('var-002-m-grey', 'prod-002', 'ADIDAS-ESS-M-GREY', '{"size":"M","color":"Grey"}', 420000.00, 379000.00, 50, '1234567890013', 0.2),

-- Uniqlo Oxford
('var-003-m-blue', 'prod-003', 'UNIQLO-OX-M-BLUE', '{"size":"M","color":"Blue"}', 590000.00, NULL, 40, '1234567890021', 0.3),
('var-003-l-blue', 'prod-003', 'UNIQLO-OX-L-BLUE', '{"size":"L","color":"Blue"}', 590000.00, NULL, 35, '1234567890022', 0.32),
('var-003-m-white', 'prod-003', 'UNIQLO-OX-M-WHITE', '{"size":"M","color":"White"}', 590000.00, NULL, 45, '1234567890023', 0.3),

-- Zara Jeans
('var-004-30-blue', 'prod-004', 'ZARA-JEAN-30-BLUE', '{"size":"30","color":"Dark Blue"}', 890000.00, 790000.00, 25, '1234567890031', 0.5),
('var-004-32-blue', 'prod-004', 'ZARA-JEAN-32-BLUE', '{"size":"32","color":"Dark Blue"}', 890000.00, 790000.00, 30, '1234567890032', 0.52),
('var-004-34-blue', 'prod-004', 'ZARA-JEAN-34-BLUE', '{"size":"34","color":"Dark Blue"}', 890000.00, 790000.00, 20, '1234567890033', 0.55),

-- H&M Hoodie
('var-005-m-grey', 'prod-005', 'HM-HOOD-M-GREY', '{"size":"M","color":"Grey"}', 690000.00, 590000.00, 35, '1234567890041', 0.6),
('var-005-l-grey', 'prod-005', 'HM-HOOD-L-GREY', '{"size":"L","color":"Grey"}', 690000.00, 590000.00, 30, '1234567890042', 0.65),
('var-005-m-black', 'prod-005', 'HM-HOOD-M-BLACK', '{"size":"M","color":"Black"}', 690000.00, 590000.00, 40, '1234567890043', 0.6),

-- Nike Dri-FIT
('var-006-m-red', 'prod-006', 'NIKE-DRI-M-RED', '{"size":"M","color":"Red"}', 550000.00, 499000.00, 45, '1234567890051', 0.18),
('var-006-l-red', 'prod-006', 'NIKE-DRI-L-RED', '{"size":"L","color":"Red"}', 550000.00, 499000.00, 40, '1234567890052', 0.2),

-- Uniqlo Polo
('var-007-m-navy', 'prod-007', 'UNIQLO-POLO-M-NAVY', '{"size":"M","color":"Navy"}', 490000.00, NULL, 50, '1234567890061', 0.25),
('var-007-l-navy', 'prod-007', 'UNIQLO-POLO-L-NAVY', '{"size":"L","color":"Navy"}', 490000.00, NULL, 45, '1234567890062', 0.27),

-- Zara Khaki (Draft)
('var-008-30-beige', 'prod-008', 'ZARA-KAKI-30-BEIGE', '{"size":"30","color":"Beige"}', 790000.00, NULL, 30, '1234567890071', 0.45),
('var-008-32-beige', 'prod-008', 'ZARA-KAKI-32-BEIGE', '{"size":"32","color":"Beige"}', 790000.00, NULL, 35, '1234567890072', 0.47);

-- 6. Thêm Product Images
INSERT INTO product_image (id, product_id, variant_id, url, alt_text, sort_order) VALUES
('img-001-1', 'prod-001', NULL, 'https://via.placeholder.com/600x800?text=Nike+Sportswear+1', 'Nike Sportswear Front', 1),
('img-001-2', 'prod-001', NULL, 'https://via.placeholder.com/600x800?text=Nike+Sportswear+2', 'Nike Sportswear Back', 2),
('img-002-1', 'prod-002', NULL, 'https://via.placeholder.com/600x800?text=Adidas+Essentials+1', 'Adidas Essentials Front', 1),
('img-002-2', 'prod-002', NULL, 'https://via.placeholder.com/600x800?text=Adidas+Essentials+2', 'Adidas Essentials Back', 2),
('img-003-1', 'prod-003', NULL, 'https://via.placeholder.com/600x800?text=Uniqlo+Oxford+1', 'Uniqlo Oxford Blue', 1),
('img-003-2', 'prod-003', NULL, 'https://via.placeholder.com/600x800?text=Uniqlo+Oxford+2', 'Uniqlo Oxford White', 2),
('img-004-1', 'prod-004', NULL, 'https://via.placeholder.com/600x800?text=Zara+Jeans+1', 'Zara Jeans Front', 1),
('img-005-1', 'prod-005', NULL, 'https://via.placeholder.com/600x800?text=HM+Hoodie+1', 'H&M Hoodie Grey', 1),
('img-006-1', 'prod-006', NULL, 'https://via.placeholder.com/600x800?text=Nike+Dri-FIT+1', 'Nike Dri-FIT Red', 1),
('img-007-1', 'prod-007', NULL, 'https://via.placeholder.com/600x800?text=Uniqlo+Polo+1', 'Uniqlo Polo Navy', 1);

-- 7. Thêm Product Tags
INSERT INTO product_tag (product_id, tag_id) VALUES
('prod-001', 'tag-001'), -- Hot Sale
('prod-001', 'tag-003'), -- Best Seller
('prod-002', 'tag-002'), -- New Arrival
('prod-003', 'tag-003'), -- Best Seller
('prod-004', 'tag-001'), -- Hot Sale
('prod-004', 'tag-005'), -- Sale Off 50%
('prod-005', 'tag-001'), -- Hot Sale
('prod-006', 'tag-002'), -- New Arrival
('prod-006', 'tag-004'); -- Limited Edition

-- Kết thúc
SELECT 'Sample data inserted successfully!' AS message;
