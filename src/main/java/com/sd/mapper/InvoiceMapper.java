package com.sd.mapper;

import com.sd.entity.Invoice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface InvoiceMapper {
    int insert(Invoice invoice);
    int update(Invoice invoice);
    int deleteById(Long id);
    Invoice selectById(Long id);
    List<Invoice> selectPage(@Param("keyword") String keyword, @Param("status") Integer status, @Param("customerId") Long customerId, @Param("offset") Integer offset, @Param("limit") Integer limit);
    Long selectCount(@Param("keyword") String keyword, @Param("status") Integer status, @Param("customerId") Long customerId);
} 