package com.aiblog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 每月支出统计实体
 */
@Data
@Builder
@TableName("monthly_expense_stats")
public class MonthlyExpenseStats {

    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    /**
     * 年月 (格式：2026-01)
     */
    private String yearAndMonth;
    
    /**
     * 总支出
     */
    private BigDecimal totalExpense;
    
    /**
     * 总收入
     */
    private BigDecimal totalIncome;
    
    /**
     * 支出笔数
     */
    private Integer expenseCount;
    
    /**
     * 收入笔数
     */
    private Integer incomeCount;
    
    /**
     * 预算
     */
    private BigDecimal budget;
    
    private LocalDateTime createTime;
}
