<template>
  <view class="login-container">
    <!-- 背景装饰 -->
    <view class="bg-decoration">
      <view class="circle circle-1"></view>
      <view class="circle circle-2"></view>
      <view class="circle circle-3"></view>
    </view>
    
    <!-- 登录卡片 -->
    <view class="login-card">
      <!-- Logo/图标区域 -->
      <view class="logo-section">
        <view class="logo-icon">
          <text class="icon-text">✏️</text>
        </view>
      </view>
      
      <!-- 标题区域 -->
      <view class="header-section">
        <text class="subtitle">记一笔</text>
      </view>
      
      <!-- 登录按钮 -->
      <view class="login-section">
        <view class="wechat-login-btn">
          <button 
            class="btn-wechat" 
            :loading="loading"
            @click="handleWechatLogin"
          >
            <view class="btn-content">
              <text class="wechat-text">微信一键登录</text>
            </view>
          </button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { wechatLogin } from '@/api/auth'

export default {
  data() {
    return {
      loading: false
    }
  },
  onLoad() {
    // 检查本地是否有 token，如果有则直接跳转到首页
    const token = uni.getStorageSync('token')
    if (token) {
      console.log('检测到本地缓存 token，自动登录')
      uni.switchTab({
        url: '/pages/index/index'
      })
    }
  },
  methods: {
    async handleWechatLogin() {
      console.log('开始登录...')
      this.loading = true
      
      try {
        // 1. 调用微信登录接口，获取 code
        console.log('调用 uni.login...')
        const loginRes = await uni.login({ provider: 'weixin' })
        console.log('微信登录返回:', loginRes)
        
        if (loginRes.code) {
          // 2. 将 code 发送到后端，换取 token
          console.log('发送请求到后端，code:', loginRes.code)
          const res = await wechatLogin(loginRes.code)
          console.log('后端响应:', res)
          
          if (res.code === 200 && res.data) {
            // 3. 保存 token 和用户信息到本地
            const newToken = res.data.token
            uni.setStorageSync('token', newToken)
            uni.setStorageSync('userInfo', res.data.userInfo || {})
            
            console.log('登录成功，token 已保存到本地:', newToken)
            
            uni.showToast({
              title: '登录成功',
              icon: 'success'
            })
            
            // 4. 跳转到首页
            setTimeout(() => {
              uni.switchTab({
                url: '/pages/index/index'
              })
            }, 1500)
          } else {
            throw new Error(res.message || '登录失败')
          }
        } else {
          throw new Error('微信登录失败')
        }
      } catch (e) {
        console.error('登录失败:', e)
        // 如果是 401 错误，不要清除 token（可能是刚保存的）
        if (e.message !== '未授权') {
          uni.removeStorageSync('token')
          uni.removeStorageSync('userInfo')
        }
        uni.showToast({
          title: e.message || '登录失败，请重试',
          icon: 'none'
        })
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

// 背景装饰
.bg-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  z-index: 0;
  
  .circle {
    position: absolute;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.1);
    animation: float 6s ease-in-out infinite;
    
    &.circle-1 {
      width: 300rpx;
      height: 300rpx;
      top: -100rpx;
      left: -100rpx;
      background: linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%);
      animation-delay: 0s;
    }
    
    &.circle-2 {
      width: 400rpx;
      height: 400rpx;
      bottom: -150rpx;
      right: -150rpx;
      background: linear-gradient(135deg, rgba(255,255,255,0.08) 0%, rgba(255,255,255,0.03) 100%);
      animation-delay: 2s;
    }
    
    &.circle-3 {
      width: 200rpx;
      height: 200rpx;
      top: 30%;
      right: 10%;
      background: linear-gradient(135deg, rgba(255,255,255,0.12) 0%, rgba(255,255,255,0.06) 100%);
      animation-delay: 4s;
    }
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) scale(1);
  }
  50% {
    transform: translateY(-20rpx) scale(1.05);
  }
}

.login-card {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 640rpx;
  padding: 60rpx 40rpx;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 32rpx;
  box-shadow: 0 8rpx 48rpx rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  align-items: center;
  animation: slideUp 0.6s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(40rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

// Logo 区域
.logo-section {
  margin-bottom: 40rpx;
  
  .logo-icon {
    width: 144rpx;
    height: 144rpx;
    border-radius: 32rpx;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 8rpx 24rpx rgba(102, 126, 234, 0.4);
    animation: pulse 2s ease-in-out infinite;
    
    .icon-text {
      font-size: 64rpx;
      filter: drop-shadow(0 2rpx 4rpx rgba(0,0,0,0.2));
    }
  }
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 8rpx 24rpx rgba(102, 126, 234, 0.4);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 12rpx 32rpx rgba(102, 126, 234, 0.5);
  }
}

// 标题区域
.header-section {
  text-align: center;
  margin-bottom: 60rpx;
  
  .title {
    display: block;
    font-size: 52rpx;
    font-weight: 800;
    color: #1a202c;
    margin-bottom: 12rpx;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
  
  .subtitle {
    display: block;
    font-size: 28rpx;
    color: #718096;
    letter-spacing: 1rpx;
  }
}

// 登录按钮区域
.login-section {
  width: 100%;
  margin-bottom: 50rpx;
  
  .wechat-login-btn {
    width: 100%;
    
    .btn-wechat {
      width: 100%;
      height: 100rpx;
      border-radius: 20rpx;
      background: linear-gradient(135deg, #07C160 0%, #10B981 100%);
      border: none;
      display: flex;
      align-items: center;
      justify-content: center;
      box-shadow: 0 8rpx 32rpx rgba(7, 193, 96, 0.35);
      transition: all 0.3s ease;
      position: relative;
      overflow: visible;
      
      &::after {
        border: none;
      }
      
      .btn-content {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 16rpx;
        width: 100%;
        
        .wechat-icon {
          font-size: 40rpx;
          line-height: 1;
        }
        
        .wechat-text {
          font-size: 34rpx;
          font-weight: 600;
          color: #FFFFFF;
          letter-spacing: 1rpx;
        }
      }
      
      &:active {
        transform: scale(0.98);
        box-shadow: 0 4rpx 16rpx rgba(7, 193, 96, 0.25);
      }
    }
  }
}

// 提示区域
.tips-section {
  display: flex;
  flex-direction: row;
  justify-content: space-around;
  width: 100%;
  padding-top: 30rpx;
  border-top: 1rpx solid rgba(0, 0, 0, 0.05);
  
  .tip-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12rpx;
    
    .tip-icon {
      font-size: 36rpx;
      filter: drop-shadow(0 2rpx 4rpx rgba(0,0,0,0.1));
    }
    
    .tip-text {
      font-size: 22rpx;
      color: #94A3B8;
      white-space: nowrap;
    }
  }
}
</style>
