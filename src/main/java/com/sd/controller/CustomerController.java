package com.sd.controller;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.common.Result;
import com.sd.entity.Customer;
import com.sd.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    /**
     * 分页查询客户列表
     */
    @GetMapping
    public Result<PageResult<Customer>> getCustomerPage(PageRequest pageRequest) {
        try {
            PageResult<Customer> result = customerService.getCustomerPage(pageRequest);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询客户
     */
    @GetMapping("/{id}")
    public Result<Customer> getCustomerById(@PathVariable Long id) {
        try {
            Customer customer = customerService.getCustomerById(id);
            if (customer == null) {
                return Result.error("客户不存在");
            }
            return Result.success(customer);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建客户
     */
    @PostMapping
    public Result<Void> createCustomer(@RequestBody Customer customer) {
        try {
            customerService.createCustomer(customer);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新客户
     */
    @PutMapping("/{id}")
    public Result<Void> updateCustomer(@PathVariable Long id, @RequestBody Customer customer) {
        try {
            customer.setId(id);
            customerService.updateCustomer(customer);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除客户
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteCustomer(@PathVariable Long id) {
        try {
            customerService.deleteCustomer(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询所有客户（用于下拉选择）
     */
    @GetMapping("/all")
    public Result<List<Customer>> getAllCustomers() {
        try {
            List<Customer> customers = customerService.getAllCustomers();
            return Result.success(customers);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
} 