package com.sd.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Order {
    private Long id;
    private String orderCode;
    private Long quotationId;
    private Long customerId;
    private Long contactId;
    private LocalDate orderDate;
    private LocalDate deliveryDate;
    private BigDecimal totalAmount;
    private String paymentTerms;
    private String deliveryTerms;
    private Integer status;
    private String remarks;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    
    // 关联的报价单信息
    private Quotation quotation;
    // 关联的客户信息
    private Customer customer;
    // 关联的联系人信息
    private Contact contact;
    // 关联的订单明细
    private List<OrderItem> orderItems;
} 