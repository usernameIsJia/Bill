package com.aiblog.controller;

import com.aiblog.common.Result;
import com.aiblog.dto.AccountRequest;
import com.aiblog.service.AccountService;
import com.aiblog.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 账户管理 Controller
 */
@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final JwtUtil jwtUtil;

    /**
     * 获取当前登录用户 ID
     */
    private Long getCurrentUserId(@RequestHeader("Authorization") String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new RuntimeException("未登录");
        }
        String token = authorization.substring(7);
        return jwtUtil.getUserIdFromToken(token);
    }

    /**
     * 获取所有账户
     */
    @GetMapping("/list")
    public Result<Object> getList(@RequestHeader("Authorization") String authorization) {
        Long userId = getCurrentUserId(authorization);
        return Result.ok(accountService.getAll(userId));
    }

    /**
     * 获取账户详情
     */
    @GetMapping("/{id}")
    public Result<Object> getById(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long id) {
        Long userId = getCurrentUserId(authorization);
        return Result.ok(accountService.getById(id, userId));
    }

    /**
     * 创建账户
     */
    @PostMapping
    public Result<?> create(
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody AccountRequest request) {
        Long userId = getCurrentUserId(authorization);
        return Result.ok(accountService.create(userId, request));
    }

    /**
     * 更新账户
     */
    @PutMapping("/{id}")
    public Result<?> update(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long id,
            @Valid @RequestBody AccountRequest request) {
        Long userId = getCurrentUserId(authorization);
        return Result.ok(accountService.update(id, userId, request));
    }

    /**
     * 删除账户
     */
    @DeleteMapping("/{id}")
    public Result<Object> delete(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long id) {
        Long userId = getCurrentUserId(authorization);
        accountService.delete(id, userId);
        return Result.ok(null);
    }

    /**
     * 获取账户统计
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(
            @RequestHeader("Authorization") String authorization) {
        Long userId = getCurrentUserId(authorization);
        Map<String, Object> stats = accountService.getStats(userId);
        return Result.ok(stats);
    }
}
