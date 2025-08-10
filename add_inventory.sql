-- 为新产品添加库存信息
INSERT INTO inventory (product_id, quantity, min_quantity, max_quantity, location, created_time, updated_time) VALUES
(74, 100, 10, 200, '华为仓库A区', NOW(), NOW()),
(75, 80, 5, 150, '华为仓库B区', NOW(), NOW()),
(76, 50, 5, 100, '华为仓库C区', NOW(), NOW()),
(77, 120, 10, 250, '小米仓库A区', NOW(), NOW()),
(78, 90, 5, 180, '小米仓库B区', NOW(), NOW()),
(79, 60, 5, 120, '小米仓库C区', NOW(), NOW()),
(80, 30, 3, 60, '联想仓库A区', NOW(), NOW()),
(81, 70, 5, 140, '联想仓库B区', NOW(), NOW()),
(82, 40, 3, 80, '联想仓库C区', NOW(), NOW()); 