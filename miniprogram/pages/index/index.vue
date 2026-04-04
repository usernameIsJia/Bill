<template>
  <view class="container">
    <view class="card">
      <text class="card-title">今日概览</text>
      
      <view class="today-stats">
        <view class="stat-main">
          <text class="stat-label">今日消费</text>
          <text class="stat-amount">¥{{ todayData.totalExpense.toFixed(2) }}</text>
        </view>
        <view class="stat-sub">
          <view class="sub-item">
            <text class="sub-label">支出笔数</text>
            <text class="sub-value">{{ todayData.expenseCount }}</text>
          </view>
          <view class="sub-divider"></view>
          <view class="sub-item">
            <text class="sub-label">收入笔数</text>
            <text class="sub-value">{{ todayData.incomeCount }}</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 本月预计结余 -->
    <view class="card monthly-surplus-card">
      <text class="card-title">本月预计结余</text>
      
      <view class="surplus-content">
        <view class="surplus-row">
          <text class="surplus-label">月薪</text>
          <text class="surplus-value salary">¥{{ monthlySalary.toFixed(2) }}</text>
        </view>
        <view class="surplus-row">
          <text class="surplus-label">支出预算</text>
          <text class="surplus-value budget">¥{{ monthlyBudget.toFixed(2) }}</text>
        </view>
        <view class="surplus-row">
          <text class="surplus-label">本月已消费</text>
          <text class="surplus-value expense">¥{{ monthExpense.toFixed(2) }}</text>
        </view>
        
        <!-- 预算进度条 -->
        <view class="budget-progress" v-if="monthlyBudget > 0">
          <view class="progress-bar">
            <view 
              class="progress-fill" 
              :style="{ width: budgetPercentage + '%', backgroundColor: progressColor }"
            ></view>
          </view>
          <view class="progress-text">
            <text class="percentage">{{ budgetPercentage.toFixed(1) }}%</text>
            <text class="detail">已使用 ¥{{ monthExpense.toFixed(2) }} / ¥{{ monthlyBudget.toFixed(2) }}</text>
          </view>
        </view>
        
        <view class="surplus-divider"></view>
        <view class="surplus-row surplus-total">
          <text class="surplus-label">预计结余</text>
          <text :class="['surplus-value', 'surplus-amount', monthSurplus >= 0 ? 'positive' : 'negative']">
            ¥{{ Math.abs(monthSurplus).toFixed(2) }}
          </text>
        </view>
      </view>
      
      <view class="action-btns">
        <view class="set-salary-btn" @click="showSetSalaryModal = true">
          <text class="btn-text">{{ monthlySalary > 0 ? '修改月薪' : '设置月薪' }}</text>
        </view>
        <view class="set-budget-btn" @click="showSetBudgetModal = true">
          <text class="btn-text">{{ monthlyBudget > 0 ? '修改预算' : '设置预算' }}</text>
        </view>
      </view>
    </view>
    
    <view class="quick-actions">
      <text class="section-title">快捷操作</text>
      
      <view class="action-grid">
        <navigator url="/pages/bill-form/bill-form?type=create" class="action-item">
          <text class="action-icon">💰</text>
          <text class="action-text">记一笔</text>
        </navigator>
        
        <view class="action-item" @click="goToBillList">
          <text class="action-icon">📊</text>
          <text class="action-text">账单明细</text>
        </view>
        
        <view class="action-item" @click="goToAccountList">
          <text class="action-icon">💳</text>
          <text class="action-text">账户管理</text>
        </view>
        
        <navigator url="/pages/account-form/account-form?type=create" class="action-item">
          <text class="action-icon">➕</text>
          <text class="action-text">添加账户</text>
        </navigator>
      </view>
    </view>
    
    <!-- 设置月薪弹窗 -->
    <view v-if="showSetSalaryModal" class="modal-overlay" @click="showSetSalaryModal = false">
      <view class="modal-content" @click.stop>
        <view class="modal-header">
          <text class="modal-title">设置月薪</text>
        </view>
        <view class="modal-body">
          <input 
            type="digit" 
            v-model="tempSalary" 
            class="salary-input"
            placeholder="请输入月薪金额"
          />
        </view>
        <view class="modal-footer">
          <button class="modal-btn cancel" @click="showSetSalaryModal = false">取消</button>
          <button class="modal-btn confirm" @click="saveMonthlySalary">确定</button>
        </view>
      </view>
    </view>
    
    <!-- 设置预算弹窗 -->
    <view v-if="showSetBudgetModal" class="modal-overlay" @click="showSetBudgetModal = false">
      <view class="modal-content" @click.stop>
        <view class="modal-header">
          <text class="modal-title">设置本月支出预算</text>
        </view>
        <view class="modal-body">
          <input 
            type="digit" 
            v-model="tempBudget" 
            class="salary-input"
            placeholder="请输入预算金额"
          />
        </view>
        <view class="modal-footer">
          <button class="modal-btn cancel" @click="showSetBudgetModal = false">取消</button>
          <button class="modal-btn confirm" @click="saveMonthlyBudget">确定</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { getTodayStats, getMonthStats } from '@/api/bill'
import { updateMonthlyBudget as updateBudgetApi } from '@/api/auth'

export default {
  data() {
    return {
      todayData: {
        totalExpense: 0,
        expenseCount: 0,
        incomeCount: 0
      },
      monthlySalary: 0,
      monthlyBudget: 0,
      monthExpense: 0,
      monthSurplus: 0,
      showSetSalaryModal: false,
      showSetBudgetModal: false,
      tempSalary: '',
      tempBudget: '',
      Math: Math // 引入 Math 对象供模板使用
    }
  },
  computed: {
    // 预算百分比
    budgetPercentage() {
      if (this.monthlyBudget <= 0) return 0
      const percentage = (this.monthExpense / this.monthlyBudget) * 100
      return Math.min(percentage, 100)
    },
    // 进度条颜色
    progressColor() {
      if (this.budgetPercentage < 80) {
        return '#10B981' // 绿色 - 安全
      } else if (this.budgetPercentage < 100) {
        return '#F59E0B' // 橙色 - 警告
      } else {
        return '#EF4444' // 红色 - 超支
      }
    }
  },
  onLoad() {
    // 固定使用白色主题
    this.loadTodayStats()
    this.loadMonthlyData()
  },
  onShow() {
    // 每次显示页面时刷新数据
    this.loadTodayStats()
    this.loadMonthlyData()
  },
  methods: {
    async loadTodayStats() {
      try {
        const token = uni.getStorageSync('token')
        if (!token) {
          return
        }
        
        const res = await getTodayStats()
        if (res.code === 200 && res.data) {
          this.todayData = {
            totalExpense: res.data.totalExpense || 0,
            expenseCount: res.data.expenseCount || 0,
            incomeCount: res.data.incomeCount || 0
          }
        }
      } catch (e) {
        console.error('加载今日统计失败:', e)
      }
    },
    
    async loadMonthlyData() {
      try {
        const token = uni.getStorageSync('token')
        if (!token) {
          return
        }
        
        // 加载月薪 (从用户信息获取)
        const userInfo = uni.getStorageSync('userInfo')
        if (userInfo && userInfo.monthlySalary) {
          this.monthlySalary = parseFloat(userInfo.monthlySalary)
        }
        // 加载预算 (从用户信息获取)
        if (userInfo && userInfo.monthlyBudget) {
          this.monthlyBudget = parseFloat(userInfo.monthlyBudget)
        }
        
        // 加载本月消费统计
        const res = await getMonthStats()
        if (res.code === 200 && res.data) {
          this.monthExpense = parseFloat(res.data.totalExpense || 0)
          this.monthSurplus = this.monthlySalary - this.monthExpense
        }
      } catch (e) {
        console.error('加载月度数据失败:', e)
      }
    },
    
    saveMonthlySalary() {
      const salary = parseFloat(this.tempSalary)
      if (!salary || salary <= 0) {
        uni.showToast({ title: '请输入有效的月薪金额', icon: 'none' })
        return
      }
      
      // 保存到本地存储
      const userInfo = uni.getStorageSync('userInfo') || {}
      userInfo.monthlySalary = salary
      uni.setStorageSync('userInfo', userInfo)
      
      this.monthlySalary = salary
      this.monthSurplus = salary - this.monthExpense
      this.showSetSalaryModal = false
      this.tempSalary = ''
      
      uni.showToast({ title: '设置成功', icon: 'success' })
    },
    
    saveMonthlyBudget() {
      const budget = parseFloat(this.tempBudget)
      if (!budget || budget <= 0) {
        uni.showToast({ title: '请输入有效的预算金额', icon: 'none' })
        return
      }
      
      // 调用后端 API 保存预算
      updateBudgetApi(budget).then(res => {
        if (res.code === 200) {
          // 保存到本地存储
          const userInfo = uni.getStorageSync('userInfo') || {}
          userInfo.monthlyBudget = budget
          uni.setStorageSync('userInfo', userInfo)
          
          this.monthlyBudget = budget
          this.showSetBudgetModal = false
          this.tempBudget = ''
          
          uni.showToast({ title: '设置成功', icon: 'success' })
        } else {
          uni.showToast({ title: res.message || '设置失败', icon: 'none' })
        }
      }).catch(err => {
        console.error('保存预算失败:', err)
        uni.showToast({ title: '设置失败，请重试', icon: 'none' })
      })
    },
    
    goToBillList() {
      uni.switchTab({
        url: '/pages/bill-list/bill-list'
      })
    },
    goToAccountList() {
      uni.switchTab({
        url: '/pages/account-list/account-list'
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.container {
  min-height: 100vh;
  background-color: #F8FAFC;
  padding: 20rpx;
}

.card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16rpx;
  padding: 40rpx 32rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 8rpx 32rpx rgba(102, 126, 234, 0.3);
  
  .card-title {
    display: block;
    font-size: 32rpx;
    font-weight: 600;
    color: rgba(255, 255, 255, 0.9);
    margin-bottom: 32rpx;
  }
  
  .today-stats {
    .stat-main {
      margin-bottom: 32rpx;
      
      .stat-label {
        display: block;
        font-size: 28rpx;
        color: rgba(255, 255, 255, 0.8);
        margin-bottom: 12rpx;
      }
      
      .stat-amount {
        display: block;
        font-size: 72rpx;
        font-weight: 700;
        color: #FFFFFF;
        line-height: 1;
      }
    }
    
    .stat-sub {
      display: flex;
      align-items: center;
      justify-content: space-around;
      background: rgba(255, 255, 255, 0.15);
      border-radius: 12rpx;
      padding: 24rpx 20rpx;
      
      .sub-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 8rpx;
        
        .sub-label {
          font-size: 24rpx;
          color: rgba(255, 255, 255, 0.7);
        }
        
        .sub-value {
          font-size: 36rpx;
          font-weight: 700;
          color: #FFFFFF;
        }
      }
      
      .sub-divider {
        width: 1rpx;
        height: 60rpx;
        background: rgba(255, 255, 255, 0.3);
      }
    }
  }
}

.quick-actions {
  .section-title {
    display: block;
    font-size: 32rpx;
    font-weight: 600;
    color: #0F172A;
    margin-bottom: 24rpx;
  }
  
  .action-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 20rpx;
    
    .action-item {
      background-color: #FFFFFF;
      border-radius: 12rpx;
      padding: 40rpx 20rpx;
      display: flex;
      flex-direction: column;
      align-items: center;
      box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
      
      .action-icon {
        font-size: 48rpx;
        margin-bottom: 16rpx;
      }
      
      .action-text {
        font-size: 26rpx;
        color: #64748B;
      }
    }
  }
}

// 本月预计结余卡片
.monthly-surplus-card {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  
  .surplus-content {
    background: rgba(255, 255, 255, 0.15);
    border-radius: 12rpx;
    padding: 24rpx;
    margin-bottom: 20rpx;
    
    .surplus-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16rpx;
      
      &.surplus-total {
        margin-bottom: 0;
        padding-top: 16rpx;
        
        .surplus-label {
          font-size: 32rpx;
          font-weight: 600;
          color: #FFFFFF;
        }
      }
      
      .surplus-label {
        font-size: 28rpx;
        color: rgba(255, 255, 255, 0.8);
      }
      
      .surplus-value {
        font-size: 32rpx;
        font-weight: 700;
        color: #FFFFFF;
        
        &.salary {
          color: #FFFFFF;
        }
        
        &.budget {
          color: #34D399; // 绿色 - 与支出分析总收入颜色一致
        }
        
        &.expense {
          color: #FBBF24; // 琥珀色 - 已消费 (比预算稍深一点)
        }
        
        &.surplus-amount {
          font-size: 40rpx;
          
          &.positive {
            color: #34D399;
          }
          
          &.negative {
            color: #F87171;
          }
        }
      }
    }
    
    // 预算进度条
    .budget-progress {
      margin: 20rpx 0;
      padding: 20rpx;
      background: rgba(255, 255, 255, 0.1);
      border-radius: 12rpx;
      
      .progress-bar {
        width: 100%;
        height: 20rpx;
        background: rgba(255, 255, 255, 0.2);
        border-radius: 10rpx;
        overflow: hidden;
        margin-bottom: 12rpx;
        
        .progress-fill {
          height: 100%;
          border-radius: 10rpx;
          transition: all 0.3s ease;
        }
      }
      
      .progress-text {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .percentage {
          font-size: 28rpx;
          font-weight: 600;
          color: #FFFFFF;
        }
        
        .detail {
          font-size: 24rpx;
          color: rgba(255, 255, 255, 0.7);
        }
      }
    }
    
    .surplus-divider {
      height: 1rpx;
      background: rgba(255, 255, 255, 0.3);
      margin: 16rpx 0;
    }
  }
  
  .action-btns {
    display: flex;
    gap: 16rpx;
    
    .set-salary-btn,
    .set-budget-btn {
      flex: 1;
      height: 80rpx;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 12rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: all 0.3s ease;
      
      &:active {
        background: rgba(255, 255, 255, 0.3);
      }
      
      .btn-text {
        font-size: 28rpx;
        font-weight: 600;
        color: #FFFFFF;
      }
    }
  }
}

// 弹窗样式
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  
  .modal-content {
    width: 90%;
    max-width: 600rpx;
    background: #FFFFFF;
    border-radius: 16rpx;
    overflow: hidden;
    animation: modalIn 0.3s ease-out;
    
    .modal-header {
      padding: 32rpx;
      text-align: center;
      border-bottom: 1rpx solid #f1f5f9;
      
      .modal-title {
        font-size: 36rpx;
        font-weight: 600;
        color: #1e293b;
      }
    }
    
    .modal-body {
      padding: 40rpx 32rpx;
      
      .salary-input {
        width: 100%;
        height: 88rpx;
        background: #f1f5f9;
        border-radius: 12rpx;
        padding: 0 24rpx;
        font-size: 32rpx;
        text-align: center;
      }
    }
    
    .modal-footer {
      display: flex;
      padding: 24rpx;
      gap: 20rpx;
      
      .modal-btn {
        flex: 1;
        height: 88rpx;
        border-radius: 12rpx;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 32rpx;
        border: none;
        
        &.cancel {
          background: #f1f5f9;
          color: #64748b;
        }
        
        &.confirm {
          background: linear-gradient(135deg, #10B981 0%, #059669 100%);
          color: #FFFFFF;
        }
      }
    }
  }
}

@keyframes modalIn {
  from {
    opacity: 0;
    transform: scale(0.9) translateY(-20rpx);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}
</style>
