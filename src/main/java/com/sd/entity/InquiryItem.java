package com.sd.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InquiryItem {
    private Long id;
    private Long inquiryId;
    private Long productId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private String remarks;
    private LocalDateTime createdTime;
    
    // 关联的产品信息
    private Product product;
} 