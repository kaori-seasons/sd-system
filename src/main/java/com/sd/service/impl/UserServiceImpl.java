package com.sd.service.impl;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.User;
import com.sd.mapper.PermissionMapper;
import com.sd.mapper.UserMapper;
import com.sd.mapper.UserRoleMapper;
import com.sd.entity.UserRole;
import com.sd.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.Arrays;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PermissionMapper permissionMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        if (user.getStatus() != 1) {
            throw new RuntimeException("用户已被禁用");
        }

        // 获取用户权限
        List<String> permissions = permissionMapper.selectPermissionCodesByUserId(user.getId());
        user.setPermissions(permissions);

        return user;
    }

    @Override
    @Transactional
    public User register(User user) {
        // 检查用户名是否已存在
        User existingUser = userMapper.selectByUsername(user.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        
        // 设置默认角色为客户
        if (user.getRoleId() == null) {
            user.setRoleId(3L); // 客户角色ID
        }
        
        userMapper.insert(user);
        
        // 插入用户角色关联
        UserRole userRole = new UserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(user.getRoleId());
        userRole.setCreatedTime(LocalDateTime.now());
        userRoleMapper.insert(userRole);
        
        return user;
    }
    
    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }
    
    @Override
    public User getUserByUsername(String username) {
        return userMapper.selectByUsernameWithRoles(username);
    }
    
    @Override
    public PageResult<User> getUserPage(PageRequest pageRequest, String keyword, Long roleId) {
        int offset = (pageRequest.getPageNum() - 1) * pageRequest.getPageSize();
        int limit = pageRequest.getPageSize();
        
        List<User> users = userMapper.selectPage(offset, limit, keyword, roleId);
        Long totalCount = userMapper.selectCount(keyword, roleId);
        
        return new PageResult<>(users, totalCount, pageRequest.getPageNum(), pageRequest.getPageSize());
    }
    
    @Override
    @Transactional
    public User createUser(User user) {
        // 检查用户名是否已存在
        User existingUser = userMapper.selectByUsername(user.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        
        userMapper.insert(user);
        return user;
    }
    
    @Override
    @Transactional
    public User updateUser(User user) {
        User existingUser = userMapper.selectById(user.getId());
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        user.setUpdatedTime(LocalDateTime.now());
        userMapper.update(user);
        return user;
    }
    
    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        userMapper.deleteById(id);
    }
    
    @Override
    @Transactional
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        
        String encodedNewPassword = passwordEncoder.encode(newPassword);
        userMapper.updatePassword(userId, encodedNewPassword);
    }
    
    @Override
    @Transactional
    public void updateStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        userMapper.updateStatus(userId, status);
    }
    
    @Override
    public List<String> getUserPermissions(Long userId) {
        // 获取基于角色的权限
        return permissionMapper.selectPermissionCodesByUserId(userId);
    }
    
    @Override
    public boolean hasPermission(Long userId, String permission) {
        List<String> permissions = getUserPermissions(userId);
        return permissions.contains(permission);
    }
    

}