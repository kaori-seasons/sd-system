package com.sd.payment;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class PaymentStrategyFactoryTest {

    @Autowired
    private PaymentStrategyFactory paymentStrategyFactory;

    @Test
    void testGetWeChatStrategy() {
        PaymentStrategy strategy = paymentStrategyFactory.getStrategy("WECHAT");
        
        assertNotNull(strategy);
        assertTrue(strategy instanceof WeChatPaymentStrategy);
        assertEquals("WECHAT", strategy.getPaymentMethod());
    }

    @Test
    void testGetAlipayStrategy() {
        PaymentStrategy strategy = paymentStrategyFactory.getStrategy("ALIPAY");
        
        assertNotNull(strategy);
        assertTrue(strategy instanceof AlipayPaymentStrategy);
        assertEquals("ALIPAY", strategy.getPaymentMethod());
    }

    @Test
    void testGetInvalidStrategy() {
        assertThrows(IllegalArgumentException.class, () -> {
            paymentStrategyFactory.getStrategy("INVALID_METHOD");
        });
    }

    @Test
    void testGetNullStrategy() {
        assertThrows(IllegalArgumentException.class, () -> {
            paymentStrategyFactory.getStrategy(null);
        });
    }

    @Test
    void testGetEmptyStrategy() {
        assertThrows(IllegalArgumentException.class, () -> {
            paymentStrategyFactory.getStrategy("");
        });
    }

    @Test
    void testStrategyMethods() {
        // 测试微信支付策略
        PaymentStrategy wechatStrategy = paymentStrategyFactory.getStrategy("WECHAT");
        assertNotNull(wechatStrategy.createPayment(null));
        assertNotNull(wechatStrategy.queryPaymentStatus("test"));
        assertEquals("WECHAT", wechatStrategy.getPaymentMethod());

        // 测试支付宝策略
        PaymentStrategy alipayStrategy = paymentStrategyFactory.getStrategy("ALIPAY");
        assertNotNull(alipayStrategy.createPayment(null));
        assertNotNull(alipayStrategy.queryPaymentStatus("test"));
        assertEquals("ALIPAY", alipayStrategy.getPaymentMethod());
    }
} 