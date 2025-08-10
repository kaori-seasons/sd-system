package com.sd.payment;

import com.sd.entity.Payment;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class WeChatPaymentStrategy implements PaymentStrategy {

    @Override
    public Map<String, Object> createPayment(Payment payment) {
        // 模拟微信支付创建订单
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("transactionId", "WX" + UUID.randomUUID().toString().replace("-", ""));
        result.put("paymentUrl", "https://pay.weixin.qq.com/pay/" + result.get("transactionId"));
        result.put("qrCode", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==");
        return result;
    }

    @Override
    public boolean verifyCallback(Map<String, String> callbackData) {
        // 模拟微信支付回调验证
        String transactionId = callbackData.get("transaction_id");
        String resultCode = callbackData.get("result_code");
        return transactionId != null && "SUCCESS".equals(resultCode);
    }

    @Override
    public Map<String, Object> queryPaymentStatus(String transactionId) {
        // 模拟微信支付状态查询
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("status", "SUCCESS");
        result.put("transactionId", transactionId);
        return result;
    }

    @Override
    public String getPaymentMethod() {
        return "WECHAT";
    }
} 