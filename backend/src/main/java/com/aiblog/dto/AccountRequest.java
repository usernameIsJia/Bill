package com.aiblog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 账户创建/更新请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountRequest {

    /**
     * 账户类型：微信、支付宝（必选）
     */
    @NotBlank(message = "账户类型不能为空")
    private String type;

    /**
     * 账户余额（必选）
     */
    @NotNull(message = "账户余额不能为空")
    @DecimalMin(value = "0.00", message = "账户余额不能为负数")
    private BigDecimal balance;
}
