package com.sd.controller;

import com.sd.common.Result;
import com.sd.common.security.JwtUtil;
import com.sd.entity.Role;
import com.sd.entity.User;
import com.sd.service.RoleService;
import com.sd.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private RoleService roleService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginForm) {
        try {
            String username = loginForm.get("username");
            String password = loginForm.get("password");
            
            if (username == null || password == null) {
                return Result.error("用户名和密码不能为空");
            }
            
            System.out.println("尝试登录用户: " + username); // 添加调试日志
            
            User user = userService.login(username, password);
            
            System.out.println("用户登录成功: " + username); // 添加调试日志
            
            // 生成JWT token
            String role = user.getRoles() != null && !user.getRoles().isEmpty() 
                ? user.getRoles().get(0).getRoleCode() : "CUSTOMER";
            String token = jwtUtil.generateToken(user.getUsername(), user.getId(), role);
            
            System.out.println("JWT token生成成功"); // 添加调试日志
            
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("user", user);
            
            return Result.success(result);
        } catch (Exception e) {
            System.err.println("登录异常: " + e.getMessage()); // 添加错误日志
            e.printStackTrace(); // 打印完整堆栈
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        try {
            User registeredUser = userService.register(user);
            return Result.success(registeredUser);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/profile")
    public Result<User> getProfile(HttpServletRequest request) {
        try {
            String token = extractToken(request);
            if (token == null) {
                return Result.error("未提供认证token");
            }
            
            if (!jwtUtil.validateToken(token)) {
                return Result.error("token已过期或无效");
            }
            
            Long userId = jwtUtil.extractUserId(token);
            User user = userService.getUserById(userId);
            
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/logout")
    public Result<String> logout(HttpServletRequest request) {
        try {
            String token = extractToken(request);
            if (token != null) {
                // 将token加入黑名单，使其失效
                jwtUtil.blacklistToken(token);
            }
            return Result.success("退出成功");
        } catch (Exception e) {
            return Result.error("退出失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/roles")
    public Result<List<Role>> getRoles() {
        try {
            List<Role> roles = roleService.getAllRoles();
            return Result.success(roles);
        } catch (Exception e) {
            return Result.error("获取角色列表失败: " + e.getMessage());
        }
    }
    
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
} 