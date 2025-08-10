package com.sd.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sd.entity.*;
import com.sd.service.*;
import com.sd.mapper.QuotationMapper;
import com.sd.mapper.OrderMapper;
import com.sd.mapper.QuotationItemMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 业务流程集成测试
 * 模拟完整的业务流程：询价 → 报价 → 订单 → 发货 → 发票 → 收款
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class BusinessFlowIntegrationTest {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private ProductService productService;

    @Autowired
    private InquiryService inquiryService;

    @Autowired
    private QuotationService quotationService;
    
    @Autowired
    private QuotationMapper quotationMapper;
    
    @Autowired
    private QuotationItemMapper quotationItemMapper;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private DeliveryService deliveryService;
    
    @Autowired
    private InvoiceService invoiceService;
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private InventoryService inventoryService;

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
        testCustomer.setCustomerCode("CUST001");
        testCustomer.setCustomerName("测试客户");
        testCustomer.setCompanyName("测试公司");
        testCustomer.setPhone("13800138000");
        testCustomer.setEmail("test@example.com");
        testCustomer.setAddress("测试地址");
        testCustomer.setStatus(1);
        customerService.createCustomer(testCustomer);

        // 创建测试产品
        testProduct = new Product();
        testProduct.setProductCode("PROD001");
        testProduct.setProductName("测试产品");
        testProduct.setDescription("规格：100x200mm");
        testProduct.setUnit("个");
        testProduct.setPrice(new BigDecimal("100.00"));
        testProduct.setStatus(1);
        productService.createProduct(testProduct);

        // 创建库存记录
        Inventory inventory = new Inventory();
        inventory.setProductId(testProduct.getId());
        inventory.setQuantity(100);
        inventoryService.createInventory(inventory);
    }

    @Test
    void testCompleteBusinessFlow() {
        System.out.println("=== 开始完整业务流程测试 ===");

        // 第一步：客户询价
        testCustomerInquiry();
        
        // 第二步：供应商报价
        testSupplierQuotation();
        
        // 第三步：客户确认报价
        testCustomerConfirmation();
        
        // 第四步：生成销售订单
        testOrderCreation();
        
        // 第五步：发货
        testDelivery();
        
        // 第六步：开票
        testInvoiceCreation();
        
        // 第七步：收款
        testPayment();

        System.out.println("=== 完整业务流程测试完成 ===");
    }

    /**
     * 第一步：客户询价
     */
    private void testCustomerInquiry() {
        System.out.println("1. 客户询价流程");
        
        // 创建询价单
        Inquiry testInquiry = new Inquiry();
        testInquiry.setInquiryCode("INQ" + System.currentTimeMillis());
        testInquiry.setCustomerId(this.testCustomer.getId());
        testInquiry.setInquiryDate(LocalDate.now());
        testInquiry.setStatus(1); // 待处理
        testInquiry.setRemarks("测试询价单");
        
        inquiryService.createInquiry(testInquiry);
        
        // 获取创建的询价单
        Inquiry createdInquiry = inquiryService.getInquiryByCode(testInquiry.getInquiryCode());
        assertNotNull(createdInquiry.getId());
        assertEquals(testInquiry.getInquiryCode(), createdInquiry.getInquiryCode());
        assertEquals(this.testCustomer.getId(), createdInquiry.getCustomerId());
        assertEquals(1, createdInquiry.getStatus());
        
        // 将创建的询价单赋值给实例变量
        this.testInquiry = createdInquiry;
        
        System.out.println("✓ 询价单创建成功: " + createdInquiry.getInquiryCode());
    }

    /**
     * 第二步：供应商报价
     */
    private void testSupplierQuotation() {
        System.out.println("2. 供应商报价流程");
        
        // 创建报价单
        Quotation testQuotation = new Quotation();
        testQuotation.setQuotationCode("QTA" + System.currentTimeMillis());
        testQuotation.setInquiryId(this.testInquiry.getId());
        testQuotation.setCustomerId(this.testCustomer.getId());
        testQuotation.setQuotationDate(LocalDate.now());
        testQuotation.setValidUntil(LocalDate.now().plusDays(7));
        testQuotation.setStatus(1); // 草稿
        testQuotation.setTotalAmount(new BigDecimal("1000.00"));
        testQuotation.setDiscountRate(new BigDecimal("0.05")); // 5%折扣，这样最终金额是950.00
        testQuotation.setPaymentTerms("30天付款");
        testQuotation.setDeliveryTerms("7天内交货");
        testQuotation.setRemarks("测试报价单");
        
        // 创建报价明细
        QuotationItem quotationItem = new QuotationItem();
        quotationItem.setProductId(this.testProduct.getId());
        quotationItem.setQuantity(10);
        quotationItem.setUnitPrice(new BigDecimal("100.00"));
        quotationItem.setTotalPrice(new BigDecimal("1000.00"));
        quotationItem.setRemarks("测试产品报价");
        
        // 设置报价明细到报价单
        testQuotation.setQuotationItems(Arrays.asList(quotationItem));
        
        quotationService.createQuotation(testQuotation);
        
        // 获取创建的报价单
        Quotation createdQuotation = quotationService.getQuotationByCode(testQuotation.getQuotationCode());
        assertNotNull(createdQuotation.getId());
        assertEquals(testQuotation.getQuotationCode(), createdQuotation.getQuotationCode());
        assertEquals(this.testInquiry.getId(), createdQuotation.getInquiryId());
        assertEquals(this.testCustomer.getId(), createdQuotation.getCustomerId());
        
        // 验证金额计算
        assertEquals(new BigDecimal("1000.00"), createdQuotation.getTotalAmount());
        assertEquals(new BigDecimal("0.05"), createdQuotation.getDiscountRate());
        assertEquals(new BigDecimal("950.00"), createdQuotation.getFinalAmount());
        
        // 将创建的报价单赋值给实例变量
        this.testQuotation = createdQuotation;
        
        System.out.println("✓ 报价单创建成功: " + createdQuotation.getQuotationCode());
    }

    /**
     * 第三步：客户确认报价
     */
    private void testCustomerConfirmation() {
        System.out.println("3. 客户确认报价流程");
        
        // 模拟客户接受报价 - 只更新状态，不重新计算金额
        quotationService.updateQuotationStatus(testQuotation.getId(), 5); // 已接受
        
        // 更新询价单状态
        testInquiry.setStatus(2); // 已转订单
        inquiryService.updateInquiry(testInquiry);
        
        System.out.println("✓ 客户确认报价成功");
    }

    /**
     * 第四步：生成销售订单
     */
    private void testOrderCreation() {
        System.out.println("4. 生成销售订单流程");
        
        // 使用createOrderFromQuotation方法，这会自动创建订单明细
        Long orderId = orderService.createOrderFromQuotation(testQuotation.getId());
        
        // 获取创建的订单
        Order createdOrder = orderService.getOrderById(orderId);
        assertNotNull(createdOrder.getId());
        assertEquals(testQuotation.getId(), createdOrder.getQuotationId());
        assertEquals(testCustomer.getId(), createdOrder.getCustomerId());
        assertEquals(1, createdOrder.getStatus()); // 已确认
        
        // 验证订单金额
        assertEquals(new BigDecimal("950.00"), createdOrder.getTotalAmount());
        
        System.out.println("✓ 销售订单创建成功，订单号：" + createdOrder.getOrderCode());
        testOrder = createdOrder;
    }

    /**
     * 第五步：发货
     */
    private void testDelivery() {
        System.out.println("5. 发货流程");
        
        // 创建发货单
        testDelivery = new Delivery();
        testDelivery.setOrderId(testOrder.getId());
        testDelivery.setCustomerId(testCustomer.getId());
        testDelivery.setDeliveryDate(LocalDate.now());
        testDelivery.setStatus(1); // 待发货
        testDelivery.setDeliveryAddress("客户收货地址");
        testDelivery.setRemarks("发货测试");
        
        deliveryService.createDelivery(testDelivery);
        
        // 获取创建的发货单
        Delivery createdDelivery = deliveryService.getDeliveryByCode(testDelivery.getDeliveryCode());
        assertNotNull(createdDelivery.getId());
        
        // 更新发货状态
        createdDelivery.setStatus(2); // 已发货
        deliveryService.updateDelivery(createdDelivery);
        
        // 更新订单状态
        orderService.updateOrderStatus(testOrder.getId(), 3); // 已发货
        
        System.out.println("✓ 发货单创建成功，发货单号：" + createdDelivery.getDeliveryCode());
        testDelivery = createdDelivery;
    }

    /**
     * 第六步：开票
     */
    private void testInvoiceCreation() {
        System.out.println("6. 开票流程");
        
        // 创建发票
        testInvoice = new Invoice();
        testInvoice.setDeliveryId(testDelivery.getId());
        testInvoice.setInvoiceDate(LocalDate.now());
        testInvoice.setInvoiceCode("INV" + System.currentTimeMillis());
        testInvoice.setStatus(1); // 待开票
        testInvoice.setTotalAmount(new BigDecimal("950.00"));
        testInvoice.setTaxRate(new BigDecimal("0.13"));
        testInvoice.setTaxAmount(new BigDecimal("123.50"));
        testInvoice.setRemarks("发票测试");
        
        invoiceService.createInvoice(testInvoice);
        
        // 获取创建的发票
        Invoice createdInvoice = invoiceService.getInvoiceById(testInvoice.getId());
        assertNotNull(createdInvoice.getId());
        
        // 更新发票状态
        createdInvoice.setStatus(2); // 已开票
        invoiceService.updateInvoice(createdInvoice);
        
        System.out.println("✓ 发票创建成功，发票号：" + createdInvoice.getInvoiceCode());
        testInvoice = createdInvoice;
    }

    /**
     * 第七步：收款
     */
    private void testPayment() {
        System.out.println("7. 收款流程");
        
        // 创建付款记录
        testPayment = new Payment();
        testPayment.setPaymentCode("PAY" + System.currentTimeMillis());
        testPayment.setInvoiceId(testInvoice.getId());
        testPayment.setPaymentMethod("银行转账");
        testPayment.setAmount(new BigDecimal("1073.50")); // 含税金额
        testPayment.setPaymentStatus("PENDING");
        testPayment.setRemarks("付款测试");
        
        Payment createdPayment = paymentService.createPayment(testPayment);
        assertNotNull(createdPayment.getId());
        
        // 更新付款状态
        createdPayment.setPaymentStatus("SUCCESS");
        paymentService.updatePayment(createdPayment);
        
        // 更新发票状态
        testInvoice.setStatus(3); // 已收款
        invoiceService.updateInvoice(testInvoice);
        
        // 更新订单状态为已完成
        orderService.updateOrderStatus(testOrder.getId(), 4); // 已完成
        
        System.out.println("✓ 付款记录创建成功，付款单号：" + createdPayment.getPaymentCode());
        testPayment = createdPayment;
    }

    @Test
    void testBusinessFlowValidation() {
        System.out.println("=== 业务流程数据验证测试 ===");
        
        // 执行完整流程
        testCompleteBusinessFlow();
        
        // 验证各环节数据一致性
        validateDataConsistency();
        
        System.out.println("=== 数据验证测试完成 ===");
    }

    /**
     * 验证业务流程中的数据一致性
     */
    private void validateDataConsistency() {
        System.out.println("验证数据一致性...");
        
        // 验证询价单状态
        Inquiry inquiry = inquiryService.getInquiryById(testInquiry.getId());
        assertEquals(2, inquiry.getStatus()); // 已转订单
        
        // 验证报价单状态
        Quotation quotation = quotationService.getQuotationById(testQuotation.getId());
        assertEquals(5, quotation.getStatus()); // 已接受
        
        // 验证订单状态
        Order order = orderService.getOrderById(testOrder.getId());
        assertEquals(4, order.getStatus()); // 已完成
        assertEquals(new BigDecimal("950.00"), order.getTotalAmount());
        
        // 验证发货单状态
        Delivery delivery = deliveryService.getDeliveryById(testDelivery.getId());
        assertEquals(2, delivery.getStatus()); // 已发货
        
        // 验证发票状态
        Invoice invoice = invoiceService.getInvoiceById(testInvoice.getId());
        assertEquals(3, invoice.getStatus()); // 已收款
        assertEquals(new BigDecimal("950.00"), invoice.getTotalAmount());
        
        // 验证付款状态
        Payment payment = paymentService.getPaymentById(testPayment.getId());
        assertEquals("SUCCESS", payment.getPaymentStatus()); // 已付款
        assertEquals(new BigDecimal("1073.50"), payment.getAmount());
        
        System.out.println("✓ 所有数据一致性验证通过");
    }
} 