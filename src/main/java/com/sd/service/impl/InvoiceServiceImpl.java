package com.sd.service.impl;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Invoice;
import com.sd.mapper.InvoiceMapper;
import com.sd.service.InvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class InvoiceServiceImpl implements InvoiceService {

    @Autowired
    private InvoiceMapper invoiceMapper;

    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/invoices/";

    @Override
    public PageResult<Invoice> getInvoiceList(String keyword, Integer status, Long customerId, PageRequest pageRequest) {
        int offset = (pageRequest.getPageNum() - 1) * pageRequest.getPageSize();
        List<Invoice> records = invoiceMapper.selectPage(keyword, status, customerId, offset, pageRequest.getPageSize());
        long total = invoiceMapper.selectCount(keyword, status, customerId);
        return new PageResult<>(records, total, pageRequest.getPageNum(), pageRequest.getPageSize());
    }

    @Override
    public Invoice getInvoiceById(Long id) {
        return invoiceMapper.selectById(id);
    }

    @Override
    public Invoice createInvoice(Invoice invoice) {
        // 设置默认值
        if (invoice.getStatus() == null) {
            invoice.setStatus(0); // 草稿状态
        }
        if (invoice.getTaxRate() == null) {
            invoice.setTaxRate(new BigDecimal("0.13")); // 默认税率13%
        }
        
        // 计算税额和最终金额
        if (invoice.getTotalAmount() != null && invoice.getTaxRate() != null) {
            BigDecimal taxAmount = invoice.getTotalAmount().multiply(invoice.getTaxRate());
            invoice.setTaxAmount(taxAmount);
            invoice.setTotalWithTax(invoice.getTotalAmount().add(taxAmount));
            invoice.setFinalAmount(invoice.getTotalAmount().add(taxAmount));
        }
        
        invoice.setCreatedTime(LocalDateTime.now());
        invoice.setUpdatedTime(LocalDateTime.now());
        invoiceMapper.insert(invoice);
        return invoice;
    }

    @Override
    public Invoice updateInvoice(Invoice invoice) {
        // 重新计算税额和最终金额
        if (invoice.getTotalAmount() != null && invoice.getTaxRate() != null) {
            BigDecimal taxAmount = invoice.getTotalAmount().multiply(invoice.getTaxRate());
            invoice.setTaxAmount(taxAmount);
            invoice.setTotalWithTax(invoice.getTotalAmount().add(taxAmount));
            invoice.setFinalAmount(invoice.getTotalAmount().add(taxAmount));
        }
        
        invoice.setUpdatedTime(LocalDateTime.now());
        invoiceMapper.update(invoice);
        return invoice;
    }

    @Override
    public void deleteInvoice(Long id) {
        invoiceMapper.deleteById(id);
    }

    @Override
    public String uploadInvoiceImage(Long invoiceId, MultipartFile file) {
        System.out.println("开始上传发票图片，发票ID: " + invoiceId + ", 文件名: " + file.getOriginalFilename());
        try {
            // 验证文件大小（最大2MB）
            if (file.getSize() > 2 * 1024 * 1024) {
                throw new RuntimeException("文件大小不能超过2MB");
            }

            // 验证文件类型
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                throw new RuntimeException("文件名不能为空");
            }
            
            // 检查文件扩展名
            if (!originalFilename.contains(".")) {
                throw new RuntimeException("文件必须有扩展名");
            }
            
            String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
            if (!extension.equals(".jpg") && !extension.equals(".jpeg") && !extension.equals(".png") && !extension.equals(".gif")) {
                throw new RuntimeException("只支持JPG、JPEG、PNG、GIF格式的图片");
            }
            
            // 验证文件内容类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new RuntimeException("文件必须是图片格式");
            }

            // 创建上传目录
            File uploadDir = new File(UPLOAD_DIR);
            System.out.println("上传目录路径: " + uploadDir.getAbsolutePath());
            if (!uploadDir.exists()) {
                boolean created = uploadDir.mkdirs();
                System.out.println("创建上传目录结果: " + created);
            }

            // 生成唯一文件名
            String filename = UUID.randomUUID().toString() + extension;
            
            // 保存文件
            File destFile = new File(uploadDir, filename);
            System.out.println("保存文件到: " + destFile.getAbsolutePath());
            file.transferTo(destFile);
            System.out.println("文件保存成功");

            // 生成图片URL
            String imageUrl = "/uploads/invoices/" + filename;
            System.out.println("生成图片URL: " + imageUrl);

            // 更新发票记录，保存图片URL
            Invoice invoice = invoiceMapper.selectById(invoiceId);
            if (invoice != null) {
                invoice.setImageUrl(imageUrl);
                invoice.setUpdatedTime(LocalDateTime.now());
                invoiceMapper.update(invoice);
            }

            return imageUrl;
        } catch (IOException e) {
            throw new RuntimeException("图片上传失败", e);
        }
    }

    @Override
    public Invoice issueInvoice(Long id) {
        Invoice invoice = invoiceMapper.selectById(id);
        if (invoice != null) {
            invoice.setStatus(1); // 已开具
            invoice.setUpdatedTime(LocalDateTime.now());
            invoiceMapper.update(invoice);
        }
        return invoice;
    }

    @Override
    public Invoice sendInvoice(Long id) {
        Invoice invoice = invoiceMapper.selectById(id);
        if (invoice != null) {
            invoice.setStatus(2); // 已发送
            invoice.setUpdatedTime(LocalDateTime.now());
            invoiceMapper.update(invoice);
        }
        return invoice;
    }
} 