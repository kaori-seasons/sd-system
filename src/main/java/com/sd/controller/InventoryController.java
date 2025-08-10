package com.sd.controller;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.common.Result;
import com.sd.entity.Inventory;
import com.sd.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    /**
     * 分页查询库存列表
     */
    @GetMapping
    public Result<PageResult<Inventory>> getInventoryPage(PageRequest pageRequest) {
        try {
            PageResult<Inventory> result = inventoryService.getInventoryPage(pageRequest);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据产品ID查询库存
     */
    @GetMapping("/product/{productId}")
    public Result<Inventory> getInventoryByProductId(@PathVariable Long productId) {
        try {
            Inventory inventory = inventoryService.getInventoryByProductId(productId);
            return Result.success(inventory);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询库存
     */
    @GetMapping("/{id}")
    public Result<Inventory> getInventoryById(@PathVariable Long id) {
        try {
            Inventory inventory = inventoryService.getInventoryById(id);
            if (inventory == null) {
                return Result.error("库存记录不存在");
            }
            return Result.success(inventory);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建库存记录
     */
    @PostMapping
    public Result<Void> createInventory(@RequestBody Inventory inventory) {
        try {
            inventoryService.createInventory(inventory);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新库存
     */
    @PutMapping("/{id}")
    public Result<Void> updateInventory(@PathVariable Long id, @RequestBody Inventory inventory) {
        try {
            inventory.setId(id);
            inventoryService.updateInventory(inventory);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新库存数量
     */
    @PutMapping("/product/{productId}/quantity")
    public Result<Void> updateQuantity(@PathVariable Long productId, @RequestParam Integer quantity) {
        try {
            inventoryService.updateQuantity(productId, quantity);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 增加库存
     */
    @PostMapping("/product/{productId}/increase")
    public Result<Void> increaseQuantity(@PathVariable Long productId, @RequestParam Integer quantity) {
        try {
            inventoryService.increaseQuantity(productId, quantity);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 减少库存
     */
    @PostMapping("/product/{productId}/decrease")
    public Result<Void> decreaseQuantity(@PathVariable Long productId, @RequestParam Integer quantity) {
        try {
            inventoryService.decreaseQuantity(productId, quantity);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 检查库存是否充足
     */
    @GetMapping("/product/{productId}/check")
    public Result<Boolean> checkStock(@PathVariable Long productId, @RequestParam Integer requiredQuantity) {
        try {
            boolean hasStock = inventoryService.checkStock(productId, requiredQuantity);
            return Result.success(hasStock);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除库存记录
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteInventory(@PathVariable Long id) {
        try {
            inventoryService.deleteInventory(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
} 