package com.sd.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String email;
    private String phone;
    private Integer status;
    private Long roleId;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    
    // 关联的角色列表
    private List<Role> roles;
    
    // 关联的权限列表
    private List<String> permissions;
} 