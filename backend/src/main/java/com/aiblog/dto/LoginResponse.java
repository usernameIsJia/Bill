package com.aiblog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private String username;
    private String nickname;
    private Long userId;
    private java.math.BigDecimal monthlySalary;
    private java.math.BigDecimal monthlyBudget;
}
