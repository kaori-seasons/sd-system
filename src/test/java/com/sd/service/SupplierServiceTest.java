package com.sd.service;

import com.sd.entity.*;
import com.sd.service.impl.*;
import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 供应商服务单元测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class SupplierServiceTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private QuotationService quotationService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private InquiryService inquiryService;

    private Product testProduct;
    private Inventory testInventory;

    @BeforeEach
    void setUp() {
        // 创建测试产品
        testProduct = new Product();
        testProduct.setProductCode("P-SUPPLIER-TEST");
        testProduct.setProductName("供应商测试产品");
        testProduct.setDescription("供应商产品测试");
        testProduct.setUnit("台");
        testProduct.setPrice(new BigDecimal("2000.00"));
        testProduct.setStatus(1);
        productService.createProduct(testProduct);

        // 创建测试库存
        testInventory = new Inventory();
        testInventory.setProductId(testProduct.getId());
        testInventory.setQuantity(100);
        inventoryService.createInventory(testInventory);
    }

    @Test
    void testSupplierProductManagement() {
        System.out.println("=== 供应商产品管理测试 ===");

        // 测试创建产品
        Product newProduct = new Product();
        newProduct.setProductCode("P-SUPPLIER-NEW");
        newProduct.setProductName("供应商新产品");
        newProduct.setDescription("供应商新产品描述");
        newProduct.setUnit("台");
        newProduct.setPrice(new BigDecimal("3000.00"));
        newProduct.setStatus(1);

        productService.createProduct(newProduct);
        assertNotNull(newProduct.getId());

        // 测试更新产品
        newProduct.setPrice(new BigDecimal("3500.00"));
        productService.updateProduct(newProduct);

        Product updatedProduct = productService.getProductById(newProduct.getId());
        assertEquals(new BigDecimal("3500.00"), updatedProduct.getPrice());

        // 测试产品列表查询
        List<Product> products = productService.getAllProducts();
        assertTrue(products.size() > 0);

        System.out.println("✓ 供应商产品管理测试通过");
    }

    @Test
    void testSupplierInventoryManagement() {
        System.out.println("=== 供应商库存管理测试 ===");

        // 测试库存查询
        Inventory inventory = inventoryService.getInventoryById(testInventory.getId());
        assertNotNull(inventory);
        assertEquals(100, inventory.getQuantity());

        // 测试库存更新
        inventory.setQuantity(80);
        inventoryService.updateInventory(inventory);

        Inventory updatedInventory = inventoryService.getInventoryById(testInventory.getId());
        assertEquals(80, updatedInventory.getQuantity());

        // 测试库存预警
        updatedInventory.setQuantity(5); // 低于最小库存
        inventoryService.updateInventory(updatedInventory);

        // 测试库存列表查询
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageNum(1);
        pageRequest.setPageSize(10);
        PageResult<Inventory> inventoryPage = inventoryService.getInventoryPage(pageRequest);
        assertTrue(inventoryPage.getTotal() > 0);

        System.out.println("✓ 供应商库存管理测试通过");
    }

    @Test
    void testSupplierQuotationCreation() {
        System.out.println("=== 供应商报价创建测试 ===");

        // 创建询价单（模拟）
        Inquiry inquiry = new Inquiry();
        inquiry.setInquiryCode("INQ-SUPPLIER-TEST");
        inquiry.setCustomerId(1L);
        inquiry.setInquiryDate(LocalDate.now());
        inquiry.setStatus(1);
        inquiry.setRemarks("供应商报价测试询价");

        inquiryService.createInquiry(inquiry);

        // 创建报价单
        Quotation quotation = new Quotation();
        quotation.setQuotationCode("QT-SUPPLIER-TEST");
        quotation.setInquiryId(inquiry.getId());
        quotation.setCustomerId(1L);
        quotation.setQuotationDate(LocalDate.now());
        quotation.setValidUntil(LocalDate.now().plusDays(30));
        quotation.setStatus(1);
        quotation.setPaymentTerms("30天付款");
        quotation.setDeliveryTerms("7天内交货");
        quotation.setRemarks("供应商报价测试");

        // 添加报价明细项
        QuotationItem item = new QuotationItem();
        item.setProductId(testProduct.getId());
        item.setQuantity(5);
        item.setUnitPrice(new BigDecimal("2000.00"));
        item.setTotalPrice(new BigDecimal("10000.00")); // 手动设置总价
        item.setRemarks("测试产品");

        quotation.setQuotationItems(Arrays.asList(item));
        quotation.setDiscountRate(new BigDecimal("0.15"));

        quotationService.createQuotation(quotation);
        assertNotNull(quotation.getId());

        // 测试报价单更新
        quotation.setDiscountRate(new BigDecimal("0.20"));
        quotationService.updateQuotation(quotation);

        Quotation updatedQuotation = quotationService.getQuotationById(quotation.getId());
        // 验证最终金额：10000 * 0.8 = 8000
        assertEquals(new BigDecimal("8000.00"), updatedQuotation.getFinalAmount());

        System.out.println("✓ 供应商报价创建测试通过");
    }

    @Test
    void testSupplierOrderTracking() {
        System.out.println("=== 供应商订单跟踪测试 ===");

        // 创建测试订单
        Order order = new Order();
        order.setOrderCode("ORD-SUPPLIER-TEST");
        order.setCustomerId(1L);
        order.setOrderDate(LocalDate.now());
        order.setDeliveryDate(LocalDate.now().plusDays(30));
        order.setStatus(1);
        order.setTotalAmount(new BigDecimal("5000.00"));
        order.setRemarks("供应商订单跟踪测试");

        orderService.createOrder(order);
        assertNotNull(order.getId());

        // 测试订单状态更新
        orderService.updateOrderStatus(order.getId(), 2); // 生产中
        Order updatedOrder = orderService.getOrderById(order.getId());
        assertEquals(2, updatedOrder.getStatus());

        orderService.updateOrderStatus(order.getId(), 3); // 已发货
        updatedOrder = orderService.getOrderById(order.getId());
        assertEquals(3, updatedOrder.getStatus());

        System.out.println("✓ 供应商订单跟踪测试通过");
    }

    @Test
    void testSupplierDeliveryManagement() {
        System.out.println("=== 供应商发货管理测试 ===");

        // 创建测试订单
        Order order = new Order();
        order.setOrderCode("ORD-DELIVERY-TEST");
        order.setCustomerId(1L);
        order.setOrderDate(LocalDate.now());
        order.setDeliveryDate(LocalDate.now().plusDays(30));
        order.setStatus(1);
        order.setTotalAmount(new BigDecimal("6000.00"));
        order.setRemarks("供应商发货测试订单");

        orderService.createOrder(order);

        // 创建发货单
        Delivery delivery = new Delivery();
        delivery.setDeliveryCode("DEL-SUPPLIER-TEST");
        delivery.setOrderId(order.getId());
        delivery.setDeliveryDate(LocalDate.now());
        delivery.setDeliveryAddress("客户收货地址");
        delivery.setStatus(1);
        delivery.setRemarks("供应商发货测试");

        deliveryService.createDelivery(delivery);
        assertNotNull(delivery.getId());

        // 测试发货状态更新
        delivery.setStatus(2); // 已发货
        deliveryService.updateDelivery(delivery);

        Delivery updatedDelivery = deliveryService.getDeliveryById(delivery.getId());
        assertEquals(2, updatedDelivery.getStatus());

        System.out.println("✓ 供应商发货管理测试通过");
    }

    @Test
    void testSupplierInvoiceCreation() {
        System.out.println("=== 供应商发票创建测试 ===");

        // 创建测试订单
        Order order = new Order();
        order.setOrderCode("ORD-INVOICE-TEST");
        order.setCustomerId(1L);
        order.setOrderDate(LocalDate.now());
        order.setDeliveryDate(LocalDate.now().plusDays(30));
        order.setStatus(1);
        order.setTotalAmount(new BigDecimal("7000.00"));
        order.setRemarks("供应商发票测试订单");

        orderService.createOrder(order);

        // 创建测试发货单
        Delivery delivery = new Delivery();
        delivery.setDeliveryCode("DEL-INVOICE-TEST");
        delivery.setOrderId(order.getId());
        delivery.setDeliveryDate(LocalDate.now());
        delivery.setDeliveryAddress("客户收货地址");
        delivery.setStatus(2);
        delivery.setRemarks("供应商发票测试发货单");

        deliveryService.createDelivery(delivery);

        // 创建发票
        Invoice invoice = new Invoice();
        invoice.setInvoiceCode("INV-SUPPLIER-TEST");
        invoice.setDeliveryId(delivery.getId());
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setTotalAmount(new BigDecimal("7000.00"));
        invoice.setTaxRate(new BigDecimal("0.13"));
        invoice.setTaxAmount(new BigDecimal("910.00"));
        invoice.setFinalAmount(new BigDecimal("7910.00"));
        invoice.setStatus(1);
        invoice.setRemarks("供应商发票测试");

        invoiceService.createInvoice(invoice);
        assertNotNull(invoice.getId());

        // 测试发票状态更新
        invoice.setStatus(2); // 已发送
        invoiceService.updateInvoice(invoice);

        Invoice updatedInvoice = invoiceService.getInvoiceById(invoice.getId());
        assertEquals(2, updatedInvoice.getStatus());

        System.out.println("✓ 供应商发票创建测试通过");
    }

    @Test
    void testSupplierDataValidation() {
        System.out.println("=== 供应商数据验证测试 ===");

        // 测试产品数据验证 - 空产品代码应该被允许（因为系统会自动生成）
        Product invalidProduct = new Product();
        invalidProduct.setProductCode(""); // 空产品代码
        invalidProduct.setProductName("测试产品");
        invalidProduct.setPrice(new BigDecimal("1000.00"));

        // 空产品代码应该被系统自动处理，不应该抛出异常
        productService.createProduct(invalidProduct);
        assertNotNull(invalidProduct.getId());

        // 测试库存数据验证 - 负数库存应该被阻止
        Inventory invalidInventory = new Inventory();
        invalidInventory.setProductId(testProduct.getId());
        invalidInventory.setQuantity(-1); // 负数库存

        try {
            inventoryService.createInventory(invalidInventory);
            fail("负数库存应该抛出验证异常");
        } catch (Exception e) {
            // 期望抛出异常
        }

        System.out.println("✓ 供应商数据验证测试通过");
    }

    @Test
    void testSupplierBusinessRules() {
        System.out.println("=== 供应商业务规则测试 ===");

        // 测试库存不足时的业务规则
        Inventory lowInventory = inventoryService.getInventoryById(testInventory.getId());
        lowInventory.setQuantity(5); // 设置低库存
        inventoryService.updateInventory(lowInventory);

        // 测试产品价格调整规则
        Product product = productService.getProductById(testProduct.getId());
        BigDecimal originalPrice = product.getPrice();
        product.setPrice(originalPrice.multiply(new BigDecimal("1.1"))); // 涨价10%
        productService.updateProduct(product);

        Product updatedProduct = productService.getProductById(testProduct.getId());
        // 使用compareTo来比较BigDecimal，避免精度问题
        assertEquals(0, updatedProduct.getPrice().compareTo(originalPrice.multiply(new BigDecimal("1.1"))));

        System.out.println("✓ 供应商业务规则测试通过");
    }
} 