package com.sd.service.impl;

import com.sd.entity.Role;
import com.sd.mapper.RoleMapper;
import com.sd.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleServiceImpl implements RoleService {
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Override
    public List<Role> getAllRoles() {
        return roleMapper.selectAll();
    }
    
    @Override
    public Role getRoleById(Long id) {
        return roleMapper.selectById(id);
    }
    
    @Override
    public Role getRoleByCode(String roleCode) {
        return roleMapper.selectByCode(roleCode);
    }
} 