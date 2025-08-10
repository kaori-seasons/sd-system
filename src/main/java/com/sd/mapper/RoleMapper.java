package com.sd.mapper;

import com.sd.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface RoleMapper {
    
    List<Role> selectAll();
    
    Role selectById(Long id);
    
    Role selectByCode(String roleCode);
    
    List<Role> selectByUserId(Long userId);
    
    int insert(Role role);
    
    int update(Role role);
    
    int deleteById(Long id);
    
    List<Role> selectPage(@Param("offset") int offset, @Param("limit") int limit, 
                         @Param("keyword") String keyword);
    
    Long selectCount(@Param("keyword") String keyword);
} 