package com.aiblog.mapper;

import com.aiblog.entity.MonthlyExpenseStats;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 每月支出统计 Mapper
 */
@Mapper
public interface MonthlyExpenseStatsMapper extends BaseMapper<MonthlyExpenseStats> {
}
