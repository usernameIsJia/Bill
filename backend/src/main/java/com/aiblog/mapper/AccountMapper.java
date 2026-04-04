package com.aiblog.mapper;

import com.aiblog.entity.Account;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 账户 Mapper 接口
 */
@Mapper
public interface AccountMapper extends BaseMapper<Account> {

    /**
     * 软删除账户
     */
    int softDeleteAccount(@Param("id") Long id, @Param("userId") Long userId, @Param("deleted") Integer deleted, @Param("updateTime") java.util.Date updateTime);
}
