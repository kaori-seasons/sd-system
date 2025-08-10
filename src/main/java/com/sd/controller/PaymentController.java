package com.sd.controller;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.common.Result;
import com.sd.entity.Payment;
import com.sd.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @GetMapping
    public Result<PageResult<Payment>> getPaymentList(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(required = false) Long customerId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageNum(pageNum);
        pageRequest.setPageSize(pageSize);
        PageResult<Payment> result = paymentService.getPaymentList(keyword, paymentStatus, paymentMethod, customerId, pageRequest);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Payment> getPaymentById(@PathVariable Long id) {
        Payment payment = paymentService.getPaymentById(id);
        return Result.success(payment);
    }

    @PostMapping
    public Result<Payment> createPayment(@RequestBody Payment payment) {
        Payment result = paymentService.createPayment(payment);
        return Result.success(result);
    }

    @PutMapping("/{id}")
    public Result<Payment> updatePayment(@PathVariable Long id, @RequestBody Payment payment) {
        payment.setId(id);
        Payment result = paymentService.updatePayment(payment);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePayment(@PathVariable Long id) {
        paymentService.deletePayment(id);
        return Result.success();
    }

    @PostMapping("/create-order")
    public Result<Map<String, Object>> createPaymentOrder(@RequestBody Payment payment) {
        Map<String, Object> result = paymentService.createPaymentOrder(payment);
        return Result.success(result);
    }

    @PostMapping("/callback/{paymentMethod}")
    public Result<Boolean> handlePaymentCallback(@PathVariable String paymentMethod, @RequestParam Map<String, String> callbackData) {
        boolean success = paymentService.handlePaymentCallback(paymentMethod, callbackData);
        return Result.success(success);
    }

    @GetMapping("/{id}/status")
    public Result<Map<String, Object>> queryPaymentStatus(@PathVariable Long id) {
        Map<String, Object> result = paymentService.queryPaymentStatus(id);
        return Result.success(result);
    }

    @PostMapping("/{id}/update-status")
    public Result<Payment> updatePaymentStatus(@PathVariable Long id, @RequestParam String status) {
        Payment payment = paymentService.updatePaymentStatus(id, status);
        return Result.success(payment);
    }
} 