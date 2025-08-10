-- 创建数据库
CREATE DATABASE IF NOT EXISTS sd_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE sd_system;

-- 客户表
CREATE TABLE customers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_code VARCHAR(50) NOT NULL UNIQUE COMMENT '客户编码',
    customer_name VARCHAR(200) NOT NULL COMMENT '客户名称',
    company_name VARCHAR(200) COMMENT '公司名称',
    address TEXT COMMENT '地址',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    tax_number VARCHAR(50) COMMENT '税号',
    bank_account VARCHAR(100) COMMENT '银行账户',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '客户表';

-- 联系人表
CREATE TABLE contacts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    contact_name VARCHAR(100) NOT NULL COMMENT '联系人姓名',
    position VARCHAR(100) COMMENT '职位',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    is_primary TINYINT DEFAULT 0 COMMENT '是否主要联系人：1-是，0-否',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
) COMMENT '联系人表';

-- 产品表
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_code VARCHAR(50) NOT NULL UNIQUE COMMENT '产品编码',
    product_name VARCHAR(200) NOT NULL COMMENT '产品名称',
    description TEXT COMMENT '产品描述',
    unit VARCHAR(20) COMMENT '单位',
    price DECIMAL(10,2) COMMENT '单价',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '产品表';

-- 库存表
CREATE TABLE inventory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id BIGINT NOT NULL COMMENT '产品ID',
    quantity INT DEFAULT 0 COMMENT '库存数量',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
) COMMENT '库存表';

-- 询价表
CREATE TABLE inquiries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    inquiry_code VARCHAR(50) NOT NULL UNIQUE COMMENT '询价单号',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    contact_id BIGINT COMMENT '联系人ID',
    inquiry_date DATE NOT NULL COMMENT '询价日期',
    valid_until DATE COMMENT '有效期至',
    status TINYINT DEFAULT 1 COMMENT '状态：1-待处理，2-已报价，3-已关闭',
    remarks TEXT COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (contact_id) REFERENCES contacts(id)
) COMMENT '询价表';

-- 询价明细表
CREATE TABLE inquiry_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    inquiry_id BIGINT NOT NULL COMMENT '询价ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    quantity INT NOT NULL COMMENT '数量',
    unit_price DECIMAL(10,2) COMMENT '单价',
    remarks VARCHAR(500) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (inquiry_id) REFERENCES inquiries(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
) COMMENT '询价明细表';

-- 报价表
CREATE TABLE quotations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    quotation_code VARCHAR(50) NOT NULL UNIQUE COMMENT '报价单号',
    inquiry_id BIGINT COMMENT '询价ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    contact_id BIGINT COMMENT '联系人ID',
    quotation_date DATE NOT NULL COMMENT '报价日期',
    valid_until DATE COMMENT '有效期至',
    total_amount DECIMAL(12,2) DEFAULT 0 COMMENT '总金额',
    status TINYINT DEFAULT 1 COMMENT '状态：1-待确认，2-已确认，3-已拒绝，4-已过期',
    remarks TEXT COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (inquiry_id) REFERENCES inquiries(id),
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (contact_id) REFERENCES contacts(id)
) COMMENT '报价表';

-- 报价明细表
CREATE TABLE quotation_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    quotation_id BIGINT NOT NULL COMMENT '报价ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    quantity INT NOT NULL COMMENT '数量',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    total_price DECIMAL(10,2) NOT NULL COMMENT '小计',
    remarks VARCHAR(500) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (quotation_id) REFERENCES quotations(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
) COMMENT '报价明细表';

-- 订单表
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_code VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    quotation_id BIGINT COMMENT '报价ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    contact_id BIGINT COMMENT '联系人ID',
    order_date DATE NOT NULL COMMENT '订单日期',
    delivery_date DATE COMMENT '交货日期',
    total_amount DECIMAL(12,2) DEFAULT 0 COMMENT '订单总金额',
    status TINYINT DEFAULT 1 COMMENT '状态：1-待确认，2-已确认，3-生产中，4-待发货，5-已发货，6-已完成，7-已取消',
    remarks TEXT COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (quotation_id) REFERENCES quotations(id),
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (contact_id) REFERENCES contacts(id)
) COMMENT '订单表';

-- 订单明细表
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    quantity INT NOT NULL COMMENT '数量',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    total_price DECIMAL(10,2) NOT NULL COMMENT '小计',
    delivered_quantity INT DEFAULT 0 COMMENT '已发货数量',
    remarks VARCHAR(500) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
) COMMENT '订单明细表';

-- 发货单表
CREATE TABLE deliveries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    delivery_code VARCHAR(50) NOT NULL UNIQUE COMMENT '发货单号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    delivery_date DATE NOT NULL COMMENT '发货日期',
    delivery_address TEXT COMMENT '发货地址',
    contact_person VARCHAR(100) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    total_amount DECIMAL(12,2) DEFAULT 0 COMMENT '发货总金额',
    status TINYINT DEFAULT 1 COMMENT '状态：1-待发货，2-已发货，3-已签收',
    remarks TEXT COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (customer_id) REFERENCES customers(id)
) COMMENT '发货单表';

-- 发货明细表
CREATE TABLE delivery_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    delivery_id BIGINT NOT NULL COMMENT '发货单ID',
    order_item_id BIGINT NOT NULL COMMENT '订单明细ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    quantity INT NOT NULL COMMENT '发货数量',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    total_price DECIMAL(10,2) NOT NULL COMMENT '小计',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (delivery_id) REFERENCES deliveries(id) ON DELETE CASCADE,
    FOREIGN KEY (order_item_id) REFERENCES order_items(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
) COMMENT '发货明细表';

-- 发票表
CREATE TABLE invoices (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    invoice_code VARCHAR(50) NOT NULL UNIQUE COMMENT '发票号',
    delivery_id BIGINT NOT NULL COMMENT '发货单ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    invoice_date DATE NOT NULL COMMENT '开票日期',
    due_date DATE COMMENT '到期日期',
    total_amount DECIMAL(12,2) DEFAULT 0 COMMENT '发票金额',
    tax_rate DECIMAL(5,2) DEFAULT 0.13 COMMENT '税率',
    tax_amount DECIMAL(12,2) DEFAULT 0 COMMENT '税额',
    total_with_tax DECIMAL(12,2) DEFAULT 0 COMMENT '含税总额',
    status TINYINT DEFAULT 1 COMMENT '状态：1-待付款，2-部分付款，3-已付款',
    remarks TEXT COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (delivery_id) REFERENCES deliveries(id),
    FOREIGN KEY (customer_id) REFERENCES customers(id)
) COMMENT '发票表';

-- 付款记录表
CREATE TABLE payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    payment_code VARCHAR(50) NOT NULL UNIQUE COMMENT '付款单号',
    invoice_id BIGINT NOT NULL COMMENT '发票ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    payment_date DATE NOT NULL COMMENT '付款日期',
    payment_amount DECIMAL(12,2) NOT NULL COMMENT '付款金额',
    payment_method VARCHAR(50) COMMENT '付款方式',
    reference_number VARCHAR(100) COMMENT '参考号',
    remarks TEXT COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (invoice_id) REFERENCES invoices(id),
    FOREIGN KEY (customer_id) REFERENCES customers(id)
) COMMENT '付款记录表';

-- 用户表
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(100) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用户表';

-- 插入初始数据
INSERT INTO users (username, password, real_name, email) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', '系统管理员', 'admin@sd.com');

-- 插入示例产品数据
INSERT INTO products (product_code, product_name, description, unit, price) VALUES 
('P001', '标准产品A', '标准产品A的详细描述', '个', 100.00),
('P002', '标准产品B', '标准产品B的详细描述', '个', 200.00),
('P003', '标准产品C', '标准产品C的详细描述', '个', 150.00);

-- 插入示例库存数据
INSERT INTO inventory (product_id, quantity) VALUES 
(1, 1000),
(2, 500),
(3, 800); 

-- 角色表
CREATE TABLE roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    role_name VARCHAR(100) NOT NULL COMMENT '角色名称',
    description VARCHAR(500) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '角色表';

-- 权限表
CREATE TABLE permissions (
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
CREATE TABLE user_roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
) COMMENT '用户角色关联表';

-- 角色权限关联表
CREATE TABLE role_permissions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
) COMMENT '角色权限关联表';

-- 插入角色数据
INSERT INTO roles (role_code, role_name, description) VALUES 
('ADMIN', '系统管理员', '拥有系统所有权限'),
('SUPPLIER', '供应商', '供应商角色，可以管理产品、库存等'),
('CUSTOMER', '客户', '客户角色，可以查看订单、询价等');

-- 插入权限数据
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
INSERT INTO role_permissions (role_id, permission_id)
SELECT 1, id FROM permissions;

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
);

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
);

-- 更新用户表，添加角色字段
ALTER TABLE users ADD COLUMN role_id BIGINT DEFAULT 1 COMMENT '默认角色ID';
ALTER TABLE users ADD FOREIGN KEY (role_id) REFERENCES roles(id);

-- 为现有管理员用户分配管理员角色
INSERT INTO user_roles (user_id, role_id) VALUES (1, 1);

-- 创建索引
CREATE INDEX idx_roles_code ON roles(role_code);
CREATE INDEX idx_permissions_code ON permissions(permission_code);
CREATE INDEX idx_permissions_module ON permissions(module);
CREATE INDEX idx_user_roles_user ON user_roles(user_id);
CREATE INDEX idx_user_roles_role ON user_roles(role_id);
CREATE INDEX idx_role_permissions_role ON role_permissions(role_id);
CREATE INDEX idx_role_permissions_permission ON role_permissions(permission_id); 