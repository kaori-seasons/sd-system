package com.sd.service;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Invoice;
import org.springframework.web.multipart.MultipartFile;

public interface InvoiceService {
    PageResult<Invoice> getInvoiceList(String keyword, Integer status, Long customerId, PageRequest pageRequest);
    Invoice getInvoiceById(Long id);
    Invoice createInvoice(Invoice invoice);
    Invoice updateInvoice(Invoice invoice);
    void deleteInvoice(Long id);
    String uploadInvoiceImage(Long invoiceId, MultipartFile file);
    Invoice issueInvoice(Long id);
    Invoice sendInvoice(Long id);
} 