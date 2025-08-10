package com.sd.mapper;

import com.sd.entity.Quotation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface QuotationMapper {
    
    /**
     * 分页查询报价单列表
     */
    List<Quotation> selectPage(@Param("keyword") String keyword, 
                              @Param("status") Integer status,
                              @Param("customerId") Long customerId,
                              @Param("offset") Integer offset, 
                              @Param("limit") Integer limit);
    
    /**
     * 查询报价单总数
     */
    Long selectCount(@Param("keyword") String keyword, 
                    @Param("status") Integer status,
                    @Param("customerId") Long customerId);
    
    /**
     * 根据ID查询报价单
     */
    Quotation selectById(@Param("id") Long id);
    
    /**
     * 根据报价单号查询报价单
     */
    Quotation selectByQuotationCode(@Param("quotationCode") String quotationCode);
    
    /**
     * 插入报价单
     */
    int insert(Quotation quotation);
    
    /**
     * 更新报价单
     */
    int update(Quotation quotation);
    
    /**
     * 删除报价单
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 更新报价单状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 根据客户ID查询报价单
     */
    List<Quotation> selectByCustomerId(@Param("customerId") Long customerId);
    
    /**
     * 根据询价单ID查询报价单
     */
    Quotation selectByInquiryId(@Param("inquiryId") Long inquiryId);
} 