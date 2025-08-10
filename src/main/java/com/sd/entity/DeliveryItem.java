package com.sd.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DeliveryItem {
    private Long id;
    private Long deliveryId;
    private Long productId;
    private Integer quantity;
    private String remarks;
    private LocalDateTime createdTime;
    
    // 关联的产品信息
    private Product product;
} 