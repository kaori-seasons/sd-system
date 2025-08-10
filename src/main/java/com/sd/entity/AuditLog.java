package com.sd.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AuditLog {
    private Long id;
    private String userId;
    private String username;
    private String operation;
    private String module;
    private String targetType;
    private Long targetId;
    private String targetCode;
    private String oldValue;
    private String newValue;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime createTime;
    private String remarks;
} 