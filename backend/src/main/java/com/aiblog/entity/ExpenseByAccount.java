package com.aiblog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 按账户统计支出实体
 */
@Data
@Builder
@TableName("expense_by_account")
public class ExpenseByAccount {

    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    /**
     * 统计类型：daily/weekly/monthly/yearly
     */
    private String statType;
    
    /**
     * 统计值 (日期/周数/月份/年份)
     */
    private String statValue;
    
    /**
     * 账户 ID
     */
    private Long accountId;
    
    /**
     * 账户名称
     */
    private String accountName;
    
    /**
     * 金额
     */
    private BigDecimal amount;
    
    /**
     * 占比 (%)
     */
    private BigDecimal percentage;
    
    private LocalDateTime createTime;
}
