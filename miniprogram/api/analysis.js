import request from '@/utils/request.js'

/**
 * 获取周度分析数据
 */
export const getWeeklyAnalysis = (yearWeek) => {
  return request({
    url: '/api/analysis/weekly/detail',
    method: 'GET',
    params: { 
      yearWeek: yearWeek
    }
  })
}

/**
 * 获取月度分析数据
 */
export const getMonthlyAnalysis = (yearMonth) => {
  return request({
    url: '/api/analysis/monthly/detail',
    method: 'GET',
    params: { 
      yearMonth: yearMonth
    }
  })
}

/**
 * 获取年度分析数据
 */
export const getYearlyAnalysis = (year) => {
  return request({
    url: '/api/analysis/yearly/detail',
    method: 'GET',
    params: { 
      year: year
    }
  })
}
