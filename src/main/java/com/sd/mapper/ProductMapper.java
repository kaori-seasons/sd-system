package com.sd.mapper;

import com.sd.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ProductMapper {
    
    /**
     * 分页查询产品列表
     */
    List<Product> selectPage(@Param("keyword") String keyword, 
                            @Param("offset") Integer offset, 
                            @Param("limit") Integer limit);
    
    /**
     * 查询产品总数
     */
    Long selectCount(@Param("keyword") String keyword);
    
    /**
     * 根据ID查询产品
     */
    Product selectById(@Param("id") Long id);
    
    /**
     * 根据产品编码查询产品
     */
    Product selectByProductCode(@Param("productCode") String productCode);
    
    /**
     * 插入产品
     */
    int insert(Product product);
    
    /**
     * 更新产品
     */
    int update(Product product);
    
    /**
     * 删除产品
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 查询所有产品（用于下拉选择）
     */
    List<Product> selectAll();
    
    /**
     * 统计有库存的产品数量
     */
    Long selectStockProductCount();
    
    /**
     * 统计热销产品数量（被询价或报价次数最多的产品）
     */
    Long selectHotProductCount();
} 