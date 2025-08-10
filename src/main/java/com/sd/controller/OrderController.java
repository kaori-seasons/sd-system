package com.sd.controller;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.common.Result;
import com.sd.entity.Order;
import com.sd.entity.OrderItem;
import com.sd.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 分页查询订单列表
     */
    @GetMapping
    public Result<PageResult<Order>> getOrderPage(
            PageRequest pageRequest,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long customerId) {
        try {
            PageResult<Order> result = orderService.getOrderPage(pageRequest, status, customerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询订单
     */
    @GetMapping("/{id}")
    public Result<Order> getOrderById(@PathVariable Long id) {
        try {
            Order order = orderService.getOrderById(id);
            if (order == null) {
                return Result.error("订单不存在");
            }
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据订单ID查询订单明细
     */
    @GetMapping("/{id}/items")
    public Result<List<OrderItem>> getOrderItems(@PathVariable Long id) {
        try {
            List<OrderItem> items = orderService.getOrderItemsByOrderId(id);
            return Result.success(items);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建订单
     */
    @PostMapping
    public Result<Void> createOrder(@RequestBody Order order) {
        try {
            orderService.createOrder(order);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新订单
     */
    @PutMapping("/{id}")
    public Result<Void> updateOrder(@PathVariable Long id, @RequestBody Order order) {
        try {
            order.setId(id);
            orderService.updateOrder(order);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除订单
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteOrder(@PathVariable Long id) {
        try {
            orderService.deleteOrder(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新订单状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateOrderStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            orderService.updateOrderStatus(id, status);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据客户ID查询订单
     */
    @GetMapping("/customer/{customerId}")
    public Result<List<Order>> getOrdersByCustomerId(@PathVariable Long customerId) {
        try {
            List<Order> orders = orderService.getOrdersByCustomerId(customerId);
            return Result.success(orders);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据报价单ID创建订单
     */
    @PostMapping("/from-quotation/{quotationId}")
    public Result<Long> createOrderFromQuotation(@PathVariable Long quotationId) {
        try {
            Long orderId = orderService.createOrderFromQuotation(quotationId);
            return Result.success(orderId);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 开始生产
     */
    @PostMapping("/{id}/start-production")
    public Result<Void> startProduction(@PathVariable Long id) {
        try {
            // 将订单状态更新为生产中(状态2)
            orderService.updateOrderStatus(id, 2);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 订单完成
     */
    @PostMapping("/{id}/complete")
    public Result<Void> completeOrder(@PathVariable Long id) {
        try {
            // 将订单状态更新为已完成(状态3)
            orderService.updateOrderStatus(id, 3);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 订单确认
     */
    @PostMapping("/{id}/confirm")
    public Result<Void> confirmOrder(@PathVariable Long id) {
        try {
            // 将订单状态更新为已确认(状态1)
            orderService.updateOrderStatus(id, 1);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
} 