<template>
  <view class="container">
    <scroll-view scroll-y class="form-container">
      <!-- 类型选择 -->
      <view class="form-section">
        <text class="section-title">类型</text>
        <view class="type-selector">
          <view 
            :class="['type-btn', form.type === 1 ? 'type-btn-active' : '']"
            @click="form.type = 1"
          >
            <text :class="['type-icon', form.type === 1 ? 'text-white' : 'text-danger']">💸</text>
            <text :class="['type-text', form.type === 1 ? 'text-white' : 'text-danger']">支出</text>
          </view>
          <view 
            :class="['type-btn', form.type === 2 ? 'type-btn-active' : '']"
            @click="form.type = 2"
          >
            <text :class="['type-icon', form.type === 2 ? 'text-white' : 'text-success']">💰</text>
            <text :class="['type-text', form.type === 2 ? 'text-white' : 'text-success']">收入</text>
          </view>
        </view>
      </view>
      
      <!-- 来源选择 -->
      <view class="form-section">
        <text class="section-title">来源</text>
        <picker 
          mode="selector" 
          :range="sourceOptions" 
          range-key="label"
          @change="onSourceChange"
        >
          <view class="form-picker">
            <text>{{ sourceOptions[sourceIndex].label }}</text>
            <text class="arrow">›</text>
          </view>
        </picker>
        
        <view v-if="showCustomSource" class="custom-input">
          <input 
            v-model="form.sourceCustom" 
            type="text" 
            placeholder="请输入自定义来源" 
            class="input"
          />
        </view>
      </view>
      
      <!-- 关联账户 -->
      <view class="form-section">
        <text class="section-title">关联账户</text>
        <picker 
          mode="selector" 
          :range="accountList" 
          range-key="name"
          @change="onAccountChange"
        >
          <view class="form-picker">
            <text v-if="selectedAccount">{{ selectedAccount.name }} (余额：¥{{ parseFloat(selectedAccount.balance).toFixed(2) }})</text>
            <text v-else class="placeholder">请选择关联账户</text>
            <text class="arrow">›</text>
          </view>
        </picker>
      </view>
      
      <!-- 金额输入 -->
      <view class="form-section">
        <text class="section-title">金额</text>
        <view class="amount-input-wrapper">
          <text class="currency-symbol">¥</text>
          <input 
            v-model="form.amount" 
            type="digit" 
            placeholder="0.00" 
            class="amount-input"
          />
        </view>
      </view>
      
      <!-- 备注 -->
      <view class="form-section">
        <text class="section-title">备注</text>
        <textarea 
          v-model="form.remark" 
          placeholder="选填，添加更多描述" 
          maxlength="200"
          class="textarea"
        />
      </view>
    </scroll-view>
    
    <!-- 提交按钮 -->
    <view class="submit-bar">
      <button class="btn-submit btn-primary" :loading="loading" @click="handleSubmit">
        {{ isEdit ? '保存修改' : '确认添加' }}
      </button>
    </view>
  </view>
</template>

<script>
import { createBill, updateBill, getBillDetail } from '@/api/bill'
import { getAccountList } from '@/api/account'

export default {
  data() {
    return {
      id: null,
      isEdit: false,
      loading: false,
      typeIndex: 0,
      form: {
        type: 'expense',
        source: '',
        sourceCustom: '',
        accountId: '',
        amount: '',
        remark: ''
      },
      sourceOptions: [
        { label: '餐饮', value: '餐饮' },
        { label: '交通', value: '交通' },
        { label: '购物', value: '购物' },
        { label: '娱乐', value: '娱乐' },
        { label: '医疗', value: '医疗' },
        { label: '房租', value: '房租' },
        { label: '水费', value: '水费' },
        { label: '电费', value: '电费' },
        { label: '其他', value: '其他' }
      ],
      sourceIndex: 0,
      showCustomSource: false,
      accountList: [],
      selectedAccount: null
    }
  },
  onLoad(options) {
    if (options.type === 'create') {
      this.isEdit = false
    } else if (options.id) {
      this.id = options.id
      this.isEdit = true
      this.loadBillDetail()
    }
    this.loadAccountList()
  },
  methods: {
    handleThemeChange(data) {
      const { themeKey, theme } = data
      this.currentTheme = themeKey
      this.applyTheme(themeKey)
    },
    
    applyTheme(themeKey) {
      const app = getApp()
      const theme = app.globalData.themes[themeKey]
      if (theme) {
        this.themeStyles = `
          page {
            --bg-primary: ${theme.bgDark};
            --bg-card: ${theme.bgCard};
            --text-primary: ${theme.textPrimary};
            --text-secondary: ${theme.textSecondary};
            --color-primary: ${theme.primary};
          }
        `
      }
    },
    async loadBillDetail() {
      try {
        const res = await getBillDetail(this.id)
        if (res.code === 200 && res.data) {
          const bill = res.data
          this.form.type = bill.type
          this.form.amount = String(bill.amount)
          this.form.remark = bill.remark || ''
          this.form.accountId = bill.accountId
          
          // 设置来源
          const sourceIdx = this.sourceOptions.findIndex(item => item.value === bill.source)
          if (sourceIdx >= 0) {
            this.sourceIndex = sourceIdx
            this.form.source = bill.source
            this.showCustomSource = bill.source === '其他'
            if (this.showCustomSource) {
              this.form.sourceCustom = bill.sourceCustom || ''
            }
          }
          
          // 设置账户
          if (bill.accountId) {
            const account = this.accountList.find(a => a.id === bill.accountId)
            if (account) {
              this.selectedAccount = account
            }
          }
        }
      } catch (e) {
        console.error('加载详情失败:', e)
        uni.showToast({ title: '加载失败', icon: 'none' })
      }
    },
    
    async loadAccountList() {
      try {
        const res = await getAccountList()
        if (res.code === 200 && res.data) {
          this.accountList = res.data.map(acc => ({
            ...acc,
            name: `${acc.type} (余额：¥${parseFloat(acc.balance).toFixed(2)})`
          }))
          
          // 如果没有账户，提示先创建
          if (this.accountList.length === 0 && !this.isEdit) {
            uni.showModal({
              title: '提示',
              content: '暂无可用账户，请先创建账户后再添加账单',
              showCancel: false,
              success: () => {
                uni.navigateBack()
              }
            })
          }
        }
      } catch (e) {
        console.error('加载账户列表失败:', e)
      }
    },
    
    onSourceChange(e) {
      this.sourceIndex = e.detail.value
      const selected = this.sourceOptions[this.sourceIndex]
      this.form.source = selected.value
      this.showCustomSource = selected.value === '其他'
      if (!this.showCustomSource) {
        this.form.sourceCustom = ''
      }
    },
    
    onAccountChange(e) {
      const index = e.detail.value
      this.selectedAccount = this.accountList[index]
      this.form.accountId = this.selectedAccount.id
    },
    
    async handleSubmit() {
      // 校验
      if (!this.form.amount || parseFloat(this.form.amount) <= 0) {
        uni.showToast({ title: '请输入有效金额', icon: 'none' })
        return
      }
      
      if (!this.form.accountId) {
        uni.showToast({ title: '请选择关联账户', icon: 'none' })
        return
      }
      
      if (this.form.source === '其他' && !this.form.sourceCustom) {
        uni.showToast({ title: '请输入自定义来源', icon: 'none' })
        return
      }
      
      this.loading = true
      
      try {
        const submitData = {
          type: this.form.type,
          source: this.form.source,
          sourceCustom: this.form.source === '其他' ? this.form.sourceCustom : '',
          accountId: parseInt(this.form.accountId),
          amount: parseFloat(this.form.amount),
          remark: this.form.remark
        }
        
        let result
        if (this.isEdit) {
          result = await updateBill(this.id, submitData)
        } else {
          result = await createBill(submitData)
        }
        
        if (result.code === 200) {
          uni.showToast({ 
            title: this.isEdit ? '修改成功' : '添加成功', 
            icon: 'success' 
          })
          setTimeout(() => {
            uni.navigateBack()
          }, 1500)
        }
      } catch (e) {
        console.error('提交失败:', e)
        uni.showToast({ title: '操作失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.container {
  min-height: 100vh;
  background-color: #F8FAFC;
  padding-bottom: 140rpx;
}

.form-container {
  height: calc(100vh - 140rpx);
  padding: 20rpx;
}

.form-section {
  background-color: #FFFFFF;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  
  .section-title {
    display: block;
    color: #64748B;
    font-size: 28rpx;
    margin-bottom: 20rpx;
  }
}


.type-selector {
  display: flex;
  gap: 20rpx;
  
  .type-btn {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 32rpx 20rpx;
    background-color: rgba(255, 255, 255, 0.06);
    border-radius: 12rpx;
    transition: all 0.3s;
    
    &.type-btn-active {
      background-color: #06B6D4;
    }
    
    .type-icon {
      font-size: 48rpx;
      margin-bottom: 12rpx;
    }
    
    .type-text {
      font-size: 28rpx;
    }
  }
}

.form-picker {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx;
  background-color: #f1f5f9;
  border-radius: 8rpx;
  
  text {
    color: #1e293b;
    font-size: 28rpx;
  }
  
  .placeholder {
    color: #64748B;
  }
  
  .arrow {
    color: #94A3B8;
    font-size: 32rpx;
  }
}

.custom-input {
  margin-top: 20rpx;
  
  .input {
    width: 100%;
    height: 80rpx;
    padding: 0 24rpx;
    background-color: #f1f5f9;
    border-radius: 8rpx;
    color: #1e293b;
    font-size: 28rpx;
  }
}

.amount-input-wrapper {
  display: flex;
  align-items: center;
  background-color: #f1f5f9;
  border-radius: 8rpx;
  padding: 24rpx;
  
  .currency-symbol {
    color: #06B6D4;
    font-size: 40rpx;
    font-weight: 600;
    margin-right: 12rpx;
  }
  
  .amount-input {
    flex: 1;
    color: #1e293b;
    font-size: 48rpx;
    font-weight: 600;
  }
}

.textarea {
  width: 100%;
  min-height: 200rpx;
  padding: 20rpx;
  background-color: #f1f5f9;
  border-radius: 8rpx;
  color: #1e293b;
  font-size: 28rpx;
  line-height: 1.6;
}

.submit-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx;
  background-color: #FFFFFF;
  box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.05);
  
  .btn-submit {
    width: 100%;
    height: 88rpx;
    line-height: 88rpx;
    font-size: 32rpx;
    border-radius: 12rpx;
  }
}
</style>
