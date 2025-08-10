package com.sd.service;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Customer;
import java.util.List;

public interface CustomerService {
    
    /**
     * 分页查询客户列表
     */
    PageResult<Customer> getCustomerPage(PageRequest pageRequest);
    
    /**
     * 根据ID查询客户
     */
    Customer getCustomerById(Long id);
    
    /**
     * 根据客户编码查询客户
     */
    Customer getCustomerByCode(String customerCode);
    
    /**
     * 创建客户
     */
    void createCustomer(Customer customer);
    
    /**
     * 更新客户
     */
    void updateCustomer(Customer customer);
    
    /**
     * 删除客户
     */
    void deleteCustomer(Long id);
    
    /**
     * 查询所有客户（用于下拉选择）
     */
    List<Customer> getAllCustomers();
} 