package com.sd.service.impl;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Inquiry;
import com.sd.entity.InquiryItem;
import com.sd.mapper.InquiryMapper;
import com.sd.mapper.InquiryItemMapper;
import com.sd.service.InquiryService;
import com.sd.service.QuotationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class InquiryServiceImpl implements InquiryService {

    @Autowired
    private InquiryMapper inquiryMapper;
    
    @Autowired
    private InquiryItemMapper inquiryItemMapper;
    
    @Autowired
    private QuotationService quotationService;

    @Override
    public PageResult<Inquiry> getInquiryPage(PageRequest pageRequest, Integer status, Long customerId) {
        String keyword = pageRequest.getKeyword();
        Integer pageNum = pageRequest.getPageNum();
        Integer pageSize = pageRequest.getPageSize();
        
        int offset = (pageNum - 1) * pageSize;
        
        List<Inquiry> inquiries = inquiryMapper.selectPage(keyword, status, customerId, offset, pageSize);
        Long total = inquiryMapper.selectCount(keyword, status, customerId);
        
        // 加载询价明细
        for (Inquiry inquiry : inquiries) {
            List<InquiryItem> items = inquiryItemMapper.selectByInquiryId(inquiry.getId());
            inquiry.setInquiryItems(items);
        }
        
        return new PageResult<>(inquiries, total, pageNum, pageSize);
    }

    @Override
    public Inquiry getInquiryById(Long id) {
        Inquiry inquiry = inquiryMapper.selectById(id);
        if (inquiry != null) {
            List<InquiryItem> items = inquiryItemMapper.selectByInquiryId(id);
            inquiry.setInquiryItems(items);
        }
        return inquiry;
    }

    @Override
    public Inquiry getInquiryByCode(String inquiryCode) {
        return inquiryMapper.selectByInquiryCode(inquiryCode);
    }

    @Override
    @Transactional
    public void createInquiry(Inquiry inquiry) {
        // 生成询价单号
        if (!StringUtils.hasText(inquiry.getInquiryCode())) {
            inquiry.setInquiryCode("INQ" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        
        // 检查询价单号是否已存在
        Inquiry existingInquiry = inquiryMapper.selectByInquiryCode(inquiry.getInquiryCode());
        if (existingInquiry != null) {
            throw new RuntimeException("询价单号已存在");
        }
        
        inquiry.setStatus(1); // 待处理
        inquiry.setCreatedTime(LocalDateTime.now());
        inquiry.setUpdatedTime(LocalDateTime.now());
        
        inquiryMapper.insert(inquiry);
        
        // 保存询价明细
        if (inquiry.getInquiryItems() != null && !inquiry.getInquiryItems().isEmpty()) {
            for (InquiryItem item : inquiry.getInquiryItems()) {
                item.setInquiryId(inquiry.getId());
                inquiryItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional
    public void updateInquiry(Inquiry inquiry) {
        Inquiry existingInquiry = inquiryMapper.selectById(inquiry.getId());
        if (existingInquiry == null) {
            throw new RuntimeException("询价单不存在");
        }
        
        inquiry.setUpdatedTime(LocalDateTime.now());
        inquiryMapper.update(inquiry);
        
        // 更新询价明细
        if (inquiry.getInquiryItems() != null) {
            // 删除原有明细
            inquiryItemMapper.deleteByInquiryId(inquiry.getId());
            
            // 插入新明细
            for (InquiryItem item : inquiry.getInquiryItems()) {
                item.setInquiryId(inquiry.getId());
                inquiryItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional
    public void deleteInquiry(Long id) {
        Inquiry inquiry = inquiryMapper.selectById(id);
        if (inquiry == null) {
            throw new RuntimeException("询价单不存在");
        }
        
        // 删除询价明细
        inquiryItemMapper.deleteByInquiryId(id);
        
        // 删除询价单
        inquiryMapper.deleteById(id);
    }

    @Override
    public void updateInquiryStatus(Long id, Integer status) {
        Inquiry inquiry = inquiryMapper.selectById(id);
        if (inquiry == null) {
            throw new RuntimeException("询价单不存在");
        }
        
        inquiryMapper.updateStatus(id, status);
    }

    @Override
    public List<Inquiry> getInquiriesByCustomerId(Long customerId) {
        return inquiryMapper.selectByCustomerId(customerId);
    }

    @Override
    @Transactional
    public Long convertToQuotation(Long inquiryId) {
        Inquiry inquiry = getInquiryById(inquiryId);
        if (inquiry == null) {
            throw new RuntimeException("询价单不存在");
        }
        
        if (inquiry.getStatus() != 1) {
            throw new RuntimeException("询价单状态不允许转换为报价单");
        }
        
        // 实现报价单创建逻辑
        return quotationService.createQuotationFromInquiry(inquiryId);
    }
} 