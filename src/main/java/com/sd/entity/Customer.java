package com.sd.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Customer {
    private Long id;
    private String customerCode;
    private String customerName;
    private String companyName;
    private String address;
    private String phone;
    private String email;
    private String taxNumber;
    private String bankAccount;
    private Integer status;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    
    // 关联的联系人列表
    private List<Contact> contacts;
} 