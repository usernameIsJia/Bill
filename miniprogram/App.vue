<script>
export default {
  onLaunch: function() {
    console.log('App Launch')
    // 检查登录状态
    this.checkLoginStatus()
  },
  onShow: function() {
    console.log('App Show')
  },
  onHide: function() {
    console.log('App Hide')
  },
  methods: {
    // 检查登录状态
    checkLoginStatus() {
      const token = uni.getStorageSync('token')
      if (token) {
        console.log('已登录，token 存在')
      } else {
        console.log('未登录，需要跳转到登录页')
      }
    }
  }
}
</script>

<style lang="scss">
/*每个页面公共 css */
page {
  background-color: #F8FAFC;
  font-size: 14px;
  line-height: 1.5;
}

view, text {
  box-sizing: border-box;
}

button {
  border: none;
  background: transparent;
}

button::after {
  border: none;
}

/* 主题色变量 */
.uni-bg-primary {
  background-color: #0EA5E9;
}

.uni-text-primary {
  color: #0EA5E9;
}

.uni-bg-success {
  background-color: #10B981;
}

.uni-text-success {
  color: #10B981;
}

.uni-bg-danger {
  background-color: #EF4444;
}

.uni-text-danger {
  color: #EF4444;
}

/* 通用样式 */
.container {
  padding: 20rpx;
}

.card {
  background-color: #FFFFFF;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.btn-primary {
  background-color: #0EA5E9;
  color: #FFFFFF;
  border-radius: 8rpx;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  font-size: 32rpx;
}

.btn-block {
  width: 100%;
}
</style>
