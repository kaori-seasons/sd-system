package com.sd.mapper;

import com.sd.entity.Customer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CustomerMapper {
    
    /**
     * 分页查询客户列表
     */
    List<Customer> selectPage(@Param("keyword") String keyword, 
                             @Param("offset") Integer offset, 
                             @Param("limit") Integer limit);
    
    /**
     * 查询客户总数
     */
    Long selectCount(@Param("keyword") String keyword);
    
    /**
     * 根据ID查询客户
     */
    Customer selectById(@Param("id") Long id);
    
    /**
     * 根据客户编码查询客户
     */
    Customer selectByCustomerCode(@Param("customerCode") String customerCode);
    
    /**
     * 插入客户
     */
    int insert(Customer customer);
    
    /**
     * 更新客户
     */
    int update(Customer customer);
    
    /**
     * 删除客户
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 查询所有客户（用于下拉选择）
     */
    List<Customer> selectAll();
    
    /**
     * 统计活跃客户数量（有询价或报价的客户）
     */
    Long selectActiveCustomerCount();
    
    /**
     * 统计本月新增客户数量
     */
    Long selectNewCustomerCount(@Param("startDate") String startDate, @Param("endDate") String endDate);
} 