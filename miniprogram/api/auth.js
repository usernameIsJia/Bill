import request from '@/utils/request.js'

/**
 * 微信一键登录
 * @param {string} code - 微信登录凭证
 */
export const wechatLogin = (code) => {
  return request({
    url: '/auth/wechat',
    method: 'POST',
    data: { code }
  })
}

/**
 * 获取用户信息
 */
export const getUserInfo = () => {
  return request({
    url: '/auth/userinfo',
    method: 'GET'
  })
}

/**
 * 退出登录
 */
export const logout = () => {
  return request({
    url: '/auth/logout',
    method: 'POST'
  })
}

/**
 * 更新月度预算
 * @param {number} monthlyBudget - 月度预算金额
 */
export const updateMonthlyBudget = (monthlyBudget) => {
  return request({
    url: '/auth/budget',
    method: 'POST',
    data: { monthlyBudget }
  })
}
