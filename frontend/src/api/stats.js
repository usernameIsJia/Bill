import request from './request'

/**
 * 获取收支统计（按来源分组）
 */
export function getBillStats() {
  return request({
    url: '/bills/stats',
    method: 'get',
  })
}

/**
 * 获取账户余额统计
 */
export function getAccountStats() {
  return request({
    url: '/accounts/stats',
    method: 'get',
  })
}
