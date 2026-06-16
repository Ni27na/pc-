import request from './request'

// 用户注册
export const register = (data) => request({ url: '/api/user/register', method: 'POST', data })

// 用户登录
export const login = (data) => request({ url: '/api/user/login', method: 'POST', data })

// 获取用户信息
export const getUserInfo = () => request({ url: '/api/user/info', method: 'GET' })

// 更新用户信息
export const updateUserInfo = (data) => request({ url: '/api/user/info', method: 'PUT', data })