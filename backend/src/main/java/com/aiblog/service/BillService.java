package com.aiblog.service;

import com.aiblog.dto.BillRequest;
import com.aiblog.entity.Bill;
import com.aiblog.entity.Account;
import com.aiblog.mapper.BillMapper;
import com.aiblog.mapper.AccountMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 账单 Service
 */
@Service
@RequiredArgsConstructor
public class BillService {

    private final BillMapper billMapper;
    private final AccountMapper accountMapper;

    /**
     * 分页查询账单列表
     */
    public Page<Bill> getPage(Long userId, Integer type, String startDate, String endDate, Integer pageNum, Integer pageSize) {
        // 格式化日期时间字符串
        String startDateTime = null;
        String endDateTime = null;

        if (startDate != null && !startDate.isEmpty()) {
            startDateTime = startDate + " 00:00:00";
        }
        if (endDate != null && !endDate.isEmpty()) {
            endDateTime = endDate + " 23:59:59";
        }

        Page<Bill> page = new Page<>(pageNum, pageSize);
        Page<Bill> resultPage = billMapper.selectPageWithFilter(page, userId, type, startDateTime, endDateTime);

        // 为每个账单设置账户名称
        for (Bill bill : resultPage.getRecords()) {
            if (bill.getAccountId() != null) {
                Account account = accountMapper.selectById(bill.getAccountId());
                if (account != null) {
                    bill.setAccountName(account.getType()); // 使用账户类型作为账户名称
                }
            }
        }

        return resultPage;
    }

    /**
     * 获取所有账单（不分页）
     */
    public List<Bill> getAll(Long userId) {
        LambdaQueryWrapper<Bill> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Bill::getUserId, userId);
        wrapper.eq(Bill::getDeleted, 0);
        wrapper.orderByDesc(Bill::getCreateTime);
        return billMapper.selectList(wrapper);
    }

    /**
     * 根据 ID 获取账单
     */
    public Bill getById(Long id, Long userId) {
        return billMapper.selectByIdWithUser(id, userId);
    }

    /**
     * 创建账单
     */
    @Transactional(rollbackFor = Exception.class)
    public Bill create(Long userId, BillRequest request) {
        // 检查账户是否存在
        Account account = accountMapper.selectById(request.getAccountId());
        if (account == null || !account.getUserId().equals(userId) || account.getDeleted() == 1) {
            throw new RuntimeException("关联的账户不存在或已被删除");
        }

        Bill bill = Bill.builder()
                .userId(userId)
                .type(request.getType())
                .source(request.getSource())
                .sourceCustom(request.getSourceCustom())
                .accountId(request.getAccountId())
                .amount(request.getAmount())
                .remark(request.getRemark())
                .createTime(new Date())
                .deleted(0)
                .build();

        billMapper.insert(bill);

        // 更新账户余额
        updateAccountBalance(account, request.getType(), request.getAmount());

        return bill;
    }

    /**
     * 更新账单
     */
    @Transactional(rollbackFor = Exception.class)
    public Bill update(Long id, Long userId, BillRequest request) {
        Bill bill = getById(id, userId);
        if (bill == null) {
            throw new RuntimeException("账单不存在");
        }

        // 检查新账户是否存在（如果账户 ID 发生变化）
        if (!bill.getAccountId().equals(request.getAccountId())) {
            Account newAccount = accountMapper.selectById(request.getAccountId());
            if (newAccount == null || !newAccount.getUserId().equals(userId) || newAccount.getDeleted() == 1) {
                throw new RuntimeException("关联的账户不存在或已被删除");
            }

            // 恢复原账户余额
            Account oldAccount = accountMapper.selectById(bill.getAccountId());
            if (oldAccount != null && oldAccount.getDeleted() == 0) {
                restoreAccountBalance(oldAccount, bill.getType(), bill.getAmount());
            }

            // 更新新账户余额
            updateAccountBalance(newAccount, request.getType(), request.getAmount());
        } else {
            // 同一账户，只更新差额
            BigDecimal amountDiff = request.getAmount().subtract(bill.getAmount());
            if (amountDiff.compareTo(java.math.BigDecimal.ZERO) != 0) {
                Account account = accountMapper.selectById(bill.getAccountId());
                if (account != null && account.getDeleted() == 0) {
                    adjustAccountBalance(account, bill.getType(), amountDiff);
                }
            }
        }

        bill.setType(request.getType());
        bill.setSource(request.getSource());
        bill.setSourceCustom(request.getSourceCustom());
        bill.setAccountId(request.getAccountId());
        bill.setAmount(request.getAmount());
        bill.setRemark(request.getRemark());
        bill.setUpdateTime(new Date());

        billMapper.updateById(bill);
        return bill;
    }

    /**
     * 删除账单
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long userId) {
        Bill bill = getById(id, userId);
        if (bill == null) {
            throw new RuntimeException("账单不存在");
        }

        // 恢复账户余额
        Account account = accountMapper.selectById(bill.getAccountId());
        if (account != null && account.getDeleted() == 0) {
            restoreAccountBalance(account, bill.getType(), bill.getAmount());
        }

        // 软删除账单
        java.util.Date now = new java.util.Date();
        int result = billMapper.softDeleteBill(id, userId, 1, now);
        
        if (result == 0) {
            throw new RuntimeException("删除账单失败");
        }
    }

    /**
     * 获取今日消费统计
     */
    public Map<String, Object> getTodayStats(Long userId) {
        // 获取今日开始和结束时间 (格式化为字符串)
        String startTime = java.time.LocalDate.now().atStartOfDay().toString().replace('T', ' ');
        String endTime = java.time.LocalDate.now().atTime(23, 59, 59).toString().replace('T', ' ');

        // 使用 XML 查询，避免类型转换问题
        List<Bill> bills = billMapper.selectBillsByDateRange(userId, startTime, endTime);

        // 统计今日消费总额
        double totalExpense = bills.stream()
                .filter(bill -> bill.getType() == 1) // 支出
                .mapToDouble(bill -> bill.getAmount().doubleValue())
                .sum();

        // 统计支出笔数
        long expenseCount = bills.stream()
                .filter(bill -> bill.getType() == 1)
                .count();

        // 统计收入笔数
        long incomeCount = bills.stream()
                .filter(bill -> bill.getType() == 2)
                .count();

        Map<String, Object> result = new HashMap<>();
        result.put("totalExpense", totalExpense);
        result.put("expenseCount", expenseCount);
        result.put("incomeCount", incomeCount);

        return result;
    }

    /**
     * 获取本月消费统计
     */
    public Map<String, Object> getMonthStats(Long userId) {
        // 获取本月开始和结束时间
        LocalDateTime startOfMonth = java.time.LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime endOfMonth = java.time.LocalDate.now().withDayOfMonth(
            java.time.LocalDate.now().lengthOfMonth()
        ).atTime(23, 59, 59);

        String startTime = startOfMonth.toString().replace('T', ' ');
        String endTime = endOfMonth.toString().replace('T', ' ');

        // 使用 XML 查询
        List<Bill> bills = billMapper.selectBillsByDateRange(userId, startTime, endTime);

        // 统计本月消费总额
        double totalExpense = bills.stream()
                .filter(bill -> bill.getType() == 1) // 支出
                .mapToDouble(bill -> bill.getAmount().doubleValue())
                .sum();

        // 统计本月收入总额
        double totalIncome = bills.stream()
                .filter(bill -> bill.getType() == 2) // 收入
                .mapToDouble(bill -> bill.getAmount().doubleValue())
                .sum();

        // 统计支出笔数
        long expenseCount = bills.stream()
                .filter(bill -> bill.getType() == 1)
                .count();

        // 统计收入笔数
        long incomeCount = bills.stream()
                .filter(bill -> bill.getType() == 2)
                .count();

        Map<String, Object> result = new HashMap<>();
        result.put("totalExpense", totalExpense);
        result.put("totalIncome", totalIncome);
        result.put("expenseCount", expenseCount);
        result.put("incomeCount", incomeCount);

        return result;
    }

    /**
     * 获取统计数据（按来源分组）
     */
    public Map<String, Object> getStats(Long userId) {
        // 查询所有未删除的账单 - 使用 QueryWrapper
        QueryWrapper<Bill> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("deleted", 0);
        List<Bill> bills = billMapper.selectList(wrapper);

        // 按来源分组统计支出
        Map<String, Double> expenseBySource = bills.stream()
                .filter(bill -> bill.getType() == 1) // 支出
                .collect(Collectors.groupingBy(
                        bill -> {
                            if ("其他".equals(bill.getSource()) && bill.getSourceCustom() != null) {
                                return bill.getSourceCustom();
                            }
                            return bill.getSource() != null ? bill.getSource() : "未知";
                        },
                        Collectors.summingDouble(bill -> bill.getAmount().doubleValue())
                ));

        // 按来源分组统计收入
        Map<String, Double> incomeBySource = bills.stream()
                .filter(bill -> bill.getType() == 2) // 收入
                .collect(Collectors.groupingBy(
                        bill -> {
                            if ("其他".equals(bill.getSource()) && bill.getSourceCustom() != null) {
                                return bill.getSourceCustom();
                            }
                            return bill.getSource() != null ? bill.getSource() : "未知";
                        },
                        Collectors.summingDouble(bill -> bill.getAmount().doubleValue())
                ));

        Map<String, Object> result = new HashMap<>();

        // 转换支出数据
        List<Map<String, Object>> expenseList = expenseBySource.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("source", entry.getKey());
                    item.put("amount", entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());

        // 转换收入数据
        List<Map<String, Object>> incomeList = incomeBySource.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("source", entry.getKey());
                    item.put("amount", entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());

        result.put("expenseBySource", expenseList);
        result.put("incomeBySource", incomeList);

        return result;
    }

    /**
     * 更新账户余额
     */
    private void updateAccountBalance(Account account, Integer type, BigDecimal amount) {
        if (type == 1) { // 支出：减少余额
            account.setBalance(account.getBalance().subtract(amount));
        } else if (type == 2) { // 收入：增加余额
            account.setBalance(account.getBalance().add(amount));
        }
        account.setUpdateTime(new java.util.Date());
        accountMapper.updateById(account);
    }

    /**
     * 调整账户余额（用于更新时的差额调整）
     */
    private void adjustAccountBalance(Account account, Integer type, BigDecimal diff) {
        if (type == 1) { // 支出：diff 为正表示支出增加，余额减少
            account.setBalance(account.getBalance().subtract(diff));
        } else if (type == 2) { // 收入：diff 为正表示收入增加，余额增加
            account.setBalance(account.getBalance().add(diff));
        }
        account.setUpdateTime(new java.util.Date());
        accountMapper.updateById(account);
    }

    /**
     * 恢复账户余额（用于删除或更改账户时）
     */
    private void restoreAccountBalance(Account account, Integer type, BigDecimal amount) {
        if (type == 1) { // 支出：恢复余额
            account.setBalance(account.getBalance().add(amount));
        } else if (type == 2) { // 收入：恢复余额
            account.setBalance(account.getBalance().subtract(amount));
        }
        account.setUpdateTime(new java.util.Date());
        accountMapper.updateById(account);
    }
}
