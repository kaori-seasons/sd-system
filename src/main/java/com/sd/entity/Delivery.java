package com.sd.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Delivery {
    private Long id;
    private String deliveryCode;
    private Long orderId;
    private Long customerId;
    private LocalDate deliveryDate;
    private String deliveryAddress;
    private String carrier;
    private String trackingNumber;
    private BigDecimal totalAmount;
    private Integer status;
    private String remarks;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    
    // 关联的订单信息
    private Order order;
    // 关联的客户信息
    private Customer customer;
    // 关联的发货明细
    private List<DeliveryItem> deliveryItems;
} 