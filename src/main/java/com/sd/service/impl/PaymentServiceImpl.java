package com.sd.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Payment;
import com.sd.mapper.PaymentMapper;
import com.sd.payment.PaymentStrategy;
import com.sd.payment.PaymentStrategyFactory;
import com.sd.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private PaymentStrategyFactory paymentStrategyFactory;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public PageResult<Payment> getPaymentList(String keyword, String paymentStatus, String paymentMethod, Long customerId, PageRequest pageRequest) {
        int offset = (pageRequest.getPageNum() - 1) * pageRequest.getPageSize();
        List<Payment> records = paymentMapper.selectPage(keyword, paymentStatus, paymentMethod, customerId, offset, pageRequest.getPageSize());
        long total = paymentMapper.selectCount(keyword, paymentStatus, paymentMethod, customerId);
        return new PageResult<>(records, total, pageRequest.getPageNum(), pageRequest.getPageSize());
    }

    @Override
    public Payment getPaymentById(Long id) {
        return paymentMapper.selectById(id);
    }

    @Override
    public Payment createPayment(Payment payment) {
        payment.setCreatedTime(LocalDateTime.now());
        payment.setUpdatedTime(LocalDateTime.now());
        payment.setPaymentStatus("PENDING"); // 设置默认状态
        paymentMapper.insert(payment);
        return payment;
    }

    @Override
    public Payment updatePayment(Payment payment) {
        payment.setUpdatedTime(LocalDateTime.now());
        paymentMapper.update(payment);
        return payment;
    }

    @Override
    public void deletePayment(Long id) {
        paymentMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> createPaymentOrder(Payment payment) {
        try {
            // 检查付款记录是否已存在（通过ID或付款编号）
            Payment existingPayment = null;
            if (payment.getId() != null) {
                existingPayment = paymentMapper.selectById(payment.getId());
                System.out.println("通过ID查找付款记录: " + (existingPayment != null ? "找到" : "未找到"));
            } else if (payment.getPaymentCode() != null) {
                // 通过付款编号查找
                existingPayment = paymentMapper.selectByPaymentCode(payment.getPaymentCode());
                System.out.println("通过付款编号查找付款记录: " + payment.getPaymentCode() + " - " + (existingPayment != null ? "找到" : "未找到"));
            }
            
            if (existingPayment != null) {
                System.out.println("找到已存在的付款记录，ID: " + existingPayment.getId());
                // 如果付款记录已存在，只更新状态为PENDING
                existingPayment.setPaymentStatus("PENDING");
                existingPayment.setUpdatedTime(LocalDateTime.now());
                paymentMapper.update(existingPayment);
                
                // 获取支付策略
                PaymentStrategy strategy = paymentStrategyFactory.getStrategy(existingPayment.getPaymentMethod());
                
                // 创建支付订单
                Map<String, Object> result = strategy.createPayment(existingPayment);
                
                if ((Boolean) result.get("success")) {
                    // 保存transactionId到数据库
                    String transactionId = (String) result.get("transactionId");
                    if (transactionId != null) {
                        existingPayment.setTransactionId(transactionId);
                        paymentMapper.update(existingPayment);
                    }
                    
                    result.put("paymentId", existingPayment.getId());
                    result.put("payment", existingPayment);
                }
                
                return result;
            }
            
            // 获取支付策略
            PaymentStrategy strategy = paymentStrategyFactory.getStrategy(payment.getPaymentMethod());
            
            // 创建支付订单
            Map<String, Object> result = strategy.createPayment(payment);
            
            if ((Boolean) result.get("success")) {
                // 设置支付记录
                payment.setPaymentStatus("PENDING");
                payment.setCreatedTime(LocalDateTime.now());
                payment.setUpdatedTime(LocalDateTime.now());
                
                // 保存transactionId
                String transactionId = (String) result.get("transactionId");
                if (transactionId != null) {
                    payment.setTransactionId(transactionId);
                }
                
                paymentMapper.insert(payment);
                
                // 重新获取插入后的记录
                Payment savedPayment = paymentMapper.selectById(payment.getId());
                result.put("paymentId", savedPayment.getId());
                result.put("payment", savedPayment);
            }
            
            return result;
        } catch (Exception e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", e.getMessage());
            return errorResult;
        }
    }

    @Override
    public boolean handlePaymentCallback(String paymentMethod, Map<String, String> callbackData) {
        try {
            // 获取支付策略
            PaymentStrategy strategy = paymentStrategyFactory.getStrategy(paymentMethod);
            
            // 验证回调
            if (strategy.verifyCallback(callbackData)) {
                // 根据回调数据查找支付记录
                String transactionId = callbackData.get("transaction_id");
                if (transactionId != null) {
                    // 查找对应的支付记录
                    Payment payment = paymentMapper.selectByTransactionId(transactionId);
                    if (payment != null) {
                        // 更新支付状态
                        payment.setPaymentStatus("SUCCESS");
                        payment.setPaymentTime(LocalDateTime.now());
                        payment.setUpdatedTime(LocalDateTime.now());
                        paymentMapper.update(payment);
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Map<String, Object> queryPaymentStatus(Long paymentId) {
        try {
            Payment payment = paymentMapper.selectById(paymentId);
            if (payment == null) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "付款记录不存在");
                return result;
            }
            
            // 如果没有交易号，返回当前付款状态信息
            if (payment.getTransactionId() == null || payment.getTransactionId().trim().isEmpty()) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("message", "该付款记录尚未创建支付订单");
                result.put("transactionId", "无");
                result.put("status", payment.getPaymentStatus() != null ? payment.getPaymentStatus() : "PENDING");
                result.put("paymentCode", payment.getPaymentCode());
                result.put("amount", payment.getAmount());
                result.put("paymentMethod", payment.getPaymentMethod());
                return result;
            }
            
            // 获取支付策略
            PaymentStrategy strategy = paymentStrategyFactory.getStrategy(payment.getPaymentMethod());
            if (strategy == null) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "不支持的支付方式: " + payment.getPaymentMethod());
                return result;
            }
            
            // 查询支付状态，传递实际的交易号
            Map<String, Object> strategyResult = strategy.queryPaymentStatus(payment.getTransactionId());
            
            // 增强返回结果，添加付款记录的基本信息
            if (strategyResult != null) {
                strategyResult.put("paymentCode", payment.getPaymentCode());
                strategyResult.put("amount", payment.getAmount());
                strategyResult.put("paymentMethod", payment.getPaymentMethod());
                strategyResult.put("paymentTime", payment.getPaymentTime());
            }
            
            return strategyResult;
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "查询支付状态失败: " + e.getMessage());
            return result;
        }
    }

    @Override
    public Payment updatePaymentStatus(Long id, String status) {
        Payment payment = paymentMapper.selectById(id);
        if (payment == null) {
            throw new RuntimeException("Payment not found");
        }
        payment.setPaymentStatus(status);
        payment.setUpdatedTime(LocalDateTime.now());
        if ("SUCCESS".equals(status)) {
            payment.setPaymentTime(LocalDateTime.now());
        }
        paymentMapper.update(payment);
        return payment;
    }
} 