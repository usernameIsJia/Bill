// API 基础配置
const BASE_URL = 'http://localhost:8080/api' // 请根据实际情况修改

/**
 * 请求封装
 */
export const request = (options) => {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')
    
    // 如果没有 token，且不是登录相关接口，则跳转到登录页
    const skipAuthUrls = ['/auth/login', '/auth/wechat']
    if (!token && !skipAuthUrls.includes(options.url)) {
      console.log('未检测到 token，跳转到登录页')
      uni.reLaunch({
        url: '/pages/login/login'
      })
      reject(new Error('未登录'))
      return
    }
    
    // 处理请求参数
    let requestData = {}
    if (options.method === 'GET') {
      // GET 请求使用 params
      requestData = options.params || {}
    } else {
      // POST/PUT/DELETE 使用 data
      requestData = options.data || {}
    }
    
    uni.request({
      url: BASE_URL + options.url,
      method: options.method || 'GET',
      data: requestData,
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : ''
      },
      success: (res) => {
        if (res.statusCode === 200) {
          resolve(res.data)
        } else if (res.statusCode === 401) {
          // 未授权，清除本地缓存并跳转到登录页
          console.log('token 已过期或无效，清除缓存并跳转到登录页')
          uni.removeStorageSync('token')
          uni.removeStorageSync('userInfo')
          
          // 提示用户登录已过期
          uni.showToast({
            title: '登录已过期，请重新登录',
            icon: 'none',
            duration: 2000
          })
          
          // 延迟跳转到登录页，让用户看到提示
          setTimeout(() => {
            uni.reLaunch({
              url: '/pages/login/login'
            })
          }, 2000)
          
          reject(new Error('未授权'))
        } else {
          uni.showToast({
            title: res.data.message || '请求失败',
            icon: 'none'
          })
          reject(new Error(res.data.message || '请求失败'))
        }
      },
      fail: (err) => {
        uni.showToast({
          title: '网络错误',
          icon: 'none'
        })
        reject(err)
      }
    })
  })
}

export default request
