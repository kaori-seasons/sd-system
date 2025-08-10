package com.sd.payment;

import com.sd.entity.Payment;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class AlipayPaymentStrategy implements PaymentStrategy {

    @Override
    public Map<String, Object> createPayment(Payment payment) {
        // 模拟支付宝支付创建订单
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("transactionId", "ALI" + UUID.randomUUID().toString().replace("-", ""));
        result.put("paymentUrl", "https://openapi.alipay.com/gateway.do?trade_no=" + result.get("transactionId"));
        result.put("qrCode", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==");
        return result;
    }

    @Override
    public boolean verifyCallback(Map<String, String> callbackData) {
        // 模拟支付宝支付回调验证
        String tradeNo = callbackData.get("trade_no");
        String tradeStatus = callbackData.get("trade_status");
        return tradeNo != null && "TRADE_SUCCESS".equals(tradeStatus);
    }

    @Override
    public Map<String, Object> queryPaymentStatus(String transactionId) {
        // 模拟支付宝支付状态查询
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("status", "TRADE_SUCCESS");
        result.put("transactionId", transactionId);
        return result;
    }

    @Override
    public String getPaymentMethod() {
        return "ALIPAY";
    }
} 