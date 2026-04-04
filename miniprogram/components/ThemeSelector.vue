<template>
  <view class="theme-selector" v-if="visible">
    <view class="mask" @click="close"></view>
    <view class="theme-panel">
      <view class="panel-header">
        <text class="panel-title">选择主题色</text>
        <text class="panel-close" @click="close">✕</text>
      </view>
      
      <view class="theme-grid">
        <view 
          v-for="(theme, key) in themes" 
          :key="key"
          :class="['theme-item', currentTheme === key ? 'theme-item-active' : '']"
          :style="{ backgroundColor: theme.bgDark }"
          @click="selectTheme(key)"
        >
          <view class="theme-preview" :style="{ backgroundColor: theme.primary }"></view>
          <text class="theme-name" :style="{ color: theme.textPrimary }">{{ theme.name }}</text>
          <view v-if="currentTheme === key" class="theme-check">✓</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'ThemeSelector',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    currentTheme: {
      type: String,
      default: 'cyberpunk'
    }
  },
  data() {
    return {
      themes: {
        // 赛博朋克 - 蓝青色系
        cyberpunk: {
          name: '赛博朋克',
          primary: '#06b6d4',
          bgDark: '#0f172a',
          textPrimary: '#f1f5f9'
        },
        // 星际迷航 - 深蓝色系
        startrek: {
          name: '星际迷航',
          primary: '#3b82f6',
          bgDark: '#0c1445',
          textPrimary: '#e0e7ff'
        },
        // 黑客帝国 - 绿色系
        matrix: {
          name: '黑客帝国',
          primary: '#22c55e',
          bgDark: '#0a1f0d',
          textPrimary: '#dcfce7'
        },
        // 炽热橙光 - 橙色系
        fieryorange: {
          name: '炽热橙光',
          primary: '#f97316',
          bgDark: '#1a0f0a',
          textPrimary: '#ffedd5'
        },
        // 极光白 - 亮色系
        aurorawhite: {
          name: '极光白',
          primary: '#0ea5e9',
          bgDark: '#f8fafc',
          textPrimary: '#0f172a'
        }
      }
    }
  },
  methods: {
    close() {
      this.$emit('update:visible', false)
    },
    selectTheme(themeKey) {
      this.$emit('change', themeKey)
      this.close()
    }
  }
}
</script>

<style lang="scss" scoped>
.theme-selector {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 1000;
  
  .mask {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-color: rgba(0, 0, 0, 0.7);
  }
  
  .theme-panel {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    background-color: #1E293B;
    border-radius: 24rpx 24rpx 0 0;
    padding: 32rpx;
    animation: slideUp 0.3s ease-out;
    
    .panel-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 32rpx;
      
      .panel-title {
        color: #F1F5F9;
        font-size: 32rpx;
        font-weight: 600;
      }
      
      .panel-close {
        color: #94A3B8;
        font-size: 40rpx;
        padding: 10rpx;
      }
    }
    
    .theme-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 20rpx;
      
      .theme-item {
        position: relative;
        border-radius: 16rpx;
        padding: 32rpx 24rpx;
        display: flex;
        flex-direction: column;
        align-items: center;
        transition: all 0.3s;
        border: 2rpx solid transparent;
        
        &.theme-item-active {
          border-color: #06B6D4;
        }
        
        .theme-preview {
          width: 60rpx;
          height: 60rpx;
          border-radius: 50%;
          margin-bottom: 16rpx;
          box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.2);
        }
        
        .theme-name {
          font-size: 28rpx;
          margin-bottom: 12rpx;
        }
        
        .theme-check {
          position: absolute;
          top: 16rpx;
          right: 16rpx;
          width: 40rpx;
          height: 40rpx;
          background-color: #06B6D4;
          color: #FFFFFF;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 28rpx;
          font-weight: bold;
        }
      }
    }
  }
}

@keyframes slideUp {
  from {
    transform: translateY(100%);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}
</style>
