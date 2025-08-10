package com.sd.service;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.User;

import java.util.List;

public interface UserService {
    User login(String username, String password);
    User register(User user);
    User getUserById(Long id);
    User getUserByUsername(String username);
    PageResult<User> getUserPage(PageRequest pageRequest, String keyword, Long roleId);
    User createUser(User user);
    User updateUser(User user);
    void deleteUser(Long id);
    void updatePassword(Long userId, String oldPassword, String newPassword);
    void updateStatus(Long userId, Integer status);
    List<String> getUserPermissions(Long userId);
    boolean hasPermission(Long userId, String permission);
    

} 