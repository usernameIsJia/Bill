import request from './request'

/**
 * 账户管理 API
 */

// 获取所有账户
export function getAccountList() {
  return request.get('/account/list')
}

// 获取账户详情
export function getAccountDetail(id) {
  return request.get(`/account/${id}`)
}

// 创建账户
export function createAccount(data) {
  return request.post('/account', data)
}

// 更新账户
export function updateAccount(id, data) {
  return request.put(`/account/${id}`, data)
}

// 删除账户
export function deleteAccount(id) {
  return request.delete(`/account/${id}`)
}
