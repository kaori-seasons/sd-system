package com.sd.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Inquiry {
    private Long id;
    private String inquiryCode;
    private Long customerId;
    private Long contactId;
    private LocalDate inquiryDate;
    private LocalDate validUntil;
    private Integer status;
    private String remarks;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    
    // 关联的客户信息
    private Customer customer;
    // 关联的联系人信息
    private Contact contact;
    // 关联的询价明细
    private List<InquiryItem> inquiryItems;
} 