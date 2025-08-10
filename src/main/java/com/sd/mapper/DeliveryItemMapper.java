package com.sd.mapper;

import com.sd.entity.DeliveryItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface DeliveryItemMapper {
    
    /**
     * 根据发货单ID查询明细
     */
    List<DeliveryItem> selectByDeliveryId(@Param("deliveryId") Long deliveryId);
    
    /**
     * 根据ID查询明细
     */
    DeliveryItem selectById(@Param("id") Long id);
    
    /**
     * 插入明细
     */
    int insert(DeliveryItem item);
    
    /**
     * 更新明细
     */
    int update(DeliveryItem item);
    
    /**
     * 删除明细
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据发货单ID删除所有明细
     */
    int deleteByDeliveryId(@Param("deliveryId") Long deliveryId);
} 