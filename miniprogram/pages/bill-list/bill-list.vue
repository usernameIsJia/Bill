<template>
  <view class="container">
    <!-- 筛选条件 -->
    <view class="filter-card">
      <view class="filter-row">
        <text class="filter-label">类型:</text>
        <picker 
          mode="selector" 
          :range="typeOptions" 
          range-key="label"
          @change="onTypeChange"
        >
          <view class="picker-value">
            {{ typeOptions[typeIndex].label }}
          </view>
        </picker>
      </view>
            
      <view class="filter-row">
        <text class="filter-label">日期:</text>
        <picker 
          mode="date" 
          :value="startDate" 
          @change="onStartDateChange"
        >
          <view class="picker-value date-picker">
            {{ startDate || '开始日期' }}
          </view>
        </picker>
        <text class="date-separator">-</text>
        <picker 
          mode="date" 
          :value="endDate" 
          @change="onEndDateChange"
        >
          <view class="picker-value date-picker">
            {{ endDate || '结束日期' }}
          </view>
        </picker>
      </view>
            
      <view class="filter-actions">
        <button class="btn-filter" @click="resetFilter">重置</button>
        <button class="btn-filter btn-primary" @click="searchData">查询</button>
      </view>
    </view>
    
    <!-- 账单列表 -->
    <scroll-view scroll-y class="bill-scroll" @scrolltolower="loadMore">
      <view v-if="loading" class="loading-text">加载中...</view>
      
      <view v-else-if="billList.length === 0" class="empty-state">
        <text class="empty-icon">📝</text>
        <text class="empty-text">暂无账单记录</text>
      </view>
      
      <view v-else class="bill-list">
        <view 
          v-for="bill in billList" 
          :key="bill.id" 
          class="bill-item"
          @click="goToDetail(bill.id)"
        >
          <view class="bill-header">
            <text class="bill-source">{{ getSourceName(bill) }}</text>
            <text 
              :class="['bill-type', bill.type === 1 ? 'bill-expense' : 'bill-income']"
            >
              {{ bill.type === 1 ? '支出' : '收入' }}
            </text>
          </view>
          
          <view class="bill-account">
            <text class="account-name">{{ getAccountName(bill) }}</text>
          </view>
          
          <view class="bill-body">
            <text 
              :class="['bill-amount', bill.type === 1 ? 'text-danger' : 'text-success']"
            >
              {{ bill.type === 1 ? '-' : '+' }}¥{{ parseFloat(bill.amount).toFixed(2) }}
            </text>
            <text v-if="bill.remark" class="bill-remark">{{ bill.remark }}</text>
          </view>
          
          <view class="bill-footer">
            <text class="bill-time">{{ formatTime(bill.createTime) }}</text>
            <view class="bill-actions">
              <navigator 
                :url="`/pages/bill-form/bill-form?id=${bill.id}`" 
                class="btn-edit"
              >
                编辑
              </navigator>
              <text class="btn-delete" @click.stop="deleteBill(bill)">删除</text>
            </view>
          </view>
        </view>
        
        <view v-if="hasMore" class="load-more-text">上拉加载更多</view>
      </view>
    </scroll-view>
    
    <!-- 添加按钮 -->
    <view class="add-button" @click="goToCreate">
      <text class="add-icon">+</text>
    </view>
  </view>
</template>

<script>
import { getBillPage, deleteBill } from '@/api/bill'

export default {
  data() {
    return {
      billList: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      hasMore: true,
      loading: false,
      typeIndex: 0,
      filterType: null,
      startDate: '',
      endDate: '',
      typeOptions: [
        { label: '全部', value: null },
        { label: '支出', value: 1 },
        { label: '收入', value: 2 }
      ]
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
  onReachBottom() {
    this.loadMore()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const params = {
          pageNum: this.pageNum,
          pageSize: this.pageSize
        }
        // 只有当 filterType 不为 null 时才传递 type 参数
        if (this.filterType !== null && this.filterType !== undefined) {
          params.type = this.filterType
        }
        // 添加日期参数
        if (this.startDate) {
          params.startDate = this.startDate
        }
        if (this.endDate) {
          params.endDate = this.endDate
        }
        console.log('查询参数:', params)
        const res = await getBillPage(params)
        console.log('查询结果:', res)
        
        if (res.code === 200 && res.data) {
          if (this.pageNum === 1) {
            this.billList = res.data.list || []
          } else {
            this.billList = [...this.billList, ...(res.data.list || [])]
          }
          this.total = res.data.total || 0
          this.hasMore = this.billList.length < this.total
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
      this.pageNum = 1
      this.billList = []
      this.hasMore = true
      this.loadData()
    },
    
    searchData() {
      // 查询时重置分页并加载数据
      this.refreshData()
    },
    
    loadMore() {
      if (!this.loading && this.hasMore) {
        this.pageNum++
        this.loadData()
      }
    },
    
    resetFilter() {
      this.typeIndex = 0
      this.filterType = null
      this.startDate = ''
      this.endDate = ''
      this.refreshData()
    },
    
    onTypeChange(e) {
      this.typeIndex = e.detail.value
      const selectedValue = this.typeOptions[this.typeIndex].value
      // 如果是 null(全部),则不传 type 参数
      this.filterType = selectedValue === null ? null : selectedValue
      console.log('类型选择:', {
        typeIndex: this.typeIndex,
        selectedValue: selectedValue,
        filterType: this.filterType
      })
      // 选择类型后自动查询
      this.searchData()
    },
    
    onStartDateChange(e) {
      this.startDate = e.detail.value
      console.log('开始日期:', this.startDate)
      // 选择日期后自动查询
      this.searchData()
    },
    
    onEndDateChange(e) {
      this.endDate = e.detail.value
      console.log('结束日期:', this.endDate)
      // 选择日期后自动查询
      this.searchData()
    },
    
    getSourceName(bill) {
      if (bill.source === '其他' && bill.sourceCustom) {
        return bill.sourceCustom
      }
      return bill.source || '-'
    },
    
    getAccountName(bill) {
      // 根据账户类型显示中文名称
      const accountTypeMap = {
        'wechat': '微信',
        'alipay': '支付宝',
        'stock': '股票',
        'bank': '银行卡',
        'cash': '现金',
        'other': '其他'
      }
      
      // 如果后端返回了 accountName(账户类型),转换为中文
      if (bill.accountName) {
        // 如果是英文类型，转换为中文
        if (accountTypeMap[bill.accountName]) {
          return accountTypeMap[bill.accountName]
        }
        // 否则直接返回
        return bill.accountName
      }
      
      // 如果没有 accountName，显示默认值
      if (!bill.accountId) {
        return '未关联'
      }
      
      return `账户${bill.accountId}`
    },
    
    formatTime(timeStr) {
      if (!timeStr) return ''
      const date = new Date(timeStr)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hour = String(date.getHours()).padStart(2, '0')
      const minute = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hour}:${minute}`
    },
    
    goToCreate() {
      uni.navigateTo({ url: '/pages/bill-form/bill-form?type=create' })
    },
    
    goToDetail(id) {
      uni.navigateTo({ url: `/pages/bill-form/bill-form?id=${id}` })
    },
    
    deleteBill(bill) {
      uni.showModal({
        title: '提示',
        content: '确定要删除这条账单吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              const result = await deleteBill(bill.id)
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

.filter-card {
  background-color: #FFFFFF;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.filter-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
  
  .filter-label {
    color: #94A3B8;
    font-size: 28rpx;
  }
  
  .picker-value {
    color: #1e293b;
    font-size: 28rpx;
    padding: 12rpx 24rpx;
    background-color: #f1f5f9;
    border-radius: 8rpx;
  }
  
  .date-picker {
    flex: 1;
    text-align: center;
  }
  
  .date-separator {
    color: #94A3B8;
    font-size: 28rpx;
    margin: 0 10rpx;
  }
}

.filter-actions {
  display: flex;
  gap: 20rpx;
  
  .btn-filter {
    flex: 1;
    height: 72rpx;
    line-height: 72rpx;
    font-size: 28rpx;
    border-radius: 8rpx;
    background-color: #f1f5f9;
    color: #64748B;
  }
  
  .btn-primary {
    background-color: #06B6D4;
    color: #FFFFFF;
  }
}

.bill-scroll {
  height: calc(100vh - 300rpx);
}

.loading-text {
  text-align: center;
  color: #94A3B8;
  padding: 40rpx;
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
  }
}

.bill-list {
  .bill-item {
    background-color: #FFFFFF;
    border-radius: 12rpx;
    padding: 24rpx;
    margin-bottom: 20rpx;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
  }
  
  .bill-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8rpx;
    
    .bill-source {
      color: #1e293b;
      font-size: 30rpx;
      font-weight: 600;
    }
    
    .bill-type {
      font-size: 24rpx;
      padding: 6rpx 16rpx;
      border-radius: 6rpx;
      
      &.bill-expense {
        background-color: rgba(239, 68, 68, 0.15);
        color: #EF4444;
      }
      
      &.bill-income {
        background-color: rgba(16, 185, 129, 0.15);
        color: #10B981;
      }
    }
  }
  
  .bill-account {
    display: inline-flex;
    align-items: center;
    gap: 6rpx;
    padding: 6rpx 12rpx;
    background-color: #f1f5f9;
    border-radius: 6rpx;
    margin-bottom: 12rpx;
    
    .account-icon {
      font-size: 24rpx;
    }
    
    .account-name {
      color: #64748B;
      font-size: 24rpx;
    }
  }
  
  .bill-body {
    margin-bottom: 16rpx;
    
    .bill-amount {
      display: block;
      font-size: 36rpx;
      font-weight: 700;
      margin-bottom: 8rpx;
    }
    
    .bill-remark {
      display: block;
      color: #94A3B8;
      font-size: 26rpx;
    }
  }
  
  .bill-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .bill-time {
      color: #64748B;
      font-size: 24rpx;
    }
    
    .bill-actions {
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

.load-more-text {
  text-align: center;
  color: #94A3B8;
  padding: 30rpx;
  font-size: 26rpx;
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
