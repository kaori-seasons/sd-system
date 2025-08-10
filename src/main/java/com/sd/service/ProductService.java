package com.sd.service;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Product;
import java.util.List;

public interface ProductService {
    
    /**
     * 分页查询产品列表
     */
    PageResult<Product> getProductPage(PageRequest pageRequest);
    
    /**
     * 根据ID查询产品
     */
    Product getProductById(Long id);
    
    /**
     * 根据产品编码查询产品
     */
    Product getProductByCode(String productCode);
    
    /**
     * 创建产品
     */
    void createProduct(Product product);
    
    /**
     * 更新产品
     */
    void updateProduct(Product product);
    
    /**
     * 删除产品
     */
    void deleteProduct(Long id);
    
    /**
     * 查询所有产品（用于下拉选择）
     */
    List<Product> getAllProducts();
} 