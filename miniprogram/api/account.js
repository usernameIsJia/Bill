import request from '@/utils/request.js'

/**
 * 获取账户列表
 */
export const getAccountList = () => {
  return request({
    url: '/account/list',
    method: 'GET'
  })
}

/**
 * 获取账户详情
 */
export const getAccountDetail = (id) => {
  return request({
    url: `/account/${id}`,
    method: 'GET'
  })
}

/**
 * 创建账户
 */
export const createAccount = (data) => {
  return request({
    url: '/account',
    method: 'POST',
    data
  })
}

/**
 * 更新账户
 */
export const updateAccount = (id, data) => {
  return request({
    url: `/account/${id}`,
    method: 'PUT',
    data
  })
}

/**
 * 删除账户
 */
export const deleteAccount = (id) => {
  return request({
    url: `/account/${id}`,
    method: 'DELETE'
  })
}

/**
 * 获取账户统计
 */
export const getAccountStats = () => {
  return request({
    url: '/account/stats',
    method: 'GET'
  })
}

export default {
  getAccountList,
  getAccountDetail,
  createAccount,
  updateAccount,
  deleteAccount,
  getAccountStats
}
