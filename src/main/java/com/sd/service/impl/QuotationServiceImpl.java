package com.sd.service.impl;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Inquiry;
import com.sd.entity.InquiryItem;
import com.sd.entity.Quotation;
import com.sd.entity.QuotationItem;
import com.sd.mapper.InquiryMapper;
import com.sd.mapper.InquiryItemMapper;
import com.sd.mapper.QuotationMapper;
import com.sd.mapper.QuotationItemMapper;
import com.sd.service.QuotationService;
import com.sd.service.OrderService;
import com.sd.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class QuotationServiceImpl implements QuotationService {

    @Autowired
    private QuotationMapper quotationMapper;
    
    @Autowired
    private QuotationItemMapper quotationItemMapper;
    
    @Autowired
    private InquiryMapper inquiryMapper;
    
    @Autowired
    private InquiryItemMapper inquiryItemMapper;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private AuditLogService auditLogService;

    @Override
    public PageResult<Quotation> getQuotationPage(PageRequest pageRequest, Integer status, Long customerId) {
        String keyword = pageRequest.getKeyword();
        Integer pageNum = pageRequest.getPageNum();
        Integer pageSize = pageRequest.getPageSize();
        
        int offset = (pageNum - 1) * pageSize;
        
        List<Quotation> quotations = quotationMapper.selectPage(keyword, status, customerId, offset, pageSize);
        Long total = quotationMapper.selectCount(keyword, status, customerId);
        
        // 加载报价明细
        for (Quotation quotation : quotations) {
            List<QuotationItem> items = quotationItemMapper.selectByQuotationId(quotation.getId());
            quotation.setQuotationItems(items);
        }
        
        return new PageResult<>(quotations, total, pageNum, pageSize);
    }

    @Override
    public Quotation getQuotationById(Long id) {
        Quotation quotation = quotationMapper.selectById(id);
        if (quotation != null) {
            List<QuotationItem> items = quotationItemMapper.selectByQuotationId(id);
            quotation.setQuotationItems(items);
        }
        return quotation;
    }

    @Override
    public Quotation getQuotationByCode(String quotationCode) {
        return quotationMapper.selectByQuotationCode(quotationCode);
    }

    @Override
    @Transactional
    public void createQuotation(Quotation quotation) {
        // 生成报价单号
        if (!StringUtils.hasText(quotation.getQuotationCode())) {
            quotation.setQuotationCode("QT" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        
        // 检查报价单号是否已存在
        Quotation existingQuotation = quotationMapper.selectByQuotationCode(quotation.getQuotationCode());
        if (existingQuotation != null) {
            throw new RuntimeException("报价单号已存在");
        }
        
        quotation.setStatus(1); // 草稿
        quotation.setCreatedTime(LocalDateTime.now());
        quotation.setUpdatedTime(LocalDateTime.now());
        
        // 计算金额
        calculateAmounts(quotation);
        
        quotationMapper.insert(quotation);
        
        // 保存报价明细
        if (quotation.getQuotationItems() != null && !quotation.getQuotationItems().isEmpty()) {
            for (QuotationItem item : quotation.getQuotationItems()) {
                item.setQuotationId(quotation.getId());
                calculateItemAmounts(item);
                quotationItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional
    public void updateQuotation(Quotation quotation) {
        Quotation existingQuotation = quotationMapper.selectById(quotation.getId());
        if (existingQuotation == null) {
            throw new RuntimeException("报价单不存在");
        }
        
        // 只有草稿状态的报价单可以修改
        if (existingQuotation.getStatus() != 1) {
            throw new RuntimeException("只有草稿状态的报价单可以修改");
        }
        
        quotation.setUpdatedTime(LocalDateTime.now());
        
        // 计算金额
        calculateAmounts(quotation);
        
        quotationMapper.update(quotation);
        
        // 更新报价明细
        if (quotation.getQuotationItems() != null) {
            // 删除原有明细
            quotationItemMapper.deleteByQuotationId(quotation.getId());
            
            // 插入新明细
            for (QuotationItem item : quotation.getQuotationItems()) {
                item.setQuotationId(quotation.getId());
                calculateItemAmounts(item);
                quotationItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional
    public void deleteQuotation(Long id) {
        Quotation quotation = quotationMapper.selectById(id);
        if (quotation == null) {
            throw new RuntimeException("报价单不存在");
        }
        
        // 只有草稿状态的报价单可以删除
        if (quotation.getStatus() != 1) {
            throw new RuntimeException("只有草稿状态的报价单可以删除");
        }
        
        // 删除报价明细
        quotationItemMapper.deleteByQuotationId(id);
        
        // 删除报价单
        quotationMapper.deleteById(id);
    }

    @Override
    public void updateQuotationStatus(Long id, Integer status) {
        Quotation quotation = quotationMapper.selectById(id);
        if (quotation == null) {
            throw new RuntimeException("报价单不存在");
        }
        
        quotationMapper.updateStatus(id, status);
    }

    @Override
    public List<Quotation> getQuotationsByCustomerId(Long customerId) {
        return quotationMapper.selectByCustomerId(customerId);
    }

    @Override
    @Transactional
    public Long createQuotationFromInquiry(Long inquiryId) {
        Inquiry inquiry = inquiryMapper.selectById(inquiryId);
        if (inquiry == null) {
            throw new RuntimeException("询价单不存在");
        }
        
        // 检查是否已经创建过报价单
        Quotation existingQuotation = quotationMapper.selectByInquiryId(inquiryId);
        if (existingQuotation != null) {
            throw new RuntimeException("该询价单已创建过报价单");
        }
        
        // 创建报价单
        Quotation quotation = new Quotation();
        quotation.setInquiryId(inquiryId);
        quotation.setCustomerId(inquiry.getCustomerId());
        quotation.setContactId(inquiry.getContactId());
        quotation.setQuotationDate(LocalDate.now());
        quotation.setValidUntil(LocalDate.now().plusDays(30)); // 默认30天有效期
        quotation.setStatus(1); // 草稿
        quotation.setPaymentTerms("月结30天");
        quotation.setDeliveryTerms("FOB");
        
        createQuotation(quotation);
        
        // 复制询价明细到报价明细
        List<InquiryItem> inquiryItems = inquiryItemMapper.selectByInquiryId(inquiryId);
        for (InquiryItem inquiryItem : inquiryItems) {
            QuotationItem quotationItem = new QuotationItem();
            quotationItem.setQuotationId(quotation.getId());
            quotationItem.setProductId(inquiryItem.getProductId());
            quotationItem.setQuantity(inquiryItem.getQuantity());
            quotationItem.setUnitPrice(inquiryItem.getUnitPrice());
            quotationItem.setRemarks(inquiryItem.getRemarks());
            
            calculateItemAmounts(quotationItem);
            quotationItemMapper.insert(quotationItem);
        }
        
        // 更新询价单状态为已报价
        inquiryMapper.updateStatus(inquiryId, 2);
        
        return quotation.getId();
    }

    @Override
    @Transactional
    public Long convertToOrder(Long quotationId) {
        Quotation quotation = getQuotationById(quotationId);
        if (quotation == null) {
            throw new RuntimeException("报价单不存在");
        }
        
        if (quotation.getStatus() != 3) { // 已批准
            throw new RuntimeException("只有已批准的报价单可以转换为订单");
        }
        
        // 实现订单创建逻辑
        Long orderId = orderService.createOrderFromQuotation(quotationId);
        
        // 记录转换日志
        try {
            auditLogService.logAudit(
                "SYSTEM", "SYSTEM", "CONVERT", "QUOTATION", 
                "ORDER", quotationId, quotation.getQuotationCode(), 
                quotation.getStatus().toString(), orderId.toString(), null, "报价单转换为订单"
            );
        } catch (Exception e) {
            // 审计日志记录失败不影响主流程
            System.err.println("审计日志记录失败: " + e.getMessage());
        }
        
        return orderId;
    }

    @Override
    @Transactional
    public void approveQuotation(Long id, String approver, String approvalComments) {
        Quotation quotation = quotationMapper.selectById(id);
        if (quotation == null) {
            throw new RuntimeException("报价单不存在");
        }
        
        if (quotation.getStatus() != 2) { // 待审批
            throw new RuntimeException("只有待审批状态的报价单可以审批");
        }
        
        // 更新状态为已批准
        quotationMapper.updateStatus(id, 3);
        
        // 记录审批日志
        try {
            auditLogService.logAudit(
                approver, approver, "APPROVE", "QUOTATION", 
                "QUOTATION", id, quotation.getQuotationCode(), 
                null, "已批准", null, approvalComments
            );
        } catch (Exception e) {
            // 审计日志记录失败不影响主流程
            System.err.println("审计日志记录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void rejectQuotation(Long id, String rejector, String rejectReason) {
        Quotation quotation = quotationMapper.selectById(id);
        if (quotation == null) {
            throw new RuntimeException("报价单不存在");
        }
        
        if (quotation.getStatus() != 2) { // 待审批
            throw new RuntimeException("只有待审批状态的报价单可以拒绝");
        }
        
        // 更新状态为已拒绝
        quotationMapper.updateStatus(id, 4);
        
        // 记录拒绝日志
        try {
            auditLogService.logAudit(
                rejector, rejector, "REJECT", "QUOTATION", 
                "QUOTATION", id, quotation.getQuotationCode(), 
                null, "已拒绝", null, rejectReason
            );
        } catch (Exception e) {
            // 审计日志记录失败不影响主流程
            System.err.println("审计日志记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 计算报价单总金额
     */
    private void calculateAmounts(Quotation quotation) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        if (quotation.getQuotationItems() != null) {
            for (QuotationItem item : quotation.getQuotationItems()) {
                totalAmount = totalAmount.add(item.getTotalPrice());
            }
        }
        
        quotation.setTotalAmount(totalAmount);
        
        // 计算折扣金额（不存储，只用于计算）
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (quotation.getDiscountRate() != null && quotation.getDiscountRate().compareTo(BigDecimal.ZERO) > 0) {
            discountAmount = totalAmount.multiply(quotation.getDiscountRate());
        }
        
        // 计算最终金额
        quotation.setFinalAmount(totalAmount.subtract(discountAmount));
    }
    
    /**
     * 计算报价明细金额
     */
    private void calculateItemAmounts(QuotationItem item) {
        // 计算总价
        item.setTotalPrice(item.getUnitPrice().multiply(new BigDecimal(item.getQuantity())));
    }
} 