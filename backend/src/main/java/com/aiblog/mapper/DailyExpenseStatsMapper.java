package com.aiblog.mapper;

import com.aiblog.entity.DailyExpenseStats;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 每日支出统计 Mapper
 */
@Mapper
public interface DailyExpenseStatsMapper extends BaseMapper<DailyExpenseStats> {
}
