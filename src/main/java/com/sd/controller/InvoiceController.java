package com.sd.controller;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.common.Result;
import com.sd.entity.Invoice;
import com.sd.service.InvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    @GetMapping
    public Result<PageResult<Invoice>> getInvoiceList(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageNum(pageNum);
        pageRequest.setPageSize(pageSize);
        PageResult<Invoice> result = invoiceService.getInvoiceList(keyword, status, customerId, pageRequest);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Invoice> getInvoiceById(@PathVariable Long id) {
        Invoice invoice = invoiceService.getInvoiceById(id);
        return Result.success(invoice);
    }

    @PostMapping
    public Result<Invoice> createInvoice(@RequestBody Invoice invoice) {
        Invoice result = invoiceService.createInvoice(invoice);
        return Result.success(result);
    }

    @PutMapping("/{id}")
    public Result<Invoice> updateInvoice(@PathVariable Long id, @RequestBody Invoice invoice) {
        invoice.setId(id);
        Invoice result = invoiceService.updateInvoice(invoice);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteInvoice(id);
        return Result.success();
    }

    @PostMapping("/{id}/upload-image")
    public Result<String> uploadInvoiceImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("请选择要上传的文件");
            }
            String imageUrl = invoiceService.uploadInvoiceImage(id, file);
            return Result.success(imageUrl);
        } catch (Exception e) {
            return Result.error("图片上传失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/issue")
    public Result<Invoice> issueInvoice(@PathVariable Long id) {
        Invoice invoice = invoiceService.issueInvoice(id);
        return Result.success(invoice);
    }

    @PostMapping("/{id}/send")
    public Result<Invoice> sendInvoice(@PathVariable Long id) {
        Invoice invoice = invoiceService.sendInvoice(id);
        return Result.success(invoice);
    }
} 