package com.aiblog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 账单创建/更新请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillRequest {

    /**
     * 类型：1-支出，2-收入（必选）
     */
    @NotNull(message = "类型不能为空")
    private Integer type;

    /**
     * 来源：微信、支付宝、其他（可选）
     */
    private String source;

    /**
     * 自定义来源（当 source 为其他时）（可选）
     */
    private String sourceCustom;

    /**
     * 关联账户 ID（必选）
     */
    @NotNull(message = "请选择关联账户")
    private Long accountId;

    /**
     * 金额（必选）
     */
    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于 0")
    private BigDecimal amount;

    /**
     * 备注（可选）
     */
    private String remark;
}
