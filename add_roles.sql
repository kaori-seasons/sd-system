-- 插入角色数据
INSERT INTO roles (role_code, role_name, description) VALUES 
('ADMIN', '系统管理员', '拥有系统所有权限，可以管理用户、角色、权限等'),
('SUPPLIER', '供应商', '供应商角色，可以管理产品、库存、查看订单等'),
('CUSTOMER', '客户', '客户角色，可以查看产品、创建询价、查看订单等')
ON DUPLICATE KEY UPDATE 
role_name = VALUES(role_name),
description = VALUES(description);

-- 确保权限数据存在
INSERT INTO permissions (permission_code, permission_name, module, description) VALUES 
-- 客户管理权限
('customer:view', '查看客户', 'customer', '查看客户信息'),
('customer:create', '创建客户', 'customer', '创建新客户'),
('customer:edit', '编辑客户', 'customer', '编辑客户信息'),
('customer:delete', '删除客户', 'customer', '删除客户'),

-- 产品管理权限
('product:view', '查看产品', 'product', '查看产品信息'),
('product:create', '创建产品', 'product', '创建新产品'),
('product:edit', '编辑产品', 'product', '编辑产品信息'),
('product:delete', '删除产品', 'product', '删除产品'),

-- 询价管理权限
('inquiry:view', '查看询价', 'inquiry', '查看询价信息'),
('inquiry:create', '创建询价', 'inquiry', '创建新询价'),
('inquiry:edit', '编辑询价', 'inquiry', '编辑询价信息'),
('inquiry:delete', '删除询价', 'inquiry', '删除询价'),

-- 报价管理权限
('quotation:view', '查看报价', 'quotation', '查看报价信息'),
('quotation:create', '创建报价', 'quotation', '创建新报价'),
('quotation:edit', '编辑报价', 'quotation', '编辑报价信息'),
('quotation:delete', '删除报价', 'quotation', '删除报价'),

-- 订单管理权限
('order:view', '查看订单', 'order', '查看订单信息'),
('order:create', '创建订单', 'order', '创建新订单'),
('order:edit', '编辑订单', 'order', '编辑订单信息'),
('order:delete', '删除订单', 'order', '删除订单'),

-- 发货管理权限
('delivery:view', '查看发货', 'delivery', '查看发货信息'),
('delivery:create', '创建发货', 'delivery', '创建新发货单'),
('delivery:edit', '编辑发货', 'delivery', '编辑发货信息'),
('delivery:delete', '删除发货', 'delivery', '删除发货单'),

-- 发票管理权限
('invoice:view', '查看发票', 'invoice', '查看发票信息'),
('invoice:create', '创建发票', 'invoice', '创建新发票'),
('invoice:edit', '编辑发票', 'invoice', '编辑发票信息'),
('invoice:delete', '删除发票', 'invoice', '删除发票'),

-- 付款管理权限
('payment:view', '查看付款', 'payment', '查看付款信息'),
('payment:create', '创建付款', 'payment', '创建新付款'),
('payment:edit', '编辑付款', 'payment', '编辑付款信息'),
('payment:delete', '删除付款', 'payment', '删除付款'),

-- 库存管理权限
('inventory:view', '查看库存', 'inventory', '查看库存信息'),
('inventory:edit', '编辑库存', 'inventory', '编辑库存信息'),

-- 审计日志权限
('audit:view', '查看审计日志', 'audit', '查看系统审计日志'),

-- 用户管理权限
('user:view', '查看用户', 'user', '查看用户信息'),
('user:create', '创建用户', 'user', '创建新用户'),
('user:edit', '编辑用户', 'user', '编辑用户信息'),
('user:delete', '删除用户', 'user', '删除用户'),

-- 角色管理权限
('role:view', '查看角色', 'role', '查看角色信息'),
('role:create', '创建角色', 'role', '创建新角色'),
('role:edit', '编辑角色', 'role', '编辑角色信息'),
('role:delete', '删除角色', 'role', '删除角色')
ON DUPLICATE KEY UPDATE 
permission_name = VALUES(permission_name),
module = VALUES(module),
description = VALUES(description);

-- 为管理员角色分配所有权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT 1, id FROM permissions
ON DUPLICATE KEY UPDATE created_time = NOW();

-- 为供应商角色分配相关权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT 2, id FROM permissions WHERE permission_code IN (
    'product:view', 'product:create', 'product:edit', 'product:delete',
    'inventory:view', 'inventory:edit',
    'inquiry:view', 'inquiry:edit',
    'quotation:view', 'quotation:create', 'quotation:edit',
    'order:view', 'order:edit',
    'delivery:view', 'delivery:create', 'delivery:edit',
    'invoice:view', 'invoice:create', 'invoice:edit',
    'payment:view', 'payment:create', 'payment:edit'
)
ON DUPLICATE KEY UPDATE created_time = NOW();

-- 为客户角色分配相关权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT 3, id FROM permissions WHERE permission_code IN (
    'product:view',
    'inquiry:view', 'inquiry:create',
    'quotation:view',
    'order:view',
    'delivery:view',
    'invoice:view',
    'payment:view', 'payment:create'
)
ON DUPLICATE KEY UPDATE created_time = NOW(); 