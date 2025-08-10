package com.sd.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Invoice {
    private Long id;
    private String invoiceCode;
    private Long deliveryId;
    private Long customerId; // 客户ID
    private String customerName; // 客户名称
    private LocalDate invoiceDate;
    private LocalDate dueDate; // 到期日期
    private BigDecimal totalAmount;
    private BigDecimal taxRate;
    private BigDecimal taxAmount;
    private BigDecimal totalWithTax; // 含税总金额
    private BigDecimal finalAmount;
    private Integer status;
    private String remarks;
    private String imageUrl; // 发票图片URL
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    
    // 关联的发货单信息
    private Delivery delivery;
    // 关联的客户信息
    private Customer customer;
} 