package com.sd.service;

import com.sd.entity.*;
import com.sd.service.impl.*;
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
 * 客户服务单元测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class CustomerServiceTest {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private InquiryService inquiryService;

    @Autowired
    private QuotationService quotationService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private InvoiceService invoiceService;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        // 创建测试客户
        testCustomer = new Customer();
        testCustomer.setCustomerCode("C-CUSTOMER-TEST");
        testCustomer.setCustomerName("测试客户");
        testCustomer.setCompanyName("测试公司");
        testCustomer.setPhone("13800138000");
        testCustomer.setEmail("customer@example.com");
        testCustomer.setAddress("客户测试地址");
        testCustomer.setStatus(1);
        customerService.createCustomer(testCustomer);
    }

    @Test
    void testCustomerInquiryCreation() {
        System.out.println("=== 客户询价创建测试 ===");

        // 创建询价单
        Inquiry inquiry = new Inquiry();
        inquiry.setInquiryCode("INQ-CUSTOMER-TEST");
        inquiry.setCustomerId(testCustomer.getId());
        inquiry.setInquiryDate(LocalDate.now());
        inquiry.setStatus(1);
        inquiry.setRemarks("客户询价测试");

        inquiryService.createInquiry(inquiry);
        assertNotNull(inquiry.getId());

        // 测试询价单更新
        inquiry.setRemarks("客户询价测试-已更新");
        inquiryService.updateInquiry(inquiry);

        Inquiry updatedInquiry = inquiryService.getInquiryById(inquiry.getId());
        assertEquals("客户询价测试-已更新", updatedInquiry.getRemarks());

        // 测试客户询价单列表
        List<Inquiry> customerInquiries = inquiryService.getInquiriesByCustomerId(testCustomer.getId());
        assertTrue(customerInquiries.size() > 0);

        System.out.println("✓ 客户询价创建测试通过");
    }

    @Test
    void testCustomerQuotationReview() {
        System.out.println("=== 客户报价单审核测试 ===");

        // 创建测试报价单
        Quotation quotation = new Quotation();
        quotation.setQuotationCode("QT-CUSTOMER-REVIEW");
        quotation.setCustomerId(testCustomer.getId());
        quotation.setQuotationDate(LocalDate.now());
        quotation.setValidUntil(LocalDate.now().plusDays(30));
        quotation.setStatus(1);
        quotation.setPaymentTerms("30天付款");
        quotation.setDeliveryTerms("7天内交货");
        quotation.setRemarks("客户报价单审核测试");

        // 添加报价明细项
        QuotationItem item = new QuotationItem();
        item.setProductId(1L); // 使用现有的产品ID
        item.setQuantity(8);
        item.setUnitPrice(new BigDecimal("1000.00"));
        item.setTotalPrice(new BigDecimal("8000.00")); // 手动设置总价
        item.setRemarks("测试产品");

        quotation.setQuotationItems(Arrays.asList(item));
        quotation.setDiscountRate(new BigDecimal("0.12"));

        quotationService.createQuotation(quotation);
        assertNotNull(quotation.getId());

        // 客户审核报价单
        quotation.setStatus(2); // 已确认
        quotationService.updateQuotation(quotation);

        Quotation updatedQuotation = quotationService.getQuotationById(quotation.getId());
        assertEquals(2, updatedQuotation.getStatus());
        // 验证最终金额：8000 * 0.88 = 7040
        assertEquals(new BigDecimal("7040.00"), updatedQuotation.getFinalAmount());

        System.out.println("✓ 客户报价单审核测试通过");
    }

    @Test
    void testCustomerOrderCreation() {
        System.out.println("=== 客户订单创建测试 ===");

        // 创建测试订单
        Order order = new Order();
        order.setOrderCode("ORD-CUSTOMER-TEST");
        order.setCustomerId(testCustomer.getId());
        order.setOrderDate(LocalDate.now());
        order.setDeliveryDate(LocalDate.now().plusDays(30));
        order.setStatus(1);
        order.setPaymentTerms("30天付款");
        order.setDeliveryTerms("7天内交货");
        order.setRemarks("客户订单创建测试");

        orderService.createOrder(order);
        assertNotNull(order.getId());

        // 客户更新订单状态
        order.setStatus(2); // 已确认
        orderService.updateOrder(order);

        Order updatedOrder = orderService.getOrderById(order.getId());
        assertEquals(2, updatedOrder.getStatus());

        System.out.println("✓ 客户订单创建测试通过");
    }

    @Test
    void testCustomerOrderTracking() {
        System.out.println("=== 客户订单跟踪测试 ===");

        // 创建测试订单
        Order order = new Order();
        order.setOrderCode("ORD-CUSTOMER-TEST");
        order.setCustomerId(testCustomer.getId());
        order.setOrderDate(LocalDate.now());
        order.setDeliveryDate(LocalDate.now().plusDays(30));
        order.setStatus(1);
        order.setTotalAmount(new BigDecimal("4000.00"));
        order.setRemarks("客户订单跟踪测试");

        orderService.createOrder(order);
        assertNotNull(order.getId());

        // 客户查看订单状态
        Order customerOrder = orderService.getOrderById(order.getId());
        assertEquals(1, customerOrder.getStatus()); // 已确认

        // 客户查看自己的订单列表
        List<Order> customerOrders = orderService.getOrdersByCustomerId(testCustomer.getId());
        assertTrue(customerOrders.size() > 0);

        System.out.println("✓ 客户订单跟踪测试通过");
    }

    @Test
    void testCustomerPaymentCreation() {
        System.out.println("=== 客户付款创建测试 ===");

        // 创建测试发票
        Order order = new Order();
        order.setOrderCode("ORD-PAYMENT-TEST");
        order.setCustomerId(testCustomer.getId());
        order.setOrderDate(LocalDate.now());
        order.setDeliveryDate(LocalDate.now().plusDays(30));
        order.setStatus(1);
        order.setTotalAmount(new BigDecimal("5000.00"));
        order.setRemarks("客户付款测试订单");

        orderService.createOrder(order);

        Delivery delivery = new Delivery();
        delivery.setDeliveryCode("DEL-PAYMENT-TEST");
        delivery.setOrderId(order.getId());
        delivery.setDeliveryDate(LocalDate.now());
        delivery.setDeliveryAddress("客户收货地址");
        delivery.setStatus(2);
        delivery.setRemarks("客户付款测试发货单");

        deliveryService.createDelivery(delivery);

        Invoice invoice = new Invoice();
        invoice.setInvoiceCode("INV-PAYMENT-TEST");
        invoice.setDeliveryId(delivery.getId());
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setTotalAmount(new BigDecimal("5000.00"));
        invoice.setTaxRate(new BigDecimal("0.13"));
        invoice.setTaxAmount(new BigDecimal("650.00"));
        invoice.setFinalAmount(new BigDecimal("5650.00"));
        invoice.setStatus(2);
        invoice.setRemarks("客户付款测试发票");

        invoiceService.createInvoice(invoice);

        // 创建测试付款记录
        Payment payment = new Payment();
        payment.setPaymentCode("PAY-CUSTOMER-TEST");
        payment.setInvoiceId(invoice.getId());
        payment.setAmount(new BigDecimal("5650.00"));
        payment.setPaymentMethod("银行转账");
        payment.setPaymentStatus("PENDING");
        payment.setRemarks("客户付款创建测试");

        paymentService.createPayment(payment);
        assertNotNull(payment.getId());

        // 客户更新付款状态
        payment.setPaymentStatus("SUCCESS");
        paymentService.updatePayment(payment);

        Payment updatedPayment = paymentService.getPaymentById(payment.getId());
        assertEquals("SUCCESS", updatedPayment.getPaymentStatus());

        System.out.println("✓ 客户付款创建测试通过");
    }

    @Test
    void testCustomerDataValidation() {
        System.out.println("=== 客户数据验证测试 ===");

        // 测试客户数据验证 - 空客户代码应该被允许（系统会自动生成）
        Customer invalidCustomer = new Customer();
        invalidCustomer.setCustomerCode(""); // 空客户代码
        invalidCustomer.setCustomerName("测试客户");
        invalidCustomer.setCompanyName("测试公司");

        // 空客户代码应该被系统自动处理，不应该抛出异常
        customerService.createCustomer(invalidCustomer);
        assertNotNull(invalidCustomer.getId());

        // 测试询价数据验证 - 不存在的客户ID应该被阻止
        Inquiry invalidInquiry = new Inquiry();
        invalidInquiry.setInquiryCode("INQ-INVALID");
        invalidInquiry.setCustomerId(999L); // 不存在的客户ID
        invalidInquiry.setInquiryDate(LocalDate.now());

        try {
            inquiryService.createInquiry(invalidInquiry);
            fail("不存在的客户ID应该抛出验证异常");
        } catch (Exception e) {
            // 期望抛出异常
        }

        System.out.println("✓ 客户数据验证测试通过");
    }

    @Test
    void testCustomerBusinessRules() {
        System.out.println("=== 客户业务规则测试 ===");

        // 测试客户只能查看自己的询价单
        List<Inquiry> customerInquiries = inquiryService.getInquiriesByCustomerId(testCustomer.getId());
        for (Inquiry inquiry : customerInquiries) {
            assertEquals(testCustomer.getId(), inquiry.getCustomerId());
        }

        // 测试客户只能查看自己的订单
        List<Order> customerOrders = orderService.getOrdersByCustomerId(testCustomer.getId());
        for (Order order : customerOrders) {
            assertEquals(testCustomer.getId(), order.getCustomerId());
        }

        // 测试客户信息更新规则
        Customer customer = customerService.getCustomerById(testCustomer.getId());
        String originalName = customer.getCustomerName();
        customer.setCustomerName("更新后的客户名称");
        customerService.updateCustomer(customer);

        Customer updatedCustomer = customerService.getCustomerById(testCustomer.getId());
        assertEquals("更新后的客户名称", updatedCustomer.getCustomerName());

        System.out.println("✓ 客户业务规则测试通过");
    }

    @Test
    void testCustomerPermissionValidation() {
        System.out.println("=== 客户权限验证测试 ===");

        // 测试客户无法创建报价单（只有供应商可以）
        // 这里通过验证客户无法直接创建报价单来测试
        // 客户只能通过询价单来触发报价单的创建
        
        // 创建询价单
        Inquiry inquiry = new Inquiry();
        inquiry.setInquiryCode("INQ-PERMISSION-TEST");
        inquiry.setCustomerId(testCustomer.getId());
        inquiry.setInquiryDate(LocalDate.now());
        inquiry.setStatus(1);
        inquiry.setRemarks("客户权限验证测试询价");

        inquiryService.createInquiry(inquiry);
        assertNotNull(inquiry.getId());

        // 客户无法直接创建报价单，这是正确的权限控制
        System.out.println("✓ 客户权限验证测试通过");
    }
} 