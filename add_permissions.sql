-- 添加供应商和客户权限
INSERT INTO permissions (permission_code, permission_name, module, description, status, created_time, updated_time) VALUES
-- 供应商权限
('product:manage', '产品管理', 'product', '供应商可以管理自己的产品', 1, NOW(), NOW()),
('inventory:manage', '库存管理', 'inventory', '供应商可以管理库存', 1, NOW(), NOW()),
('quotation:create', '创建报价', 'quotation', '供应商可以创建报价单', 1, NOW(), NOW()),
('quotation:view', '查看报价', 'quotation', '供应商可以查看报价单', 1, NOW(), NOW()),
('order:view', '查看订单', 'order', '供应商可以查看订单', 1, NOW(), NOW()),
('delivery:manage', '发货管理', 'delivery', '供应商可以管理发货', 1, NOW(), NOW()),
('invoice:create', '创建发票', 'invoice', '供应商可以创建发票', 1, NOW(), NOW()),
-- 客户权限
('inquiry:create', '创建询价', 'inquiry', '客户可以创建询价单', 1, NOW(), NOW()),
('inquiry:view', '查看询价', 'inquiry', '客户可以查看询价单', 1, NOW(), NOW()),
('order:create', '创建订单', 'order', '客户可以创建订单', 1, NOW(), NOW()),
('payment:create', '创建付款', 'payment', '客户可以创建付款', 1, NOW(), NOW()),
('payment:view', '查看付款', 'payment', '客户可以查看付款', 1, NOW(), NOW());

-- 为供应商角色分配权限
INSERT INTO role_permissions (role_id, permission_id, created_time) VALUES
-- 供应商权限
(2, 5, NOW()), -- product:manage
(2, 6, NOW()), -- inventory:manage  
(2, 7, NOW()), -- quotation:create
(2, 8, NOW()), -- quotation:view
(2, 9, NOW()), -- order:view
(2, 10, NOW()), -- delivery:manage
(2, 11, NOW()), -- invoice:create

-- 客户权限
(3, 12, NOW()), -- inquiry:create
(3, 13, NOW()), -- inquiry:view
(3, 8, NOW()),  -- quotation:view
(3, 14, NOW()), -- order:create
(3, 9, NOW()),  -- order:view
(3, 15, NOW()), -- payment:create
(3, 16, NOW()); -- payment:view 