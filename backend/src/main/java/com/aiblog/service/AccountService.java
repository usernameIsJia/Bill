package com.aiblog.service;

import com.aiblog.dto.AccountRequest;
import com.aiblog.entity.Account;
import com.aiblog.mapper.AccountMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 账户 Service
 */
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountMapper accountMapper;

    /**
     * 获取所有账户
     */
    public List<Account> getAll(Long userId) {
        LambdaQueryWrapper<Account> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Account::getUserId, userId);
        wrapper.eq(Account::getDeleted, 0);
        return accountMapper.selectList(wrapper);
    }

    /**
     * 根据 ID 获取账户
     */
    public Account getById(Long id, Long userId) {
        LambdaQueryWrapper<Account> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Account::getId, id);
        wrapper.eq(Account::getUserId, userId);
        wrapper.eq(Account::getDeleted, 0);
        return accountMapper.selectOne(wrapper);
    }

    /**
     * 根据类型获取账户
     */
    public Account getByType(Long userId, String type) {
        LambdaQueryWrapper<Account> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Account::getUserId, userId);
        wrapper.eq(Account::getType, type);
        wrapper.eq(Account::getDeleted, 0);
        return accountMapper.selectOne(wrapper);
    }

    /**
     * 创建账户
     */
    @Transactional(rollbackFor = Exception.class)
    public Account create(Long userId, AccountRequest request) {
        // 检查是否已存在该类型的账户
        Account existing = getByType(userId, request.getType());
        if (existing != null) {
            throw new RuntimeException("该类型的账户已存在：" + request.getType());
        }

        Account account = Account.builder()
                .userId(userId)
                .type(request.getType())
                .balance(request.getBalance())
                .createTime(new Date())
                .deleted(0)
                .build();

        accountMapper.insert(account);
        return account;
    }

    /**
     * 更新账户余额
     */
    @Transactional(rollbackFor = Exception.class)
    public Account update(Long id, Long userId, AccountRequest request) {
        Account account = getById(id, userId);
        if (account == null) {
            throw new RuntimeException("账户不存在");
        }

        account.setType(request.getType());
        account.setBalance(request.getBalance());
        account.setUpdateTime(new Date());

        accountMapper.updateById(account);
        return account;
    }

    /**
     * 更新账户余额（单独方法）
     */
    @Transactional(rollbackFor = Exception.class)
    public Account updateBalance(Long id, Long userId, BigDecimal balance) {
        Account account = getById(id, userId);
        if (account == null) {
            throw new RuntimeException("账户不存在");
        }

        account.setBalance(balance);
        account.setUpdateTime(new Date());

        accountMapper.updateById(account);
        return account;
    }

    /**
     * 删除账户
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long userId) {
        Account account = getById(id, userId);
        if (account == null) {
            throw new RuntimeException("账户不存在");
        }

        // 软删除账户
        java.util.Date now = new java.util.Date();
        int result = accountMapper.softDeleteAccount(id, userId, 1, now);
        
        if (result == 0) {
            throw new RuntimeException("删除账户失败");
        }
    }

    /**
     * 获取账户统计数据
     */
    public Map<String, Object> getStats(Long userId) {
        // 查询所有未删除的账户
        LambdaQueryWrapper<Account> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Account::getUserId, userId);
        wrapper.eq(Account::getDeleted, 0);
        List<Account> accounts = accountMapper.selectList(wrapper);

        // 转换为统计格式
        List<Map<String, Object>> accountList = accounts.stream()
                .map(account -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("type", account.getType());
                    item.put("balance", account.getBalance().doubleValue());
                    return item;
                })
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("accounts", accountList);

        return result;
    }
}
