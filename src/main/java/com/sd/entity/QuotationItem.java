package com.sd.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class QuotationItem {
    private Long id;
    private Long quotationId;
    private Long productId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String remarks;
    private LocalDateTime createdTime;
    
    // 关联的产品信息
    private Product product;
} 