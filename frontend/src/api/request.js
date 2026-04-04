import axios from 'axios'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'

const request = axios.create({
  baseURL: import.meta.env.DEV ? '/api' : import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
})

request.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.token) {
    config.headers.Authorization = `Bearer ${auth.token}`
  }
  return config
})

request.interceptors.response.use(
  (res) => res.data,
  (err) => {
    const data = err.response?.data
    const message = data?.message || err.message || '请求失败'
    if (err.response?.status === 401) {
      const auth = useAuthStore()
      // 调用 logout，显示提示消息并跳转到登录页
      auth.logout(true)
    }
    return Promise.reject(new Error(message))
  }
)

export default request
