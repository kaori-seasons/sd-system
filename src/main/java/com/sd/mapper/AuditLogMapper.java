package com.sd.mapper;

import com.sd.entity.AuditLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface AuditLogMapper {
    
    /**
     * 插入审计日志
     */
    int insert(AuditLog auditLog);
    
    /**
     * 分页查询审计日志
     */
    List<AuditLog> selectPage(@Param("userId") String userId,
                             @Param("operation") String operation,
                             @Param("module") String module,
                             @Param("targetType") String targetType,
                             @Param("startTime") String startTime,
                             @Param("endTime") String endTime,
                             @Param("offset") Integer offset,
                             @Param("limit") Integer limit);
    
    /**
     * 查询审计日志总数
     */
    Long selectCount(@Param("userId") String userId,
                    @Param("operation") String operation,
                    @Param("module") String module,
                    @Param("targetType") String targetType,
                    @Param("startTime") String startTime,
                    @Param("endTime") String endTime);
    
    /**
     * 根据目标ID查询审计日志
     */
    List<AuditLog> selectByTargetId(@Param("targetType") String targetType, @Param("targetId") Long targetId);
} 