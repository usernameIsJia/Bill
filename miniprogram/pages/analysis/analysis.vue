<template>
  <view class="container">
    <!-- 顶部切换 -->
    <view class="tabs">
      <view 
        :class="['tab-item', currentTab === 'weekly' ? 'active' : '']"
        @click="switchTab('weekly')"
      >
        周度
      </view>
      <view 
        :class="['tab-item', currentTab === 'monthly' ? 'active' : '']"
        @click="switchTab('monthly')"
      >
        月度
      </view>
      <view 
        :class="['tab-item', currentTab === 'yearly' ? 'active' : '']"
        @click="switchTab('yearly')"
      >
        年度
      </view>
    </view>

    <!-- 时间选择 -->
    <view class="time-selector">
      <picker mode="selector" :range="timeOptions" range-key="label" @change="onTimeChange">
        <view class="time-picker">
          <text>{{ selectedTimeLabel }}</text>
          <text class="arrow">▼</text>
        </view>
      </picker>
    </view>

    <!-- 总支出概览 -->
    <view class="overview-card">
      <view class="card-header">
        <text class="card-title">支出概览</text>
      </view>
      <view class="overview-content">
        <view class="stat-row">
          <text class="stat-label">总支出</text>
          <text class="stat-amount expense">¥{{ overview.totalExpense.toFixed(2) }}</text>
        </view>
        <view class="stat-row">
          <text class="stat-label">总收入</text>
          <text class="stat-amount income">¥{{ overview.totalIncome.toFixed(2) }}</text>
        </view>
        <view class="stat-row">
          <text class="stat-label">结余</text>
          <text :class="['stat-amount', overview.balance >= 0 ? 'positive' : 'negative']">
            ¥{{ Math.abs(overview.balance).toFixed(2) }}
          </text>
        </view>
        <view class="stat-divider"></view>
        <view class="comparison">
          <text class="comparison-label">较上期</text>
          <text :class="['comparison-value', overview.changePercent >= 0 ? 'up' : 'down']">
            {{ overview.changePercent >= 0 ? '+' : '' }}{{ overview.changePercent.toFixed(1) }}%
          </text>
        </view>
      </view>
    </view>

    <!-- 按来源分类 -->
    <view class="analysis-card">
      <view class="card-header">
        <text class="card-title">支出来源分布</text>
      </view>
      <view class="source-list">
        <view class="source-item" v-for="(item, index) in sourceData" :key="index">
          <view class="source-info">
            <text class="source-name">{{ item.source }}</text>
            <text class="source-amount">¥{{ item.amount.toFixed(2) }}</text>
          </view>
          <view class="source-bar">
            <view 
              class="source-fill" 
              :style="{ width: item.percentage + '%', backgroundColor: getSourceColor(index) }"
            ></view>
          </view>
          <text class="source-percentage">{{ item.percentage.toFixed(1) }}%</text>
        </view>
      </view>
    </view>

    <!-- 按账户分类 -->
    <view class="analysis-card">
      <view class="card-header">
        <text class="card-title">账户支出分布</text>
      </view>
      <view class="account-list">
        <view class="account-item" v-for="(item, index) in accountData" :key="index">
          <view class="account-info">
            <text class="account-name">{{ item.accountName }}</text>
            <text class="account-amount">¥{{ item.amount.toFixed(2) }}</text>
          </view>
          <view class="account-bar">
            <view 
              class="account-fill" 
              :style="{ width: item.percentage + '%', backgroundColor: getAccountColor(index) }"
            ></view>
          </view>
          <text class="account-percentage">{{ item.percentage.toFixed(1) }}%</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { getWeeklyAnalysis, getMonthlyAnalysis, getYearlyAnalysis } from '@/api/analysis'

export default {
  data() {
    return {
      currentTab: 'weekly',
      timeOptions: [],
      selectedTimeIndex: 0,
      selectedTimeLabel: '',
      overview: {
        totalExpense: 0,
        totalIncome: 0,
        balance: 0,
        changePercent: 0
      },
      sourceData: [],
      accountData: [],
      Math: Math
    }
  },
  onLoad() {
    this.initTimeOptions()
    this.loadAnalysisData()
  },
  methods: {
    switchTab(tab) {
      this.currentTab = tab
      this.selectedTimeIndex = 0
      this.initTimeOptions()
      this.loadAnalysisData()
    },
    
    initTimeOptions() {
      const now = new Date()
      const options = []
      
      if (this.currentTab === 'weekly') {
        // 最近 12 周
        for (let i = 0; i < 12; i++) {
          const date = new Date(now.getFullYear(), now.getMonth(), now.getDate() - i * 7)
          const year = date.getFullYear()
          const week = this.getWeekNumber(date)
          const label = `${year}年 第${week.toString().padStart(2, '0')}周`
          options.push({
            label,
            value: `${year}-W${week.toString().padStart(2, '0')}`
          })
        }
      } else if (this.currentTab === 'monthly') {
        // 最近 12 个月
        for (let i = 0; i < 12; i++) {
          const year = now.getFullYear() - Math.floor((now.getMonth() - i) / 12)
          const month = ((now.getMonth() - i) % 12 + 12) % 12 + 1
          const label = `${year}年${month}月`
          options.push({
            label,
            value: `${year}-${month.toString().padStart(2, '0')}`
          })
        }
      } else {
        // 最近 5 年
        for (let i = 0; i < 5; i++) {
          const year = now.getFullYear() - i
          options.push({
            label: `${year}年`,
            value: year.toString()
          })
        }
      }
      
      this.timeOptions = options
      this.selectedTimeLabel = options[0].label
    },
    
    onTimeChange(e) {
      this.selectedTimeIndex = e.detail.value
      this.selectedTimeLabel = this.timeOptions[this.selectedTimeIndex].label
      this.loadAnalysisData()
    },
    
    async loadAnalysisData() {
      try {
        const timeValue = this.timeOptions[this.selectedTimeIndex].value
        
        let res
        if (this.currentTab === 'weekly') {
          res = await getWeeklyAnalysis(timeValue)
        } else if (this.currentTab === 'monthly') {
          res = await getMonthlyAnalysis(timeValue)
        } else {
          res = await getYearlyAnalysis(timeValue)
        }
        
        if (res.code === 200 && res.data) {
          this.overview = {
            totalExpense: res.data.totalExpense || 0,
            totalIncome: res.data.totalIncome || 0,
            balance: (res.data.totalIncome || 0) - (res.data.totalExpense || 0),
            changePercent: res.data.changePercent || 0
          }
          
          this.sourceData = res.data.bySource || []
          this.accountData = res.data.byAccount || []
        }
      } catch (e) {
        console.error('加载分析数据失败:', e)
      }
    },
    
    getWeekNumber(date) {
      const firstDayOfYear = new Date(date.getFullYear(), 0, 1)
      const pastDays = Math.floor((date - firstDayOfYear) / 86400000)
      return Math.ceil((pastDays + firstDayOfYear.getDay() + 1) / 7)
    },
    
    getSourceColor(index) {
      const colors = ['#10B981', '#3B82F6', '#F59E0B', '#EF4444', '#8B5CF6', '#EC4899']
      return colors[index % colors.length]
    },
    
    getAccountColor(index) {
      const colors = ['#10B981', '#3B82F6', '#F59E0B', '#EF4444', '#8B5CF6', '#EC4899']
      return colors[index % colors.length]
    }
  }
}
</script>

<style>
.container {
  padding: 20rpx;
  background: #F8FAFC;
  min-height: 100vh;
}

/* 顶部切换 */
.tabs {
  display: flex;
  gap: 20rpx;
  margin-bottom: 30rpx;
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 8rpx;
}

.tabs .tab-item {
  flex: 1;
  text-align: center;
  padding: 16rpx 0;
  font-size: 28rpx;
  color: #64748B;
  border-radius: 8rpx;
  transition: all 0.3s ease;
}

.tabs .tab-item.active {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  color: #FFFFFF;
  font-weight: 600;
}

/* 时间选择 */
.time-selector {
  margin-bottom: 20rpx;
}

.time-selector .time-picker {
  background: #FFFFFF;
  padding: 24rpx;
  border-radius: 12rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 32rpx;
  color: #1E293B;
}

.time-selector .time-picker .arrow {
  font-size: 24rpx;
  color: #94A3B8;
}

/* 概览卡片 */
.overview-card {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  border-radius: 16rpx;
  padding: 32rpx;
  margin-bottom: 20rpx;
}

.overview-card .overview-content .stat-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.overview-card .overview-content .stat-row .stat-label {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.8);
}

.overview-card .overview-content .stat-row .stat-amount {
  font-size: 36rpx;
  font-weight: 700;
  color: #FFFFFF;
}

.overview-card .overview-content .stat-row .stat-amount.expense {
  color: #FCD34D;
}

.overview-card .overview-content .stat-row .stat-amount.income {
  color: #34D399;
}

.overview-card .overview-content .stat-row .stat-amount.positive {
  color: #34D399;
}

.overview-card .overview-content .stat-row .stat-amount.negative {
  color: #F87171;
}

.overview-card .overview-content .stat-divider {
  height: 1rpx;
  background: rgba(255, 255, 255, 0.3);
  margin: 20rpx 0;
}

.overview-card .overview-content .comparison {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.overview-card .overview-content .comparison .comparison-label {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.8);
}

.overview-card .overview-content .comparison .comparison-value {
  font-size: 32rpx;
  font-weight: 700;
}

.overview-card .overview-content .comparison .comparison-value.up {
  color: #F87171;
}

.overview-card .overview-content .comparison .comparison-value.down {
  color: #34D399;
}

/* 分析卡片 */
.analysis-card {
  background: #FFFFFF;
  border-radius: 16rpx;
  padding: 32rpx;
  margin-bottom: 20rpx;
}

.analysis-card .card-header {
  margin-bottom: 24rpx;
}

.analysis-card .card-header .card-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #1E293B;
}

/* 来源列表 */
.source-list .source-item {
  margin-bottom: 24rpx;
}

.source-list .source-item .source-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12rpx;
}

.source-list .source-item .source-info .source-name {
  font-size: 28rpx;
  color: #64748B;
}

.source-list .source-item .source-info .source-amount {
  font-size: 30rpx;
  font-weight: 600;
  color: #1E293B;
}

.source-list .source-item .source-bar {
  width: 100%;
  height: 12rpx;
  background: #F1F5F9;
  border-radius: 6rpx;
  overflow: hidden;
  margin-bottom: 8rpx;
}

.source-list .source-item .source-bar .source-fill {
  height: 100%;
  border-radius: 6rpx;
  transition: all 0.3s ease;
}

.source-list .source-item .source-percentage {
  font-size: 24rpx;
  color: #94A3B8;
}

/* 账户列表 */
.account-list .account-item {
  margin-bottom: 24rpx;
}

.account-list .account-item .account-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12rpx;
}

.account-list .account-item .account-info .account-name {
  font-size: 28rpx;
  color: #64748B;
}

.account-list .account-item .account-info .account-amount {
  font-size: 30rpx;
  font-weight: 600;
  color: #1E293B;
}

.account-list .account-item .account-bar {
  width: 100%;
  height: 12rpx;
  background: #F1F5F9;
  border-radius: 6rpx;
  overflow: hidden;
  margin-bottom: 8rpx;
}

.account-list .account-item .account-bar .account-fill {
  height: 100%;
  border-radius: 6rpx;
  transition: all 0.3s ease;
}

.account-list .account-item .account-percentage {
  font-size: 24rpx;
  color: #94A3B8;
}
</style>
