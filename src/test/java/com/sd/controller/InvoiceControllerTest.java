package com.sd.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sd.entity.Invoice;
import com.sd.entity.Delivery;
import com.sd.entity.Order;
import com.sd.mapper.DeliveryMapper;
import com.sd.mapper.OrderMapper;
import com.sd.service.InvoiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Transactional
public class InvoiceControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DeliveryMapper deliveryMapper;

    @Autowired
    private OrderMapper orderMapper;

    private MockMvc mockMvc;
    private Long testDeliveryId;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        
        // 先创建一个测试订单
        Order testOrder = new Order();
        testOrder.setOrderCode("ORD-CONTROLLER-001");
        testOrder.setCustomerId(1L);
        testOrder.setOrderDate(LocalDate.now());
        testOrder.setDeliveryDate(LocalDate.now().plusDays(7));
        testOrder.setStatus(1);
        testOrder.setTotalAmount(new BigDecimal("1000.00"));
        testOrder.setRemarks("测试订单");
        
        orderMapper.insert(testOrder);
        
        // 创建测试发货单
        Delivery testDelivery = new Delivery();
        testDelivery.setDeliveryCode("DEL-CONTROLLER-001");
        testDelivery.setOrderId(testOrder.getId());
        testDelivery.setDeliveryDate(LocalDate.now());
        testDelivery.setDeliveryAddress("测试地址");
        testDelivery.setStatus(1);
        testDelivery.setRemarks("测试发货单");
        
        deliveryMapper.insert(testDelivery);
        testDeliveryId = testDelivery.getId();
    }

    @Test
    void testCreateInvoice() throws Exception {
        Invoice invoice = new Invoice();
        invoice.setInvoiceCode("INV-001");
        invoice.setDeliveryId(testDeliveryId);
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setTotalAmount(new BigDecimal("1000.00"));
        invoice.setTaxRate(new BigDecimal("0.13"));
        invoice.setTaxAmount(new BigDecimal("130.00"));
        invoice.setFinalAmount(new BigDecimal("1130.00"));
        invoice.setStatus(0);
        invoice.setRemarks("测试发票");

        mockMvc.perform(post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invoice)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.invoiceCode").value("INV-001"))
                .andExpect(jsonPath("$.data.status").value(0));
    }

    @Test
    void testGetInvoiceList() throws Exception {
        mockMvc.perform(get("/api/invoices")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    void testGetInvoiceById() throws Exception {
        // 先创建一个发票
        Invoice invoice = new Invoice();
        invoice.setInvoiceCode("INV-002");
        invoice.setDeliveryId(testDeliveryId);
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setTotalAmount(new BigDecimal("2000.00"));
        invoice.setTaxRate(new BigDecimal("0.13"));
        invoice.setTaxAmount(new BigDecimal("260.00"));
        invoice.setFinalAmount(new BigDecimal("2260.00"));
        invoice.setStatus(0);
        invoice.setRemarks("测试发票2");

        Invoice createdInvoice = invoiceService.createInvoice(invoice);

        mockMvc.perform(get("/api/invoices/{id}", createdInvoice.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.invoiceCode").value("INV-002"));
    }

    @Test
    void testUpdateInvoice() throws Exception {
        // 先创建一个发票
        Invoice invoice = new Invoice();
        invoice.setInvoiceCode("INV-003");
        invoice.setDeliveryId(testDeliveryId);
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setTotalAmount(new BigDecimal("3000.00"));
        invoice.setTaxRate(new BigDecimal("0.13"));
        invoice.setTaxAmount(new BigDecimal("390.00"));
        invoice.setFinalAmount(new BigDecimal("3390.00"));
        invoice.setStatus(0);
        invoice.setRemarks("测试发票3");

        Invoice createdInvoice = invoiceService.createInvoice(invoice);

        // 更新发票
        createdInvoice.setRemarks("更新后的备注");

        mockMvc.perform(put("/api/invoices/{id}", createdInvoice.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createdInvoice)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.remarks").value("更新后的备注"));
    }

    @Test
    void testDeleteInvoice() throws Exception {
        // 先创建一个发票
        Invoice invoice = new Invoice();
        invoice.setInvoiceCode("INV-004");
        invoice.setDeliveryId(testDeliveryId);
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setTotalAmount(new BigDecimal("4000.00"));
        invoice.setTaxRate(new BigDecimal("0.13"));
        invoice.setTaxAmount(new BigDecimal("520.00"));
        invoice.setFinalAmount(new BigDecimal("4520.00"));
        invoice.setStatus(0);
        invoice.setRemarks("测试发票4");

        Invoice createdInvoice = invoiceService.createInvoice(invoice);

        mockMvc.perform(delete("/api/invoices/{id}", createdInvoice.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUploadInvoiceImage() throws Exception {
        // 先创建一个发票
        Invoice invoice = new Invoice();
        invoice.setInvoiceCode("INV-005");
        invoice.setDeliveryId(testDeliveryId);
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setTotalAmount(new BigDecimal("5000.00"));
        invoice.setTaxRate(new BigDecimal("0.13"));
        invoice.setTaxAmount(new BigDecimal("650.00"));
        invoice.setFinalAmount(new BigDecimal("5650.00"));
        invoice.setStatus(0);
        invoice.setRemarks("测试发票5");

        Invoice createdInvoice = invoiceService.createInvoice(invoice);

        // 创建模拟文件
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                "test image content".getBytes()
        );

        mockMvc.perform(multipart("/api/invoices/{id}/upload-image", createdInvoice.getId())
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isNotEmpty());
    }

    @Test
    void testIssueInvoice() throws Exception {
        // 先创建一个发票
        Invoice invoice = new Invoice();
        invoice.setInvoiceCode("INV-006");
        invoice.setDeliveryId(testDeliveryId);
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setTotalAmount(new BigDecimal("6000.00"));
        invoice.setTaxRate(new BigDecimal("0.13"));
        invoice.setTaxAmount(new BigDecimal("780.00"));
        invoice.setFinalAmount(new BigDecimal("6780.00"));
        invoice.setStatus(0);
        invoice.setRemarks("测试发票6");

        Invoice createdInvoice = invoiceService.createInvoice(invoice);

        mockMvc.perform(post("/api/invoices/{id}/issue", createdInvoice.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value(1));
    }

    @Test
    void testSendInvoice() throws Exception {
        // 先创建一个已开具的发票
        Invoice invoice = new Invoice();
        invoice.setInvoiceCode("INV-007");
        invoice.setDeliveryId(testDeliveryId);
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setTotalAmount(new BigDecimal("7000.00"));
        invoice.setTaxRate(new BigDecimal("0.13"));
        invoice.setTaxAmount(new BigDecimal("910.00"));
        invoice.setFinalAmount(new BigDecimal("7910.00"));
        invoice.setStatus(1); // 已开具
        invoice.setRemarks("测试发票7");

        Invoice createdInvoice = invoiceService.createInvoice(invoice);

        mockMvc.perform(post("/api/invoices/{id}/send", createdInvoice.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value(2));
    }

    @Test
    void testSearchInvoices() throws Exception {
        mockMvc.perform(get("/api/invoices")
                .param("keyword", "INV")
                .param("status", "0")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    void testCreateInvoiceValidation() throws Exception {
        Invoice invoice = new Invoice();
        // 缺少必填字段
        invoice.setInvoiceCode("");

        mockMvc.perform(post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invoice)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }
} 