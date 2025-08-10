package com.sd.mapper;

import com.sd.entity.Inquiry;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface InquiryMapper {
    
    /**
     * 分页查询询价单列表
     */
    List<Inquiry> selectPage(@Param("keyword") String keyword, 
                            @Param("status") Integer status,
                            @Param("customerId") Long customerId,
                            @Param("offset") Integer offset, 
                            @Param("limit") Integer limit);
    
    /**
     * 查询询价单总数
     */
    Long selectCount(@Param("keyword") String keyword, 
                    @Param("status") Integer status,
                    @Param("customerId") Long customerId);
    
    /**
     * 根据ID查询询价单
     */
    Inquiry selectById(@Param("id") Long id);
    
    /**
     * 根据询价单号查询询价单
     */
    Inquiry selectByInquiryCode(@Param("inquiryCode") String inquiryCode);
    
    /**
     * 插入询价单
     */
    int insert(Inquiry inquiry);
    
    /**
     * 更新询价单
     */
    int update(Inquiry inquiry);
    
    /**
     * 删除询价单
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 更新询价单状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 根据客户ID查询询价单
     */
    List<Inquiry> selectByCustomerId(@Param("customerId") Long customerId);
} 