package com.sd.mapper;

import com.sd.entity.Permission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface PermissionMapper {
    
    List<Permission> selectAll();
    
    Permission selectById(Long id);
    
    List<Permission> selectByRoleId(Long roleId);
    
    List<Permission> selectByUserId(Long userId);
    
    List<String> selectPermissionCodesByUserId(Long userId);
    
    List<String> selectDirectPermissionCodesByUserId(Long userId);
    
    int insert(Permission permission);
    
    int update(Permission permission);
    
    int deleteById(Long id);
    
    List<Permission> selectPage(@Param("offset") int offset, @Param("limit") int limit, 
                               @Param("keyword") String keyword, @Param("module") String module);
    
    Long selectCount(@Param("keyword") String keyword, @Param("module") String module);
    

} 