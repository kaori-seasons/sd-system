package com.sd.payment;

import com.sd.entity.Payment;
import java.util.Map;

public interface PaymentStrategy {
    /**
     * 创建支付订单
     */
    Map<String, Object> createPayment(Payment payment);
    
    /**
     * 验证支付回调
     */
    boolean verifyCallback(Map<String, String> callbackData);
    
    /**
     * 查询支付状态
     */
    Map<String, Object> queryPaymentStatus(String transactionId);
    
    /**
     * 获取支付方式名称
     */
    String getPaymentMethod();
} 