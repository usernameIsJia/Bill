package com.aiblog.controller;

import com.aiblog.common.Result;
import com.aiblog.dto.LoginRequest;
import com.aiblog.dto.LoginResponse;
import com.aiblog.dto.WechatLoginRequest;
import com.aiblog.dto.WechatLoginResponse;
import com.aiblog.entity.User;
import com.aiblog.service.UserService;
import com.aiblog.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        if (auth == null || !auth.isAuthenticated()) {
            return Result.fail("登录失败");
        }
        User user = userService.getByUsername(request.getUsername());
        if (user == null) {
            return Result.fail("用户不存在");
        }
        String token = jwtUtil.generateToken(user.getUsername(), user.getId());
        LoginResponse response = LoginResponse.builder()
                .token(token)
                .username(user.getUsername())
                .nickname(user.getNickname() != null ? user.getNickname() : user.getUsername())
                .userId(user.getId())
                .build();
        return Result.ok(response);
    }

    /**
     * 微信一键登录
     */
    @PostMapping("/wechat")
    public Result<WechatLoginResponse> wechatLogin(@RequestBody WechatLoginRequest request) {
        log.info("微信登录请求 - code: {}", request.getCode());

        try {
            WechatLoginResponse response = userService.wechatLogin(request.getCode());
            return Result.ok(response);
        } catch (Exception e) {
            log.error("微信登录失败", e);
            return Result.fail("登录失败：" + e.getMessage());
        }
    }

    @GetMapping("/me")
    public Result<LoginResponse> me(@RequestHeader("Authorization") String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return Result.fail(401, "未登录");
        }
        String token = authorization.substring(7);
        if (!jwtUtil.validateToken(token)) {
            return Result.fail(401, "token 无效或已过期");
        }
        String username = jwtUtil.getUsernameFromToken(token);
        Long userId = jwtUtil.getUserIdFromToken(token);
        User user = userService.getById(userId);
        if (user == null) {
            return Result.fail(401, "用户不存在");
        }
        LoginResponse response = LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname() != null ? user.getNickname() : user.getUsername())
                .monthlySalary(user.getMonthlySalary())
                .monthlyBudget(user.getMonthlyBudget())
                .build();
        return Result.ok(response);
    }

    /**
     * 更新用户月度预算
     */
    @PostMapping("/budget")
    public Result<Object> updateBudget(@RequestHeader("Authorization") String authorization,
                                       @RequestBody Map<String, BigDecimal> request) {
        try {
            if (authorization == null || !authorization.startsWith("Bearer ")) {
                return Result.fail(401, "未登录");
            }
            String token = authorization.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return Result.fail(401, "token 无效或已过期");
            }
            Long userId = jwtUtil.getUserIdFromToken(token);
            java.math.BigDecimal monthlyBudget = request.get("monthlyBudget");

            if (monthlyBudget == null || monthlyBudget.compareTo(java.math.BigDecimal.ZERO) < 0) {
                return Result.fail("请输入有效的预算金额");
            }

            userService.updateMonthlyBudget(userId, monthlyBudget);
            return Result.ok(null);
        } catch (Exception e) {
            log.error("更新预算失败", e);
            return Result.fail("更新失败：" + e.getMessage());
        }
    }
}
