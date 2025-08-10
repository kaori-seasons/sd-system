package com.sd.service;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Inquiry;
import java.util.List;

public interface InquiryService {
    
    /**
     * 分页查询询价单列表
     */
    PageResult<Inquiry> getInquiryPage(PageRequest pageRequest, Integer status, Long customerId);
    
    /**
     * 根据ID查询询价单
     */
    Inquiry getInquiryById(Long id);
    
    /**
     * 根据询价单号查询询价单
     */
    Inquiry getInquiryByCode(String inquiryCode);
    
    /**
     * 创建询价单
     */
    void createInquiry(Inquiry inquiry);
    
    /**
     * 更新询价单
     */
    void updateInquiry(Inquiry inquiry);
    
    /**
     * 删除询价单
     */
    void deleteInquiry(Long id);
    
    /**
     * 更新询价单状态
     */
    void updateInquiryStatus(Long id, Integer status);
    
    /**
     * 根据客户ID查询询价单
     */
    List<Inquiry> getInquiriesByCustomerId(Long customerId);
    
    /**
     * 将询价单转换为报价单
     */
    Long convertToQuotation(Long inquiryId);
} 