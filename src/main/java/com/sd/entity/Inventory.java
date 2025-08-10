package com.sd.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Inventory {
    private Long id;
    private Long productId;
    private Integer quantity;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    
    // 关联的产品信息
    private Product product;
} 