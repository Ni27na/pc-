import request from './request'

// 获取默认分类
export const getDefaultCategories = () => request({ url: '/api/category/default', method: 'GET' })

// 获取用户分类
export const getUserCategories = (type) => request({ url: '/api/category/list', method: 'GET', data: { type } })

// 添加自定义分类
export const addCategory = (data) => request({ url: '/api/category/add', method: 'POST', data })

// 删除分类
export const deleteCategory = (id) => request({ url: `/api/category/${id}`, method: 'DELETE' })