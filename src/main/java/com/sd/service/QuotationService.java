package com.sd.service;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Quotation;
import java.util.List;

public interface QuotationService {
    
    /**
     * 分页查询报价单列表
     */
    PageResult<Quotation> getQuotationPage(PageRequest pageRequest, Integer status, Long customerId);
    
    /**
     * 根据ID查询报价单
     */
    Quotation getQuotationById(Long id);
    
    /**
     * 根据报价单号查询报价单
     */
    Quotation getQuotationByCode(String quotationCode);
    
    /**
     * 创建报价单
     */
    void createQuotation(Quotation quotation);
    
    /**
     * 更新报价单
     */
    void updateQuotation(Quotation quotation);
    
    /**
     * 删除报价单
     */
    void deleteQuotation(Long id);
    
    /**
     * 更新报价单状态
     */
    void updateQuotationStatus(Long id, Integer status);
    
    /**
     * 根据客户ID查询报价单
     */
    List<Quotation> getQuotationsByCustomerId(Long customerId);
    
    /**
     * 根据询价单ID创建报价单
     */
    Long createQuotationFromInquiry(Long inquiryId);
    
    /**
     * 将报价单转换为订单
     */
    Long convertToOrder(Long quotationId);
    
    /**
     * 审批报价单
     */
    void approveQuotation(Long id, String approver, String approvalComments);
    
    /**
     * 拒绝报价单
     */
    void rejectQuotation(Long id, String rejector, String rejectReason);
} 