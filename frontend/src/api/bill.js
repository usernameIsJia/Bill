import request from './request'

/**
 * 账单管理 API
 */

// 获取账单列表（分页）
export function getBillPage(params) {
  return request.get('/bill/page', { params })
}

// 获取所有账单
export function getBillList(params) {
  return request.get('/bill/list', { params })
}

// 获取账单详情
export function getBillDetail(id) {
  return request.get(`/bill/${id}`)
}

// 创建账单
export function createBill(data) {
  return request.post('/bill', data)
}

// 更新账单
export function updateBill(id, data) {
  return request.put(`/bill/${id}`, data)
}

// 删除账单
export function deleteBill(id) {
  return request.delete(`/bill/${id}`)
}
