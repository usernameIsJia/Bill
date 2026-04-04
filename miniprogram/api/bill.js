import request from '@/utils/request.js'

/**
 * 登录
 */
export const login = (username, password) => {
  return request({
    url: '/auth/login',
    method: 'POST',
    data: { username, password }
  })
}

/**
 * 获取账单列表
 */
export const getBillPage = (params) => {
  return request({
    url: '/bill/page',
    method: 'GET',
    params
  })
}

/**
 * 获取账单详情
 */
export const getBillDetail = (id) => {
  return request({
    url: `/bill/${id}`,
    method: 'GET'
  })
}

/**
 * 创建账单
 */
export const createBill = (data) => {
  return request({
    url: '/bill',
    method: 'POST',
    data
  })
}

/**
 * 更新账单
 */
export const updateBill = (id, data) => {
  return request({
    url: `/bill/${id}`,
    method: 'PUT',
    data
  })
}

/**
 * 删除账单
 */
export const deleteBill = (id) => {
  return request({
    url: `/bill/${id}`,
    method: 'DELETE'
  })
}

/**
 * 获取今日消费统计
 */
export const getTodayStats = () => {
  return request({
    url: '/bill/today-stats',
    method: 'GET'
  })
}

/**
 * 获取本月消费统计
 */
export const getMonthStats = () => {
  return request({
    url: '/bill/month-stats',
    method: 'GET'
  })
}

/**
 * 获取收支统计
 */
export const getBillStats = () => {
  return request({
    url: '/bill/stats',
    method: 'GET'
  })
}

export default {
  login,
  getBillPage,
  getBillDetail,
  createBill,
  updateBill,
  deleteBill,
  getTodayStats,
  getMonthStats,
  getBillStats
}
