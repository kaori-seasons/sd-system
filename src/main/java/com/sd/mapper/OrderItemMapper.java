package com.sd.mapper;

import com.sd.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface OrderItemMapper {
    
    /**
     * 根据订单ID查询明细
     */
    List<OrderItem> selectByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 根据ID查询明细
     */
    OrderItem selectById(@Param("id") Long id);
    
    /**
     * 插入明细
     */
    int insert(OrderItem item);
    
    /**
     * 更新明细
     */
    int update(OrderItem item);
    
    /**
     * 删除明细
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据订单ID删除所有明细
     */
    int deleteByOrderId(@Param("orderId") Long orderId);
} 