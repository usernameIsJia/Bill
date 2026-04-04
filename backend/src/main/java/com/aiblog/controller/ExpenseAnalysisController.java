package com.aiblog.controller;

import com.aiblog.common.Result;
import com.aiblog.entity.Bill;
import com.aiblog.service.ExpenseAnalysisService;
import com.aiblog.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Map;
import java.util.Random;

/**
 * 支出分析 Controller
 */
@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
@Slf4j
public class ExpenseAnalysisController {

    private final ExpenseAnalysisService expenseAnalysisService;
    private final JwtUtil jwtUtil;

    /**
     * 获取周度分析详情
     */
    @GetMapping("/weekly/detail")
    public Result<Object> getWeeklyDetail(
            @RequestHeader("Authorization") String authorization,
            @RequestParam String yearWeek) {
        log.info("获取周度分析数据 - yearWeek: {}", yearWeek);
        Long userId = getCurrentUserId(authorization);
        Map<String, Object> data = expenseAnalysisService.getWeeklyAnalysis(userId, yearWeek);
        return Result.ok(data);
    }

    /**
     * 获取月度分析详情
     */
    @GetMapping("/monthly/detail")
    public Result<Object> getMonthlyDetail(
            @RequestHeader("Authorization") String authorization,
            @RequestParam String yearMonth) {
        log.info("获取月度分析数据 - yearMonth: {}", yearMonth);
        Long userId = getCurrentUserId(authorization);
        Map<String, Object> data = expenseAnalysisService.getMonthlyAnalysis(userId, yearMonth);
        return Result.ok(data);
    }

    /**
     * 获取年度分析详情
     */
    @GetMapping("/yearly/detail")
    public Result<Object> getYearlyDetail(
            @RequestHeader("Authorization") String authorization,
            @RequestParam String year) {
        log.info("获取年度分析数据 - year: {}", year);
        Long userId = getCurrentUserId(authorization);
        Map<String, Object> data = expenseAnalysisService.getYearlyAnalysis(userId, year);
        return Result.ok(data);
    }

    private Long getCurrentUserId(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new RuntimeException("未授权访问");
        }
        String token = authorization.substring(7);
        if (!jwtUtil.validateToken(token)) {
            throw new RuntimeException("token 无效或已过期");
        }
        return jwtUtil.getUserIdFromToken(token);
    }
    
    /**
     * 手动触发每日统计 (用于测试)
     */
    @PostMapping("/daily/manual")
    public Result<Object> manualDailyStats(
            @RequestHeader("Authorization") String authorization,
            @RequestParam String date) {
        try {
            LocalDate localDate = LocalDate.parse(date);
            Long userId = getCurrentUserId(authorization);
            expenseAnalysisService.analyzeDailyExpense(userId, localDate);
            return Result.ok("统计完成");
        } catch (Exception e) {
            log.error("手动触发每日统计失败", e);
            return Result.fail("统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 生成测试数据 (用于测试)
     */
    @PostMapping("/generate-test-data")
    public Result<Object> generateTestData(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(defaultValue = "30") int days) {
        try {
            Long userId = getCurrentUserId(authorization);
            generateBills(userId, days);
            return Result.ok("测试数据生成成功");
        } catch (Exception e) {
            log.error("生成测试数据失败", e);
            return Result.fail("生成失败：" + e.getMessage());
        }
    }
    
    /**
     * 生成测试账单
     */
    private void generateBills(Long userId, int days) {
        Random random = new Random();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);
        
        String[] sources = {"餐饮", "交通", "购物", "娱乐", "医疗", "房租", "水费", "电费"};
        
        log.info("开始为用户 {} 生成最近 {} 天的测试数据", userId, days);
        
        int billCount = 0;
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            // 每天生成 2-5 笔支出
            int billsPerDay = 2 + random.nextInt(4);
            
            for (int j = 0; j < billsPerDay; j++) {
                String source = sources[random.nextInt(sources.length)];
                BigDecimal amount = new BigDecimal(String.valueOf(10 + random.nextInt(490)));
                
                // 将 LocalDate 转换为 Date
                java.util.Date createTime = java.sql.Timestamp.valueOf(
                    date.atTime(10 + random.nextInt(12), random.nextInt(60))
                );
                
                Bill bill = Bill.builder()
                        .userId(userId)
                        .type(1) // 支出
                        .source(source)
                        .accountId(1L)
                        .amount(amount)
                        .remark("测试 - " + source)
                        .createTime(createTime)
                        .deleted(0)
                        .build();
                
                billCount++;
            }
            
            // 每 3 天生成一笔收入
            if (random.nextInt(3) == 0) {
                // 将 LocalDate 转换为 Date
                java.util.Date createTime = java.sql.Timestamp.valueOf(
                    date.atTime(9, 0)
                );
                
                Bill incomeBill = Bill.builder()
                        .userId(userId)
                        .type(2) // 收入
                        .source("工资")
                        .accountId(1L)
                        .amount(new BigDecimal("5000.00"))
                        .remark("测试 - 工资")
                        .createTime(createTime)
                        .deleted(0)
                        .build();
                
                billCount++;
            }
        }
        
        log.info("共生成 {} 笔测试账单", billCount);
    }
}
