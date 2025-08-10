package com.sd.mapper;

import com.sd.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface UserRoleMapper {
    
    /**
     * 插入用户角色关联
     * @param userRole 用户角色关联
     * @return 影响行数
     */
    int insert(UserRole userRole);
    
    /**
     * 根据用户ID删除所有角色关联
     * @param userId 用户ID
     * @return 影响行数
     */
    int deleteByUserId(Long userId);
    
    /**
     * 根据用户ID获取角色关联列表
     * @param userId 用户ID
     * @return 角色关联列表
     */
    List<UserRole> selectByUserId(Long userId);
    
    /**
     * 根据角色ID获取用户关联列表
     * @param roleId 角色ID
     * @return 用户关联列表
     */
    List<UserRole> selectByRoleId(Long roleId);
    
    /**
     * 检查用户是否已有指定角色
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 是否存在
     */
    boolean existsByUserIdAndRoleId(@Param("userId") Long userId, @Param("roleId") Long roleId);
} 