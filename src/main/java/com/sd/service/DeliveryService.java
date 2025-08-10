package com.sd.service;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Delivery;
import java.util.List;

public interface DeliveryService {
    
    /**
     * 分页查询发货单列表
     */
    PageResult<Delivery> getDeliveryPage(PageRequest pageRequest, Integer status, Long orderId);
    
    /**
     * 根据ID查询发货单
     */
    Delivery getDeliveryById(Long id);
    
    /**
     * 根据发货单号查询发货单
     */
    Delivery getDeliveryByCode(String deliveryCode);
    
    /**
     * 创建发货单
     */
    void createDelivery(Delivery delivery);
    
    /**
     * 更新发货单
     */
    void updateDelivery(Delivery delivery);
    
    /**
     * 删除发货单
     */
    void deleteDelivery(Long id);
    
    /**
     * 更新发货单状态
     */
    void updateDeliveryStatus(Long id, Integer status);
    
    /**
     * 根据订单ID查询发货单
     */
    List<Delivery> getDeliveriesByOrderId(Long orderId);
    
    /**
     * 根据订单ID创建发货单
     */
    Long createDeliveryFromOrder(Long orderId);
} 