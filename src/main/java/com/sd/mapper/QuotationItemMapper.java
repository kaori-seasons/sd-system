package com.sd.mapper;

import com.sd.entity.QuotationItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface QuotationItemMapper {
    
    /**
     * 根据报价单ID查询明细
     */
    List<QuotationItem> selectByQuotationId(@Param("quotationId") Long quotationId);
    
    /**
     * 根据ID查询明细
     */
    QuotationItem selectById(@Param("id") Long id);
    
    /**
     * 插入明细
     */
    int insert(QuotationItem item);
    
    /**
     * 更新明细
     */
    int update(QuotationItem item);
    
    /**
     * 删除明细
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据报价单ID删除所有明细
     */
    int deleteByQuotationId(@Param("quotationId") Long quotationId);
} 