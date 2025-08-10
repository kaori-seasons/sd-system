package com.sd.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReportService {
    
    /**
     * 销售统计报表
     */
    Map<String, Object> getSalesReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * 客户统计报表
     */
    Map<String, Object> getCustomerReport();
    
    /**
     * 产品统计报表
     */
    Map<String, Object> getProductReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * 库存统计报表
     */
    Map<String, Object> getInventoryReport();
    
    /**
     * 询价转化率统计
     */
    Map<String, Object> getInquiryConversionReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * 报价成功率统计
     */
    Map<String, Object> getQuotationSuccessReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * 收入统计
     */
    Map<String, Object> getRevenueReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * 获取仪表板数据
     */
    Map<String, Object> getDashboardData();
} 