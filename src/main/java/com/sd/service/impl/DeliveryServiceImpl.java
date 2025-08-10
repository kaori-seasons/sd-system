package com.sd.service.impl;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Delivery;
import com.sd.entity.DeliveryItem;
import com.sd.entity.Order;
import com.sd.entity.OrderItem;
import com.sd.mapper.DeliveryMapper;
import com.sd.mapper.DeliveryItemMapper;
import com.sd.mapper.OrderMapper;
import com.sd.mapper.OrderItemMapper;
import com.sd.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DeliveryServiceImpl implements DeliveryService {

    @Autowired
    private DeliveryMapper deliveryMapper;
    
    @Autowired
    private DeliveryItemMapper deliveryItemMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderItemMapper orderItemMapper;

    @Override
    public PageResult<Delivery> getDeliveryPage(PageRequest pageRequest, Integer status, Long orderId) {
        String keyword = pageRequest.getKeyword();
        Integer pageNum = pageRequest.getPageNum();
        Integer pageSize = pageRequest.getPageSize();
        
        int offset = (pageNum - 1) * pageSize;
        
        List<Delivery> deliveries = deliveryMapper.selectPage(keyword, status, orderId, offset, pageSize);
        Long total = deliveryMapper.selectCount(keyword, status, orderId);
        
        // 加载发货明细
        for (Delivery delivery : deliveries) {
            List<DeliveryItem> items = deliveryItemMapper.selectByDeliveryId(delivery.getId());
            delivery.setDeliveryItems(items);
        }
        
        return new PageResult<>(deliveries, total, pageNum, pageSize);
    }

    @Override
    public Delivery getDeliveryById(Long id) {
        Delivery delivery = deliveryMapper.selectById(id);
        if (delivery != null) {
            List<DeliveryItem> items = deliveryItemMapper.selectByDeliveryId(id);
            delivery.setDeliveryItems(items);
        }
        return delivery;
    }

    @Override
    public Delivery getDeliveryByCode(String deliveryCode) {
        return deliveryMapper.selectByDeliveryCode(deliveryCode);
    }

    @Override
    @Transactional
    public void createDelivery(Delivery delivery) {
        // 生成发货单号
        if (!StringUtils.hasText(delivery.getDeliveryCode())) {
            delivery.setDeliveryCode("DEL" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        
        // 检查发货单号是否已存在
        Delivery existingDelivery = deliveryMapper.selectByDeliveryCode(delivery.getDeliveryCode());
        if (existingDelivery != null) {
            throw new RuntimeException("发货单号已存在");
        }
        
        delivery.setStatus(1); // 已创建
        delivery.setCreatedTime(LocalDateTime.now());
        delivery.setUpdatedTime(LocalDateTime.now());
        
        deliveryMapper.insert(delivery);
        
        // 保存发货明细
        if (delivery.getDeliveryItems() != null && !delivery.getDeliveryItems().isEmpty()) {
            for (DeliveryItem item : delivery.getDeliveryItems()) {
                item.setDeliveryId(delivery.getId());
                deliveryItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional
    public void updateDelivery(Delivery delivery) {
        Delivery existingDelivery = deliveryMapper.selectById(delivery.getId());
        if (existingDelivery == null) {
            throw new RuntimeException("发货单不存在");
        }
        
        // 只有已创建状态的发货单可以修改
        if (existingDelivery.getStatus() != 1) {
            throw new RuntimeException("只有已创建状态的发货单可以修改");
        }
        
        delivery.setUpdatedTime(LocalDateTime.now());
        
        deliveryMapper.update(delivery);
        
        // 更新发货明细
        if (delivery.getDeliveryItems() != null) {
            // 删除原有明细
            deliveryItemMapper.deleteByDeliveryId(delivery.getId());
            
            // 插入新明细
            for (DeliveryItem item : delivery.getDeliveryItems()) {
                item.setDeliveryId(delivery.getId());
                deliveryItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional
    public void deleteDelivery(Long id) {
        Delivery delivery = deliveryMapper.selectById(id);
        if (delivery == null) {
            throw new RuntimeException("发货单不存在");
        }
        
        // 允许删除草稿、已创建、已签收的发货单
        if (delivery.getStatus() != 0 && delivery.getStatus() != 1 && delivery.getStatus() != 3) {
            throw new RuntimeException("只有草稿、已创建、已签收状态的发货单可以删除");
        }
        
        // 删除发货明细
        deliveryItemMapper.deleteByDeliveryId(id);
        
        // 删除发货单
        deliveryMapper.deleteById(id);
    }

    @Override
    public void updateDeliveryStatus(Long id, Integer status) {
        Delivery delivery = deliveryMapper.selectById(id);
        if (delivery == null) {
            throw new RuntimeException("发货单不存在");
        }
        
        deliveryMapper.updateStatus(id, status);
    }

    @Override
    public List<Delivery> getDeliveriesByOrderId(Long orderId) {
        return deliveryMapper.selectByOrderId(orderId);
    }

    @Override
    @Transactional
    public Long createDeliveryFromOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 检查是否已经创建过发货单
        List<Delivery> existingDeliveries = deliveryMapper.selectByOrderId(orderId);
        if (!existingDeliveries.isEmpty()) {
            throw new RuntimeException("该订单已创建过发货单");
        }
        
        // 创建发货单
        Delivery delivery = new Delivery();
        delivery.setOrderId(orderId);
        delivery.setDeliveryDate(LocalDate.now());
        delivery.setDeliveryAddress("客户地址"); // 可以从订单或客户信息获取
        delivery.setCarrier("默认承运商");
        delivery.setStatus(1); // 已创建
        
        createDelivery(delivery);
        
        // 复制订单明细到发货明细
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(orderId);
        for (OrderItem orderItem : orderItems) {
            DeliveryItem deliveryItem = new DeliveryItem();
            deliveryItem.setDeliveryId(delivery.getId());
            deliveryItem.setProductId(orderItem.getProductId());
            deliveryItem.setQuantity(orderItem.getQuantity());
            deliveryItem.setRemarks(orderItem.getRemarks());
            
            deliveryItemMapper.insert(deliveryItem);
        }
        
        // 更新订单状态为已发货
        orderMapper.updateStatus(orderId, 3); // 假设3是已发货状态
        
        return delivery.getId();
    }
} 