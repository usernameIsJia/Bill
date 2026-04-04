# 微信小程序登录接口说明

## 后端需要实现的接口

### 1. 微信一键登录接口

**接口地址**: `POST /api/auth/wechat`

**请求参数**:
```json
{
  "code": "微信登录凭证"
}
```

**响应格式**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "JWT token",
    "userInfo": {
      "id": 1,
      "username": "微信用户",
      "avatar": "头像 URL",
      "nickname": "微信昵称"
    }
  }
}
```

**实现逻辑**:
1. 接收前端传来的微信 code
2. 使用 code + appid + secret 调用微信接口获取 openid 和 session_key
   - 微信接口：`https://api.weixin.qq.com/sns/jscode2session`
3. 根据 openid 判断用户是否存在
   - 如果存在：生成 token 返回
   - 如果不存在：自动创建新用户，生成 token 返回
4. 返回 JWT token 和用户信息

---

### 2. 获取用户信息接口 (可选)

**接口地址**: `GET /api/auth/userinfo`

**请求头**: 
```
Authorization: Bearer <token>
```

**响应格式**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "微信用户",
    "avatar": "头像 URL",
    "nickname": "微信昵称"
  }
}
```

---

### 3. 退出登录接口 (可选)

**接口地址**: `POST /api/auth/logout`

**请求头**: 
```
Authorization: Bearer <token>
```

**响应格式**:
```json
{
  "code": 200,
  "message": "success"
}
```

---

## 小程序配置说明

### 1. manifest.json 配置

确保在 `manifest.json` 中配置了微信小程序的 AppID:

```json
"mp-weixin": {
  "appid": "",
  "setting": {
    "urlCheck": false
  }
}
```

### 2. 服务器域名配置

在微信公众平台配置服务器域名:
- request 合法域名：`https://your-api-domain.com`

开发阶段可以在开发者工具中勾选 "不校验合法域名"

---

## 前端使用说明

### 登录页面位置
`/Applications/wenjian/bolg/aiblog/miniprogram/pages/login/login.vue`

### 登录流程

1. 用户点击"微信一键登录"按钮
2. 调用 `uni.login({ provider: 'weixin' })` 获取微信 code
3. 将 code 发送到后端 `/api/auth/wechat`
4. 后端返回 token 和用户信息
5. 保存 token 到本地存储
6. 跳转到首页

### API 调用示例

```javascript
import { wechatLogin } from '@/api/auth'

// 调用微信登录
const loginRes = await uni.login({ provider: 'weixin' })

if (loginRes.code) {
  // 发送 code 到后端
  const res = await wechatLogin(loginRes.code)
  
  if (res.code === 200) {
    // 保存 token
    uni.setStorageSync('token', res.data.token)
    
    // 跳转首页
    uni.switchTab({ url: '/pages/index/index' })
  }
}
```

---

## 注意事项

1. **微信 AppID 配置**: 
   - 确保小程序 AppID 已正确配置
   - 确保 AppID 已在微信公众平台注册

2. **服务器域名**:
   - 生产环境必须配置合法的 HTTPS 域名
   - 开发环境可以在开发者工具中关闭域名校验

3. **用户隐私保护**:
   - 获取用户信息需要用户授权
   - 建议使用最新的头像昵称填写能力

4. **Token 管理**:
   - Token 存储在 localStorage 中
   - 401 错误时自动清除 token 并跳转登录页

---

## 技术栈

- 前端：uni-app (Vue 3)
- 后端：需实现微信登录相关接口
- 认证：JWT Token
