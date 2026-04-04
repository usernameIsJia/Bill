<template>
  <view class="container">
    <scroll-view scroll-y class="form-container">
      <!-- 账户类型 -->
      <view class="form-section">
        <text class="section-title">账户类型</text>
        <view class="type-grid">
          <view 
            v-for="item in typeOptions" 
            :key="item.value"
            :class="['type-item', form.type === item.value ? 'type-item-active' : '']"
            @click="selectType(item.value)"
          >
            <text class="type-icon">{{ item.icon }}</text>
            <text :class="['type-name', form.type === item.value ? 'text-white' : '']">{{ item.label }}</text>
          </view>
        </view>
        
        <!-- 自定义类型输入 -->
        <view v-if="showCustomInput" class="custom-input-wrapper">
          <input 
            v-model="customType" 
            type="text" 
            placeholder="请输入账户类型" 
            class="custom-input"
          />
        </view>
      </view>
      
      <!-- 初始余额 -->
      <view class="form-section">
        <text class="section-title">初始余额</text>
        <view class="amount-input-wrapper">
          <text class="currency-symbol">¥</text>
          <input 
            v-model="form.balance" 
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
import { createAccount, updateAccount, getAccountDetail } from '@/api/account'

export default {
  data() {
    return {
      id: null,
      isEdit: false,
      loading: false,
      typeOptions: [
        { label: '微信', value: 'wechat', icon: '💚' },
        { label: '支付宝', value: 'alipay', icon: '💙' },
        { label: '股票', value: 'stock', icon: '📈' },
        { label: '其他', value: 'other', icon: '📦' }
      ],
      showCustomInput: false,
      customType: '',
      form: {
        type: '',
        balance: '',
        remark: ''
      }
    }
  },
  onLoad(options) {
    if (options.type === 'create') {
      this.isEdit = false
    } else if (options.id) {
      this.id = options.id
      this.isEdit = true
      this.loadAccountDetail()
    }
  },
  methods: {
    async loadAccountDetail() {
      try {
        const res = await getAccountDetail(this.id)
        if (res.code === 200 && res.data) {
          const account = res.data
          this.form.type = account.type
          this.form.balance = String(account.balance)
          this.form.remark = account.remark || ''
          
          // 检查是否是自定义类型
          const predefinedTypes = this.typeOptions.map(item => item.value)
          if (!predefinedTypes.includes(account.type)) {
            this.showCustomInput = true
            this.customType = account.type
          }
        }
      } catch (e) {
        console.error('加载详情失败:', e)
        uni.showToast({ title: '加载失败', icon: 'none' })
      }
    },
    
    selectType(type) {
      this.form.type = type
      if (type === 'other') {
        this.showCustomInput = true
        this.customType = ''
      } else {
        this.showCustomInput = false
        this.customType = ''
      }
    },
    
    async handleSubmit() {
      // 校验
      if (!this.form.type) {
        uni.showToast({ title: '请选择账户类型', icon: 'none' })
        return
      }
      
      // 如果选择其他，需要输入自定义类型
      if (this.form.type === 'other' && !this.customType.trim()) {
        uni.showToast({ title: '请输入账户类型', icon: 'none' })
        return
      }
      
      if (!this.form.balance || parseFloat(this.form.balance) < 0) {
        uni.showToast({ title: '请输入有效的初始余额', icon: 'none' })
        return
      }
      
      this.loading = true
      
      try {
        const submitData = {
          type: this.form.type === 'other' ? this.customType.trim() : this.form.type,
          balance: parseFloat(this.form.balance),
          remark: this.form.remark
        }
        
        let result
        if (this.isEdit) {
          result = await updateAccount(this.id, submitData)
        } else {
          result = await createAccount(submitData)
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

.type-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20rpx;
  
  .type-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 32rpx 16rpx;
    background-color: #f1f5f9;
    border-radius: 12rpx;
    transition: all 0.3s;
    
    &.type-item-active {
      background-color: #06B6D4;
    }
    
    .type-icon {
      font-size: 48rpx;
      margin-bottom: 12rpx;
    }
    
    .type-name {
      font-size: 26rpx;
    }
  }
}

.custom-input-wrapper {
  margin-top: 20rpx;
  
  .custom-input {
    width: 100%;
    height: 88rpx;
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
