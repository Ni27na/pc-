import request from './request'

// 添加记录
export const addRecord = (data) => request({ url: '/api/record/add', method: 'POST', data })

// 更新记录
export const updateRecord = (id, data) => request({ url: `/api/record/${id}`, method: 'PUT', data })

// 删除记录
export const deleteRecord = (id) => request({ url: `/api/record/${id}`, method: 'DELETE' })

// 获取记录列表
export const getRecordList = (params) => request({ url: '/api/record/list', method: 'GET', data: params })

// 获取概览
export const getOverview = (params) => request({ url: '/api/record/overview', method: 'GET', data: params })

// 按分类统计
export const statsByCategory = (params) => request({ url: '/api/record/stats/category', method: 'GET', data: params })

// 按日统计
export const statsByDay = (params) => request({ url: '/api/record/stats/day', method: 'GET', data: params })