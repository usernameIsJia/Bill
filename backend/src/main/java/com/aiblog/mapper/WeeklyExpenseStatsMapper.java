package com.aiblog.mapper;

import com.aiblog.entity.WeeklyExpenseStats;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 每周支出统计 Mapper
 */
@Mapper
public interface WeeklyExpenseStatsMapper extends BaseMapper<WeeklyExpenseStats> {
}
