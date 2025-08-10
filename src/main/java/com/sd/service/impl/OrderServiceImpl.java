package com.sd.service.impl;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Order;
import com.sd.entity.OrderItem;
import com.sd.entity.Quotation;
import com.sd.entity.QuotationItem;
import com.sd.entity.Delivery;
import com.sd.mapper.OrderMapper;
import com.sd.mapper.OrderItemMapper;
import com.sd.mapper.QuotationMapper;
import com.sd.mapper.QuotationItemMapper;
import com.sd.mapper.DeliveryMapper;
import com.sd.mapper.DeliveryItemMapper;
import com.sd.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderItemMapper orderItemMapper;
    
    @Autowired
    private QuotationMapper quotationMapper;
    
    @Autowired
    private QuotationItemMapper quotationItemMapper;
    
    @Autowired
    private DeliveryMapper deliveryMapper;
    
    @Autowired
    private DeliveryItemMapper deliveryItemMapper;

    @Override
    public PageResult<Order> getOrderPage(PageRequest pageRequest, Integer status, Long customerId) {
        String keyword = pageRequest.getKeyword();
        Integer pageNum = pageRequest.getPageNum();
        Integer pageSize = pageRequest.getPageSize();
        
        int offset = (pageNum - 1) * pageSize;
        
        List<Order> orders = orderMapper.selectPage(keyword, status, customerId, offset, pageSize);
        Long total = orderMapper.selectCount(keyword, status, customerId);
        
        // 加载订单明细
        for (Order order : orders) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(order.getId());
            order.setOrderItems(items);
        }
        
        return new PageResult<>(orders, total, pageNum, pageSize);
    }

    @Override
    public Order getOrderById(Long id) {
        Order order = orderMapper.selectById(id);
        if (order != null) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(id);
            order.setOrderItems(items);
        }
        return order;
    }

    @Override
    public Order getOrderByCode(String orderCode) {
        return orderMapper.selectByOrderCode(orderCode);
    }

    @Override
    @Transactional
    public void createOrder(Order order) {
        // 生成订单号
        if (!StringUtils.hasText(order.getOrderCode())) {
            order.setOrderCode("ORD" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        
        // 检查订单号是否已存在
        Order existingOrder = orderMapper.selectByOrderCode(order.getOrderCode());
        if (existingOrder != null) {
            throw new RuntimeException("订单号已存在");
        }
        
        order.setStatus(1); // 已确认
        order.setCreatedTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        
        // 计算总金额
        calculateTotalAmount(order);
        
        orderMapper.insert(order);
        
        // 保存订单明细
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            for (OrderItem item : order.getOrderItems()) {
                item.setOrderId(order.getId());
                calculateItemAmount(item);
                orderItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional
    public void updateOrder(Order order) {
        Order existingOrder = orderMapper.selectById(order.getId());
        if (existingOrder == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 只有已确认状态的订单可以修改
        if (existingOrder.getStatus() != 1) {
            throw new RuntimeException("只有已确认状态的订单可以修改");
        }
        
        order.setUpdatedTime(LocalDateTime.now());
        
        // 计算总金额
        calculateTotalAmount(order);
        
        orderMapper.update(order);
        
        // 更新订单明细
        if (order.getOrderItems() != null) {
            // 删除原有明细
            orderItemMapper.deleteByOrderId(order.getId());
            
            // 插入新明细
            for (OrderItem item : order.getOrderItems()) {
                item.setOrderId(order.getId());
                calculateItemAmount(item);
                orderItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 允许删除草稿、已确认、已完成的订单
        if (order.getStatus() != 0 && order.getStatus() != 1 && order.getStatus() != 3) {
            throw new RuntimeException("只有草稿、已确认、已完成状态的订单可以删除");
        }
        
        // 先删除相关的发货单明细
        List<Delivery> deliveries = deliveryMapper.selectByOrderId(id);
        for (Delivery delivery : deliveries) {
            deliveryItemMapper.deleteByDeliveryId(delivery.getId());
        }
        
        // 删除相关的发货单
        deliveryMapper.deleteByOrderId(id);
        
        // 删除订单明细
        orderItemMapper.deleteByOrderId(id);
        
        // 删除订单
        orderMapper.deleteById(id);
    }

    @Override
    public void updateOrderStatus(Long id, Integer status) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        orderMapper.updateStatus(id, status);
    }

    @Override
    public List<Order> getOrdersByCustomerId(Long customerId) {
        return orderMapper.selectByCustomerId(customerId);
    }

    @Override
    @Transactional
    public Long createOrderFromQuotation(Long quotationId) {
        Quotation quotation = quotationMapper.selectById(quotationId);
        if (quotation == null) {
            throw new RuntimeException("报价单不存在");
        }
        
        // 检查是否已经创建过订单
        Order existingOrder = orderMapper.selectByQuotationId(quotationId);
        if (existingOrder != null) {
            throw new RuntimeException("该报价单已创建过订单");
        }
        
        // 创建订单
        Order order = new Order();
        // 生成订单号
        order.setOrderCode("ORD" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setQuotationId(quotationId);
        order.setCustomerId(quotation.getCustomerId());
        order.setContactId(quotation.getContactId());
        order.setOrderDate(LocalDate.now());
        order.setDeliveryDate(LocalDate.now().plusDays(30));
        order.setStatus(1); // 已确认
        order.setTotalAmount(quotation.getFinalAmount()); // 使用报价单的折扣后金额
        order.setPaymentTerms(quotation.getPaymentTerms());
        order.setDeliveryTerms(quotation.getDeliveryTerms());
        order.setRemarks("基于报价单生成的订单");
        
        // 直接插入订单，不调用createOrder方法避免calculateTotalAmount的干扰
        orderMapper.insert(order);
        
        // 复制报价明细到订单明细
        List<QuotationItem> quotationItems = quotationItemMapper.selectByQuotationId(quotationId);
        for (QuotationItem quotationItem : quotationItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(quotationItem.getProductId());
            orderItem.setQuantity(quotationItem.getQuantity());
            orderItem.setUnitPrice(quotationItem.getUnitPrice());
            orderItem.setTotalPrice(quotationItem.getTotalPrice());
            orderItem.setRemarks(quotationItem.getRemarks());
            
            orderItemMapper.insert(orderItem);
        }
        
        // 更新报价单状态为已转订单
        quotationMapper.updateStatus(quotationId, 5);
        
        return order.getId();
    }
    
    /**
     * 计算订单总金额
     */
    private void calculateTotalAmount(Order order) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        if (order.getOrderItems() != null) {
            for (OrderItem item : order.getOrderItems()) {
                // 确保TotalPrice不为null
                if (item.getTotalPrice() != null) {
                    totalAmount = totalAmount.add(item.getTotalPrice());
                } else {
                    // 如果TotalPrice为null，计算它
                    calculateItemAmount(item);
                    totalAmount = totalAmount.add(item.getTotalPrice());
                }
            }
        }
        
        order.setTotalAmount(totalAmount);
    }
    
    /**
     * 计算订单明细金额
     */
    private void calculateItemAmount(OrderItem item) {
        // 确保UnitPrice和Quantity不为null
        if (item.getUnitPrice() != null && item.getQuantity() != null) {
            item.setTotalPrice(item.getUnitPrice().multiply(new BigDecimal(item.getQuantity())));
        } else {
            // 如果任一值为null，设置为0
            item.setTotalPrice(BigDecimal.ZERO);
        }
    }
    
    @Override
    public List<OrderItem> getOrderItemsByOrderId(Long orderId) {
        return orderItemMapper.selectByOrderId(orderId);
    }
} 