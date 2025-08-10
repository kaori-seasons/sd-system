-- 创建发票表
CREATE TABLE IF NOT EXISTS invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_code VARCHAR(50) NOT NULL UNIQUE COMMENT '发票编号',
    delivery_id BIGINT COMMENT '发货单ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    invoice_date DATE NOT NULL COMMENT '发票日期',
    due_date DATE COMMENT '到期日期',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '总金额',
    tax_rate DECIMAL(5,2) DEFAULT 0.13 COMMENT '税率',
    tax_amount DECIMAL(10,2) DEFAULT 0 COMMENT '税额',
    total_with_tax DECIMAL(10,2) NOT NULL COMMENT '含税总金额',
    status INT DEFAULT 0 COMMENT '状态：0-草稿，1-已开具，2-已发送，3-已付款',
    remarks TEXT COMMENT '备注',
    image_url VARCHAR(500) COMMENT '发票图片URL',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_customer_id (customer_id),
    INDEX idx_delivery_id (delivery_id),
    INDEX idx_status (status),
    INDEX idx_invoice_date (invoice_date)
) COMMENT='发票表';

-- 创建付款表
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_code VARCHAR(50) NOT NULL UNIQUE COMMENT '付款编号',
    invoice_id BIGINT NOT NULL COMMENT '发票ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    customer_name VARCHAR(100) COMMENT '客户名称',
    amount DECIMAL(10,2) NOT NULL COMMENT '付款金额',
    payment_method VARCHAR(20) NOT NULL COMMENT '支付方式：WECHAT, ALIPAY',
    payment_status VARCHAR(20) DEFAULT 'PENDING' COMMENT '支付状态：PENDING, SUCCESS, FAILED, REFUNDED',
    transaction_id VARCHAR(100) COMMENT '第三方支付平台交易号',
    payment_time DATETIME COMMENT '支付时间',
    callback_data TEXT COMMENT '支付回调数据',
    remarks TEXT COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_invoice_id (invoice_id),
    INDEX idx_customer_id (customer_id),
    INDEX idx_payment_status (payment_status),
    INDEX idx_transaction_id (transaction_id)
) COMMENT='付款表'; 