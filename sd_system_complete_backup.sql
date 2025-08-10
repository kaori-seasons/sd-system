-- MySQL dump 10.13  Distrib 9.3.0, for macos14.7 (arm64)
--
-- Host: localhost    Database: sd_system
-- ------------------------------------------------------
-- Server version	8.0.27

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `audit_logs`
--

DROP TABLE IF EXISTS `audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `audit_logs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `operation` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '操作类型：CREATE, UPDATE, DELETE, APPROVE, REJECT',
  `module` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '模块：CUSTOMER, PRODUCT, INQUIRY, QUOTATION, ORDER',
  `target_type` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '目标类型',
  `target_id` bigint DEFAULT NULL COMMENT '目标ID',
  `target_code` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '目标编码',
  `old_value` text COLLATE utf8mb4_unicode_ci COMMENT '变更前值',
  `new_value` text COLLATE utf8mb4_unicode_ci COMMENT '变更后值',
  `ip_address` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'IP地址',
  `user_agent` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户代理',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remarks` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_audit_logs_user` (`user_id`),
  KEY `idx_audit_logs_operation` (`operation`),
  KEY `idx_audit_logs_module` (`module`),
  KEY `idx_audit_logs_target` (`target_type`,`target_id`),
  KEY `idx_audit_logs_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审计日志表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_logs`
--

LOCK TABLES `audit_logs` WRITE;
/*!40000 ALTER TABLE `audit_logs` DISABLE KEYS */;
/*!40000 ALTER TABLE `audit_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contacts`
--

DROP TABLE IF EXISTS `contacts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contacts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `contact_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '联系人姓名',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '电话',
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
  `position` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '职位',
  `is_primary` tinyint DEFAULT '0' COMMENT '是否主要联系人：1-是，0-否',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `customer_id` (`customer_id`),
  CONSTRAINT `contacts_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='联系人表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contacts`
--

LOCK TABLES `contacts` WRITE;
/*!40000 ALTER TABLE `contacts` DISABLE KEYS */;
/*!40000 ALTER TABLE `contacts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `customers`
--

DROP TABLE IF EXISTS `customers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customers` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `customer_code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客户编码',
  `customer_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客户名称',
  `company_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '公司名称',
  `address` text COLLATE utf8mb4_unicode_ci COMMENT '地址',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '电话',
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
  `tax_number` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '税号',
  `bank_account` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '银行账户',
  `status` tinyint DEFAULT '1' COMMENT '状态：1-正常，0-禁用',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `customer_code` (`customer_code`),
  KEY `idx_customers_code` (`customer_code`),
  KEY `idx_customers_name` (`customer_name`)
) ENGINE=InnoDB AUTO_INCREMENT=205 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customers`
--

LOCK TABLES `customers` WRITE;
/*!40000 ALTER TABLE `customers` DISABLE KEYS */;
INSERT INTO `customers` VALUES (1,'C001','张三','张三贸易公司',NULL,'13800138001','zhangsan@example.com',NULL,NULL,1,'2025-07-23 06:43:55','2025-07-23 06:43:55'),(2,'C002','李四','李四商贸有限公司',NULL,'13800138002','lisi@example.com',NULL,NULL,1,'2025-07-23 06:43:55','2025-07-23 06:43:55'),(3,'C003','王五','王五进出口公司',NULL,'13800138003','wangwu@example.com',NULL,NULL,1,'2025-07-23 06:43:55','2025-07-23 06:43:55'),(4,'ffsdfsd','fsdfsfsdfs','fsdfsfsdf','fdsfsdfs','18250877379','1887802738@qq.com','343244324234','432423424234234',1,'2025-07-26 13:11:16','2025-07-26 13:11:16'),(75,'C004','马云','阿里巴巴集团','浙江省杭州市余杭区文一西路969号','13800138020','customer1@alibaba.com','91330100710930278X','1234567890123456789',1,'2025-08-01 03:53:35','2025-08-01 03:53:35'),(76,'C005','马化腾','腾讯科技有限公司','广东省深圳市南山区深南大道10000号','13800138021','customer2@tencent.com','91440300708461136T','1234567890123456790',1,'2025-08-01 03:53:35','2025-08-01 03:53:35'),(77,'C006','李彦宏','百度在线网络技术有限公司','北京市海淀区上地十街10号','13800138022','customer3@baidu.com','91110108700000000X','1234567890123456791',1,'2025-08-01 03:53:35','2025-08-01 03:53:35'),(78,'C007','刘强东','京东集团股份有限公司','北京市大兴区京东总部','13800138023','customer4@jd.com','91110115700000000X','1234567890123456792',1,'2025-08-01 03:53:35','2025-08-01 03:53:35');
/*!40000 ALTER TABLE `customers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `deliveries`
--

DROP TABLE IF EXISTS `deliveries`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `deliveries` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `delivery_code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '发货单号',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `delivery_date` date NOT NULL COMMENT '发货日期',
  `delivery_address` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发货地址',
  `carrier` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '承运商',
  `tracking_number` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '跟踪号',
  `total_amount` decimal(12,2) DEFAULT '0.00' COMMENT '总金额',
  `status` tinyint DEFAULT '1' COMMENT '状态：1-已创建，2-已发货，3-已签收',
  `remarks` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `delivery_code` (`delivery_code`),
  KEY `order_id` (`order_id`),
  CONSTRAINT `deliveries_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=269 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='发货单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `deliveries`
--

LOCK TABLES `deliveries` WRITE;
/*!40000 ALTER TABLE `deliveries` DISABLE KEYS */;
INSERT INTO `deliveries` VALUES (268,'234423423423423',260,'2025-08-04',NULL,NULL,'42342342423',0.00,2,'42342342342342','2025-08-04 08:18:42','2025-08-04 08:18:45');
/*!40000 ALTER TABLE `deliveries` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `delivery_items`
--

DROP TABLE IF EXISTS `delivery_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `delivery_id` bigint NOT NULL COMMENT '发货单ID',
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `quantity` int NOT NULL COMMENT '数量',
  `remarks` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `delivery_id` (`delivery_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `delivery_items_ibfk_1` FOREIGN KEY (`delivery_id`) REFERENCES `deliveries` (`id`) ON DELETE CASCADE,
  CONSTRAINT `delivery_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='发货明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `delivery_items`
--

LOCK TABLES `delivery_items` WRITE;
/*!40000 ALTER TABLE `delivery_items` DISABLE KEYS */;
INSERT INTO `delivery_items` VALUES (2,268,79,1,NULL,'2025-08-04 08:18:42');
/*!40000 ALTER TABLE `delivery_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inquiries`
--

DROP TABLE IF EXISTS `inquiries`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inquiries` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `inquiry_code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '询价单号',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `contact_id` bigint DEFAULT NULL COMMENT '联系人ID',
  `inquiry_date` date NOT NULL COMMENT '询价日期',
  `status` tinyint DEFAULT '1' COMMENT '状态：1-待处理，2-已报价，3-已关闭',
  `remarks` text COLLATE utf8mb4_unicode_ci COMMENT '备注',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `inquiry_code` (`inquiry_code`),
  KEY `contact_id` (`contact_id`),
  KEY `idx_inquiries_code` (`inquiry_code`),
  KEY `idx_inquiries_customer` (`customer_id`),
  CONSTRAINT `inquiries_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`),
  CONSTRAINT `inquiries_ibfk_2` FOREIGN KEY (`contact_id`) REFERENCES `contacts` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=158 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='询价表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inquiries`
--

LOCK TABLES `inquiries` WRITE;
/*!40000 ALTER TABLE `inquiries` DISABLE KEYS */;
INSERT INTO `inquiries` VALUES (157,'INQB84CDC7B',75,NULL,'2025-07-28',2,'wqdadasdasda','2025-08-04 08:10:53','2025-08-04 08:10:57');
/*!40000 ALTER TABLE `inquiries` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inquiry_items`
--

DROP TABLE IF EXISTS `inquiry_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inquiry_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `inquiry_id` bigint NOT NULL COMMENT '询价ID',
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `quantity` int NOT NULL COMMENT '数量',
  `unit_price` decimal(10,2) DEFAULT NULL COMMENT '单价',
  `remarks` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `inquiry_id` (`inquiry_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `inquiry_items_ibfk_1` FOREIGN KEY (`inquiry_id`) REFERENCES `inquiries` (`id`) ON DELETE CASCADE,
  CONSTRAINT `inquiry_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='询价明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inquiry_items`
--

LOCK TABLES `inquiry_items` WRITE;
/*!40000 ALTER TABLE `inquiry_items` DISABLE KEYS */;
/*!40000 ALTER TABLE `inquiry_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inventory`
--

DROP TABLE IF EXISTS `inventory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `quantity` int DEFAULT '0' COMMENT '库存数量',
  `min_quantity` int DEFAULT '0' COMMENT '最小库存',
  `max_quantity` int DEFAULT '9999' COMMENT '最大库存',
  `location` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '库位',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `inventory_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=176 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inventory`
--

LOCK TABLES `inventory` WRITE;
/*!40000 ALTER TABLE `inventory` DISABLE KEYS */;
INSERT INTO `inventory` VALUES (2,2,50,5,100,NULL,'2025-07-23 06:43:55','2025-07-23 06:43:55'),(3,3,80,8,150,NULL,'2025-07-23 06:43:55','2025-07-23 06:43:55'),(84,77,120,10,250,'小米仓库A区','2025-08-01 05:40:15','2025-08-04 07:59:14'),(85,78,90,5,180,'小米仓库B区','2025-08-01 05:40:15','2025-08-01 05:40:15'),(86,79,60,5,120,'小米仓库C区','2025-08-01 05:40:15','2025-08-01 05:40:15'),(87,80,30,3,60,'联想仓库A区','2025-08-01 05:40:15','2025-08-01 05:40:15'),(88,81,70,5,140,'联想仓库B区','2025-08-01 05:40:15','2025-08-01 05:40:15'),(89,82,40,3,80,'联想仓库C区','2025-08-01 05:40:15','2025-08-01 05:40:15');
/*!40000 ALTER TABLE `inventory` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `invoices`
--

DROP TABLE IF EXISTS `invoices`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `invoices` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `invoice_code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '发票号',
  `delivery_id` bigint DEFAULT NULL COMMENT '发货单ID',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `customer_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '客户名称',
  `invoice_date` date NOT NULL COMMENT '开票日期',
  `due_date` date DEFAULT NULL COMMENT '到期日期',
  `total_amount` decimal(12,2) DEFAULT '0.00' COMMENT '总金额',
  `tax_rate` decimal(5,2) DEFAULT '0.13' COMMENT '税率',
  `tax_amount` decimal(12,2) DEFAULT '0.00' COMMENT '税额',
  `total_with_tax` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '含税总金额',
  `final_amount` decimal(12,2) DEFAULT '0.00' COMMENT '最终金额',
  `status` tinyint DEFAULT '1' COMMENT '状态：1-已开票，2-已发送，3-已确认',
  `remarks` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `image_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发票图片URL',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `invoice_code` (`invoice_code`),
  KEY `delivery_id` (`delivery_id`),
  KEY `idx_status` (`status`),
  KEY `idx_invoice_date` (`invoice_date`),
  CONSTRAINT `invoices_ibfk_1` FOREIGN KEY (`delivery_id`) REFERENCES `deliveries` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=226 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='发票表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `invoices`
--

LOCK TABLES `invoices` WRITE;
/*!40000 ALTER TABLE `invoices` DISABLE KEYS */;
INSERT INTO `invoices` VALUES (223,'TEST001_UPDATED',NULL,75,'马云','2025-08-04','2025-09-04',1500.00,0.13,195.00,1695.00,1695.00,NULL,'测试发票更新',NULL,'2025-08-04 08:36:09','2025-08-04 08:41:47'),(224,'TEST002',268,76,'马化腾','2025-08-04','2025-09-04',0.00,0.13,0.00,0.00,0.00,0,'测试发票2',NULL,'2025-08-04 08:39:06','2025-08-04 08:39:32'),(225,'42344234',268,77,'李彦宏','2025-08-03','2025-08-05',12.00,0.13,1.56,13.56,13.56,0,'42342423',NULL,'2025-08-04 08:39:59','2025-08-04 08:39:59');
/*!40000 ALTER TABLE `invoices` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_items`
--

DROP TABLE IF EXISTS `order_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `quantity` int NOT NULL COMMENT '数量',
  `unit_price` decimal(10,2) NOT NULL COMMENT '单价',
  `total_price` decimal(12,2) DEFAULT '0.00' COMMENT '小计',
  `remarks` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `order_id` (`order_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `order_items_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
  CONSTRAINT `order_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=79 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_items`
--

LOCK TABLES `order_items` WRITE;
/*!40000 ALTER TABLE `order_items` DISABLE KEYS */;
INSERT INTO `order_items` VALUES (78,260,79,1,11.00,11.00,NULL,'2025-08-04 08:17:50');
/*!40000 ALTER TABLE `order_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '订单号',
  `quotation_id` bigint DEFAULT NULL COMMENT '报价单ID',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `contact_id` bigint DEFAULT NULL COMMENT '联系人ID',
  `order_date` date NOT NULL COMMENT '订单日期',
  `delivery_date` date DEFAULT NULL COMMENT '交货日期',
  `total_amount` decimal(12,2) DEFAULT '0.00' COMMENT '总金额',
  `payment_terms` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '付款条件',
  `delivery_terms` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '交货条件',
  `status` tinyint DEFAULT '1' COMMENT '状态：1-已确认，2-生产中，3-已发货，4-已完成，5-已取消',
  `remarks` text COLLATE utf8mb4_unicode_ci COMMENT '备注',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `order_code` (`order_code`),
  KEY `quotation_id` (`quotation_id`),
  KEY `contact_id` (`contact_id`),
  KEY `idx_orders_code` (`order_code`),
  KEY `idx_orders_customer` (`customer_id`),
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`quotation_id`) REFERENCES `quotations` (`id`),
  CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`),
  CONSTRAINT `orders_ibfk_3` FOREIGN KEY (`contact_id`) REFERENCES `contacts` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=261 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (260,'23453524242',NULL,75,NULL,'2025-08-04','2025-08-28',11.00,NULL,NULL,2,'42344234234','2025-08-04 08:17:50','2025-08-04 08:18:05');
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `payments`
--

DROP TABLE IF EXISTS `payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `payment_code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '付款单号',
  `invoice_id` bigint NOT NULL COMMENT '发票ID',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `customer_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '客户名称',
  `amount` decimal(10,2) NOT NULL COMMENT '付款金额',
  `payment_method` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '付款方式',
  `payment_status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'PENDING' COMMENT '支付状态：PENDING, SUCCESS, FAILED, REFUNDED',
  `transaction_id` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '第三方支付平台交易号',
  `payment_time` datetime DEFAULT NULL COMMENT '支付时间',
  `callback_data` text COLLATE utf8mb4_unicode_ci COMMENT '支付回调数据',
  `remarks` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `payment_code` (`payment_code`),
  KEY `invoice_id` (`invoice_id`),
  KEY `idx_payment_status` (`payment_status`),
  CONSTRAINT `payments_ibfk_1` FOREIGN KEY (`invoice_id`) REFERENCES `invoices` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=122 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='付款表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payments`
--

LOCK TABLES `payments` WRITE;
/*!40000 ALTER TABLE `payments` DISABLE KEYS */;
INSERT INTO `payments` VALUES (110,'PAY-TEST',223,75,'马云',1695.00,'ALIPAY',NULL,NULL,NULL,NULL,'测试付款','2025-08-04 08:52:43','2025-08-04 08:52:43'),(111,'PAY-1754297610445',225,77,'李彦宏',13.56,'WECHAT','SUCCESS',NULL,'2025-08-04 16:58:49',NULL,'ewrewrwrwerw','2025-08-04 08:53:37','2025-08-04 08:58:49'),(113,'PAY-1754297963471',225,77,'李彦宏',13.56,'WECHAT','PENDING',NULL,NULL,NULL,'tewttertetet','2025-08-04 08:59:31','2025-08-04 09:01:37'),(115,'PAY-TEST-EDIT',225,77,'李彦宏',15.00,'WECHAT','PENDING',NULL,NULL,NULL,'测试编辑订单','2025-08-04 09:06:45','2025-08-04 09:14:58'),(119,'PAY-TEST-DETAIL',225,77,'李彦宏',20.00,'WECHAT','PENDING',NULL,NULL,NULL,'测试订单详情','2025-08-04 09:14:47','2025-08-04 09:18:59'),(120,'PAY-TEST-BUTTON',225,77,'李彦宏',25.00,'WECHAT','PENDING',NULL,NULL,NULL,'测试按钮状态','2025-08-04 09:17:50','2025-08-04 09:20:23'),(121,'PAY-TEST-BUTTON-FIX',225,77,'李彦宏',30.00,'WECHAT','PENDING','WXad432a94a4d94b029ea47579aa5734d1',NULL,NULL,'测试按钮状态修复','2025-08-04 09:23:12','2025-08-04 09:23:12');
/*!40000 ALTER TABLE `payments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `permissions`
--

DROP TABLE IF EXISTS `permissions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `permissions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `permission_code` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '权限编码',
  `permission_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '权限名称',
  `module` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '所属模块',
  `description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '权限描述',
  `status` tinyint DEFAULT '1' COMMENT '状态：1-启用，0-禁用',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `permission_code` (`permission_code`)
) ENGINE=InnoDB AUTO_INCREMENT=102 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `permissions`
--

LOCK TABLES `permissions` WRITE;
/*!40000 ALTER TABLE `permissions` DISABLE KEYS */;
INSERT INTO `permissions` VALUES (1,'customer:view','查看客户','customer','查看客户信息',1,'2025-07-26 20:00:31','2025-07-26 20:00:31'),(2,'customer:create','创建客户','customer','创建新客户',1,'2025-07-26 20:00:31','2025-07-26 20:00:31'),(3,'customer:edit','编辑客户','customer','编辑客户信息',1,'2025-07-26 20:00:31','2025-07-26 20:00:31'),(4,'customer:delete','删除客户','customer','删除客户',1,'2025-07-26 20:00:31','2025-07-26 20:00:31'),(5,'product:manage','产品管理','product','供应商可以管理自己的产品',1,'2025-08-01 11:58:43','2025-08-01 11:58:43'),(6,'inventory:manage','库存管理','inventory','供应商可以管理库存',1,'2025-08-01 11:58:43','2025-08-01 11:58:43'),(7,'quotation:create','创建报价','quotation','创建新报价',1,'2025-08-01 11:58:43','2025-08-04 14:54:06'),(8,'quotation:view','查看报价','quotation','查看报价信息',1,'2025-08-01 11:58:43','2025-08-04 14:54:06'),(9,'order:view','查看订单','order','查看订单信息',1,'2025-08-01 11:58:43','2025-08-04 14:54:06'),(10,'delivery:manage','发货管理','delivery','供应商可以管理发货',1,'2025-08-01 11:58:43','2025-08-01 11:58:43'),(11,'invoice:create','创建发票','invoice','创建新发票',1,'2025-08-01 11:58:43','2025-08-04 14:54:06'),(12,'inquiry:create','创建询价','inquiry','创建新询价',1,'2025-08-01 11:58:43','2025-08-04 14:54:06'),(13,'inquiry:view','查看询价','inquiry','查看询价信息',1,'2025-08-01 11:58:43','2025-08-04 14:54:06'),(14,'order:create','创建订单','order','创建新订单',1,'2025-08-01 11:58:43','2025-08-04 14:54:06'),(15,'payment:create','创建付款','payment','创建新付款',1,'2025-08-01 11:58:43','2025-08-04 14:54:06'),(16,'payment:view','查看付款','payment','查看付款信息',1,'2025-08-01 11:58:43','2025-08-04 14:54:06'),(59,'product:view','查看产品','product','查看产品信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(60,'product:create','创建产品','product','创建新产品',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(61,'product:edit','编辑产品','product','编辑产品信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(62,'product:delete','删除产品','product','删除产品',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(63,'inquiry:edit','编辑询价','inquiry','编辑询价信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(64,'inquiry:delete','删除询价','inquiry','删除询价',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(65,'quotation:edit','编辑报价','quotation','编辑报价信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(66,'quotation:delete','删除报价','quotation','删除报价',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(67,'order:edit','编辑订单','order','编辑订单信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(68,'order:delete','删除订单','order','删除订单',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(69,'delivery:view','查看发货','delivery','查看发货信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(70,'delivery:create','创建发货','delivery','创建新发货单',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(71,'delivery:edit','编辑发货','delivery','编辑发货信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(72,'delivery:delete','删除发货','delivery','删除发货单',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(73,'invoice:view','查看发票','invoice','查看发票信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(74,'invoice:edit','编辑发票','invoice','编辑发票信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(75,'invoice:delete','删除发票','invoice','删除发票',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(76,'payment:edit','编辑付款','payment','编辑付款信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(77,'payment:delete','删除付款','payment','删除付款',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(78,'inventory:view','查看库存','inventory','查看库存信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(79,'inventory:edit','编辑库存','inventory','编辑库存信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(80,'audit:view','查看审计日志','audit','查看系统审计日志',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(81,'user:view','查看用户','user','查看用户信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(82,'user:create','创建用户','user','创建新用户',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(83,'user:edit','编辑用户','user','编辑用户信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(84,'user:delete','删除用户','user','删除用户',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(85,'role:view','查看角色','role','查看角色信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(86,'role:create','创建角色','role','创建新角色',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(87,'role:edit','编辑角色','role','编辑角色信息',1,'2025-08-04 14:54:06','2025-08-04 14:54:06'),(88,'role:delete','删除角色','role','删除角色',1,'2025-08-04 14:54:06','2025-08-04 14:54:06');
/*!40000 ALTER TABLE `permissions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '产品编码',
  `product_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '产品名称',
  `description` text COLLATE utf8mb4_unicode_ci COMMENT '产品描述',
  `unit` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '单位',
  `price` decimal(10,2) DEFAULT '0.00' COMMENT '价格',
  `status` tinyint DEFAULT '1' COMMENT '状态：1-正常，0-禁用',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `product_code` (`product_code`),
  KEY `idx_products_code` (`product_code`),
  KEY `idx_products_name` (`product_name`)
) ENGINE=InnoDB AUTO_INCREMENT=219 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='产品表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (1,'P001','笔记本电脑','高性能笔记本电脑','台',5999.00,1,'2025-07-23 06:43:55','2025-07-23 06:43:55'),(2,'P002','手机','智能手机','部',2999.00,1,'2025-07-23 06:43:55','2025-07-23 06:43:55'),(3,'P003','平板电脑','轻薄平板电脑','台',3999.00,1,'2025-07-23 06:43:55','2025-07-23 06:43:55'),(76,'P006','华为MateBook X Pro','华为高端笔记本电脑，轻薄便携','台',12999.00,1,'2025-08-01 03:53:35','2025-08-01 03:53:35'),(77,'P007','小米14 Ultra','小米影像旗舰手机','台',6499.00,1,'2025-08-01 03:53:35','2025-08-01 03:53:35'),(78,'P008','小米13 Pro','小米性能旗舰手机','台',4999.00,1,'2025-08-01 03:53:35','2025-08-01 03:53:35'),(79,'P009','小米笔记本Pro','小米高性能笔记本电脑','台',5999.00,1,'2025-08-01 03:53:35','2025-08-01 03:53:35'),(80,'P010','联想ThinkPad X1','联想商务笔记本电脑','台',15999.00,1,'2025-08-01 03:53:35','2025-08-01 03:53:35'),(81,'P011','联想小新Pro','联想轻薄笔记本电脑','台',4999.00,1,'2025-08-01 03:53:35','2025-08-01 03:53:35'),(82,'P012','联想Yoga','联想二合一笔记本电脑','台',7999.00,1,'2025-08-01 03:53:35','2025-08-01 03:53:35');
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `quotation_items`
--

DROP TABLE IF EXISTS `quotation_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `quotation_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `quotation_id` bigint NOT NULL COMMENT '报价ID',
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `quantity` int NOT NULL COMMENT '数量',
  `unit_price` decimal(10,2) NOT NULL COMMENT '单价',
  `total_price` decimal(12,2) DEFAULT '0.00' COMMENT '小计',
  `remarks` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `quotation_id` (`quotation_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `quotation_items_ibfk_1` FOREIGN KEY (`quotation_id`) REFERENCES `quotations` (`id`) ON DELETE CASCADE,
  CONSTRAINT `quotation_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=95 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报价明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `quotation_items`
--

LOCK TABLES `quotation_items` WRITE;
/*!40000 ALTER TABLE `quotation_items` DISABLE KEYS */;
/*!40000 ALTER TABLE `quotation_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `quotations`
--

DROP TABLE IF EXISTS `quotations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `quotations` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `quotation_code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '报价单号',
  `inquiry_id` bigint DEFAULT NULL COMMENT '询价ID',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `contact_id` bigint DEFAULT NULL COMMENT '联系人ID',
  `quotation_date` date NOT NULL COMMENT '报价日期',
  `valid_until` date DEFAULT NULL COMMENT '有效期至',
  `total_amount` decimal(12,2) DEFAULT '0.00' COMMENT '总金额',
  `discount_rate` decimal(5,2) DEFAULT '0.00' COMMENT '折扣率',
  `final_amount` decimal(12,2) DEFAULT '0.00' COMMENT '最终金额',
  `payment_terms` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '付款条件',
  `delivery_terms` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '交货条件',
  `status` tinyint DEFAULT '1' COMMENT '状态：1-草稿，2-待审批，3-已批准，4-已拒绝，5-已接受',
  `remarks` text COLLATE utf8mb4_unicode_ci COMMENT '备注',
  `created_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `quotation_code` (`quotation_code`),
  KEY `inquiry_id` (`inquiry_id`),
  KEY `contact_id` (`contact_id`),
  KEY `idx_quotations_code` (`quotation_code`),
  KEY `idx_quotations_customer` (`customer_id`),
  CONSTRAINT `quotations_ibfk_1` FOREIGN KEY (`inquiry_id`) REFERENCES `inquiries` (`id`),
  CONSTRAINT `quotations_ibfk_2` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`),
  CONSTRAINT `quotations_ibfk_3` FOREIGN KEY (`contact_id`) REFERENCES `contacts` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=125 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报价表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `quotations`
--

LOCK TABLES `quotations` WRITE;
/*!40000 ALTER TABLE `quotations` DISABLE KEYS */;
INSERT INTO `quotations` VALUES (124,'QT43A35350',157,75,NULL,'2025-08-04','2025-09-03',0.00,NULL,0.00,'月结30天','FOB',1,NULL,'2025-08-04 08:10:57','2025-08-04 08:10:57');
/*!40000 ALTER TABLE `quotations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `role_permissions`
--

DROP TABLE IF EXISTS `role_permissions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role_permissions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`,`permission_id`),
  KEY `permission_id` (`permission_id`),
  CONSTRAINT `role_permissions_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE CASCADE,
  CONSTRAINT `role_permissions_ibfk_2` FOREIGN KEY (`permission_id`) REFERENCES `permissions` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=123 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `role_permissions`
--

LOCK TABLES `role_permissions` WRITE;
/*!40000 ALTER TABLE `role_permissions` DISABLE KEYS */;
INSERT INTO `role_permissions` VALUES (1,1,2,'2025-08-04 14:54:06'),(2,1,4,'2025-08-04 14:54:06'),(3,1,3,'2025-08-04 14:54:06'),(4,1,1,'2025-08-04 14:54:06'),(8,2,5,'2025-08-01 11:58:44'),(9,2,6,'2025-08-01 11:58:44'),(10,2,7,'2025-08-04 14:54:06'),(11,2,8,'2025-08-04 14:54:06'),(12,2,9,'2025-08-04 14:54:06'),(13,2,10,'2025-08-01 11:58:44'),(14,2,11,'2025-08-04 14:54:06'),(15,3,12,'2025-08-04 14:54:06'),(16,3,13,'2025-08-04 14:54:06'),(17,3,8,'2025-08-04 14:54:06'),(18,3,14,'2025-08-01 11:58:44'),(19,3,9,'2025-08-04 14:54:06'),(20,3,15,'2025-08-04 14:54:06'),(21,3,16,'2025-08-04 14:54:06'),(22,1,80,'2025-08-04 14:54:06'),(23,1,70,'2025-08-04 14:54:06'),(24,1,72,'2025-08-04 14:54:06'),(25,1,71,'2025-08-04 14:54:06'),(26,1,10,'2025-08-04 14:54:06'),(27,1,69,'2025-08-04 14:54:06'),(28,1,12,'2025-08-04 14:54:06'),(29,1,64,'2025-08-04 14:54:06'),(30,1,63,'2025-08-04 14:54:06'),(31,1,13,'2025-08-04 14:54:06'),(32,1,79,'2025-08-04 14:54:06'),(33,1,6,'2025-08-04 14:54:06'),(34,1,78,'2025-08-04 14:54:06'),(35,1,11,'2025-08-04 14:54:06'),(36,1,75,'2025-08-04 14:54:06'),(37,1,74,'2025-08-04 14:54:06'),(38,1,73,'2025-08-04 14:54:06'),(39,1,14,'2025-08-04 14:54:06'),(40,1,68,'2025-08-04 14:54:06'),(41,1,67,'2025-08-04 14:54:06'),(42,1,9,'2025-08-04 14:54:06'),(43,1,15,'2025-08-04 14:54:06'),(44,1,77,'2025-08-04 14:54:06'),(45,1,76,'2025-08-04 14:54:06'),(46,1,16,'2025-08-04 14:54:06'),(47,1,60,'2025-08-04 14:54:06'),(48,1,62,'2025-08-04 14:54:06'),(49,1,61,'2025-08-04 14:54:06'),(50,1,5,'2025-08-04 14:54:06'),(51,1,59,'2025-08-04 14:54:06'),(52,1,7,'2025-08-04 14:54:06'),(53,1,66,'2025-08-04 14:54:06'),(54,1,65,'2025-08-04 14:54:06'),(55,1,8,'2025-08-04 14:54:06'),(56,1,86,'2025-08-04 14:54:06'),(57,1,88,'2025-08-04 14:54:06'),(58,1,87,'2025-08-04 14:54:06'),(59,1,85,'2025-08-04 14:54:06'),(60,1,82,'2025-08-04 14:54:06'),(61,1,84,'2025-08-04 14:54:06'),(62,1,83,'2025-08-04 14:54:06'),(63,1,81,'2025-08-04 14:54:06'),(85,2,70,'2025-08-04 14:54:06'),(86,2,71,'2025-08-04 14:54:06'),(87,2,69,'2025-08-04 14:54:06'),(88,2,63,'2025-08-04 14:54:06'),(89,2,13,'2025-08-04 14:54:06'),(90,2,79,'2025-08-04 14:54:06'),(91,2,78,'2025-08-04 14:54:06'),(92,2,74,'2025-08-04 14:54:06'),(93,2,73,'2025-08-04 14:54:06'),(94,2,67,'2025-08-04 14:54:06'),(95,2,15,'2025-08-04 14:54:06'),(96,2,76,'2025-08-04 14:54:06'),(97,2,16,'2025-08-04 14:54:06'),(98,2,60,'2025-08-04 14:54:06'),(99,2,62,'2025-08-04 14:54:06'),(100,2,61,'2025-08-04 14:54:06'),(101,2,59,'2025-08-04 14:54:06'),(102,2,65,'2025-08-04 14:54:06'),(116,3,69,'2025-08-04 14:54:06'),(117,3,73,'2025-08-04 14:54:06'),(118,3,59,'2025-08-04 14:54:06');
/*!40000 ALTER TABLE `role_permissions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色编码',
  `role_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色名称',
  `description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '角色描述',
  `status` tinyint DEFAULT '1' COMMENT '状态：1-启用，0-禁用',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `role_code` (`role_code`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles`
--

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
INSERT INTO `roles` VALUES (1,'ADMIN','系统管理员','拥有系统所有权限，可以管理用户、角色、权限等',1,'2025-07-26 20:00:17','2025-08-04 14:54:06'),(2,'SUPPLIER','供应商','供应商角色，可以管理产品、库存、查看订单等',1,'2025-07-26 20:00:17','2025-08-04 14:54:06'),(3,'CUSTOMER','客户','客户角色，可以查看产品、创建询价、查看订单等',1,'2025-07-26 20:00:17','2025-08-04 14:54:06');
/*!40000 ALTER TABLE `roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_permissions`
--

DROP TABLE IF EXISTS `user_permissions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_permissions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `permission_code` varchar(100) NOT NULL,
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_permission` (`user_id`,`permission_code`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_permission_code` (`permission_code`)
) ENGINE=InnoDB AUTO_INCREMENT=1657 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户权限表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_permissions`
--

LOCK TABLES `user_permissions` WRITE;
/*!40000 ALTER TABLE `user_permissions` DISABLE KEYS */;
/*!40000 ALTER TABLE `user_permissions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_roles`
--

DROP TABLE IF EXISTS `user_roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`),
  KEY `role_id` (`role_id`),
  CONSTRAINT `user_roles_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `user_roles_ibfk_2` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_roles`
--

LOCK TABLES `user_roles` WRITE;
/*!40000 ALTER TABLE `user_roles` DISABLE KEYS */;
INSERT INTO `user_roles` VALUES (2,1,1,'2025-07-26 20:00:21'),(3,2,1,'2025-07-26 20:56:00'),(4,3,2,'2025-08-01 11:53:35'),(5,4,2,'2025-08-01 11:53:35'),(6,5,2,'2025-08-01 11:53:35'),(7,6,3,'2025-08-01 11:53:35'),(8,7,3,'2025-08-01 11:53:35'),(9,8,3,'2025-08-01 11:53:35'),(10,9,3,'2025-08-01 11:53:35'),(11,13,2,'2025-08-04 15:21:03');
/*!40000 ALTER TABLE `user_roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `real_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '真实姓名',
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '电话',
  `status` tinyint DEFAULT '1' COMMENT '状态：1-正常，0-禁用',
  `role_id` bigint DEFAULT '1' COMMENT '默认角色ID',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'admin','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa','系统管理员','admin@sd.com',NULL,1,1,'2025-07-26 20:00:01','2025-07-26 20:00:01'),(2,'admin2','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa','管理员2','admin2@sd.com',NULL,1,1,'2025-07-26 20:55:43','2025-08-04 11:19:45'),(3,'supplier1','$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi','华为技术有限公司','supplier1@huawei.com','13800138010',1,2,'2025-08-01 11:53:35','2025-08-01 11:53:35'),(4,'supplier2','$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi','小米科技有限公司','supplier2@xiaomi.com','13800138011',1,2,'2025-08-01 11:53:35','2025-08-01 11:53:35'),(5,'supplier3','$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi','联想集团有限公司','supplier3@lenovo.com','13800138012',1,2,'2025-08-01 11:53:35','2025-08-01 11:53:35'),(6,'customer1','$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi','阿里巴巴集团','customer1@alibaba.com','13800138020',1,3,'2025-08-01 11:53:35','2025-08-01 11:53:35'),(7,'customer2','$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi','腾讯科技有限公司','customer2@tencent.com','13800138021',1,3,'2025-08-01 11:53:35','2025-08-01 11:53:35'),(8,'customer3','$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi','百度在线网络技术有限公司','customer3@baidu.com','13800138022',1,3,'2025-08-01 11:53:35','2025-08-01 11:53:35'),(9,'customer4','$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi','京东集团股份有限公司','customer4@jd.com','13800138023',1,3,'2025-08-01 11:53:35','2025-08-01 11:53:35'),(11,'admin3','$2a$10$V2qPZHokHQ.C1eGfGnOR6e6GrWWtd.qLT8DupKKOnxNj3BKRqRWdC','chenguy','1816803738@qq.com','13425445464',1,3,'2025-08-04 11:29:38','2025-08-04 11:29:38'),(12,'supplier4','$2a$10$yQxSKaf3INhAD96rlP/kDubZLKp8nMXn8aa1A3BtbDdhYctyn/DZa','chengfasfasfasfasf','2664504213@qq.com','13425445464',1,3,'2025-08-04 14:38:55','2025-08-04 14:38:55'),(13,'supplier6','$2a$10$djkAVJudIFW6xqkGJq.XF.sSmJ6MbhQRpHPrgr3L4BN9TpEvq0yni','chengxy235252424','2334949946@qq.com','13425445464',1,2,'2025-08-04 15:21:03','2025-08-04 15:21:03');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-08-04 17:26:25
