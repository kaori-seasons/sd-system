package com.sd.controller;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.common.Result;
import com.sd.entity.Quotation;
import com.sd.service.QuotationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quotations")
@CrossOrigin
public class QuotationController {

    @Autowired
    private QuotationService quotationService;

    /**
     * 分页查询报价单列表
     */
    @GetMapping
    public Result<PageResult<Quotation>> getQuotationPage(
            PageRequest pageRequest,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long customerId) {
        try {
            PageResult<Quotation> result = quotationService.getQuotationPage(pageRequest, status, customerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询报价单
     */
    @GetMapping("/{id}")
    public Result<Quotation> getQuotationById(@PathVariable Long id) {
        try {
            Quotation quotation = quotationService.getQuotationById(id);
            if (quotation == null) {
                return Result.error("报价单不存在");
            }
            return Result.success(quotation);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建报价单
     */
    @PostMapping
    public Result<Void> createQuotation(@RequestBody Quotation quotation) {
        try {
            quotationService.createQuotation(quotation);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新报价单
     */
    @PutMapping("/{id}")
    public Result<Void> updateQuotation(@PathVariable Long id, @RequestBody Quotation quotation) {
        try {
            quotation.setId(id);
            quotationService.updateQuotation(quotation);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除报价单
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteQuotation(@PathVariable Long id) {
        try {
            quotationService.deleteQuotation(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新报价单状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateQuotationStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            quotationService.updateQuotationStatus(id, status);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据客户ID查询报价单
     */
    @GetMapping("/customer/{customerId}")
    public Result<List<Quotation>> getQuotationsByCustomerId(@PathVariable Long customerId) {
        try {
            List<Quotation> quotations = quotationService.getQuotationsByCustomerId(customerId);
            return Result.success(quotations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据询价单ID创建报价单
     */
    @PostMapping("/from-inquiry/{inquiryId}")
    public Result<Long> createQuotationFromInquiry(@PathVariable Long inquiryId) {
        try {
            Long quotationId = quotationService.createQuotationFromInquiry(inquiryId);
            return Result.success(quotationId);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 将报价单转换为订单
     */
    @PostMapping("/{id}/convert-to-order")
    public Result<Long> convertToOrder(@PathVariable Long id) {
        try {
            Long orderId = quotationService.convertToOrder(id);
            return Result.success(orderId);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 审批报价单
     */
    @PostMapping("/{id}/approve")
    public Result<Void> approveQuotation(@PathVariable Long id, 
                                       @RequestParam String approver,
                                       @RequestParam(required = false) String approvalComments) {
        try {
            quotationService.approveQuotation(id, approver, approvalComments);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 拒绝报价单
     */
    @PostMapping("/{id}/reject")
    public Result<Void> rejectQuotation(@PathVariable Long id, 
                                      @RequestParam String rejector,
                                      @RequestParam String rejectReason) {
        try {
            quotationService.rejectQuotation(id, rejector, rejectReason);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
} 