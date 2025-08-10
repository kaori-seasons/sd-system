package com.sd.service;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Payment;
import java.util.Map;

public interface PaymentService {
    PageResult<Payment> getPaymentList(String keyword, String paymentStatus, String paymentMethod, Long customerId, PageRequest pageRequest);
    Payment getPaymentById(Long id);
    Payment createPayment(Payment payment);
    Payment updatePayment(Payment payment);
    void deletePayment(Long id);
    Map<String, Object> createPaymentOrder(Payment payment);
    boolean handlePaymentCallback(String paymentMethod, Map<String, String> callbackData);
    Map<String, Object> queryPaymentStatus(Long paymentId);
    Payment updatePaymentStatus(Long id, String status);
} 