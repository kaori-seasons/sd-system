package com.sd.controller;

import com.sd.common.PageRequest;
import com.sd.common.PageResult;
import com.sd.common.Result;
import com.sd.entity.AuditLog;
import com.sd.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@CrossOrigin
public class AuditLogController {

    @Autowired
    private AuditLogService auditLogService;

    /**
     * 分页查询审计日志
     */
    @GetMapping
    public Result<PageResult<AuditLog>> getAuditLogPage(
            PageRequest pageRequest,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        try {
            PageResult<AuditLog> result = auditLogService.getAuditLogPage(
                pageRequest, userId, operation, module, targetType, startTime, endTime);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据目标ID查询审计日志
     */
    @GetMapping("/target/{targetType}/{targetId}")
    public Result<List<AuditLog>> getAuditLogsByTargetId(
            @PathVariable String targetType, 
            @PathVariable Long targetId) {
        try {
            List<AuditLog> logs = auditLogService.getAuditLogsByTargetId(targetType, targetId);
            return Result.success(logs);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
} 