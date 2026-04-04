package com.aiblog.dto;

import lombok.Data;

/**
 * 微信登录请求 DTO
 */
@Data
public class WechatLoginRequest {
    /**
     * 微信登录凭证 code
     */
    private String code;
}
