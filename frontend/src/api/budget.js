import request from './request'

// 设置月度预算
export const setBudget = (data) => request({ url: '/api/budget/set', method: 'POST', data })

// 获取月度预算
export const getBudget = (month) => request({ url: '/api/budget', method: 'GET', data: { month } })