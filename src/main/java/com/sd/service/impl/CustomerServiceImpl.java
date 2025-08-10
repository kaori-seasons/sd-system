package com.sd.service.impl;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.Customer;
import com.sd.mapper.CustomerMapper;
import com.sd.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerMapper customerMapper;

    @Override
    public PageResult<Customer> getCustomerPage(PageRequest pageRequest) {
        String keyword = pageRequest.getKeyword();
        Integer pageNum = pageRequest.getPageNum();
        Integer pageSize = pageRequest.getPageSize();
        
        int offset = (pageNum - 1) * pageSize;
        
        List<Customer> customers = customerMapper.selectPage(keyword, offset, pageSize);
        Long total = customerMapper.selectCount(keyword);
        
        return new PageResult<>(customers, total, pageNum, pageSize);
    }

    @Override
    public Customer getCustomerById(Long id) {
        return customerMapper.selectById(id);
    }

    @Override
    public Customer getCustomerByCode(String customerCode) {
        return customerMapper.selectByCustomerCode(customerCode);
    }

    @Override
    @Transactional
    public void createCustomer(Customer customer) {
        // 生成客户编码
        if (!StringUtils.hasText(customer.getCustomerCode())) {
            customer.setCustomerCode("C" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        
        // 检查客户编码是否已存在
        Customer existingCustomer = customerMapper.selectByCustomerCode(customer.getCustomerCode());
        if (existingCustomer != null) {
            throw new RuntimeException("客户编码已存在");
        }
        
        customer.setStatus(1);
        customer.setCreatedTime(LocalDateTime.now());
        customer.setUpdatedTime(LocalDateTime.now());
        
        customerMapper.insert(customer);
    }

    @Override
    @Transactional
    public void updateCustomer(Customer customer) {
        Customer existingCustomer = customerMapper.selectById(customer.getId());
        if (existingCustomer == null) {
            throw new RuntimeException("客户不存在");
        }
        
        // 检查客户编码是否重复（排除自己）
        if (StringUtils.hasText(customer.getCustomerCode())) {
            Customer duplicateCustomer = customerMapper.selectByCustomerCode(customer.getCustomerCode());
            if (duplicateCustomer != null && !duplicateCustomer.getId().equals(customer.getId())) {
                throw new RuntimeException("客户编码已存在");
            }
        }
        
        customer.setUpdatedTime(LocalDateTime.now());
        customerMapper.update(customer);
    }

    @Override
    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new RuntimeException("客户不存在");
        }
        
        customerMapper.deleteById(id);
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerMapper.selectAll();
    }
} 