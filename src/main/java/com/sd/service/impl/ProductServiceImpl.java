package com.sd.service.impl;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Product;
import com.sd.mapper.ProductMapper;
import com.sd.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    public PageResult<Product> getProductPage(PageRequest pageRequest) {
        String keyword = pageRequest.getKeyword();
        Integer pageNum = pageRequest.getPageNum();
        Integer pageSize = pageRequest.getPageSize();
        
        int offset = (pageNum - 1) * pageSize;
        
        List<Product> products = productMapper.selectPage(keyword, offset, pageSize);
        Long total = productMapper.selectCount(keyword);
        
        return new PageResult<>(products, total, pageNum, pageSize);
    }

    @Override
    public Product getProductById(Long id) {
        return productMapper.selectById(id);
    }

    @Override
    public Product getProductByCode(String productCode) {
        return productMapper.selectByProductCode(productCode);
    }

    @Override
    @Transactional
    public void createProduct(Product product) {
        // 生成产品编码
        if (!StringUtils.hasText(product.getProductCode())) {
            product.setProductCode("P" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        
        // 检查产品编码是否已存在
        Product existingProduct = productMapper.selectByProductCode(product.getProductCode());
        if (existingProduct != null) {
            throw new RuntimeException("产品编码已存在");
        }
        
        product.setStatus(1);
        product.setCreatedTime(LocalDateTime.now());
        product.setUpdatedTime(LocalDateTime.now());
        
        productMapper.insert(product);
    }

    @Override
    @Transactional
    public void updateProduct(Product product) {
        Product existingProduct = productMapper.selectById(product.getId());
        if (existingProduct == null) {
            throw new RuntimeException("产品不存在");
        }
        
        // 检查产品编码是否重复（排除自己）
        if (StringUtils.hasText(product.getProductCode())) {
            Product duplicateProduct = productMapper.selectByProductCode(product.getProductCode());
            if (duplicateProduct != null && !duplicateProduct.getId().equals(product.getId())) {
                throw new RuntimeException("产品编码已存在");
            }
        }
        
        product.setUpdatedTime(LocalDateTime.now());
        productMapper.update(product);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new RuntimeException("产品不存在");
        }
        
        productMapper.deleteById(id);
    }

    @Override
    public List<Product> getAllProducts() {
        return productMapper.selectAll();
    }
} 