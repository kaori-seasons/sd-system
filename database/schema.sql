-- 创建数据库
CREATE DATABASE IF NOT EXISTS sd_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE sd_system;

-- 客户表
CREATE TABLE customers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_code VARCHAR(50) NOT NULL UNIQUE COMMENT '客户编码',
    customer_name VARCHAR(100) NOT NULL COMMENT '客户名称',
    company_name VARCHAR(200) COMMENT '公司名称',
    address TEXT COMMENT '地址',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    tax_number VARCHAR(50) COMMENT '税号',
    bank_account VARCHAR(100) COMMENT '银行账户',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '客户表';

-- 联系人表
CREATE TABLE contacts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    contact_name VARCHAR(50) NOT NULL COMMENT '联系人姓名',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    position VARCHAR(50) COMMENT '职位',
    is_primary TINYINT DEFAULT 0 COMMENT '是否主要联系人：1-是，0-否',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
) COMMENT '联系人表';

-- 产品表
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_code VARCHAR(50) NOT NULL UNIQUE COMMENT '产品编码',
    product_name VARCHAR(100) NOT NULL COMMENT '产品名称',
    description TEXT COMMENT '产品描述',
    unit VARCHAR(20) COMMENT '单位',
    price DECIMAL(10,2) DEFAULT 0.00 COMMENT '价格',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '产品表';

-- 库存表
CREATE TABLE inventory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id BIGINT NOT NULL COMMENT '产品ID',
    quantity INT DEFAULT 0 COMMENT '库存数量',
    min_quantity INT DEFAULT 0 COMMENT '最小库存',
    max_quantity INT DEFAULT 9999 COMMENT '最大库存',
    location VARCHAR(100) COMMENT '库位',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
) COMMENT '库存表';

-- 询价表
CREATE TABLE inquiries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    inquiry_code VARCHAR(50) NOT NULL UNIQUE COMMENT '询价单号',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    contact_id BIGINT COMMENT '联系人ID',
    inquiry_date DATE NOT NULL COMMENT '询价日期',
    status TINYINT DEFAULT 1 COMMENT '状态：1-待处理，2-已报价，3-已关闭',
    remarks TEXT COMMENT '备注',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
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
    remarks VARCHAR(200) COMMENT '备注',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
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
    total_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '总金额',
    discount_rate DECIMAL(5,2) DEFAULT 0.00 COMMENT '折扣率',
    final_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '最终金额',
    payment_terms VARCHAR(200) COMMENT '付款条件',
    delivery_terms VARCHAR(200) COMMENT '交货条件',
    status TINYINT DEFAULT 1 COMMENT '状态：1-草稿，2-待审批，3-已批准，4-已拒绝，5-已接受',
    remarks TEXT COMMENT '备注',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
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
    total_price DECIMAL(12,2) DEFAULT 0.00 COMMENT '小计',
    remarks VARCHAR(200) COMMENT '备注',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (quotation_id) REFERENCES quotations(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
) COMMENT '报价明细表';

-- 订单表
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_code VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    quotation_id BIGINT COMMENT '报价单ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    contact_id BIGINT COMMENT '联系人ID',
    order_date DATE NOT NULL COMMENT '订单日期',
    delivery_date DATE COMMENT '交货日期',
    total_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '总金额',
    payment_terms VARCHAR(200) COMMENT '付款条件',
    delivery_terms VARCHAR(200) COMMENT '交货条件',
    status TINYINT DEFAULT 1 COMMENT '状态：1-已确认，2-生产中，3-已发货，4-已完成，5-已取消',
    remarks TEXT COMMENT '备注',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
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
    total_price DECIMAL(12,2) DEFAULT 0.00 COMMENT '小计',
    remarks VARCHAR(200) COMMENT '备注',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
) COMMENT '订单明细表';

-- 发货单表
CREATE TABLE deliveries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    delivery_code VARCHAR(50) NOT NULL UNIQUE COMMENT '发货单号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    delivery_date DATE NOT NULL COMMENT '发货日期',
    delivery_address VARCHAR(200) COMMENT '发货地址',
    carrier VARCHAR(100) COMMENT '承运商',
    tracking_number VARCHAR(100) COMMENT '跟踪号',
    total_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '总金额',
    status TINYINT DEFAULT 1 COMMENT '状态：1-已创建，2-已发货，3-已签收',
    remarks VARCHAR(500) COMMENT '备注',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (order_id) REFERENCES orders(id)
) COMMENT '发货单表';

-- 发货明细表
CREATE TABLE delivery_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    delivery_id BIGINT NOT NULL COMMENT '发货单ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    quantity INT NOT NULL COMMENT '数量',
    remarks VARCHAR(200) COMMENT '备注',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (delivery_id) REFERENCES deliveries(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
) COMMENT '发货明细表';

-- 发票表
CREATE TABLE invoices (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    invoice_code VARCHAR(50) NOT NULL UNIQUE COMMENT '发票号',
    delivery_id BIGINT NOT NULL COMMENT '发货单ID',
    invoice_date DATE NOT NULL COMMENT '开票日期',
    total_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '总金额',
    tax_rate DECIMAL(5,2) DEFAULT 0.13 COMMENT '税率',
    tax_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '税额',
    final_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '最终金额',
    status TINYINT DEFAULT 1 COMMENT '状态：1-已开票，2-已发送，3-已确认',
    remarks VARCHAR(500) COMMENT '备注',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (delivery_id) REFERENCES deliveries(id)
) COMMENT '发票表';

-- 付款表
CREATE TABLE payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    payment_code VARCHAR(50) NOT NULL UNIQUE COMMENT '付款单号',
    invoice_id BIGINT NOT NULL COMMENT '发票ID',
    payment_date DATE NOT NULL COMMENT '付款日期',
    payment_amount DECIMAL(12,2) NOT NULL COMMENT '付款金额',
    payment_method VARCHAR(50) COMMENT '付款方式',
    status TINYINT DEFAULT 1 COMMENT '状态：1-已付款，2-已确认',
    remarks VARCHAR(500) COMMENT '备注',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (invoice_id) REFERENCES invoices(id)
) COMMENT '付款表';

-- 审计日志表
CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(50) NOT NULL COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    operation VARCHAR(20) NOT NULL COMMENT '操作类型：CREATE, UPDATE, DELETE, APPROVE, REJECT',
    module VARCHAR(20) NOT NULL COMMENT '模块：CUSTOMER, PRODUCT, INQUIRY, QUOTATION, ORDER',
    target_type VARCHAR(20) NOT NULL COMMENT '目标类型',
    target_id BIGINT COMMENT '目标ID',
    target_code VARCHAR(50) COMMENT '目标编码',
    old_value TEXT COMMENT '变更前值',
    new_value TEXT COMMENT '变更后值',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent VARCHAR(500) COMMENT '用户代理',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    remarks VARCHAR(500) COMMENT '备注'
) COMMENT '审计日志表';

-- 创建索引
CREATE INDEX idx_customers_code ON customers(customer_code);
CREATE INDEX idx_customers_name ON customers(customer_name);
CREATE INDEX idx_products_code ON products(product_code);
CREATE INDEX idx_products_name ON products(product_name);
CREATE INDEX idx_inquiries_code ON inquiries(inquiry_code);
CREATE INDEX idx_inquiries_customer ON inquiries(customer_id);
CREATE INDEX idx_quotations_code ON quotations(quotation_code);
CREATE INDEX idx_quotations_customer ON quotations(customer_id);
CREATE INDEX idx_orders_code ON orders(order_code);
CREATE INDEX idx_orders_customer ON orders(customer_id);
CREATE INDEX idx_audit_logs_user ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_operation ON audit_logs(operation);
CREATE INDEX idx_audit_logs_module ON audit_logs(module);
CREATE INDEX idx_audit_logs_target ON audit_logs(target_type, target_id);
CREATE INDEX idx_audit_logs_time ON audit_logs(create_time);

-- 插入测试数据
INSERT INTO customers (customer_code, customer_name, company_name, phone, email) VALUES
('C001', '张三', '张三贸易公司', '13800138001', 'zhangsan@example.com'),
('C002', '李四', '李四商贸有限公司', '13800138002', 'lisi@example.com'),
('C003', '王五', '王五进出口公司', '13800138003', 'wangwu@example.com');

INSERT INTO products (product_code, product_name, description, unit, price) VALUES
('P001', '笔记本电脑', '高性能笔记本电脑', '台', 5999.00),
('P002', '手机', '智能手机', '部', 2999.00),
('P003', '平板电脑', '轻薄平板电脑', '台', 3999.00);

INSERT INTO inventory (product_id, quantity, min_quantity, max_quantity) VALUES
(1, 100, 10, 200),
(2, 50, 5, 100),
(3, 80, 8, 150); 