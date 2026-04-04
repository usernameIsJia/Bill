package com.aiblog.mapper;

import com.aiblog.entity.Bill;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 账单 Mapper 接口
 */
@Mapper
public interface BillMapper extends BaseMapper<Bill> {
    
    /**
     * 分页查询账单列表
     */
    Page<Bill> selectPageWithFilter(Page<Bill> page, 
                                     @Param("userId") Long userId,
                                     @Param("type") Integer type,
                                     @Param("startDate") String startDate,
                                     @Param("endDate") String endDate);
    
    /**
     * 查询指定日期范围内的账单
     */
    List<Bill> selectBillsByDateRange(@Param("userId") Long userId,
                                       @Param("startTime") String startTime,
                                       @Param("endTime") String endTime);
    /**
     * 根据 ID 获取账单详情
     */
    Bill selectByIdWithUser(@Param("id") Long id, @Param("userId") Long userId);
    
    /**
     * 软删除账单
     */
    int softDeleteBill(@Param("id") Long id, @Param("userId") Long userId, @Param("deleted") Integer deleted, @Param("updateTime") java.util.Date updateTime);
}
