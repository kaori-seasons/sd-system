-- 创建供应商和客户账号的SQL脚本
-- 密码都是123456的BCrypt加密

-- 1. 创建三个供应商账号
INSERT INTO users (username, password, real_name, email, phone, status, role_id, created_time, updated_time) VALUES
('supplier1', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '华为技术有限公司', 'supplier1@huawei.com', '13800138010', 1, 2, NOW(), NOW()),
('supplier2', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '小米科技有限公司', 'supplier2@xiaomi.com', '13800138011', 1, 2, NOW(), NOW()),
('supplier3', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '联想集团有限公司', 'supplier3@lenovo.com', '13800138012', 1, 2, NOW(), NOW());

-- 2. 创建四个客户账号
INSERT INTO users (username, password, real_name, email, phone, status, role_id, created_time, updated_time) VALUES
('customer1', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '阿里巴巴集团', 'customer1@alibaba.com', '13800138020', 1, 3, NOW(), NOW()),
('customer2', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '腾讯科技有限公司', 'customer2@tencent.com', '13800138021', 1, 3, NOW(), NOW()),
('customer3', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '百度在线网络技术有限公司', 'customer3@baidu.com', '13800138022', 1, 3, NOW(), NOW()),
('customer4', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '京东集团股份有限公司', 'customer4@jd.com', '13800138023', 1, 3, NOW(), NOW());

-- 3. 为用户分配角色权限
INSERT INTO user_roles (user_id, role_id, created_time) VALUES
(3, 2, NOW()), -- supplier1 -> SUPPLIER
(4, 2, NOW()), -- supplier2 -> SUPPLIER  
(5, 2, NOW()), -- supplier3 -> SUPPLIER
(6, 3, NOW()), -- customer1 -> CUSTOMER
(7, 3, NOW()), -- customer2 -> CUSTOMER
(8, 3, NOW()), -- customer3 -> CUSTOMER
(9, 3, NOW()); -- customer4 -> CUSTOMER

-- 4. 更新客户表，添加新的客户信息
INSERT INTO customers (customer_code, customer_name, company_name, address, phone, email, tax_number, bank_account, status, created_time, updated_time) VALUES
('C004', '马云', '阿里巴巴集团', '浙江省杭州市余杭区文一西路969号', '13800138020', 'customer1@alibaba.com', '91330100710930278X', '1234567890123456789', 1, NOW(), NOW()),
('C005', '马化腾', '腾讯科技有限公司', '广东省深圳市南山区深南大道10000号', '13800138021', 'customer2@tencent.com', '91440300708461136T', '1234567890123456790', 1, NOW(), NOW()),
('C006', '李彦宏', '百度在线网络技术有限公司', '北京市海淀区上地十街10号', '13800138022', 'customer3@baidu.com', '91110108700000000X', '1234567890123456791', 1, NOW(), NOW()),
('C007', '刘强东', '京东集团股份有限公司', '北京市大兴区京东总部', '13800138023', 'customer4@jd.com', '91110115700000000X', '1234567890123456792', 1, NOW(), NOW());

-- 5. 为供应商添加产品
INSERT INTO products (product_code, product_name, description, unit, price, status, created_time, updated_time) VALUES
-- 华为产品
('P004', '华为Mate60 Pro', '华为最新旗舰手机，搭载麒麟芯片', '台', 6999.00, 1, NOW(), NOW()),
('P005', '华为P60 Art', '华为P系列旗舰手机，徕卡四摄', '台', 5999.00, 1, NOW(), NOW()),
('P006', '华为MateBook X Pro', '华为高端笔记本电脑，轻薄便携', '台', 12999.00, 1, NOW(), NOW()),
-- 小米产品
('P007', '小米14 Ultra', '小米影像旗舰手机', '台', 6499.00, 1, NOW(), NOW()),
('P008', '小米13 Pro', '小米性能旗舰手机', '台', 4999.00, 1, NOW(), NOW()),
('P009', '小米笔记本Pro', '小米高性能笔记本电脑', '台', 5999.00, 1, NOW(), NOW()),
-- 联想产品
('P010', '联想ThinkPad X1', '联想商务笔记本电脑', '台', 15999.00, 1, NOW(), NOW()),
('P011', '联想小新Pro', '联想轻薄笔记本电脑', '台', 4999.00, 1, NOW(), NOW()),
('P012', '联想Yoga', '联想二合一笔记本电脑', '台', 7999.00, 1, NOW(), NOW());

-- 6. 添加库存信息
INSERT INTO inventory (product_id, quantity, min_quantity, max_quantity, location, created_time, updated_time) VALUES
(4, 100, 10, 200, '华为仓库A区', NOW(), NOW()),
(5, 80, 5, 150, '华为仓库B区', NOW(), NOW()),
(6, 50, 5, 100, '华为仓库C区', NOW(), NOW()),
(7, 120, 10, 250, '小米仓库A区', NOW(), NOW()),
(8, 90, 5, 180, '小米仓库B区', NOW(), NOW()),
(9, 60, 5, 120, '小米仓库C区', NOW(), NOW()),
(10, 30, 3, 60, '联想仓库A区', NOW(), NOW()),
(11, 70, 5, 140, '联想仓库B区', NOW(), NOW()),
(12, 40, 3, 80, '联想仓库C区', NOW(), NOW());

-- 7. 添加权限配置（为供应商和客户添加特定权限）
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
('quotation:view', '查看报价', 'quotation', '客户可以查看报价单', 1, NOW(), NOW()),
('order:create', '创建订单', 'order', '客户可以创建订单', 1, NOW(), NOW()),
('order:view', '查看订单', 'order', '客户可以查看订单', 1, NOW(), NOW()),
('payment:create', '创建付款', 'payment', '客户可以创建付款', 1, NOW(), NOW()),
('payment:view', '查看付款', 'payment', '客户可以查看付款', 1, NOW(), NOW());

-- 8. 为供应商角色分配权限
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
(3, 8, NOW()),  -- quotation:view (重复，但没关系)
(3, 14, NOW()), -- order:create
(3, 9, NOW()),  -- order:view (重复，但没关系)
(3, 15, NOW()), -- payment:create
(3, 16, NOW()); -- payment:view 