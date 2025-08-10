package com.sd.service;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Inventory;

public interface InventoryService {
    
    /**
     * 分页查询库存列表
     */
    PageResult<Inventory> getInventoryPage(PageRequest pageRequest);
    
    /**
     * 根据产品ID查询库存
     */
    Inventory getInventoryByProductId(Long productId);
    
    /**
     * 根据ID查询库存
     */
    Inventory getInventoryById(Long id);
    
    /**
     * 创建库存记录
     */
    void createInventory(Inventory inventory);
    
    /**
     * 更新库存
     */
    void updateInventory(Inventory inventory);
    
    /**
     * 更新库存数量
     */
    void updateQuantity(Long productId, Integer quantity);
    
    /**
     * 增加库存
     */
    void increaseQuantity(Long productId, Integer quantity);
    
    /**
     * 减少库存
     */
    void decreaseQuantity(Long productId, Integer quantity);
    
    /**
     * 检查库存是否充足
     */
    boolean checkStock(Long productId, Integer requiredQuantity);
    
    /**
     * 删除库存记录
     */
    void deleteInventory(Long id);
} 