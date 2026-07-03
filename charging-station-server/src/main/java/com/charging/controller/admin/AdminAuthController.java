package com.charging.controller.admin;

import com.charging.common.result.R;
import com.charging.entity.Admin;
import com.charging.entity.LoginLog;
import com.charging.service.AdminService;
import com.charging.service.LoginLogService;
import com.charging.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Tag(name = "管理端 - 认证接口")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminService adminService;
    private final LoginLogService loginLogService;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Operation(summary = "管理员登录")
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody Map<String, String> params, HttpServletRequest request) {
        String username = params.get("username");
        String password = params.get("password");

        Admin admin = adminService.lambdaQuery()
                .eq(Admin::getUsername, username)
                .one();

        if (admin == null || !passwordEncoder.matches(password, admin.getPassword())) {
            return R.error("用户名或密码错误");
        }

        // 记录登录日志（异步，不阻塞主流程）
        CompletableFuture.runAsync(() -> {
            try {
                LoginLog log = new LoginLog();
                log.setUserId(admin.getId());
                log.setType("admin");
                log.setIp(getClientIp(request));
                String device = request.getHeader("User-Agent");
                log.setDevice(device != null && device.length() > 200 ? device.substring(0, 200) : device);
                log.setCreateTime(LocalDateTime.now());
                loginLogService.save(log);
            } catch (Exception ignored) {
            }
        });

        String token = jwtUtil.generateToken(admin.getId());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("admin", admin);
        return R.ok(result);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
