package com.sd.mapper;

import com.sd.entity.Payment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface PaymentMapper {
    int insert(Payment payment);
    int update(Payment payment);
    int deleteById(Long id);
    Payment selectById(Long id);
    Payment selectByTransactionId(String transactionId);
    Payment selectByPaymentCode(String paymentCode);
    List<Payment> selectPage(@Param("keyword") String keyword, @Param("paymentStatus") String paymentStatus, @Param("paymentMethod") String paymentMethod, @Param("customerId") Long customerId, @Param("offset") Integer offset, @Param("limit") Integer limit);
    Long selectCount(@Param("keyword") String keyword, @Param("paymentStatus") String paymentStatus, @Param("paymentMethod") String paymentMethod, @Param("customerId") Long customerId);
} 