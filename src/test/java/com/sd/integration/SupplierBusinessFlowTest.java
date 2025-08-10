package com.sd.integration;

import com.sd.entity.*;
import com.sd.mapper.*;
import com.sd.service.*;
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
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 供应商业务流程集成测试
 * 测试供应商在完整业务流程中的操作
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class SupplierBusinessFlowTest {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private ProductService productService;

    @Autowired
    private InquiryService inquiryService;

    @Autowired
    private QuotationService quotationService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private InventoryService inventoryService;

    // 测试数据
    private Customer testCustomer;
    private Product testProduct;
    private Inquiry testInquiry;
    private Quotation testQuotation;
    private Order testOrder;
    private Delivery testDelivery;
    private Invoice testInvoice;
    private Payment testPayment;

    @BeforeEach
    void setUp() {
        // 创建测试客户
        testCustomer = new Customer();
        testCustomer.setCustomerCode("C-TEST-001");
        testCustomer.setCustomerName("测试客户");
        testCustomer.setCompanyName("测试公司");
        testCustomer.setPhone("13800138000");
        testCustomer.setEmail("test@example.com");
        testCustomer.setAddress("测试地址");
        testCustomer.setStatus(1);
        customerService.createCustomer(testCustomer);

        // 创建测试产品
        testProduct = new Product();
        testProduct.setProductCode("P-TEST-001");
        testProduct.setProductName("测试产品");
        testProduct.setDescription("测试产品描述");
        testProduct.setUnit("台");
        testProduct.setPrice(new BigDecimal("1000.00"));
        testProduct.setStatus(1);
        productService.createProduct(testProduct);
    }

    @Test
    void testSupplierCompleteBusinessFlow() {
        System.out.println("=== 供应商完整业务流程测试 ===");
        
        // 第一步：客户创建询价
        testCustomerCreatesInquiry();
        
        // 第二步：供应商创建报价
        testSupplierCreatesQuotation();
        
        // 第三步：客户确认报价
        testCustomerConfirmsQuotation();
        
        // 第四步：生成订单
        testOrderCreation();
        
        // 第五步：供应商发货
        testSupplierDelivery();
        
        // 第六步：供应商开票
        testSupplierCreatesInvoice();
        
        // 第七步：客户付款
        testCustomerPayment();
        
        // 验证最终状态
        validateFinalStatus();
        
        System.out.println("=== 供应商业务流程测试完成 ===");
    }

    /**
     * 第一步：客户创建询价
     */
    private void testCustomerCreatesInquiry() {
        System.out.println("1. 客户创建询价");
        
        // 创建询价单
        testInquiry = new Inquiry();
        testInquiry.setInquiryCode("INQ" + System.currentTimeMillis());
        testInquiry.setCustomerId(testCustomer.getId());
        testInquiry.setInquiryDate(LocalDate.now());
        testInquiry.setStatus(1); // 待处理
        testInquiry.setRemarks("客户询价测试");
        
        inquiryService.createInquiry(testInquiry);
        
        // 创建询价明细
        InquiryItem inquiryItem = new InquiryItem();
        inquiryItem.setInquiryId(testInquiry.getId());
        inquiryItem.setProductId(testProduct.getId());
        inquiryItem.setQuantity(10);
        inquiryItem.setUnitPrice(new BigDecimal("1000.00"));
        inquiryItem.setRemarks("测试产品询价");
        
        // 设置询价明细到询价单
        testInquiry.setInquiryItems(Arrays.asList(inquiryItem));
        inquiryService.updateInquiry(testInquiry);
        
        // 验证询价单创建成功
        Inquiry createdInquiry = inquiryService.getInquiryById(testInquiry.getId());
        assertNotNull(createdInquiry.getId());
        assertEquals(1, createdInquiry.getStatus()); // 待处理
        
        System.out.println("✓ 客户询价创建成功，询价单号：" + createdInquiry.getInquiryCode());
    }

    /**
     * 第二步：供应商创建报价
     */
    private void testSupplierCreatesQuotation() {
        System.out.println("2. 供应商创建报价");
        
        // 基于询价单创建报价单
        Long quotationId = quotationService.createQuotationFromInquiry(testInquiry.getId());
        
        // 获取创建的报价单
        Quotation createdQuotation = quotationService.getQuotationById(quotationId);
        assertNotNull(createdQuotation.getId());
        assertEquals(testInquiry.getId(), createdQuotation.getInquiryId());
        assertEquals(testCustomer.getId(), createdQuotation.getCustomerId());
        
        // 设置报价金额和折扣
        createdQuotation.setTotalAmount(new BigDecimal("10000.00"));
        createdQuotation.setDiscountRate(new BigDecimal("0.10")); // 10%折扣
        createdQuotation.setFinalAmount(new BigDecimal("9000.00"));
        createdQuotation.setPaymentTerms("30天付款");
        createdQuotation.setDeliveryTerms("7天内交货");
        createdQuotation.setRemarks("供应商报价测试");
        
        quotationService.updateQuotation(createdQuotation);
        
        // 更新询价单状态
        testInquiry.setStatus(2); // 已报价
        inquiryService.updateInquiry(testInquiry);
        
        testQuotation = createdQuotation;
        System.out.println("✓ 供应商报价创建成功，报价单号：" + createdQuotation.getQuotationCode());
    }

    /**
     * 第三步：客户确认报价
     */
    private void testCustomerConfirmsQuotation() {
        System.out.println("3. 客户确认报价");
        
        // 模拟客户接受报价
        quotationService.updateQuotationStatus(testQuotation.getId(), 5); // 已接受
        
        // 更新询价单状态
        testInquiry.setStatus(3); // 已转订单
        inquiryService.updateInquiry(testInquiry);
        
        System.out.println("✓ 客户确认报价成功");
    }

    /**
     * 第四步：生成订单
     */
    private void testOrderCreation() {
        System.out.println("4. 生成销售订单");
        
        // 基于报价单创建订单
        Long orderId = orderService.createOrderFromQuotation(testQuotation.getId());
        
        // 获取创建的订单
        Order createdOrder = orderService.getOrderById(orderId);
        assertNotNull(createdOrder.getId());
        assertEquals(testQuotation.getId(), createdOrder.getQuotationId());
        assertEquals(testCustomer.getId(), createdOrder.getCustomerId());
        assertEquals(1, createdOrder.getStatus()); // 已确认
        
        // 验证订单金额
        assertEquals(new BigDecimal("9000.00"), createdOrder.getTotalAmount());
        
        testOrder = createdOrder;
        System.out.println("✓ 销售订单创建成功，订单号：" + createdOrder.getOrderCode());
    }

    /**
     * 第五步：供应商发货
     */
    private void testSupplierDelivery() {
        System.out.println("5. 供应商发货");
        
        // 创建发货单
        testDelivery = new Delivery();
        testDelivery.setDeliveryCode("DEL" + System.currentTimeMillis());
        testDelivery.setOrderId(testOrder.getId());
        testDelivery.setDeliveryDate(LocalDate.now());
        testDelivery.setDeliveryAddress("客户收货地址");
        testDelivery.setStatus(1); // 已创建
        testDelivery.setRemarks("供应商发货测试");
        
        deliveryService.createDelivery(testDelivery);
        
        // 更新发货状态
        testDelivery.setStatus(2); // 已发货
        deliveryService.updateDelivery(testDelivery);
        
        // 更新订单状态
        orderService.updateOrderStatus(testOrder.getId(), 3); // 已发货
        
        System.out.println("✓ 供应商发货成功，发货单号：" + testDelivery.getDeliveryCode());
    }

    /**
     * 第六步：供应商开票
     */
    private void testSupplierCreatesInvoice() {
        System.out.println("6. 供应商开票");
        
        // 创建发票
        testInvoice = new Invoice();
        testInvoice.setInvoiceCode("INV" + System.currentTimeMillis());
        testInvoice.setDeliveryId(testDelivery.getId());
        testInvoice.setInvoiceDate(LocalDate.now());
        testInvoice.setTotalAmount(new BigDecimal("9000.00"));
        testInvoice.setTaxRate(new BigDecimal("0.13"));
        testInvoice.setTaxAmount(new BigDecimal("1170.00"));
        testInvoice.setFinalAmount(new BigDecimal("10170.00"));
        testInvoice.setStatus(1); // 已开票
        testInvoice.setRemarks("供应商开票测试");
        
        invoiceService.createInvoice(testInvoice);
        
        System.out.println("✓ 供应商开票成功，发票号：" + testInvoice.getInvoiceCode());
    }

    /**
     * 第七步：客户付款
     */
    private void testCustomerPayment() {
        System.out.println("7. 客户付款");
        
        // 创建付款记录
        testPayment = new Payment();
        testPayment.setPaymentCode("PAY" + System.currentTimeMillis());
        testPayment.setInvoiceId(testInvoice.getId());
        testPayment.setAmount(new BigDecimal("10170.00"));
        testPayment.setPaymentMethod("银行转账");
        testPayment.setPaymentStatus("SUCCESS");
        testPayment.setRemarks("客户付款测试");
        
        Payment createdPayment = paymentService.createPayment(testPayment);
        assertNotNull(createdPayment.getId());
        
        // 更新发票状态
        testInvoice.setStatus(3); // 已收款
        invoiceService.updateInvoice(testInvoice);
        
        // 更新订单状态为已完成
        orderService.updateOrderStatus(testOrder.getId(), 4); // 已完成
        
        testPayment = createdPayment;
        System.out.println("✓ 客户付款成功，付款单号：" + createdPayment.getPaymentCode());
    }

    /**
     * 验证最终状态
     */
    private void validateFinalStatus() {
        System.out.println("验证最终状态...");
        
        // 验证询价单状态
        Inquiry inquiry = inquiryService.getInquiryById(testInquiry.getId());
        assertEquals(3, inquiry.getStatus()); // 已转订单
        
        // 验证报价单状态
        Quotation quotation = quotationService.getQuotationById(testQuotation.getId());
        assertEquals(5, quotation.getStatus()); // 已接受
        
        // 验证订单状态
        Order order = orderService.getOrderById(testOrder.getId());
        assertEquals(4, order.getStatus()); // 已完成
        
        // 验证发货单状态
        Delivery delivery = deliveryService.getDeliveryById(testDelivery.getId());
        assertEquals(2, delivery.getStatus()); // 已发货
        
        // 验证发票状态
        Invoice invoice = invoiceService.getInvoiceById(testInvoice.getId());
        assertEquals(3, invoice.getStatus()); // 已收款
        
        // 验证付款状态
        Payment payment = paymentService.getPaymentById(testPayment.getId());
        assertEquals("SUCCESS", payment.getPaymentStatus());
        
        System.out.println("✓ 所有状态验证通过");
    }

    @Test
    void testSupplierInventoryManagement() {
        System.out.println("=== 供应商库存管理测试 ===");
        
        // 测试库存列表查询
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageNum(1);
        pageRequest.setPageSize(10);
        PageResult<Inventory> inventoryPage = inventoryService.getInventoryPage(pageRequest);
        assertTrue(inventoryPage.getTotal() > 0);
        
        // 更新库存
        Inventory inventory = inventoryPage.getRecords().get(0);
        int originalQuantity = inventory.getQuantity();
        inventory.setQuantity(originalQuantity - 5);
        inventoryService.updateInventory(inventory);
        
        // 验证库存更新
        Inventory updatedInventory = inventoryService.getInventoryById(inventory.getId());
        assertEquals(originalQuantity - 5, updatedInventory.getQuantity());
        
        System.out.println("✓ 供应商库存管理测试通过");
    }

    @Test
    void testSupplierProductManagement() {
        System.out.println("=== 供应商产品管理测试 ===");
        
        // 创建新产品
        Product newProduct = new Product();
        newProduct.setProductCode("P-SUPPLIER-001");
        newProduct.setProductName("供应商测试产品");
        newProduct.setDescription("供应商产品管理测试");
        newProduct.setUnit("台");
        newProduct.setPrice(new BigDecimal("2000.00"));
        newProduct.setStatus(1);
        
        productService.createProduct(newProduct);
        
        // 验证产品创建
        Product createdProduct = productService.getProductById(newProduct.getId());
        assertNotNull(createdProduct.getId());
        assertEquals("供应商测试产品", createdProduct.getProductName());
        
        // 更新产品信息
        createdProduct.setPrice(new BigDecimal("2200.00"));
        productService.updateProduct(createdProduct);
        
        // 验证产品更新
        Product updatedProduct = productService.getProductById(newProduct.getId());
        assertEquals(new BigDecimal("2200.00"), updatedProduct.getPrice());
        
        System.out.println("✓ 供应商产品管理测试通过");
    }
} 