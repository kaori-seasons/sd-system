-- 为payments表添加customer_name字段
ALTER TABLE payments ADD COLUMN customer_name VARCHAR(100) COMMENT '客户名称' AFTER customer_id; 