package com.charging.controller.miniapp;

import com.charging.common.result.R;
import com.charging.entity.LoginLog;
import com.charging.entity.User;
import com.charging.service.LoginLogService;
import com.charging.service.UserService;
import com.charging.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Tag(name = "小程序端 - 用户接口")
@RestController
@RequestMapping("/miniapp/user")
@RequiredArgsConstructor
public class MiniUserController {

    private final UserService userService;
    private final LoginLogService loginLogService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody Map<String, String> params, HttpServletRequest request) {
        String phone = params.get("phone");
        String code = params.get("code");

        if (!"123456".equals(code)) {
            return R.error("验证码错误");
        }

        User user = userService.lambdaQuery().eq(User::getPhone, phone).one();
        if (user == null) {
            user = new User();
            user.setPhone(phone);
            user.setNickname("用户" + phone.substring(7));
            userService.save(user);
        }

        // 记录登录日志（异步，不阻塞主流程）
        CompletableFuture.runAsync(() -> {
            try {
                LoginLog log = new LoginLog();
                log.setUserId(user.getId());
                log.setType("miniapp");
                log.setIp(getClientIp(request));
                String device = request.getHeader("User-Agent");
                log.setDevice(device != null && device.length() > 200 ? device.substring(0, 200) : device);
                log.setCreateTime(LocalDateTime.now());
                loginLogService.save(log);
            } catch (Exception ignored) {
            }
        });

        String token = jwtUtil.generateToken(user.getId());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", user);
        return R.ok(result);
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public R<Map<String, Object>> register(@RequestBody Map<String, String> params, HttpServletRequest request) {
        String phone = params.get("phone");
        String code = params.get("code");

        if (!"123456".equals(code)) {
            return R.error("验证码错误");
        }

        User existing = userService.lambdaQuery().eq(User::getPhone, phone).one();
        if (existing != null) {
            return R.error("手机号已注册");
        }

        User user = new User();
        user.setPhone(phone);
        user.setNickname("用户" + phone.substring(7));
        userService.save(user);

        // 记录登录日志（异步，不阻塞主流程）
        CompletableFuture.runAsync(() -> {
            try {
                LoginLog log = new LoginLog();
                log.setUserId(user.getId());
                log.setType("miniapp");
                log.setIp(getClientIp(request));
                String device = request.getHeader("User-Agent");
                log.setDevice(device != null && device.length() > 200 ? device.substring(0, 200) : device);
                log.setCreateTime(LocalDateTime.now());
                loginLogService.save(log);
            } catch (Exception ignored) {
            }
        });

        String token = jwtUtil.generateToken(user.getId());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", user);
        return R.ok(result);
    }

    @Operation(summary = "微信登录")
    @PostMapping("/wxLogin")
    public R<Map<String, Object>> wxLogin(@RequestBody Map<String, String> params, HttpServletRequest request) {
        String code = params.get("code");
        if (code == null || code.isEmpty()) {
            return R.error("code不能为空");
        }

        // 模拟用code换取openid（实际应调用微信服务器接口）
        String openid = "wx_" + code.hashCode();

        User user = userService.lambdaQuery().eq(User::getOpenid, openid).one();
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setNickname("微信用户" + openid.substring(openid.length() - 6));
            user.setAvatar("");
            userService.save(user);
        }

        // 记录登录日志（异步，不阻塞主流程）
        CompletableFuture.runAsync(() -> {
            try {
                LoginLog log = new LoginLog();
                log.setUserId(user.getId());
                log.setType("miniapp_wx");
                log.setIp(getClientIp(request));
                String device = request.getHeader("User-Agent");
                log.setDevice(device != null && device.length() > 200 ? device.substring(0, 200) : device);
                log.setCreateTime(LocalDateTime.now());
                loginLogService.save(log);
            } catch (Exception ignored) {
            }
        });

        String token = jwtUtil.generateToken(user.getId());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", user);
        return R.ok(result);
    }

    @Operation(summary = "获取用户余额")
    @GetMapping("/balance")
    public R<java.math.BigDecimal> balance(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return R.error("未登录");
        }
        User user = userService.getById(userId);
        if (user == null) {
            return R.error("用户不存在");
        }
        return R.ok(user.getBalance() != null ? user.getBalance() : java.math.BigDecimal.ZERO);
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
