-- 角色表
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    role_name VARCHAR(100) NOT NULL COMMENT '角色名称',
    description VARCHAR(500) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '角色表';

-- 权限表
CREATE TABLE IF NOT EXISTS permissions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    permission_code VARCHAR(100) NOT NULL UNIQUE COMMENT '权限编码',
    permission_name VARCHAR(100) NOT NULL COMMENT '权限名称',
    module VARCHAR(50) NOT NULL COMMENT '所属模块',
    description VARCHAR(500) COMMENT '权限描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '权限表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS user_roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
) COMMENT '用户角色关联表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS role_permissions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
) COMMENT '角色权限关联表';

-- 插入角色数据（如果不存在）
INSERT IGNORE INTO roles (role_code, role_name, description) VALUES 
('ADMIN', '系统管理员', '拥有系统所有权限'),
('SUPPLIER', '供应商', '供应商角色，可以管理产品、库存等'),
('CUSTOMER', '客户', '客户角色，可以查看订单、询价等');

-- 插入权限数据（如果不存在）
INSERT IGNORE INTO permissions (permission_code, permission_name, module, description) VALUES 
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
('quotation:approve', '审批报价', 'quotation', '审批报价单'),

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
('role:delete', '删除角色', 'role', '删除角色');

-- 为管理员角色分配所有权限
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT 1, id FROM permissions;

-- 为供应商角色分配相关权限
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT 2, id FROM permissions WHERE permission_code IN (
    'product:view', 'product:create', 'product:edit', 'product:delete',
    'inventory:view', 'inventory:edit',
    'inquiry:view', 'inquiry:edit',
    'quotation:view', 'quotation:create', 'quotation:edit',
    'order:view', 'order:edit',
    'delivery:view', 'delivery:create', 'delivery:edit',
    'invoice:view', 'invoice:create', 'invoice:edit',
    'payment:view', 'payment:create', 'payment:edit'
);

-- 为客户角色分配相关权限
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT 3, id FROM permissions WHERE permission_code IN (
    'product:view',
    'inquiry:view', 'inquiry:create',
    'quotation:view',
    'order:view',
    'delivery:view',
    'invoice:view',
    'payment:view', 'payment:create'
);

-- 为现有管理员用户分配管理员角色
INSERT IGNORE INTO user_roles (user_id, role_id) VALUES (1, 1);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_roles_code ON roles(role_code);
CREATE INDEX IF NOT EXISTS idx_permissions_code ON permissions(permission_code);
CREATE INDEX IF NOT EXISTS idx_permissions_module ON permissions(module);
CREATE INDEX IF NOT EXISTS idx_user_roles_user ON user_roles(user_id);
CREATE INDEX IF NOT EXISTS idx_user_roles_role ON user_roles(role_id);
CREATE INDEX IF NOT EXISTS idx_role_permissions_role ON role_permissions(role_id);
CREATE INDEX IF NOT EXISTS idx_role_permissions_permission ON role_permissions(permission_id); 