package com.sd.service;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.entity.AuditLog;
import com.sd.mapper.AuditLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditLogService {
    
    @Autowired
    private AuditLogMapper auditLogMapper;
    
    /**
     * 记录审计日志
     */
    public void logAudit(String userId, String username, String operation, String module,
                        String targetType, Long targetId, String targetCode,
                        String oldValue, String newValue, HttpServletRequest request, String remarks) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUserId(userId);
        auditLog.setUsername(username);
        auditLog.setOperation(operation);
        auditLog.setModule(module);
        auditLog.setTargetType(targetType);
        auditLog.setTargetId(targetId);
        auditLog.setTargetCode(targetCode);
        auditLog.setOldValue(oldValue);
        auditLog.setNewValue(newValue);
        auditLog.setIpAddress(getClientIpAddress(request));
        auditLog.setUserAgent(request.getHeader("User-Agent"));
        auditLog.setCreateTime(LocalDateTime.now());
        auditLog.setRemarks(remarks);
        
        auditLogMapper.insert(auditLog);
    }
    
    /**
     * 分页查询审计日志
     */
    public PageResult<AuditLog> getAuditLogPage(PageRequest pageRequest, String userId,
                                               String operation, String module, String targetType,
                                               String startTime, String endTime) {
        Integer pageNum = pageRequest.getPageNum();
        Integer pageSize = pageRequest.getPageSize();
        int offset = (pageNum - 1) * pageSize;
        
        List<AuditLog> logs = auditLogMapper.selectPage(userId, operation, module, targetType,
                                                       startTime, endTime, offset, pageSize);
        Long total = auditLogMapper.selectCount(userId, operation, module, targetType,
                                               startTime, endTime);
        
        return new PageResult<>(logs, total, pageNum, pageSize);
    }
    
    /**
     * 根据目标ID查询审计日志
     */
    public List<AuditLog> getAuditLogsByTargetId(String targetType, Long targetId) {
        return auditLogMapper.selectByTargetId(targetType, targetId);
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0];
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
} 