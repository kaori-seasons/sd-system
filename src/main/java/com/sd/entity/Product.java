package com.sd.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Product {
    private Long id;
    private String productCode;
    private String productName;
    private String description;
    private String unit;
    private BigDecimal price;
    private Integer status;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
} 