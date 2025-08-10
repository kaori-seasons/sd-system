package com.sd.service;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Invoice;
import com.sd.entity.Delivery;
import com.sd.entity.Order;
import com.sd.mapper.DeliveryMapper;
import com.sd.mapper.OrderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class InvoiceServiceTest {

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private DeliveryMapper deliveryMapper;

    @Autowired
    private OrderMapper orderMapper;

    private Invoice testInvoice;
    private Long testDeliveryId;

    @BeforeEach
    void setUp() {
        // 先创建一个测试订单
        Order testOrder = new Order();
        testOrder.setOrderCode("ORD-TEST-001");
        testOrder.setCustomerId(1L);
        testOrder.setOrderDate(LocalDate.now());
        testOrder.setDeliveryDate(LocalDate.now().plusDays(7));
        testOrder.setStatus(1);
        testOrder.setTotalAmount(new BigDecimal("1000.00"));
        testOrder.setRemarks("测试订单");
        
        orderMapper.insert(testOrder);
        
        // 创建测试发货单
        Delivery testDelivery = new Delivery();
        testDelivery.setDeliveryCode("DEL-TEST-001");
        testDelivery.setOrderId(testOrder.getId());
        testDelivery.setDeliveryDate(LocalDate.now());
        testDelivery.setDeliveryAddress("测试地址");
        testDelivery.setStatus(1);
        testDelivery.setRemarks("测试发货单");
        
        deliveryMapper.insert(testDelivery);
        testDeliveryId = testDelivery.getId();

        testInvoice = new Invoice();
        testInvoice.setInvoiceCode("INV-SERVICE-001");
        testInvoice.setDeliveryId(testDeliveryId);
        testInvoice.setInvoiceDate(LocalDate.now());
        testInvoice.setTotalAmount(new BigDecimal("1000.00"));
        testInvoice.setTaxRate(new BigDecimal("0.13"));
        testInvoice.setTaxAmount(new BigDecimal("130.00"));
        testInvoice.setFinalAmount(new BigDecimal("1130.00"));
        testInvoice.setStatus(0);
        testInvoice.setRemarks("测试发票服务");
    }

    @Test
    void testCreateInvoice() {
        Invoice createdInvoice = invoiceService.createInvoice(testInvoice);
        
        assertNotNull(createdInvoice);
        assertNotNull(createdInvoice.getId());
        assertEquals("INV-SERVICE-001", createdInvoice.getInvoiceCode());
        assertEquals(0, createdInvoice.getStatus());
        assertNotNull(createdInvoice.getCreatedTime());
        assertNotNull(createdInvoice.getUpdatedTime());
    }

    @Test
    void testGetInvoiceById() {
        Invoice createdInvoice = invoiceService.createInvoice(testInvoice);
        Invoice foundInvoice = invoiceService.getInvoiceById(createdInvoice.getId());
        
        assertNotNull(foundInvoice);
        assertEquals(createdInvoice.getId(), foundInvoice.getId());
        assertEquals(createdInvoice.getInvoiceCode(), foundInvoice.getInvoiceCode());
    }

    @Test
    void testUpdateInvoice() {
        Invoice createdInvoice = invoiceService.createInvoice(testInvoice);
        
        createdInvoice.setRemarks("更新后的备注");
        createdInvoice.setTotalAmount(new BigDecimal("2000.00"));
        
        Invoice updatedInvoice = invoiceService.updateInvoice(createdInvoice);
        
        assertNotNull(updatedInvoice);
        assertEquals("更新后的备注", updatedInvoice.getRemarks());
        assertEquals(new BigDecimal("2000.00"), updatedInvoice.getTotalAmount());
    }

    @Test
    void testDeleteInvoice() {
        Invoice createdInvoice = invoiceService.createInvoice(testInvoice);
        
        assertDoesNotThrow(() -> {
            invoiceService.deleteInvoice(createdInvoice.getId());
        });
        
        // 验证删除后无法找到
        Invoice foundInvoice = invoiceService.getInvoiceById(createdInvoice.getId());
        assertNull(foundInvoice);
    }

    @Test
    void testGetInvoiceList() {
        // 创建多个发票
        for (int i = 1; i <= 5; i++) {
            // 为每个发票创建对应的订单和发货单
            Order order = new Order();
            order.setOrderCode("ORD-LIST-" + i);
            order.setCustomerId(1L);
            order.setOrderDate(LocalDate.now());
            order.setDeliveryDate(LocalDate.now().plusDays(7));
            order.setStatus(1);
            order.setTotalAmount(new BigDecimal("1000.00"));
            order.setRemarks("测试订单" + i);
            
            orderMapper.insert(order);
            
            Delivery delivery = new Delivery();
            delivery.setDeliveryCode("DEL-LIST-" + i);
            delivery.setOrderId(order.getId());
            delivery.setDeliveryDate(LocalDate.now());
            delivery.setDeliveryAddress("测试地址" + i);
            delivery.setStatus(1);
            delivery.setRemarks("测试发货单" + i);
            
            deliveryMapper.insert(delivery);
            
            Invoice invoice = new Invoice();
            invoice.setInvoiceCode("INV-LIST-" + i);
            invoice.setDeliveryId(delivery.getId());
            invoice.setInvoiceDate(LocalDate.now());
            invoice.setTotalAmount(new BigDecimal("1000.00"));
            invoice.setTaxRate(new BigDecimal("0.13"));
            invoice.setTaxAmount(new BigDecimal("130.00"));
            invoice.setFinalAmount(new BigDecimal("1130.00"));
            invoice.setStatus(0);
            invoice.setRemarks("测试发票列表" + i);
            
            invoiceService.createInvoice(invoice);
        }

        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageNum(1);
        pageRequest.setPageSize(10);
        
        PageResult<Invoice> result = invoiceService.getInvoiceList("", null, null, pageRequest);
        
        assertNotNull(result);
        assertNotNull(result.getRecords());
        assertTrue(result.getTotal() >= 5);
    }

    @Test
    void testGetInvoiceListWithKeyword() {
        // 创建测试发票
        Invoice invoice1 = new Invoice();
        invoice1.setInvoiceCode("INV-SEARCH-001");
        invoice1.setDeliveryId(testDeliveryId);
        invoice1.setInvoiceDate(LocalDate.now());
        invoice1.setTotalAmount(new BigDecimal("1000.00"));
        invoice1.setTaxRate(new BigDecimal("0.13"));
        invoice1.setTaxAmount(new BigDecimal("130.00"));
        invoice1.setFinalAmount(new BigDecimal("1130.00"));
        invoice1.setStatus(0);
        invoice1.setRemarks("搜索测试发票");
        
        invoiceService.createInvoice(invoice1);

        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageNum(1);
        pageRequest.setPageSize(10);
        
        PageResult<Invoice> result = invoiceService.getInvoiceList("搜索", null, null, pageRequest);
        
        assertNotNull(result);
        assertNotNull(result.getRecords());
        assertTrue(result.getTotal() >= 1);
    }

    @Test
    void testGetInvoiceListWithStatus() {
        // 创建不同状态的发票
        Invoice draftInvoice = new Invoice();
        draftInvoice.setInvoiceCode("INV-DRAFT-001");
        draftInvoice.setDeliveryId(testDeliveryId);
        draftInvoice.setInvoiceDate(LocalDate.now());
        draftInvoice.setTotalAmount(new BigDecimal("1000.00"));
        draftInvoice.setTaxRate(new BigDecimal("0.13"));
        draftInvoice.setTaxAmount(new BigDecimal("130.00"));
        draftInvoice.setFinalAmount(new BigDecimal("1130.00"));
        draftInvoice.setStatus(0); // 草稿
        draftInvoice.setRemarks("草稿发票");
        
        invoiceService.createInvoice(draftInvoice);

        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageNum(1);
        pageRequest.setPageSize(10);
        
        PageResult<Invoice> result = invoiceService.getInvoiceList("", 0, null, pageRequest);
        
        assertNotNull(result);
        assertNotNull(result.getRecords());
        assertTrue(result.getTotal() >= 1);
    }

    @Test
    void testIssueInvoice() {
        Invoice createdInvoice = invoiceService.createInvoice(testInvoice);
        
        Invoice issuedInvoice = invoiceService.issueInvoice(createdInvoice.getId());
        
        assertNotNull(issuedInvoice);
        assertEquals(1, issuedInvoice.getStatus()); // 已开具
    }

    @Test
    void testSendInvoice() {
        // 先创建一个已开具的发票
        testInvoice.setStatus(1);
        Invoice createdInvoice = invoiceService.createInvoice(testInvoice);
        
        Invoice sentInvoice = invoiceService.sendInvoice(createdInvoice.getId());
        
        assertNotNull(sentInvoice);
        assertEquals(2, sentInvoice.getStatus()); // 已发送
    }

    @Test
    void testUploadInvoiceImage() {
        Invoice createdInvoice = invoiceService.createInvoice(testInvoice);
        
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                "test image content".getBytes()
        );
        
        String imageUrl = invoiceService.uploadInvoiceImage(createdInvoice.getId(), file);
        
        assertNotNull(imageUrl);
        assertTrue(imageUrl.startsWith("/uploads/invoices/"));
    }

    @Test
    void testUploadInvoiceImageWithLargeFile() {
        Invoice createdInvoice = invoiceService.createInvoice(testInvoice);
        
        // 创建大文件（超过2MB）
        byte[] largeContent = new byte[3 * 1024 * 1024]; // 3MB
        
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "large.jpg",
                "image/jpeg",
                largeContent
        );
        
        // 应该抛出异常
        assertThrows(RuntimeException.class, () -> {
            invoiceService.uploadInvoiceImage(createdInvoice.getId(), file);
        });
    }

    @Test
    void testUploadInvoiceImageWithInvalidFileType() {
        Invoice createdInvoice = invoiceService.createInvoice(testInvoice);
        
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );
        
        // 应该抛出异常
        assertThrows(RuntimeException.class, () -> {
            invoiceService.uploadInvoiceImage(createdInvoice.getId(), file);
        });
    }
} 