package com.aiblog.service;

import com.aiblog.entity.*;
import com.aiblog.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 支出分析服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseAnalysisService {

    private final BillMapper billMapper;
    private final DailyExpenseStatsMapper dailyExpenseStatsMapper;
    private final WeeklyExpenseStatsMapper weeklyExpenseStatsMapper;
    private final MonthlyExpenseStatsMapper monthlyExpenseStatsMapper;
    private final ExpenseBySourceMapper expenseBySourceMapper;
    private final ExpenseByAccountMapper expenseByAccountMapper;
    private final UserService userService;

    /**
     * 统计指定日期的支出
     */
    @Transactional(rollbackFor = Exception.class)
    public void analyzeDailyExpense(Long userId, LocalDate date) {
        log.info("开始统计用户 {} 在 {} 的支出", userId, date);

        String startDateTime = date.atStartOfDay().toString().replace('T', ' ');
        String endDateTime = date.atTime(23, 59, 59).toString().replace('T', ' ');

        List<Bill> bills = billMapper.selectBillsByDateRange(userId, startDateTime, endDateTime);

        // 统计总支出和总收入
        BigDecimal totalExpense = bills.stream()
                .filter(bill -> bill.getType() == 1)
                .map(Bill::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalIncome = bills.stream()
                .filter(bill -> bill.getType() == 2)
                .map(Bill::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long expenseCount = bills.stream().filter(bill -> bill.getType() == 1).count();
        long incomeCount = bills.stream().filter(bill -> bill.getType() == 2).count();

        // 保存每日统计
        DailyExpenseStats dailyStats = DailyExpenseStats.builder()
                .userId(userId)
                .statDate(date)
                .totalExpense(totalExpense)
                .totalIncome(totalIncome)
                .expenseCount((int) expenseCount)
                .incomeCount((int) incomeCount)
                .createTime(LocalDateTime.now())
                .build();

        // 检查是否已存在，存在则更新
        LambdaQueryWrapper<DailyExpenseStats> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DailyExpenseStats::getUserId, userId)
                .eq(DailyExpenseStats::getStatDate, date);
        DailyExpenseStats existingDaily = dailyExpenseStatsMapper.selectOne(wrapper);

        if (existingDaily != null) {
            dailyStats.setId(existingDaily.getId());
            dailyExpenseStatsMapper.updateById(dailyStats);
        } else {
            dailyExpenseStatsMapper.insert(dailyStats);
        }

        // 按来源统计
        analyzeBySource(userId, "daily", date.toString(), bills);

        // 按账户统计
        analyzeByAccount(userId, "daily", date.toString(), bills);

        log.info("用户 {} 在 {} 的支出统计完成", userId, date);
    }

    /**
     * 统计指定周的支出
     */
    @Transactional(rollbackFor = Exception.class)
    public void analyzeWeeklyExpense(Long userId, LocalDate date) {
        // 获取当前日期所在周的开始和结束
        LocalDate startDate = date.minusDays(date.getDayOfWeek().getValue() - 1);
        LocalDate endDate = startDate.plusDays(6);

        String yearWeek = date.getYear() + "-W" + String.format("%02d", getWeekOfYear(date));

        log.info("开始统计用户 {} 在 {} 第 {} 周的支出", userId, date.getYear(), getWeekOfYear(date));

        String startDateTime = startDate.atStartOfDay().toString().replace('T', ' ');
        String endDateTime = endDate.atTime(23, 59, 59).toString().replace('T', ' ');

        List<Bill> bills = billMapper.selectBillsByDateRange(userId, startDateTime, endDateTime);

        BigDecimal totalExpense = bills.stream()
                .filter(bill -> bill.getType() == 1)
                .map(Bill::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalIncome = bills.stream()
                .filter(bill -> bill.getType() == 2)
                .map(Bill::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long expenseCount = bills.stream().filter(bill -> bill.getType() == 1).count();
        long incomeCount = bills.stream().filter(bill -> bill.getType() == 2).count();

        WeeklyExpenseStats weeklyStats = WeeklyExpenseStats.builder()
                .userId(userId)
                .yearWeek(yearWeek)
                .startDate(startDate)
                .endDate(endDate)
                .totalExpense(totalExpense)
                .totalIncome(totalIncome)
                .expenseCount((int) expenseCount)
                .incomeCount((int) incomeCount)
                .createTime(LocalDateTime.now())
                .build();

        LambdaQueryWrapper<WeeklyExpenseStats> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WeeklyExpenseStats::getUserId, userId)
                .eq(WeeklyExpenseStats::getYearWeek, yearWeek);
        WeeklyExpenseStats existingWeekly = weeklyExpenseStatsMapper.selectOne(wrapper);

        if (existingWeekly != null) {
            weeklyStats.setId(existingWeekly.getId());
            weeklyExpenseStatsMapper.updateById(weeklyStats);
        } else {
            weeklyExpenseStatsMapper.insert(weeklyStats);
        }

        // 按来源统计
        analyzeBySource(userId, "weekly", yearWeek, bills);

        // 按账户统计
        analyzeByAccount(userId, "weekly", yearWeek, bills);

        log.info("用户 {} 在第 {} 周的支出统计完成", userId, yearWeek);
    }

    /**
     * 统计指定月份的支出
     */
    @Transactional(rollbackFor = Exception.class)
    public void analyzeMonthlyExpense(Long userId, YearMonth yearMonth) {
        String yearMonthStr = yearMonth.toString();
        log.info("开始统计用户 {} 在 {} 的支出", userId, yearMonthStr);

        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        String startDateTime = startDate.atStartOfDay().toString().replace('T', ' ');
        String endDateTime = endDate.atTime(23, 59, 59).toString().replace('T', ' ');

        List<Bill> bills = billMapper.selectBillsByDateRange(userId, startDateTime, endDateTime);

        BigDecimal totalExpense = bills.stream()
                .filter(bill -> bill.getType() == 1)
                .map(Bill::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalIncome = bills.stream()
                .filter(bill -> bill.getType() == 2)
                .map(Bill::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long expenseCount = bills.stream().filter(bill -> bill.getType() == 1).count();
        long incomeCount = bills.stream().filter(bill -> bill.getType() == 2).count();

        // 获取用户预算
        User user = userService.getById(userId);
        BigDecimal budget = user != null ? user.getMonthlyBudget() : BigDecimal.ZERO;

        MonthlyExpenseStats monthlyStats = MonthlyExpenseStats.builder()
                .userId(userId)
                .yearAndMonth(yearMonthStr)
                .totalExpense(totalExpense)
                .totalIncome(totalIncome)
                .expenseCount((int) expenseCount)
                .incomeCount((int) incomeCount)
                .budget(budget)
                .createTime(LocalDateTime.now())
                .build();

        LambdaQueryWrapper<MonthlyExpenseStats> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MonthlyExpenseStats::getUserId, userId)
                .eq(MonthlyExpenseStats::getYearAndMonth, yearMonthStr);
        MonthlyExpenseStats existingMonthly = monthlyExpenseStatsMapper.selectOne(wrapper);

        if (existingMonthly != null) {
            monthlyStats.setId(existingMonthly.getId());
            monthlyExpenseStatsMapper.updateById(monthlyStats);
        } else {
            monthlyExpenseStatsMapper.insert(monthlyStats);
        }

        // 按来源统计
        analyzeBySource(userId, "monthly", yearMonthStr, bills);

        // 按账户统计
        analyzeByAccount(userId, "monthly", yearMonthStr, bills);

        log.info("用户 {} 在 {} 的支出统计完成", userId, yearMonthStr);
    }

    /**
     * 按来源统计支出
     */
    private void analyzeBySource(Long userId, String statType, String statValue, List<Bill> bills) {
        // 删除旧的统计数据
        LambdaQueryWrapper<ExpenseBySource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpenseBySource::getUserId, userId)
                .eq(ExpenseBySource::getStatType, statType)
                .eq(ExpenseBySource::getStatValue, statValue);
        expenseBySourceMapper.delete(wrapper);

        // 计算总支出
        BigDecimal totalExpense = bills.stream()
                .filter(bill -> bill.getType() == 1)
                .map(Bill::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalExpense.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }

        // 按来源分组
        Map<String, BigDecimal> sourceMap = bills.stream()
                .filter(bill -> bill.getType() == 1)
                .collect(Collectors.groupingBy(
                        Bill::getSource,
                        Collectors.mapping(Bill::getAmount, Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
                ));

        for (Map.Entry<String, BigDecimal> entry : sourceMap.entrySet()) {
            BigDecimal amount = entry.getValue();
            BigDecimal percentage = amount.divide(totalExpense, 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(new BigDecimal("100"));

            ExpenseBySource stats = ExpenseBySource.builder()
                    .userId(userId)
                    .statType(statType)
                    .statValue(statValue)
                    .source(entry.getKey())
                    .amount(amount)
                    .percentage(percentage)
                    .createTime(LocalDateTime.now())
                    .build();

            expenseBySourceMapper.insert(stats);
        }
    }

    /**
     * 按账户统计支出
     */
    private void analyzeByAccount(Long userId, String statType, String statValue, List<Bill> bills) {
        // 删除旧的统计数据
        LambdaQueryWrapper<ExpenseByAccount> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpenseByAccount::getUserId, userId)
                .eq(ExpenseByAccount::getStatType, statType)
                .eq(ExpenseByAccount::getStatValue, statValue);
        expenseByAccountMapper.delete(wrapper);

        // 计算总支出
        BigDecimal totalExpense = bills.stream()
                .filter(bill -> bill.getType() == 1)
                .map(Bill::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalExpense.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }

        // 按账户分组
        Map<Long, List<Bill>> accountMap = bills.stream()
                .filter(bill -> bill.getType() == 1 && bill.getAccountId() != null)
                .collect(Collectors.groupingBy(Bill::getAccountId));

        for (Map.Entry<Long, List<Bill>> entry : accountMap.entrySet()) {
            BigDecimal amount = entry.getValue().stream()
                    .map(Bill::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal percentage = amount.divide(totalExpense, 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(new BigDecimal("100"));

            // 获取账户名称
            String accountName = entry.getValue().get(0).getAccountName();
            if (accountName == null) {
                accountName = "未知账户";
            }

            ExpenseByAccount stats = ExpenseByAccount.builder()
                    .userId(userId)
                    .statType(statType)
                    .statValue(statValue)
                    .accountId(entry.getKey())
                    .accountName(accountName)
                    .amount(amount)
                    .percentage(percentage)
                    .createTime(LocalDateTime.now())
                    .build();

            expenseByAccountMapper.insert(stats);
        }
    }

    /**
     * 获取一年中的第几周
     */
    private int getWeekOfYear(LocalDate date) {
        java.time.temporal.WeekFields weekFields = java.time.temporal.WeekFields.of(java.time.DayOfWeek.MONDAY, 1);
        return date.get(weekFields.weekOfWeekBasedYear());
    }

    /**
     * 获取周度分析数据
     */
    public Map<String, Object> getWeeklyAnalysis(Long userId, String yearWeek) {
        log.info("获取周度分析数据 - userId: {}, yearWeek: {}", userId, yearWeek);
        // 获取当前周统计
        LambdaQueryWrapper<WeeklyExpenseStats> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WeeklyExpenseStats::getUserId, userId)
                .eq(WeeklyExpenseStats::getYearWeek, yearWeek);
        WeeklyExpenseStats current = weeklyExpenseStatsMapper.selectOne(wrapper);

        if (current == null) {
            log.warn("未找到周度统计数据 - yearWeek: {}", yearWeek);
            return createEmptyResult();
        }

        // 获取上一周统计
        String[] parts = yearWeek.split("-W");
        int year = Integer.parseInt(parts[0]);
        int week = Integer.parseInt(parts[1]);

        LocalDate lastWeekDate = LocalDate.now().withYear(year).with(java.time.temporal.WeekFields.of(java.time.DayOfWeek.MONDAY, 1).weekOfWeekBasedYear(), week).minusWeeks(1);
        String lastYearWeek = lastWeekDate.getYear() + "-W" + String.format("%02d", getWeekOfYear(lastWeekDate));

        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WeeklyExpenseStats::getUserId, userId)
                .eq(WeeklyExpenseStats::getYearWeek, lastYearWeek);
        WeeklyExpenseStats lastWeek = weeklyExpenseStatsMapper.selectOne(wrapper);

        // 计算环比
        BigDecimal changePercent = calculateChangePercent(current.getTotalExpense(),
                lastWeek != null ? lastWeek.getTotalExpense() : BigDecimal.ZERO);

        // 获取按来源统计
        List<ExpenseBySource> bySource = getExpenseBySource(userId, "weekly", yearWeek);

        // 获取按账户统计
        List<ExpenseByAccount> byAccount = getExpenseByAccount(userId, "weekly", yearWeek);

        log.info("周度分析数据获取成功 - 总支出：{}, 环比：{}%", current.getTotalExpense(), changePercent);
        return createResult(current.getTotalExpense(), current.getTotalIncome(), changePercent, bySource, byAccount);
    }

    /**
     * 获取月度分析数据
     */
    public Map<String, Object> getMonthlyAnalysis(Long userId, String yearMonth) {
        LambdaQueryWrapper<MonthlyExpenseStats> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MonthlyExpenseStats::getUserId, userId)
                .eq(MonthlyExpenseStats::getYearAndMonth, yearMonth);
        MonthlyExpenseStats current = monthlyExpenseStatsMapper.selectOne(wrapper);

        if (current == null) {
            return createEmptyResult();
        }

        // 获取上个月
        YearMonth ym = YearMonth.parse(yearMonth);
        YearMonth lastYm = ym.minusMonths(1);

        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MonthlyExpenseStats::getUserId, userId)
                .eq(MonthlyExpenseStats::getYearAndMonth, lastYm.toString());
        MonthlyExpenseStats lastMonth = monthlyExpenseStatsMapper.selectOne(wrapper);

        BigDecimal changePercent = calculateChangePercent(current.getTotalExpense(),
                lastMonth != null ? lastMonth.getTotalExpense() : BigDecimal.ZERO);

        List<ExpenseBySource> bySource = getExpenseBySource(userId, "monthly", yearMonth);
        List<ExpenseByAccount> byAccount = getExpenseByAccount(userId, "monthly", yearMonth);

        return createResult(current.getTotalExpense(), current.getTotalIncome(), changePercent, bySource, byAccount);
    }

    /**
     * 获取年度分析数据
     */
    public Map<String, Object> getYearlyAnalysis(Long userId, String year) {
        // 简化处理：汇总 12 个月的数据
        String yearPrefix = year + "-";

        LambdaQueryWrapper<MonthlyExpenseStats> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MonthlyExpenseStats::getUserId, userId)
                .like(MonthlyExpenseStats::getYearAndMonth, yearPrefix);
        List<MonthlyExpenseStats> monthList = monthlyExpenseStatsMapper.selectList(wrapper);

        if (monthList.isEmpty()) {
            return createEmptyResult();
        }

        BigDecimal totalExpense = monthList.stream()
                .map(MonthlyExpenseStats::getTotalExpense)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalIncome = monthList.stream()
                .map(MonthlyExpenseStats::getTotalIncome)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 获取上一年数据
        int prevYear = Integer.parseInt(year) - 1;
        String prevYearPrefix = prevYear + "-";

        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MonthlyExpenseStats::getUserId, userId)
                .like(MonthlyExpenseStats::getYearAndMonth, prevYearPrefix);
        List<MonthlyExpenseStats> prevMonthList = monthlyExpenseStatsMapper.selectList(wrapper);

        BigDecimal prevTotalExpense = prevMonthList.stream()
                .map(MonthlyExpenseStats::getTotalExpense)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal changePercent = calculateChangePercent(totalExpense, prevTotalExpense);

        List<ExpenseBySource> bySource = getExpenseBySource(userId, "yearly", year);
        List<ExpenseByAccount> byAccount = getExpenseByAccount(userId, "yearly", year);

        return createResult(totalExpense, totalIncome, changePercent, bySource, byAccount);
    }

    /**
     * 计算环比增长率
     */
    private BigDecimal calculateChangePercent(BigDecimal current, BigDecimal previous) {
        if (previous.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return current.subtract(previous)
                .divide(previous, 4, BigDecimal.ROUND_HALF_UP)
                .multiply(new BigDecimal("100"));
    }

    /**
     * 获取按来源统计数据
     */
    private List<ExpenseBySource> getExpenseBySource(Long userId, String statType, String statValue) {
        LambdaQueryWrapper<ExpenseBySource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpenseBySource::getUserId, userId)
                .eq(ExpenseBySource::getStatType, statType)
                .eq(ExpenseBySource::getStatValue, statValue)
                .orderByDesc(ExpenseBySource::getAmount);
        return expenseBySourceMapper.selectList(wrapper);
    }

    /**
     * 获取按账户统计数据
     */
    private List<ExpenseByAccount> getExpenseByAccount(Long userId, String statType, String statValue) {
        LambdaQueryWrapper<ExpenseByAccount> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpenseByAccount::getUserId, userId)
                .eq(ExpenseByAccount::getStatType, statType)
                .eq(ExpenseByAccount::getStatValue, statValue)
                .orderByDesc(ExpenseByAccount::getAmount);
        return expenseByAccountMapper.selectList(wrapper);
    }

    /**
     * 创建空结果
     */
    private Map<String, Object> createEmptyResult() {
        Map<String, Object> result = new HashMap<>();
        result.put("totalExpense", BigDecimal.ZERO);
        result.put("totalIncome", BigDecimal.ZERO);
        result.put("changePercent", BigDecimal.ZERO);
        result.put("bySource", java.util.Collections.emptyList());
        result.put("byAccount", java.util.Collections.emptyList());
        return result;
    }

    /**
     * 创建结果
     */
    private Map<String, Object> createResult(BigDecimal totalExpense, BigDecimal totalIncome,
                                             BigDecimal changePercent,
                                             List<ExpenseBySource> bySource,
                                             List<ExpenseByAccount> byAccount) {
        Map<String, Object> result = new HashMap<>();
        result.put("totalExpense", totalExpense);
        result.put("totalIncome", totalIncome);
        result.put("changePercent", changePercent);
        result.put("bySource", bySource);
        result.put("byAccount", byAccount);
        return result;
    }
}
