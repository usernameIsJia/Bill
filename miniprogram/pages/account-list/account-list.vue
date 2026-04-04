<template>
  <view class="container">
    <!-- 账户概览 -->
    <view class="overview-card">
      <text class="overview-label">总余额</text>
      <text class="overview-amount">¥{{ totalBalance.toFixed(2) }}</text>
      <view class="overview-stats">
        <view class="stat-item">
          <text class="stat-text">账户数：{{ accountList.length }}</text>
        </view>
      </view>
    </view>
    
    <!-- 账户列表 -->
    <view class="account-list">
      <view 
        v-for="account in accountList" 
        :key="account.id" 
        class="account-item"
        @click="goToDetail(account.id)"
      >
        <view class="account-header">
          <view class="account-icon-wrapper">
            <text class="account-icon">{{ getAccountIcon(account.type) }}</text>
          </view>
          <view class="account-info">
            <text class="account-name">{{ getAccountTypeText(account.type) }}</text>
            <text class="account-balance">¥{{ parseFloat(account.balance).toFixed(2) }}</text>
          </view>
        </view>
        
        <view class="account-footer">
          <text class="account-time">更新时间：{{ formatTime(account.updateTime) }}</text>
          <view class="account-actions">
            <navigator 
              :url="`/pages/account-form/account-form?id=${account.id}`" 
              class="btn-edit"
            >
              编辑
            </navigator>
            <text class="btn-delete" @click.stop="deleteAccount(account)">删除</text>
          </view>
        </view>
      </view>
      
      <view v-if="accountList.length === 0" class="empty-state">
        <text class="empty-text">暂无账户记录</text>
        <button class="btn-create" @click="goToCreate">创建第一个账户</button>
      </view>
    </view>
    
    <!-- 添加按钮 -->
    <view class="add-button" @click="goToCreate">
      <text class="add-icon">+</text>
    </view>
  </view>
</template>

<script>
import { getAccountList, deleteAccount } from '@/api/account'

export default {
  data() {
    return {
      accountList: [],
      totalBalance: 0,
      loading: false
    }
  },
  onLoad() {
    this.loadData()
  },
  onShow() {
    // 每次显示页面时刷新列表（从新增页面返回时会触发）
    this.refreshData()
  },
  onPullDownRefresh() {
    this.refreshData()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const res = await getAccountList()
        if (res.code === 200 && res.data) {
          this.accountList = res.data
          // 计算总余额
          this.totalBalance = this.accountList.reduce((sum, acc) => {
            return sum + parseFloat(acc.balance || 0)
          }, 0)
        }
      } catch (e) {
        console.error('加载失败:', e)
        uni.showToast({ title: '加载失败', icon: 'none' })
      } finally {
        this.loading = false
        uni.stopPullDownRefresh()
      }
    },
    
    refreshData() {
      this.loadData()
    },
    
    getAccountIcon(type) {
      const icons = {
        '微信': '💚',
        '支付宝': '💙',
        '股票': '📈',
        '银行卡': '🏦',
        '现金': '💵',
        '其他': '💰'
      }
      return icons[type] || '💰'
    },
    
    // 将账户类型从英文转换为中文
    getAccountTypeText(type) {
      const typeMap = {
        'wechat': '微信',
        'alipay': '支付宝',
        'stock': '股票',
        'bank': '银行卡',
        'cash': '现金',
        'other': '其他'
      }
      return typeMap[type] || type
    },
    
    formatTime(timeStr) {
      if (!timeStr) return '-'
      const date = new Date(timeStr)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hour = String(date.getHours()).padStart(2, '0')
      const minute = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hour}:${minute}`
    },
    
    goToCreate() {
      uni.navigateTo({ url: '/pages/account-form/account-form?type=create' })
    },
    
    goToDetail(id) {
      uni.navigateTo({ url: `/pages/account-form/account-form?id=${id}` })
    },
    
    deleteAccount(account) {
      uni.showModal({
        title: '提示',
        content: '确定要删除这个账户吗？删除后无法恢复。',
        success: async (res) => {
          if (res.confirm) {
            try {
              const result = await deleteAccount(account.id)
              if (result.code === 200) {
                uni.showToast({ title: '删除成功', icon: 'success' })
                this.refreshData()
              }
            } catch (e) {
              console.error('删除失败:', e)
              uni.showToast({ title: '删除失败', icon: 'none' })
            }
          }
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.container {
  padding: 20rpx;
  padding-bottom: 140rpx;
  background-color: #F8FAFC;
}

.overview-card {
  background: linear-gradient(135deg, #06B6D4 0%, #0891b2 100%);
  border-radius: 16rpx;
  padding: 40rpx 32rpx;
  margin-bottom: 20rpx;
  color: #FFFFFF;
  
  .overview-label {
    display: block;
    font-size: 28rpx;
    opacity: 0.9;
    margin-bottom: 12rpx;
  }
  
  .overview-amount {
    display: block;
    font-size: 64rpx;
    font-weight: 700;
    margin-bottom: 24rpx;
  }
  
  .overview-stats {
    .stat-item {
      display: flex;
      align-items: center;
      gap: 12rpx;
      
      .stat-icon {
        font-size: 32rpx;
      }
      
      .stat-text {
        font-size: 26rpx;
        opacity: 0.9;
      }
    }
  }
}

.account-list {
  .account-item {
    background-color: #FFFFFF;
    border-radius: 12rpx;
    padding: 24rpx;
    margin-bottom: 20rpx;
  }
  
  .account-header {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;
    
    .account-icon-wrapper {
      width: 80rpx;
      height: 80rpx;
      border-radius: 50%;
      background-color: #f1f5f9;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 20rpx;
      
      .account-icon {
        font-size: 40rpx;
      }
    }
    
    .account-info {
      flex: 1;
      
      .account-name {
        display: block;
        color: #1e293b;
        font-size: 32rpx;
        font-weight: 600;
        margin-bottom: 8rpx;
      }
      
      .account-balance {
        display: block;
        color: #06B6D4;
        font-size: 36rpx;
        font-weight: 700;
      }
    }
  }
  
  .account-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-top: 20rpx;
    border-top: 1rpx solid #f1f5f9;
    
    .account-time {
      color: #64748B;
      font-size: 24rpx;
    }
    
    .account-actions {
      display: flex;
      gap: 20rpx;
      
      .btn-edit {
        color: #06B6D4;
        font-size: 26rpx;
      }
      
      .btn-delete {
        color: #EF4444;
        font-size: 26rpx;
      }
    }
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
  
  .empty-icon {
    font-size: 100rpx;
    margin-bottom: 20rpx;
  }
  
  .empty-text {
    color: #94A3B8;
    font-size: 28rpx;
    margin-bottom: 32rpx;
  }
  
  .btn-create {
    background-color: #06B6D4;
    color: #FFFFFF;
    padding: 20rpx 60rpx;
    border-radius: 8rpx;
    font-size: 28rpx;
  }
}

.add-button {
  position: fixed;
  right: 40rpx;
  bottom: 140rpx;
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background-color: #06B6D4;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 24rpx rgba(6, 182, 212, 0.4);
  
  .add-icon {
    color: #FFFFFF;
    font-size: 60rpx;
    font-weight: 300;
  }
}
</style>
