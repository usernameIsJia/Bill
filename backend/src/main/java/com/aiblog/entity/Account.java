package com.aiblog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 账户实体
 */
@Data
@Builder
@TableName("account")
public class Account {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /**
     * 账户类型：微信、支付宝
     */
    private String type;

    /**
     * 账户余额
     */
    private BigDecimal balance;

    private Date createTime;
    private Date updateTime;
    private Integer deleted;
}
