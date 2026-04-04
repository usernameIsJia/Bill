package com.aiblog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 账单实体
 */
@Data
@Builder
@TableName("bill")
public class Bill {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    /**
     * 类型：1-支出，2-收入
     */
    @TableField("type")
    private Integer type;

    /**
     * 来源：微信、支付宝、其他
     */
    @TableField("source")
    private String source;

    /**
     * 自定义来源（当 source 为其他时）
     */
    @TableField("source_custom")
    private String sourceCustom;

    /**
     * 关联账户 ID
     */
    @TableField("account_id")
    private Long accountId;

    /**
     * 账户名称 (非数据库字段，用于返回给前端)
     */
    @TableField(exist = false)
    private String accountName;

    /**
     * 金额
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @TableField("deleted")
    private Integer deleted;
}
