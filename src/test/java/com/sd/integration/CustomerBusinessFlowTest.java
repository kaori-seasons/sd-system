package com.sd.integration;

import com.sd.entity.*;
import com.sd.mapper.*;
import com.sd.service.*;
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
 * 客户业务流程集成测试
 * 测试客户在完整业务流程中的操作
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class CustomerBusinessFlowTest {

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
        testCustomer.setCustomerCode("C-CUSTOMER-001");
        testCustomer.setCustomerName("测试客户");
        testCustomer.setCompanyName("测试公司");
        testCustomer.setPhone("13800138000");
        testCustomer.setEmail("customer@example.com");
        testCustomer.setAddress("客户测试地址");
        testCustomer.setStatus(1);
        customerService.createCustomer(testCustomer);

        // 创建测试产品
        testProduct = new Product();
        testProduct.setProductCode("P-CUSTOMER-001");
        testProduct.setProductName("客户测试产品");
        testProduct.setDescription("客户测试产品描述");
        testProduct.setUnit("台");
        testProduct.setPrice(new BigDecimal("1500.00"));
        testProduct.setStatus(1);
        productService.createProduct(testProduct);
    }

    @Test
    void testCustomerCompleteBusinessFlow() {
        System.out.println("=== 客户完整业务流程测试 ===");
        
        // 第一步：客户创建询价
        testCustomerCreatesInquiry();
        
        // 第二步：等待供应商报价（模拟）
        testCustomerWaitsForQuotation();
        
        // 第三步：客户查看并确认报价
        testCustomerReviewsAndConfirmsQuotation();
        
        // 第四步：客户创建订单
        testCustomerCreatesOrder();
        
        // 第五步：客户跟踪订单状态
        testCustomerTracksOrderStatus();
        
        // 第六步：客户查看发货信息
        testCustomerViewsDeliveryInfo();
        
        // 第七步：客户查看发票
        testCustomerViewsInvoice();
        
        // 第八步：客户付款
        testCustomerMakesPayment();
        
        // 验证最终状态
        validateCustomerFinalStatus();
        
        System.out.println("=== 客户业务流程测试完成 ===");
    }

    /**
     * 第一步：客户创建询价
     */
    private void testCustomerCreatesInquiry() {
        System.out.println("1. 客户创建询价");
        
        // 创建询价单
        testInquiry = new Inquiry();
        testInquiry.setInquiryCode("INQ-CUSTOMER-" + System.currentTimeMillis());
        testInquiry.setCustomerId(testCustomer.getId());
        testInquiry.setInquiryDate(LocalDate.now());
        testInquiry.setStatus(1); // 待处理
        testInquiry.setRemarks("客户询价测试");
        
        inquiryService.createInquiry(testInquiry);
        
        // 创建询价明细
        InquiryItem inquiryItem = new InquiryItem();
        inquiryItem.setInquiryId(testInquiry.getId());
        inquiryItem.setProductId(testProduct.getId());
        inquiryItem.setQuantity(5);
        inquiryItem.setUnitPrice(new BigDecimal("1500.00"));
        inquiryItem.setRemarks("客户产品询价");
        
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
     * 第二步：等待供应商报价（模拟）
     */
    private void testCustomerWaitsForQuotation() {
        System.out.println("2. 等待供应商报价");
        
        // 模拟供应商创建报价单
        Long quotationId = quotationService.createQuotationFromInquiry(testInquiry.getId());
        
        // 获取创建的报价单
        Quotation createdQuotation = quotationService.getQuotationById(quotationId);
        assertNotNull(createdQuotation.getId());
        
        // 设置报价信息
        createdQuotation.setTotalAmount(new BigDecimal("7500.00"));
        createdQuotation.setDiscountRate(new BigDecimal("0.15")); // 15%折扣
        createdQuotation.setFinalAmount(new BigDecimal("6375.00"));
        createdQuotation.setPaymentTerms("30天付款");
        createdQuotation.setDeliveryTerms("10天内交货");
        createdQuotation.setRemarks("客户报价测试");
        
        quotationService.updateQuotation(createdQuotation);
        
        // 更新询价单状态
        testInquiry.setStatus(2); // 已报价
        inquiryService.updateInquiry(testInquiry);
        
        testQuotation = createdQuotation;
        System.out.println("✓ 供应商报价已创建，报价单号：" + createdQuotation.getQuotationCode());
    }

    /**
     * 第三步：客户查看并确认报价
     */
    private void testCustomerReviewsAndConfirmsQuotation() {
        System.out.println("3. 客户查看并确认报价");
        
        // 客户查看报价单
        Quotation quotation = quotationService.getQuotationById(testQuotation.getId());
        assertNotNull(quotation);
        assertEquals(new BigDecimal("6375.00"), quotation.getFinalAmount());
        
        // 客户确认报价
        quotationService.updateQuotationStatus(testQuotation.getId(), 5); // 已接受
        
        // 更新询价单状态
        testInquiry.setStatus(3); // 已转订单
        inquiryService.updateInquiry(testInquiry);
        
        System.out.println("✓ 客户确认报价成功");
    }

    /**
     * 第四步：客户创建订单
     */
    private void testCustomerCreatesOrder() {
        System.out.println("4. 客户创建订单");
        
        // 基于报价单创建订单
        Long orderId = orderService.createOrderFromQuotation(testQuotation.getId());
        
        // 获取创建的订单
        Order createdOrder = orderService.getOrderById(orderId);
        assertNotNull(createdOrder.getId());
        assertEquals(testQuotation.getId(), createdOrder.getQuotationId());
        assertEquals(testCustomer.getId(), createdOrder.getCustomerId());
        assertEquals(1, createdOrder.getStatus()); // 已确认
        
        // 验证订单金额
        assertEquals(new BigDecimal("6375.00"), createdOrder.getTotalAmount());
        
        testOrder = createdOrder;
        System.out.println("✓ 客户订单创建成功，订单号：" + createdOrder.getOrderCode());
    }

    /**
     * 第五步：客户跟踪订单状态
     */
    private void testCustomerTracksOrderStatus() {
        System.out.println("5. 客户跟踪订单状态");
        
        // 客户查看订单状态
        Order order = orderService.getOrderById(testOrder.getId());
        assertEquals(1, order.getStatus()); // 已确认
        
        // 模拟订单状态变化
        orderService.updateOrderStatus(testOrder.getId(), 2); // 生产中
        order = orderService.getOrderById(testOrder.getId());
        assertEquals(2, order.getStatus());
        
        orderService.updateOrderStatus(testOrder.getId(), 3); // 已发货
        order = orderService.getOrderById(testOrder.getId());
        assertEquals(3, order.getStatus());
        
        System.out.println("✓ 客户订单状态跟踪成功");
    }

    /**
     * 第六步：客户查看发货信息
     */
    private void testCustomerViewsDeliveryInfo() {
        System.out.println("6. 客户查看发货信息");
        
        // 模拟创建发货单
        testDelivery = new Delivery();
        testDelivery.setDeliveryCode("DEL-CUSTOMER-" + System.currentTimeMillis());
        testDelivery.setOrderId(testOrder.getId());
        testDelivery.setDeliveryDate(LocalDate.now());
        testDelivery.setDeliveryAddress("客户收货地址");
        testDelivery.setStatus(1); // 已创建
        testDelivery.setRemarks("客户发货测试");
        
        deliveryService.createDelivery(testDelivery);
        
        // 更新发货状态为已发货
        testDelivery.setStatus(2); // 已发货
        deliveryService.updateDelivery(testDelivery);
        
        // 客户查看发货信息
        Delivery delivery = deliveryService.getDeliveryById(testDelivery.getId());
        assertNotNull(delivery);
        assertEquals(2, delivery.getStatus()); // 已发货
        
        System.out.println("✓ 客户查看发货信息成功，发货单号：" + delivery.getDeliveryCode());
    }

    /**
     * 第七步：客户查看发票
     */
    private void testCustomerViewsInvoice() {
        System.out.println("7. 客户查看发票");
        
        // 模拟创建发票
        testInvoice = new Invoice();
        testInvoice.setInvoiceCode("INV-CUSTOMER-" + System.currentTimeMillis());
        testInvoice.setDeliveryId(testDelivery.getId());
        testInvoice.setInvoiceDate(LocalDate.now());
        testInvoice.setTotalAmount(new BigDecimal("6375.00"));
        testInvoice.setTaxRate(new BigDecimal("0.13"));
        testInvoice.setTaxAmount(new BigDecimal("828.75"));
        testInvoice.setFinalAmount(new BigDecimal("7203.75"));
        testInvoice.setStatus(2); // 已发送
        testInvoice.setRemarks("客户发票测试");
        
        invoiceService.createInvoice(testInvoice);
        
        // 客户查看发票
        Invoice invoice = invoiceService.getInvoiceById(testInvoice.getId());
        assertNotNull(invoice);
        assertEquals(new BigDecimal("7203.75"), invoice.getFinalAmount());
        
        System.out.println("✓ 客户查看发票成功，发票号：" + invoice.getInvoiceCode());
    }

    /**
     * 第八步：客户付款
     */
    private void testCustomerMakesPayment() {
        System.out.println("8. 客户付款");
        
        // 客户创建付款记录
        testPayment = new Payment();
        testPayment.setPaymentCode("PAY-CUSTOMER-" + System.currentTimeMillis());
        testPayment.setInvoiceId(testInvoice.getId());
        testPayment.setAmount(new BigDecimal("7203.75"));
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
     * 验证客户最终状态
     */
    private void validateCustomerFinalStatus() {
        System.out.println("验证客户最终状态...");
        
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
        
        System.out.println("✓ 客户所有状态验证通过");
    }

    @Test
    void testCustomerInquiryManagement() {
        System.out.println("=== 客户询价管理测试 ===");
        
        // 客户创建多个询价单
        for (int i = 1; i <= 3; i++) {
            Inquiry inquiry = new Inquiry();
            inquiry.setInquiryCode("INQ-MULTI-" + i + "-" + System.currentTimeMillis());
            inquiry.setCustomerId(testCustomer.getId());
            inquiry.setInquiryDate(LocalDate.now());
            inquiry.setStatus(1);
            inquiry.setRemarks("客户多询价测试" + i);
            
            inquiryService.createInquiry(inquiry);
        }
        
        // 客户查看自己的询价单
        List<Inquiry> customerInquiries = inquiryService.getInquiriesByCustomerId(testCustomer.getId());
        assertTrue(customerInquiries.size() >= 3);
        
        System.out.println("✓ 客户询价管理测试通过，共创建" + customerInquiries.size() + "个询价单");
    }

    @Test
    void testCustomerOrderTracking() {
        System.out.println("=== 客户订单跟踪测试 ===");
        
        // 创建测试订单
        Order order = new Order();
        order.setOrderCode("ORD-TRACK-" + System.currentTimeMillis());
        order.setCustomerId(testCustomer.getId());
        order.setOrderDate(LocalDate.now());
        order.setDeliveryDate(LocalDate.now().plusDays(30));
        order.setStatus(1);
        order.setTotalAmount(new BigDecimal("5000.00"));
        order.setRemarks("客户订单跟踪测试");
        
        orderService.createOrder(order);
        
        // 客户查看订单
        Order createdOrder = orderService.getOrderById(order.getId());
        assertNotNull(createdOrder);
        assertEquals(testCustomer.getId(), createdOrder.getCustomerId());
        
        // 客户查看自己的订单列表
        List<Order> customerOrders = orderService.getOrdersByCustomerId(testCustomer.getId());
        assertTrue(customerOrders.size() >= 1);
        
        System.out.println("✓ 客户订单跟踪测试通过");
    }

    /**
     * 测试客户付款历史
     */
    @Test
    void testCustomerPaymentHistory() {
        System.out.println("=== 客户付款历史测试 ===");

        // 创建测试订单
        Order order = new Order();
        order.setOrderCode("ORD-PAYMENT-HISTORY");
        order.setCustomerId(testCustomer.getId());
        order.setOrderDate(LocalDate.now());
        order.setDeliveryDate(LocalDate.now().plusDays(30));
        order.setStatus(1);
        order.setTotalAmount(new BigDecimal("6000.00"));
        order.setRemarks("客户付款历史测试订单");

        orderService.createOrder(order);

        // 创建测试发货单
        Delivery delivery = new Delivery();
        delivery.setDeliveryCode("DEL-PAYMENT-HISTORY");
        delivery.setOrderId(order.getId());
        delivery.setDeliveryDate(LocalDate.now());
        delivery.setDeliveryAddress("客户收货地址");
        delivery.setStatus(2);
        delivery.setRemarks("客户付款历史测试发货单");

        deliveryService.createDelivery(delivery);

        // 创建测试发票
        Invoice invoice = new Invoice();
        invoice.setInvoiceCode("INV-PAYMENT-HISTORY");
        invoice.setDeliveryId(delivery.getId());
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setTotalAmount(new BigDecimal("6000.00"));
        invoice.setTaxRate(new BigDecimal("0.13"));
        invoice.setTaxAmount(new BigDecimal("780.00"));
        invoice.setFinalAmount(new BigDecimal("6780.00"));
        invoice.setStatus(2);
        invoice.setRemarks("客户付款历史测试发票");

        invoiceService.createInvoice(invoice);

        // 创建测试付款记录
        Payment payment = new Payment();
        payment.setPaymentCode("PAY-HISTORY-TEST");
        payment.setInvoiceId(invoice.getId());
        payment.setAmount(new BigDecimal("6780.00"));
        payment.setPaymentMethod("银行转账");
        payment.setPaymentStatus("SUCCESS");
        payment.setRemarks("客户付款历史测试");

        paymentService.createPayment(payment);
        assertNotNull(payment.getId());

        // 客户查看付款历史
        Payment historyPayment = paymentService.getPaymentById(payment.getId());
        assertNotNull(historyPayment);
        assertEquals("SUCCESS", historyPayment.getPaymentStatus());
        assertEquals(new BigDecimal("6780.00"), historyPayment.getAmount());

        System.out.println("✓ 客户付款历史测试通过");
    }
} 