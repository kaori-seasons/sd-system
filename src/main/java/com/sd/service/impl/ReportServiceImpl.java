package com.sd.service.impl;

import com.sd.mapper.CustomerMapper;
import com.sd.mapper.InquiryMapper;
import com.sd.mapper.InventoryMapper;
import com.sd.mapper.ProductMapper;
import com.sd.mapper.QuotationMapper;
import com.sd.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private CustomerMapper customerMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private InventoryMapper inventoryMapper;
    
    @Autowired
    private InquiryMapper inquiryMapper;
    
    @Autowired
    private QuotationMapper quotationMapper;

    @Override
    public Map<String, Object> getSalesReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();
        
        // 统计销售数据
        // 这里需要等订单模块实现后再完善，暂时返回模拟数据
        // 后续可以通过OrderMapper实现真实的销售统计
        report.put("totalSales", new BigDecimal("125000.00"));
        report.put("totalOrders", 25);
        report.put("averageOrderValue", new BigDecimal("5000.00"));
        report.put("topCustomers", new Object[0]);
        report.put("topProducts", new Object[0]);
        
        return report;
    }

    @Override
    public Map<String, Object> getCustomerReport() {
        Map<String, Object> report = new HashMap<>();
        
        // 统计客户总数
        Long totalCustomers = customerMapper.selectCount(null);
        report.put("totalCustomers", totalCustomers);
        
        // 统计活跃客户（有询价或报价的客户）
        Long activeCustomers = customerMapper.selectActiveCustomerCount();
        report.put("activeCustomers", activeCustomers != null ? activeCustomers : 0);
        
        // 统计新增客户（本月新增）
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        Long newCustomers = customerMapper.selectNewCustomerCount(
            startOfMonth.toString(), now.toString()
        );
        report.put("newCustomers", newCustomers != null ? newCustomers : 0);
        
        return report;
    }

    @Override
    public Map<String, Object> getProductReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();
        
        // 统计产品总数
        Long totalProducts = productMapper.selectCount(null);
        report.put("totalProducts", totalProducts);
        
        // 统计库存产品
        Long stockProducts = productMapper.selectStockProductCount();
        report.put("stockProducts", stockProducts != null ? stockProducts : 0);
        
        // 统计热销产品
        Long hotProducts = productMapper.selectHotProductCount();
        report.put("hotProducts", hotProducts != null ? hotProducts : 0);
        
        return report;
    }

    @Override
    public Map<String, Object> getInventoryReport() {
        Map<String, Object> report = new HashMap<>();
        
        // 统计库存总价值
        BigDecimal totalInventoryValue = inventoryMapper.selectTotalInventoryValue();
        report.put("totalInventoryValue", totalInventoryValue != null ? totalInventoryValue : BigDecimal.ZERO);
        
        // 统计低库存产品
        Long lowStockProducts = inventoryMapper.selectLowStockCount(10); // 库存少于10个的产品
        report.put("lowStockProducts", lowStockProducts != null ? lowStockProducts : 0);
        
        // 统计库存周转率（简化计算：本月出库数量 / 平均库存）
        BigDecimal turnoverRate = new BigDecimal("2.5"); // 暂时使用模拟数据，后续可以完善
        report.put("turnoverRate", turnoverRate);
        
        return report;
    }

    @Override
    public Map<String, Object> getInquiryConversionReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();
        
        // 统计询价总数
        Long totalInquiries = inquiryMapper.selectCount(null, null, null);
        report.put("totalInquiries", totalInquiries);
        
        // 统计已报价的询价数
        Long quotedInquiries = inquiryMapper.selectCount(null, 2, null);
        report.put("quotedInquiries", quotedInquiries);
        
        // 计算转化率
        if (totalInquiries > 0) {
            BigDecimal conversionRate = new BigDecimal(quotedInquiries)
                    .divide(new BigDecimal(totalInquiries), 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(new BigDecimal("100"));
            report.put("conversionRate", conversionRate);
        } else {
            report.put("conversionRate", BigDecimal.ZERO);
        }
        
        return report;
    }

    @Override
    public Map<String, Object> getQuotationSuccessReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();
        
        // 统计报价单总数
        Long totalQuotations = quotationMapper.selectCount(null, null, null);
        report.put("totalQuotations", totalQuotations);
        
        // 统计已接受的报价单数
        Long acceptedQuotations = quotationMapper.selectCount(null, 3, null); // 假设3是已接受状态
        report.put("acceptedQuotations", acceptedQuotations);
        
        // 计算成功率
        if (totalQuotations > 0) {
            BigDecimal successRate = new BigDecimal(acceptedQuotations)
                    .divide(new BigDecimal(totalQuotations), 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(new BigDecimal("100"));
            report.put("successRate", successRate);
        } else {
            report.put("successRate", BigDecimal.ZERO);
        }
        
        return report;
    }

    @Override
    public Map<String, Object> getRevenueReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();
        
        // 收入统计逻辑
        // 这里需要等订单和发票模块实现后再完善，暂时返回模拟数据
        // 后续可以通过OrderMapper和InvoiceMapper实现真实的收入统计
        report.put("totalRevenue", new BigDecimal("125000.00"));
        report.put("monthlyRevenue", new Object[0]);
        report.put("revenueByCustomer", new Object[0]);
        report.put("revenueByProduct", new Object[0]);
        
        return report;
    }

    @Override
    public Map<String, Object> getDashboardData() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // 获取各种统计数据
        dashboard.put("customerReport", getCustomerReport());
        dashboard.put("inquiryConversionReport", getInquiryConversionReport(null, null));
        dashboard.put("quotationSuccessReport", getQuotationSuccessReport(null, null));
        dashboard.put("inventoryReport", getInventoryReport());
        
        // 添加实时数据
        dashboard.put("todayInquiries", 0);
        dashboard.put("todayQuotations", 0);
        dashboard.put("pendingApprovals", 0);
        dashboard.put("lowStockProducts", 0);
        
        return dashboard;
    }
} 