package com.sd.common.security;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

@Component
public class PermissionInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequiresPermission requiresPermission = handlerMethod.getMethodAnnotation(RequiresPermission.class);
        
        if (requiresPermission == null) {
            return true; // 没有权限要求，直接通过
        }
        
        // 从当前用户会话中获取权限信息
        // 这里暂时简单实现，后续可以集成Spring Security
        String currentUser = getCurrentUser(request);
        if (currentUser == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("用户未登录");
            return false;
        }
        
        String[] requiredPermissions = requiresPermission.permissions();
        if (requiredPermissions.length == 0) {
            return true; // 没有具体权限要求
        }
        
        // 模拟权限检查
        // 在实际应用中，这里应该检查当前用户是否具有所需权限
        boolean hasPermission = checkUserPermissions(request, requiredPermissions);
        
        if (!hasPermission) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("权限不足");
            return false;
        }
        
        return true;
    }
    
    private boolean checkUserPermissions(HttpServletRequest request, String[] requiredPermissions) {
        // 实现真实的权限检查逻辑
        // 这里暂时返回true，表示有权限
        // 后续可以集成Spring Security或自定义权限系统
        return true;
    }
    
    private String getCurrentUser(HttpServletRequest request) {
        // 从请求头或会话中获取当前用户
        // 这里暂时返回模拟用户
        // 后续可以从JWT token、Session或请求头中获取
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // 解析JWT token获取用户信息
            return "admin"; // 模拟解析结果
        }
        return "admin"; // 默认用户
    }
} 