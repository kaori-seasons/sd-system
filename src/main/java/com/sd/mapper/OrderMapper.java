package com.sd.mapper;

import com.sd.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface OrderMapper {
    
    /**
     * 分页查询订单列表
     */
    List<Order> selectPage(@Param("keyword") String keyword, 
                          @Param("status") Integer status,
                          @Param("customerId") Long customerId,
                          @Param("offset") Integer offset, 
                          @Param("limit") Integer limit);
    
    /**
     * 查询订单总数
     */
    Long selectCount(@Param("keyword") String keyword, 
                    @Param("status") Integer status,
                    @Param("customerId") Long customerId);
    
    /**
     * 根据ID查询订单
     */
    Order selectById(@Param("id") Long id);
    
    /**
     * 根据订单号查询订单
     */
    Order selectByOrderCode(@Param("orderCode") String orderCode);
    
    /**
     * 插入订单
     */
    int insert(Order order);
    
    /**
     * 更新订单
     */
    int update(Order order);
    
    /**
     * 删除订单
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 更新订单状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 根据客户ID查询订单
     */
    List<Order> selectByCustomerId(@Param("customerId") Long customerId);
    
    /**
     * 根据报价单ID查询订单
     */
    Order selectByQuotationId(@Param("quotationId") Long quotationId);
} 