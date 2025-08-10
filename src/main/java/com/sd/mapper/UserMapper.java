package com.sd.mapper;

import com.sd.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface UserMapper {
    
    List<User> selectAll();
    
    User selectById(Long id);
    
    User selectByUsername(String username);
    
    User selectByUsernameWithRoles(String username);
    
    int insert(User user);
    
    int update(User user);
    
    int deleteById(Long id);
    
    List<User> selectPage(@Param("offset") int offset, @Param("limit") int limit, 
                          @Param("keyword") String keyword, @Param("roleId") Long roleId);
    
    Long selectCount(@Param("keyword") String keyword, @Param("roleId") Long roleId);
    
    int updatePassword(@Param("id") Long id, @Param("password") String password);
    
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
} 