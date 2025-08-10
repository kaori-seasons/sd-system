package com.sd.mapper;

import com.sd.entity.Contact;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ContactMapper {
    
    /**
     * 根据客户ID查询联系人列表
     */
    List<Contact> selectByCustomerId(@Param("customerId") Long customerId);
    
    /**
     * 根据ID查询联系人
     */
    Contact selectById(@Param("id") Long id);
    
    /**
     * 插入联系人
     */
    int insert(Contact contact);
    
    /**
     * 更新联系人
     */
    int update(Contact contact);
    
    /**
     * 删除联系人
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据客户ID删除所有联系人
     */
    int deleteByCustomerId(@Param("customerId") Long customerId);
} 