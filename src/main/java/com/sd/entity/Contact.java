package com.sd.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Contact {
    private Long id;
    private Long customerId;
    private String contactName;
    private String position;
    private String phone;
    private String email;
    private Integer isPrimary;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
} 