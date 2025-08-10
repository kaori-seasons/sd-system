package com.sd.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sd.entity.Payment;
import com.sd.entity.Invoice;
import com.sd.entity.Delivery;
import com.sd.entity.Order;
import com.sd.mapper.DeliveryMapper;
import com.sd.mapper.OrderMapper;
import com.sd.service.PaymentService;
import com.sd.service.InvoiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Transactional
public class PaymentControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DeliveryMapper deliveryMapper;

    @Autowired
    private OrderMapper orderMapper;

    private MockMvc mockMvc;
    private Long testInvoiceId;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        
        // 先创建一个测试订单
        Order testOrder = new Order();
        testOrder.setOrderCode("ORD-PAYMENT-001");
        testOrder.setCustomerId(1L);
        testOrder.setOrderDate(LocalDate.now());
        testOrder.setDeliveryDate(LocalDate.now().plusDays(7));
        testOrder.setStatus(1);
        testOrder.setTotalAmount(new BigDecimal("1000.00"));
        testOrder.setRemarks("测试订单");
        
        orderMapper.insert(testOrder);
        
        // 创建测试发货单
        Delivery testDelivery = new Delivery();
        testDelivery.setDeliveryCode("DEL-PAYMENT-001");
        testDelivery.setOrderId(testOrder.getId());
        testDelivery.setDeliveryDate(LocalDate.now());
        testDelivery.setDeliveryAddress("测试地址");
        testDelivery.setStatus(1);
        testDelivery.setRemarks("测试发货单");
        
        deliveryMapper.insert(testDelivery);
        
        // 创建测试发票
        Invoice testInvoice = new Invoice();
        testInvoice.setInvoiceCode("INV-PAYMENT-001");
        testInvoice.setDeliveryId(testDelivery.getId());
        testInvoice.setInvoiceDate(LocalDate.now());
        testInvoice.setTotalAmount(new BigDecimal("1000.00"));
        testInvoice.setTaxRate(new BigDecimal("0.13"));
        testInvoice.setTaxAmount(new BigDecimal("130.00"));
        testInvoice.setFinalAmount(new BigDecimal("1130.00"));
        testInvoice.setStatus(0);
        testInvoice.setRemarks("测试发票");
        
        Invoice createdInvoice = invoiceService.createInvoice(testInvoice);
        testInvoiceId = createdInvoice.getId();
    }

    @Test
    void testCreatePayment() throws Exception {
        Payment payment = new Payment();
        payment.setPaymentCode("PAY-001");
        payment.setInvoiceId(testInvoiceId);
        payment.setAmount(new BigDecimal("1000.00"));
        payment.setPaymentMethod("WECHAT");
        payment.setPaymentStatus("PENDING");
        payment.setRemarks("测试付款");

        mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payment)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.paymentCode").value("PAY-001"))
                .andExpect(jsonPath("$.data.paymentStatus").value("PENDING"));
    }

    @Test
    void testGetPaymentList() throws Exception {
        mockMvc.perform(get("/api/payments")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    void testGetPaymentById() throws Exception {
        // 先创建一个付款
        Payment payment = new Payment();
        payment.setPaymentCode("PAY-002");
        payment.setInvoiceId(testInvoiceId);
        payment.setAmount(new BigDecimal("2000.00"));
        payment.setPaymentMethod("ALIPAY");
        payment.setPaymentStatus("PENDING");
        payment.setRemarks("测试付款2");

        Payment createdPayment = paymentService.createPayment(payment);

        mockMvc.perform(get("/api/payments/{id}", createdPayment.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.paymentCode").value("PAY-002"));
    }

    @Test
    void testUpdatePayment() throws Exception {
        // 先创建一个付款
        Payment payment = new Payment();
        payment.setPaymentCode("PAY-003");
        payment.setInvoiceId(testInvoiceId);
        payment.setAmount(new BigDecimal("3000.00"));
        payment.setPaymentMethod("WECHAT");
        payment.setPaymentStatus("PENDING");
        payment.setRemarks("测试付款3");

        Payment createdPayment = paymentService.createPayment(payment);

        // 更新付款
        createdPayment.setRemarks("更新后的备注");

        mockMvc.perform(put("/api/payments/{id}", createdPayment.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createdPayment)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.remarks").value("更新后的备注"));
    }

    @Test
    void testDeletePayment() throws Exception {
        // 先创建一个付款
        Payment payment = new Payment();
        payment.setPaymentCode("PAY-004");
        payment.setInvoiceId(testInvoiceId);
        payment.setAmount(new BigDecimal("4000.00"));
        payment.setPaymentMethod("ALIPAY");
        payment.setPaymentStatus("PENDING");
        payment.setRemarks("测试付款4");

        Payment createdPayment = paymentService.createPayment(payment);

        mockMvc.perform(delete("/api/payments/{id}", createdPayment.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testCreatePaymentOrder() throws Exception {
        Payment payment = new Payment();
        payment.setPaymentCode("PAY-005");
        payment.setInvoiceId(testInvoiceId);
        payment.setAmount(new BigDecimal("5000.00"));
        payment.setPaymentMethod("WECHAT");
        payment.setPaymentStatus("PENDING");
        payment.setRemarks("测试付款5");

        mockMvc.perform(post("/api/payments/create-order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payment)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.success").value(true));
    }

    @Test
    void testCreatePaymentOrderWithAlipay() throws Exception {
        Payment payment = new Payment();
        payment.setPaymentCode("PAY-006");
        payment.setInvoiceId(testInvoiceId);
        payment.setAmount(new BigDecimal("6000.00"));
        payment.setPaymentMethod("ALIPAY");
        payment.setPaymentStatus("PENDING");
        payment.setRemarks("测试付款6");

        mockMvc.perform(post("/api/payments/create-order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payment)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.success").value(true));
    }

    @Test
    void testHandleWeChatPaymentCallback() throws Exception {
        Map<String, String> callbackData = new HashMap<>();
        callbackData.put("transaction_id", "WX123456789");
        callbackData.put("result_code", "SUCCESS");
        callbackData.put("total_fee", "1000");
        callbackData.put("out_trade_no", "PAY-007");

        mockMvc.perform(post("/api/payments/callback/WECHAT")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("transaction_id", "WX123456789")
                .param("result_code", "SUCCESS")
                .param("total_fee", "1000")
                .param("out_trade_no", "PAY-007"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testHandleAlipayPaymentCallback() throws Exception {
        mockMvc.perform(post("/api/payments/callback/ALIPAY")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("trade_no", "ALI123456789")
                .param("trade_status", "TRADE_SUCCESS")
                .param("total_amount", "1000")
                .param("out_trade_no", "PAY-008"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testQueryPaymentStatus() throws Exception {
        // 先创建一个付款
        Payment payment = new Payment();
        payment.setPaymentCode("PAY-009");
        payment.setInvoiceId(testInvoiceId);
        payment.setAmount(new BigDecimal("7000.00"));
        payment.setPaymentMethod("WECHAT");
        payment.setPaymentStatus("PENDING");
        payment.setRemarks("测试付款9");

        Payment createdPayment = paymentService.createPayment(payment);

        mockMvc.perform(get("/api/payments/{id}/status", createdPayment.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    void testSearchPayments() throws Exception {
        mockMvc.perform(get("/api/payments")
                .param("keyword", "PAY")
                .param("paymentStatus", "PENDING")
                .param("paymentMethod", "WECHAT")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    void testCreatePaymentValidation() throws Exception {
        Payment payment = new Payment();
        // 缺少必填字段
        payment.setPaymentCode("");

        mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payment)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void testCreatePaymentOrderWithInvalidMethod() throws Exception {
        Payment payment = new Payment();
        payment.setPaymentCode("PAY-010");
        payment.setInvoiceId(testInvoiceId);
        payment.setAmount(new BigDecimal("8000.00"));
        payment.setPaymentMethod("INVALID_METHOD"); // 无效的支付方式
        payment.setPaymentStatus("PENDING");
        payment.setRemarks("测试付款10");

        mockMvc.perform(post("/api/payments/create-order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payment)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.success").value(false));
    }

    @Test
    void testHandleInvalidPaymentCallback() throws Exception {
        mockMvc.perform(post("/api/payments/callback/INVALID_METHOD")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("transaction_id", "INVALID123")
                .param("result_code", "FAILED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(false));
    }
} 