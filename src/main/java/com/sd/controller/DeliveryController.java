package com.sd.controller;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.common.Result;
import com.sd.entity.Delivery;
import com.sd.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
@CrossOrigin
public class DeliveryController {

    @Autowired
    private DeliveryService deliveryService;

    /**
     * 分页查询发货单列表
     */
    @GetMapping
    public Result<PageResult<Delivery>> getDeliveryPage(
            PageRequest pageRequest,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long orderId) {
        try {
            PageResult<Delivery> result = deliveryService.getDeliveryPage(pageRequest, status, orderId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询发货单
     */
    @GetMapping("/{id}")
    public Result<Delivery> getDeliveryById(@PathVariable Long id) {
        try {
            Delivery delivery = deliveryService.getDeliveryById(id);
            if (delivery == null) {
                return Result.error("发货单不存在");
            }
            return Result.success(delivery);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建发货单
     */
    @PostMapping
    public Result<Void> createDelivery(@RequestBody Delivery delivery) {
        try {
            deliveryService.createDelivery(delivery);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新发货单
     */
    @PutMapping("/{id}")
    public Result<Void> updateDelivery(@PathVariable Long id, @RequestBody Delivery delivery) {
        try {
            delivery.setId(id);
            deliveryService.updateDelivery(delivery);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除发货单
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteDelivery(@PathVariable Long id) {
        try {
            deliveryService.deleteDelivery(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新发货单状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateDeliveryStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            deliveryService.updateDeliveryStatus(id, status);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据订单ID查询发货单
     */
    @GetMapping("/order/{orderId}")
    public Result<List<Delivery>> getDeliveriesByOrderId(@PathVariable Long orderId) {
        try {
            List<Delivery> deliveries = deliveryService.getDeliveriesByOrderId(orderId);
            return Result.success(deliveries);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据订单ID创建发货单
     */
    @PostMapping("/from-order/{orderId}")
    public Result<Long> createDeliveryFromOrder(@PathVariable Long orderId) {
        try {
            Long deliveryId = deliveryService.createDeliveryFromOrder(orderId);
            return Result.success(deliveryId);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 发货操作
     */
    @PostMapping("/{id}/ship")
    public Result<Void> shipDelivery(@PathVariable Long id) {
        try {
            // 将发货单状态更新为已发货(状态2)
            deliveryService.updateDeliveryStatus(id, 2);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 发货完成操作
     */
    @PostMapping("/{id}/complete")
    public Result<Void> completeDelivery(@PathVariable Long id) {
        try {
            // 将发货单状态更新为已签收(状态3)
            deliveryService.updateDeliveryStatus(id, 3);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
} 