package com.sd.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Payment {
    private Long id;
    private String paymentCode;
    private Long invoiceId;
    private Long customerId; // 客户ID
    private String customerName; // 客户名称
    private BigDecimal amount;
    private String paymentMethod; // WECHAT, ALIPAY
    private String paymentStatus; // PENDING, SUCCESS, FAILED, REFUNDED
    private String transactionId; // 第三方支付平台交易号
    private LocalDateTime paymentTime; // 支付时间
    private String callbackData; // 支付回调数据
    private String remarks;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    
    // 关联的发票信息
    private Invoice invoice;
    // 关联的客户信息
    private Customer customer;
} 