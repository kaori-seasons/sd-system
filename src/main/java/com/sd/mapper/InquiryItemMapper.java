package com.sd.mapper;

import com.sd.entity.InquiryItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface InquiryItemMapper {
    
    /**
     * 根据询价单ID查询明细
     */
    List<InquiryItem> selectByInquiryId(@Param("inquiryId") Long inquiryId);
    
    /**
     * 根据ID查询明细
     */
    InquiryItem selectById(@Param("id") Long id);
    
    /**
     * 插入明细
     */
    int insert(InquiryItem item);
    
    /**
     * 更新明细
     */
    int update(InquiryItem item);
    
    /**
     * 删除明细
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据询价单ID删除所有明细
     */
    int deleteByInquiryId(@Param("inquiryId") Long inquiryId);
} 