package com.sd.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Quotation {
    private Long id;
    private String quotationCode;
    private Long inquiryId;
    private Long customerId;
    private Long contactId;
    private LocalDate quotationDate;
    private LocalDate validUntil;
    private BigDecimal totalAmount;
    private BigDecimal discountRate;
    // 折扣金额通过计算得出，不存储在数据库中
    private BigDecimal finalAmount;
    private String paymentTerms;
    private String deliveryTerms;
    private Integer status;
    private String remarks;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    
    // 关联的询价信息
    private Inquiry inquiry;
    // 关联的客户信息
    private Customer customer;
    // 关联的联系人信息
    private Contact contact;
    // 关联的报价明细
    private List<QuotationItem> quotationItems;
} 