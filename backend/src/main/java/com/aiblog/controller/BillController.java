package com.aiblog.controller;

import com.aiblog.common.Result;
import com.aiblog.dto.BillRequest;
import com.aiblog.entity.User;
import com.aiblog.service.BillService;
import com.aiblog.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 账单管理 Controller
 */
@RestController
@RequestMapping("/bill")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;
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
     * 获取账单列表（分页）
     */
    @GetMapping("/page")
    public Result<Map<String, Object>> getPage(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        Long userId = getCurrentUserId(authorization);
        var page = billService.getPage(userId, type, startDate, endDate, pageNum, pageSize);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getRecords());
        result.put("total", page.getTotal());
        result.put("pageNum", page.getCurrent());
        result.put("pageSize", page.getSize());
        
        return Result.ok(result);
    }

    /**
     * 获取所有账单
     */
    @GetMapping("/list")
    public Result<Object> getList(@RequestHeader("Authorization") String authorization) {
        Long userId = getCurrentUserId(authorization);
        return Result.ok(billService.getAll(userId));
    }

    /**
     * 获取账单详情
     */
    @GetMapping("/{id}")
    public Result<Object> getById(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long id) {
        Long userId = getCurrentUserId(authorization);
        return Result.ok(billService.getById(id, userId));
    }

    /**
     * 创建账单
     */
    @PostMapping
    public Result<?> create(
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody BillRequest request) {
        Long userId = getCurrentUserId(authorization);
        return Result.ok(billService.create(userId, request));
    }

    /**
     * 更新账单
     */
    @PutMapping("/{id}")
    public Result<?> update(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long id,
            @Valid @RequestBody BillRequest request) {
        Long userId = getCurrentUserId(authorization);
        return Result.ok(billService.update(id, userId, request));
    }

    /**
     * 删除账单
     */
    @DeleteMapping("/{id}")
    public Result<Object> delete(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long id) {
        Long userId = getCurrentUserId(authorization);
        billService.delete(id, userId);
        return Result.ok(null);
    }

    /**
     * 获取今日消费统计
     */
    @GetMapping("/today-stats")
    public Result<Map<String, Object>> getTodayStats(
            @RequestHeader("Authorization") String authorization) {
        Long userId = getCurrentUserId(authorization);
        Map<String, Object> stats = billService.getTodayStats(userId);
        return Result.ok(stats);
    }
    
    /**
     * 获取本月消费统计
     */
    @GetMapping("/month-stats")
    public Result<Map<String, Object>> getMonthStats(
            @RequestHeader("Authorization") String authorization) {
        Long userId = getCurrentUserId(authorization);
        Map<String, Object> stats = billService.getMonthStats(userId);
        return Result.ok(stats);
    }
    
    /**
     * 获取收支统计（按来源分组）
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(
            @RequestHeader("Authorization") String authorization) {
        Long userId = getCurrentUserId(authorization);
        Map<String, Object> stats = billService.getStats(userId);
        return Result.ok(stats);
    }
}
