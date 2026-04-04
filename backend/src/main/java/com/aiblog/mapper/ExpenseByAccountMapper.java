package com.aiblog.mapper;

import com.aiblog.entity.ExpenseByAccount;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 按账户统计支出 Mapper
 */
@Mapper
public interface ExpenseByAccountMapper extends BaseMapper<ExpenseByAccount> {
}
