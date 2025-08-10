package com.sd.service.impl;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Inventory;
import com.sd.mapper.InventoryMapper;
import com.sd.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventoryServiceImpl implements InventoryService {

    @Autowired
    private InventoryMapper inventoryMapper;

    @Override
    public PageResult<Inventory> getInventoryPage(PageRequest pageRequest) {
        String keyword = pageRequest.getKeyword();
        Integer pageNum = pageRequest.getPageNum();
        Integer pageSize = pageRequest.getPageSize();
        
        int offset = (pageNum - 1) * pageSize;
        
        List<Inventory> inventories = inventoryMapper.selectPage(keyword, offset, pageSize);
        Long total = inventoryMapper.selectCount(keyword);
        
        return new PageResult<>(inventories, total, pageNum, pageSize);
    }

    @Override
    public Inventory getInventoryByProductId(Long productId) {
        return inventoryMapper.selectByProductId(productId);
    }

    @Override
    public Inventory getInventoryById(Long id) {
        return inventoryMapper.selectById(id);
    }

    @Override
    @Transactional
    public void createInventory(Inventory inventory) {
        // 检查是否已存在库存记录
        Inventory existingInventory = inventoryMapper.selectByProductId(inventory.getProductId());
        if (existingInventory != null) {
            throw new RuntimeException("该产品已存在库存记录");
        }
        
        inventory.setCreatedTime(LocalDateTime.now());
        inventory.setUpdatedTime(LocalDateTime.now());
        
        inventoryMapper.insert(inventory);
    }

    @Override
    @Transactional
    public void updateInventory(Inventory inventory) {
        Inventory existingInventory = inventoryMapper.selectById(inventory.getId());
        if (existingInventory == null) {
            throw new RuntimeException("库存记录不存在");
        }
        
        inventory.setUpdatedTime(LocalDateTime.now());
        inventoryMapper.update(inventory);
    }

    @Override
    @Transactional
    public void updateQuantity(Long productId, Integer quantity) {
        if (quantity < 0) {
            throw new RuntimeException("库存数量不能为负数");
        }
        
        inventoryMapper.updateQuantity(productId, quantity);
    }

    @Override
    @Transactional
    public void increaseQuantity(Long productId, Integer quantity) {
        if (quantity <= 0) {
            throw new RuntimeException("增加数量必须大于0");
        }
        
        Inventory inventory = inventoryMapper.selectByProductId(productId);
        if (inventory == null) {
            throw new RuntimeException("库存记录不存在");
        }
        
        int newQuantity = inventory.getQuantity() + quantity;
        inventoryMapper.updateQuantity(productId, newQuantity);
    }

    @Override
    @Transactional
    public void decreaseQuantity(Long productId, Integer quantity) {
        if (quantity <= 0) {
            throw new RuntimeException("减少数量必须大于0");
        }
        
        Inventory inventory = inventoryMapper.selectByProductId(productId);
        if (inventory == null) {
            throw new RuntimeException("库存记录不存在");
        }
        
        if (inventory.getQuantity() < quantity) {
            throw new RuntimeException("库存不足");
        }
        
        int newQuantity = inventory.getQuantity() - quantity;
        inventoryMapper.updateQuantity(productId, newQuantity);
    }

    @Override
    public boolean checkStock(Long productId, Integer requiredQuantity) {
        Inventory inventory = inventoryMapper.selectByProductId(productId);
        if (inventory == null) {
            return false;
        }
        
        return inventory.getQuantity() >= requiredQuantity;
    }

    @Override
    @Transactional
    public void deleteInventory(Long id) {
        Inventory inventory = inventoryMapper.selectById(id);
        if (inventory == null) {
            throw new RuntimeException("库存记录不存在");
        }
        
        inventoryMapper.deleteById(id);
    }
} 