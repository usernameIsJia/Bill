package com.aiblog.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.aiblog.dto.WechatLoginResponse;
import com.aiblog.entity.User;
import com.aiblog.mapper.UserMapper;
import com.aiblog.util.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements UserDetailsService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    
    @Value("${wechat.appid}")
    private String appid;
    
    @Value("${wechat.secret}")
    private String secret;
    
    private static final String JS_CODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
                        .eq(User::getDeleted, 0));
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .disabled(user.getStatus() != null && user.getStatus() != 1)
                .authorities("ROLE_USER")
                .build();
    }

    public User getByUsername(String username) {
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
                        .eq(User::getDeleted, 0));
    }

    public User getById(Long id) {
        return userMapper.selectById(id);
    }
    
    /**
     * 微信一键登录
     */
    public WechatLoginResponse wechatLogin(String code) {
        // 1. 调用微信接口，获取 openid
        String sessionResult = getWechatSession(code);
        if (StrUtil.isBlank(sessionResult)) {
            throw new RuntimeException("调用微信接口失败");
        }
        
        JSONObject sessionJson = JSONUtil.parseObj(sessionResult);
        String openid = sessionJson.getStr("openid");
        
        if (StrUtil.isBlank(openid)) {
            throw new RuntimeException("获取微信 openid 失败");
        }
        
        log.info("微信登录 - openid: {}", openid);
        
        // 2. 根据 openid 查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, openid)
                        .eq(User::getDeleted, 0));
        
        // 3. 如果用户不存在，自动注册
        if (user == null) {
            user = registerNewUser(openid);
        }
        
        // 4. 检查用户状态
        if (user.getStatus() != 1) {
            throw new RuntimeException("用户已被禁用");
        }
        
        // 5. 生成 JWT Token
        String token = jwtUtil.generateToken(user.getUsername(), user.getId());
        
        // 6. 返回登录结果
        return WechatLoginResponse.builder()
                .token(token)
                .userInfo(WechatLoginResponse.UserInfoDTO.builder()
                        .id(user.getId())
                        .username(user.getNickname() != null ? user.getNickname() : user.getUsername())
                        .nickname(user.getNickname() != null ? user.getNickname() : user.getUsername())
                        .avatar(user.getAvatar())
                        .monthlySalary(user.getMonthlySalary())
                        .monthlyBudget(user.getMonthlyBudget())
                        .build())
                .build();
    }
    
    /**
     * 调用微信接口获取 session
     */
    private String getWechatSession(String code) {
        Map<String, Object> params = new HashMap<>();
        params.put("appid", appid);
        params.put("secret", secret);
        params.put("js_code", code);
        params.put("grant_type", "authorization_code");
        
        try {
            return HttpUtil.get(JS_CODE2SESSION_URL, params);
        } catch (Exception e) {
            log.error("调用微信接口失败", e);
            return null;
        }
    }
    
    /**
     * 注册新用户
     */
    private User registerNewUser(String openid) {
        User user = new User();
        user.setUsername(openid); // 使用 openid 作为用户名
        user.setPassword(""); // 微信登录不需要密码
        user.setNickname("微信用户_" + openid.substring(0, 8));
        user.setAvatar("");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setDeleted(0);
        
        userMapper.insert(user);
        log.info("新用户注册成功 - openid: {}, userId: {}", openid, user.getId());
        
        return user;
    }
    
    /**
     * 更新用户月度预算
     */
    public void updateMonthlyBudget(Long userId, java.math.BigDecimal monthlyBudget) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        user.setMonthlyBudget(monthlyBudget);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
}
