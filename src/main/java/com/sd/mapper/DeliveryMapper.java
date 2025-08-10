package com.sd.mapper;

import com.sd.entity.Delivery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface DeliveryMapper {
    
    /**
     * 分页查询发货单列表
     */
    List<Delivery> selectPage(@Param("keyword") String keyword, 
                             @Param("status") Integer status,
                             @Param("orderId") Long orderId,
                             @Param("offset") Integer offset, 
                             @Param("limit") Integer limit);
    
    /**
     * 查询发货单总数
     */
    Long selectCount(@Param("keyword") String keyword, 
                    @Param("status") Integer status,
                    @Param("orderId") Long orderId);
    
    /**
     * 根据ID查询发货单
     */
    Delivery selectById(@Param("id") Long id);
    
    /**
     * 根据发货单号查询发货单
     */
    Delivery selectByDeliveryCode(@Param("deliveryCode") String deliveryCode);
    
    /**
     * 根据订单ID查询发货单
     */
    List<Delivery> selectByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 插入发货单
     */
    int insert(Delivery delivery);
    
    /**
     * 更新发货单
     */
    int update(Delivery delivery);
    
    /**
     * 删除发货单
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 更新发货单状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 根据订单ID删除发货单
     */
    int deleteByOrderId(@Param("orderId") Long orderId);
} 