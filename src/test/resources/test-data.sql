-- ============================================
-- 牛肉销售平台 测试数据 (幂等：先删后插)
-- ============================================

DELETE FROM order_coupon;
DELETE FROM user_coupon;
DELETE FROM coupon;
DELETE FROM product_sku;
DELETE FROM product;
DELETE FROM category;

-- 商品分类
INSERT INTO category (id, name, parent_id, level, sort, status) VALUES
(1, '牛肉部位', 0, 1, 1, 1),
(2, '牛腩', 1, 2, 1, 1),
(3, '牛排', 1, 2, 2, 1),
(4, '牛腱子', 1, 2, 3, 1);

-- 商品
INSERT INTO product (id, name, category_id, price, stock, description, image, part, grade, status) VALUES
(1, '澳洲和牛M9牛排', 3, 299.00, 50, '顶级澳洲和牛，M9级别', '/images/wagyu.jpg', '肉眼', 'M9', 1),
(2, '精选牛腩块', 2, 68.00, 200, '新鲜牛腩块，适合炖煮', '/images/brisket.jpg', '牛腩', 'A级', 1),
(3, '金钱腱', 4, 128.00, 100, '优质金钱腱', '/images/tendon.jpg', '牛腱', 'A级', 1),
(4, '澳洲安格斯西冷牛排', 3, 198.00, 30, '安格斯西冷牛排300g', '/images/sirloin.jpg', '西冷', '安格斯', 1);

-- 商品规格 SKU
INSERT INTO product_sku (id, product_id, sku_name, price, stock, status) VALUES
(1, 1, 'M9肉眼200g', 299.00, 20, 1),
(2, 1, 'M9肉眼300g', 399.00, 30, 1),
(3, 2, '牛腩块500g', 68.00, 100, 1),
(4, 2, '牛腩块1000g', 128.00, 100, 1),
(5, 3, '金钱腱500g', 128.00, 50, 1),
(6, 3, '金钱腱1000g', 238.00, 50, 1),
(7, 4, '西冷300g', 198.00, 30, 1);

-- 优惠券模板
INSERT INTO coupon (id, name, type, amount, discount, min_spend, total_count, received_count, start_time, end_time, scope_type, product_id, status) VALUES
(1, '满200减30', 1, 30, NULL, 200, 100, 0, DATEADD('DAY', -1, CURRENT_TIMESTAMP), DATEADD('DAY', 30, CURRENT_TIMESTAMP), 0, NULL, 1),
(2, '全场9折券', 2, NULL, 0.9, 100, 50, 0, DATEADD('DAY', -1, CURRENT_TIMESTAMP), DATEADD('DAY', 30, CURRENT_TIMESTAMP), 0, NULL, 1),
(3, '牛排专属8折', 2, NULL, 0.8, 150, 30, 0, DATEADD('DAY', -1, CURRENT_TIMESTAMP), DATEADD('DAY', 30, CURRENT_TIMESTAMP), 1, 1, 1);
