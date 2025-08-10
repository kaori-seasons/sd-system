package com.sd.payment;

import com.sd.entity.Payment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class PaymentStrategyTest {

    private WeChatPaymentStrategy weChatStrategy;
    private AlipayPaymentStrategy alipayStrategy;
    private Payment testPayment;

    @BeforeEach
    void setUp() {
        weChatStrategy = new WeChatPaymentStrategy();
        alipayStrategy = new AlipayPaymentStrategy();
        
        testPayment = new Payment();
        testPayment.setPaymentCode("PAY-TEST-001");
        testPayment.setInvoiceId(1L);
        testPayment.setAmount(new BigDecimal("1000.00"));
        testPayment.setPaymentMethod("WECHAT");
        testPayment.setPaymentStatus("PENDING");
        testPayment.setRemarks("测试付款");
    }

    @Test
    void testWeChatPaymentStrategyCreatePayment() {
        Map<String, Object> result = weChatStrategy.createPayment(testPayment);
        
        assertNotNull(result);
        assertTrue((Boolean) result.get("success"));
        assertNotNull(result.get("transactionId"));
        assertTrue(((String) result.get("transactionId")).startsWith("WX"));
        assertNotNull(result.get("paymentUrl"));
        assertNotNull(result.get("qrCode"));
    }

    @Test
    void testWeChatPaymentStrategyVerifyCallback() {
        Map<String, String> validCallback = new HashMap<>();
        validCallback.put("transaction_id", "WX123456789");
        validCallback.put("result_code", "SUCCESS");
        
        boolean result = weChatStrategy.verifyCallback(validCallback);
        assertTrue(result);
    }

    @Test
    void testWeChatPaymentStrategyVerifyCallbackFailed() {
        Map<String, String> invalidCallback = new HashMap<>();
        invalidCallback.put("transaction_id", "WX123456789");
        invalidCallback.put("result_code", "FAILED");
        
        boolean result = weChatStrategy.verifyCallback(invalidCallback);
        assertFalse(result);
    }

    @Test
    void testWeChatPaymentStrategyQueryPaymentStatus() {
        String transactionId = "WX123456789";
        Map<String, Object> result = weChatStrategy.queryPaymentStatus(transactionId);
        
        assertNotNull(result);
        assertTrue((Boolean) result.get("success"));
        assertEquals("SUCCESS", result.get("status"));
        assertEquals(transactionId, result.get("transactionId"));
    }

    @Test
    void testWeChatPaymentStrategyGetPaymentMethod() {
        String method = weChatStrategy.getPaymentMethod();
        assertEquals("WECHAT", method);
    }

    @Test
    void testAlipayPaymentStrategyCreatePayment() {
        Map<String, Object> result = alipayStrategy.createPayment(testPayment);
        
        assertNotNull(result);
        assertTrue((Boolean) result.get("success"));
        assertNotNull(result.get("transactionId"));
        assertTrue(((String) result.get("transactionId")).startsWith("ALI"));
        assertNotNull(result.get("paymentUrl"));
        assertNotNull(result.get("qrCode"));
    }

    @Test
    void testAlipayPaymentStrategyVerifyCallback() {
        Map<String, String> validCallback = new HashMap<>();
        validCallback.put("trade_no", "ALI123456789");
        validCallback.put("trade_status", "TRADE_SUCCESS");
        
        boolean result = alipayStrategy.verifyCallback(validCallback);
        assertTrue(result);
    }

    @Test
    void testAlipayPaymentStrategyVerifyCallbackFailed() {
        Map<String, String> invalidCallback = new HashMap<>();
        invalidCallback.put("trade_no", "ALI123456789");
        invalidCallback.put("trade_status", "TRADE_FAILED");
        
        boolean result = alipayStrategy.verifyCallback(invalidCallback);
        assertFalse(result);
    }

    @Test
    void testAlipayPaymentStrategyQueryPaymentStatus() {
        String transactionId = "ALI123456789";
        Map<String, Object> result = alipayStrategy.queryPaymentStatus(transactionId);
        
        assertNotNull(result);
        assertTrue((Boolean) result.get("success"));
        assertEquals("TRADE_SUCCESS", result.get("status"));
        assertEquals(transactionId, result.get("transactionId"));
    }

    @Test
    void testAlipayPaymentStrategyGetPaymentMethod() {
        String method = alipayStrategy.getPaymentMethod();
        assertEquals("ALIPAY", method);
    }

    @Test
    void testWeChatPaymentStrategyVerifyCallbackWithNullValues() {
        Map<String, String> nullCallback = new HashMap<>();
        nullCallback.put("transaction_id", null);
        nullCallback.put("result_code", "SUCCESS");
        
        boolean result = weChatStrategy.verifyCallback(nullCallback);
        assertFalse(result);
    }

    @Test
    void testAlipayPaymentStrategyVerifyCallbackWithNullValues() {
        Map<String, String> nullCallback = new HashMap<>();
        nullCallback.put("trade_no", null);
        nullCallback.put("trade_status", "TRADE_SUCCESS");
        
        boolean result = alipayStrategy.verifyCallback(nullCallback);
        assertFalse(result);
    }

    @Test
    void testWeChatPaymentStrategyVerifyCallbackWithEmptyValues() {
        Map<String, String> emptyCallback = new HashMap<>();
        emptyCallback.put("transaction_id", "");
        emptyCallback.put("result_code", "SUCCESS");
        
        boolean result = weChatStrategy.verifyCallback(emptyCallback);
        assertTrue(result); // 空字符串应该返回true，因为验证逻辑只检查字段是否存在
    }

    @Test
    void testAlipayPaymentStrategyVerifyCallbackWithEmptyValues() {
        Map<String, String> emptyCallback = new HashMap<>();
        emptyCallback.put("trade_no", "");
        emptyCallback.put("trade_status", "TRADE_SUCCESS");
        
        boolean result = alipayStrategy.verifyCallback(emptyCallback);
        assertTrue(result); // 空字符串应该返回true，因为验证逻辑只检查字段是否存在
    }
} 