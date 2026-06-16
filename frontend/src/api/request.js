/**
 * 网络请求封装 - 多端适配
 * 使用条件编译处理不同平台的BASE_URL
 * 微信小程序要求HTTPS，H5可使用代理，APP使用IP
 */

// 条件编译：各平台使用不同的BASE_URL
// #ifdef H5
const BASE_URL = '/api'  // H5通过vite代理转发，避免跨域
// #endif

// #ifdef MP-WEIXIN
const BASE_URL = 'http://localhost:8081'  // 开发阶段使用本地后端，上线前替换为HTTPS域名
// #endif

// #ifdef APP-PLUS
const BASE_URL = 'http://10.0.2.2:8081'  // APP使用局域网IP（模拟器用10.0.2.2）
// #endif

// 如果以上条件编译都不匹配（兜底），使用localhost
// #ifndef H5 || MP-WEIXIN || APP-PLUS
// const BASE_URL = 'http://localhost:8080'
// #endif

const request = (options) => {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')
    
    uni.request({
      url: BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      timeout: 10000,
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? 'Bearer ' + token : ''
      },
      success: (res) => {
        if (res.statusCode === 401) {
          // Token 过期，跳转登录
          uni.removeStorageSync('token')
          uni.removeStorageSync('userInfo')
          uni.reLaunch({ url: '/pages/login/index' })
          reject(new Error('未登录或登录已过期'))
          return
        }
        if (res.data.code === 200) {
          resolve(res.data)
        } else {
          uni.showToast({ title: res.data.message || '请求失败', icon: 'none' })
          reject(res.data)
        }
      },
      fail: (err) => {
        // #ifdef MP-WEIXIN
        // 微信小程序网络错误提示更详细
        let errMsg = '网络错误'
        if (err.errMsg && err.errMsg.indexOf('url not in domain list') > -1) {
          errMsg = '域名未配置，请在微信后台添加合法域名'
        } else if (err.errMsg && err.errMsg.indexOf('request:fail') > -1) {
          errMsg = '网络连接失败，请检查网络设置'
        }
        uni.showToast({ title: errMsg, icon: 'none', duration: 3000 })
        // #endif
        
        // #ifndef MP-WEIXIN
        uni.showToast({ title: '网络错误，请检查网络连接', icon: 'none' })
        // #endif
        
        reject(err)
      }
    })
  })
}

export default request