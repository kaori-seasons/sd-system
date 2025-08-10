package com.sd.mapper;

import com.sd.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface InventoryMapper {
    
    /**
     * 分页查询库存列表
     */
    List<Inventory> selectPage(@Param("keyword") String keyword, 
                              @Param("offset") Integer offset, 
                              @Param("limit") Integer limit);
    
    /**
     * 查询库存总数
     */
    Long selectCount(@Param("keyword") String keyword);
    
    /**
     * 根据产品ID查询库存
     */
    Inventory selectByProductId(@Param("productId") Long productId);
    
    /**
     * 根据ID查询库存
     */
    Inventory selectById(@Param("id") Long id);
    
    /**
     * 插入库存
     */
    int insert(Inventory inventory);
    
    /**
     * 更新库存
     */
    int update(Inventory inventory);
    
    /**
     * 更新库存数量
     */
    int updateQuantity(@Param("productId") Long productId, @Param("quantity") Integer quantity);
    
    /**
     * 删除库存
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 统计低库存产品数量
     */
    Long selectLowStockCount(@Param("minQuantity") Integer minQuantity);
    
    /**
     * 计算库存总价值
     */
    BigDecimal selectTotalInventoryValue();
} 