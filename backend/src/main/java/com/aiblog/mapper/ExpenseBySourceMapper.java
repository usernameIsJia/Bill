package com.aiblog.mapper;

import com.aiblog.entity.ExpenseBySource;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 按来源统计支出 Mapper
 */
@Mapper
public interface ExpenseBySourceMapper extends BaseMapper<ExpenseBySource> {
}
