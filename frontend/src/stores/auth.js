import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import router from '@/router'

const TOKEN_KEY = 'aiblog_token'
const USER_KEY = 'aiblog_user'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const user = ref(null)

  try {
    const saved = localStorage.getItem(USER_KEY)
    if (saved) user.value = JSON.parse(saved)
  } catch (_) {}

  const isLoggedIn = computed(() => !!token.value)

  function setLogin(t, u) {
    token.value = t
    user.value = u
    localStorage.setItem(TOKEN_KEY, t)
    if (u) localStorage.setItem(USER_KEY, JSON.stringify(u))
  }

  function logout(showMessage = true) {
    token.value = ''
    user.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
    
    // 退出登录时提示用户
    if (showMessage) {
      ElMessage.warning('登录已过期，请重新登录')
      // 跳转到登录页
      router.push('/login')
    }
  }

  return { token, user, isLoggedIn, setLogin, logout }
})
