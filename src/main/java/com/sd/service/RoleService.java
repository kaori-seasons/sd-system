package com.sd.service;

import com.sd.entity.Role;
import java.util.List;

public interface RoleService {
    
    /**
     * 获取所有可用角色
     * @return 角色列表
     */
    List<Role> getAllRoles();
    
    /**
     * 根据ID获取角色
     * @param id 角色ID
     * @return 角色信息
     */
    Role getRoleById(Long id);
    
    /**
     * 根据角色代码获取角色
     * @param roleCode 角色代码
     * @return 角色信息
     */
    Role getRoleByCode(String roleCode);
} 