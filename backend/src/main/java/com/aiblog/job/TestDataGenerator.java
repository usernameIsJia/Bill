package com.aiblog.job;

import com.aiblog.entity.Account;
import com.aiblog.entity.Bill;
import com.aiblog.mapper.AccountMapper;
import com.aiblog.mapper.BillMapper;
import com.aiblog.service.ExpenseAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Random;

/**
 * 测试数据生成器
 * 用于生成模拟的账单数据，方便测试支出分析功能
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TestDataGenerator implements CommandLineRunner {

    private final AccountMapper accountMapper;
    private final BillMapper billMapper;
    private final ExpenseAnalysisService expenseAnalysisService;

    // 是否启用测试数据生成 (生产环境请设置为 false)
    private static final boolean ENABLED = false;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(String... args) {
        if (!ENABLED) {
            log.info("测试数据生成器未启用，跳过");
            return;
        }

        log.info("========== 开始生成测试数据 ==========");

        try {
            Long userId = 1L; // 默认用户 ID

            // 创建测试账户
            createTestAccounts(userId);

            // 创建测试账单 (最近 30 天)
            createTestBills(userId);

            log.info("测试数据生成完成，开始执行定时任务...");

            // 执行每日统计任务
            executeDailyStatsJob(userId);

            // 执行每周统计任务
            executeWeeklyStatsJob(userId);

            // 执行每月统计任务
            executeMonthlyStatsJob(userId);

            log.info("========== 测试数据生成及统计任务全部完成 ==========");
        } catch (Exception e) {
            log.error("生成测试数据或执行统计任务失败", e);
        }
    }

    /**
     * 创建测试账户
     */
    private void createTestAccounts(Long userId) {
        log.info("创建测试账户...");

        String[] accountTypes = {"wechat", "alipay", "bank", "cash"};
        String[] accountNames = {"微信", "支付宝", "银行卡", "现金"};

        for (int i = 0; i < accountTypes.length; i++) {
            // 先检查是否已存在
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Account> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            wrapper.eq(Account::getUserId, userId)
                   .eq(Account::getType, accountTypes[i]);

            Account existingAccount = accountMapper.selectOne(wrapper);

            if (existingAccount != null) {
                log.info("账户 {} 已存在，跳过创建", accountNames[i]);
                continue;
            }

            Account account = Account.builder()
                    .userId(userId)
                    .type(accountTypes[i])
                    .balance(new BigDecimal("5000.00"))
                    .createTime(new Date())
                    .deleted(0)
                    .build();

            accountMapper.insert(account);
            log.info("创建账户：{}", accountNames[i]);
        }
    }

    /**
     * 创建测试账单
     */
    private void createTestBills(Long userId) {
        log.info("创建测试账单...");

        Random random = new Random();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);

        // 支出来源
        String[] sources = {"餐饮", "交通", "购物", "娱乐", "医疗", "房租", "水费", "电费"};

        // 账户类型
        Long[] accountIds = getAccountIds(userId);

        int billCount = 0;

        // 循环生成每天的账单
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            // 每天生成 2-5 笔账单
            int billsPerDay = 2 + random.nextInt(4);

            for (int j = 0; j < billsPerDay; j++) {
                // 随机选择支出来源
                String source = sources[random.nextInt(sources.length)];

                // 随机金额 (10-500 元)
                BigDecimal amount = new BigDecimal(String.valueOf(10 + random.nextInt(490)));

                // 随机账户
                Long accountId = accountIds[random.nextInt(accountIds.length)];

                // 将 LocalDate 转换为 Date
                java.util.Date createTime = java.sql.Timestamp.valueOf(
                    date.atTime(10 + random.nextInt(12), random.nextInt(60))
                );

                Bill bill = Bill.builder()
                        .userId(userId)
                        .type(1) // 1-支出
                        .source(source)
                        .accountId(accountId)
                        .amount(amount)
                        .remark("测试账单 - " + source)
                        .createTime(createTime)
                        .deleted(0)
                        .build();

                billMapper.insert(bill);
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
                        .type(2) // 2-收入
                        .source("工资")
                        .accountId(accountIds[0])
                        .amount(new BigDecimal("5000.00"))
                        .remark("测试收入 - 工资")
                        .createTime(createTime)
                        .deleted(0)
                        .build();

                billMapper.insert(incomeBill);
            }
        }

        log.info("共创建 {} 笔测试账单", billCount);
    }

    /**
     * 获取所有账户 ID
     */
    private Long[] getAccountIds(Long userId) {
        java.util.List<Account> accounts = accountMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Account>()
                        .eq(Account::getUserId, userId)
                        .eq(Account::getDeleted, 0)
        );

        return accounts.stream()
                .map(Account::getId)
                .toArray(Long[]::new);
    }

    /**
     * 执行每日统计任务
     */
    private void executeDailyStatsJob(Long userId) {
        log.info("开始执行每日支出统计任务...");
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);

        int count = 0;
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            try {
                expenseAnalysisService.analyzeDailyExpense(userId, date);
                count++;
            } catch (Exception e) {
                log.error("分析日期 {} 的支出失败", date, e);
            }
        }
        log.info("每日支出统计任务完成，共处理 {} 天", count);
    }

    /**
     * 执行每周统计任务
     */
    private void executeWeeklyStatsJob(Long userId) {
        log.info("开始执行每周支出统计任务...");
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);

        int count = 0;
        // 从起始日期开始，每周执行一次统计
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusWeeks(1)) {
            try {
                expenseAnalysisService.analyzeWeeklyExpense(userId, date);
                count++;
            } catch (Exception e) {
                log.error("分析日期 {} 所在周的支出失败", date, e);
            }
        }
        log.info("每周支出统计任务完成，共处理 {} 周", count);
    }

    /**
     * 执行每月统计任务
     */
    private void executeMonthlyStatsJob(Long userId) {
        log.info("开始执行每月支出统计任务...");
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(90); // 统计最近 3 个月

        java.time.YearMonth startYM = java.time.YearMonth.from(startDate);
        java.time.YearMonth endYM = java.time.YearMonth.from(endDate);

        int count = 0;
        for (java.time.YearMonth ym = startYM; !ym.isAfter(endYM); ym = ym.plusMonths(1)) {
            try {
                expenseAnalysisService.analyzeMonthlyExpense(userId, ym);
                count++;
            } catch (Exception e) {
                log.error("分析 {} 的支出失败", ym, e);
            }
        }
        log.info("每月支出统计任务完成，共处理 {} 月", count);
    }

    /**
     * 获取一年中的第几周
     */
    private int getWeekOfYear(LocalDate date) {
        java.time.temporal.WeekFields weekFields = java.time.temporal.WeekFields.of(java.time.DayOfWeek.MONDAY, 1);
        return date.get(weekFields.weekOfWeekBasedYear());
    }
}
