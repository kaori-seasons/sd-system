package com.sd.controller;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.common.Result;
import com.sd.entity.Inquiry;
import com.sd.service.InquiryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inquiries")
@CrossOrigin
public class InquiryController {

    @Autowired
    private InquiryService inquiryService;

    /**
     * 分页查询询价单列表
     */
    @GetMapping
    public Result<PageResult<Inquiry>> getInquiryPage(
            PageRequest pageRequest,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long customerId) {
        try {
            PageResult<Inquiry> result = inquiryService.getInquiryPage(pageRequest, status, customerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询询价单
     */
    @GetMapping("/{id}")
    public Result<Inquiry> getInquiryById(@PathVariable Long id) {
        try {
            Inquiry inquiry = inquiryService.getInquiryById(id);
            if (inquiry == null) {
                return Result.error("询价单不存在");
            }
            return Result.success(inquiry);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建询价单
     */
    @PostMapping
    public Result<Void> createInquiry(@RequestBody Inquiry inquiry) {
        try {
            inquiryService.createInquiry(inquiry);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新询价单
     */
    @PutMapping("/{id}")
    public Result<Void> updateInquiry(@PathVariable Long id, @RequestBody Inquiry inquiry) {
        try {
            inquiry.setId(id);
            inquiryService.updateInquiry(inquiry);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除询价单
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteInquiry(@PathVariable Long id) {
        try {
            inquiryService.deleteInquiry(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新询价单状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateInquiryStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            inquiryService.updateInquiryStatus(id, status);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据客户ID查询询价单
     */
    @GetMapping("/customer/{customerId}")
    public Result<List<Inquiry>> getInquiriesByCustomerId(@PathVariable Long customerId) {
        try {
            List<Inquiry> inquiries = inquiryService.getInquiriesByCustomerId(customerId);
            return Result.success(inquiries);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 将询价单转换为报价单
     */
    @PostMapping("/{id}/convert-to-quotation")
    public Result<Long> convertToQuotation(@PathVariable Long id) {
        try {
            Long quotationId = inquiryService.convertToQuotation(id);
            return Result.success(quotationId);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
} 