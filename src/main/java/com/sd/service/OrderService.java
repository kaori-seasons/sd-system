package com.sd.service;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Order;
import com.sd.entity.OrderItem;
import java.util.List;

public interface OrderService {
    
    /**
     * 分页查询订单列表
     */
    PageResult<Order> getOrderPage(PageRequest pageRequest, Integer status, Long customerId);
    
    /**
     * 根据ID查询订单
     */
    Order getOrderById(Long id);
    
    /**
     * 根据订单号查询订单
     */
    Order getOrderByCode(String orderCode);
    
    /**
     * 创建订单
     */
    void createOrder(Order order);
    
    /**
     * 更新订单
     */
    void updateOrder(Order order);
    
    /**
     * 删除订单
     */
    void deleteOrder(Long id);
    
    /**
     * 更新订单状态
     */
    void updateOrderStatus(Long id, Integer status);
    
    /**
     * 根据客户ID查询订单
     */
    List<Order> getOrdersByCustomerId(Long customerId);
    
    /**
     * 根据报价单ID创建订单
     */
    Long createOrderFromQuotation(Long quotationId);
    
    /**
     * 根据订单ID查询订单明细
     */
    List<OrderItem> getOrderItemsByOrderId(Long orderId);
} 