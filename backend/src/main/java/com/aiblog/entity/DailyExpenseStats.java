package com.aiblog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日支出统计实体
 */
@Data
@Builder
@TableName("daily_expense_stats")
public class DailyExpenseStats {

    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    /**
     * 统计日期
     */
    private LocalDate statDate;
    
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
    
    private LocalDateTime createTime;
}
