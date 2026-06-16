/**
 * 多端适配工具模块
 * 提供平台检测、安全区域、Canvas适配等功能
 * 
 * 注意：uni-app中使用uni.*全局API，不需要额外导入
 * 条件编译注释仅在uni-app编译器下生效
 */

/**
 * 获取当前运行平台
 * @returns {'h5'|'mp-weixin'|'app'} 平台标识
 */
export function getPlatform() {
  // 条件编译：各平台返回不同值
  // #ifdef H5
  return 'h5'
  // #endif
  // #ifdef MP-WEIXIN
  return 'mp-weixin'
  // #endif
  // #ifdef APP-PLUS
  return 'app'
  // #endif
  return 'h5'
}

/**
 * 判断是否为微信小程序
 * @returns {boolean}
 */
export function isWechatMiniProgram() {
  // #ifdef MP-WEIXIN
  return true
  // #endif
  // #ifndef MP-WEIXIN
  return false
  // #endif
}

/**
 * 判断是否为H5
 * @returns {boolean}
 */
export function isH5() {
  // #ifdef H5
  return true
  // #endif
  // #ifndef H5
  return false
  // #endif
}

/**
 * 判断是否为APP
 * @returns {boolean}
 */
export function isApp() {
  // #ifdef APP-PLUS
  return true
  // #endif
  // #ifndef APP-PLUS
  return false
  // #endif
}

/**
 * 获取系统信息（跨平台兼容）
 * @returns {Object} 系统信息
 */
export function getSystemInfo() {
  try {
    return uni.getSystemInfoSync()
  } catch (e) {
    console.warn('获取系统信息失败', e)
    return {
      screenWidth: 375,
      screenHeight: 667,
      windowWidth: 375,
      windowHeight: 667,
      pixelRatio: 2,
      statusBarHeight: 20,
      platform: 'unknown'
    }
  }
}

/**
 * 获取安全区域信息
 * @returns {Object} { statusBarHeight, navBarHeight, safeAreaBottom, safeAreaInsets }
 */
export function getSafeAreaInfo() {
  const sysInfo = getSystemInfo()
  const statusBarHeight = sysInfo.statusBarHeight || 0

  // 导航栏高度（各平台不同）
  let navBarHeight = 44

  // #ifdef MP-WEIXIN
  // 微信小程序需要计算胶囊按钮的位置
  try {
    const menuButton = uni.getMenuButtonBoundingClientRect()
    // 导航栏高度 = (胶囊底部 - 状态栏) + (胶囊顶部 - 状态栏)
    navBarHeight = (menuButton.bottom - statusBarHeight) + (menuButton.top - statusBarHeight)
  } catch (e) {
    navBarHeight = 44
  }
  // #endif

  // 安全区域底部距离
  let safeAreaBottom = 0
  if (sysInfo.safeArea && sysInfo.safeArea.bottom) {
    safeAreaBottom = sysInfo.screenHeight - sysInfo.safeArea.bottom
  }

  return {
    statusBarHeight,
    navBarHeight,
    safeAreaBottom: Math.max(safeAreaBottom, 0),
    totalNavHeight: statusBarHeight + navBarHeight
  }
}

/**
 * 获取Canvas上下文（兼容微信小程序Canvas 2D）
 * @param {Object} canvasId - Canvas ID或ref
 * @param {Object} componentInstance - 组件实例（微信小程序需要）
 * @returns {Promise<{ctx: CanvasRenderingContext2D, canvas: HTMLCanvasElement|null}>}
 */
export function getCanvasContext(canvasId, componentInstance) {
  return new Promise((resolve) => {
    // #ifdef MP-WEIXIN
    // 微信小程序使用 Canvas 2D API
    const query = uni.createSelectorQuery().in(componentInstance)
    query.select(`#${canvasId}`)
      .fields({ node: true, size: true })
      .exec((res) => {
        if (res && res[0]) {
          const canvas = res[0].node
          const ctx = canvas.getContext('2d')
          // 设置Canvas的DPR缩放
          const dpr = uni.getSystemInfoSync().pixelRatio
          canvas.width = res[0].width * dpr
          canvas.height = res[0].height * dpr
          ctx.scale(dpr, dpr)
          resolve({ ctx, canvas })
        } else {
          resolve({ ctx: null, canvas: null })
        }
      })
    // #endif

    // #ifndef MP-WEIXIN
    // H5和APP使用传统Canvas API
    const ctx = uni.createCanvasContext(canvasId, componentInstance)
    resolve({ ctx, canvas: null })
    // #endif
  })
}

/**
 * Canvas绘制圆角矩形（兼容各平台）
 * @param {CanvasRenderingContext2D} ctx - Canvas上下文
 * @param {number} x - 起始x
 * @param {number} y - 起始y
 * @param {number} w - 宽度
 * @param {number} h - 高度
 * @param {number} r - 圆角半径
 */
export function drawRoundRect(ctx, x, y, w, h, r) {
  ctx.beginPath()
  ctx.moveTo(x + r, y)
  ctx.lineTo(x + w - r, y)
  ctx.arcTo(x + w, y, x + w, y + r, r)
  ctx.lineTo(x + w, y + h - r)
  ctx.arcTo(x + w, y + h, x + w - r, y + h, r)
  ctx.lineTo(x + r, y + h)
  ctx.arcTo(x, y + h, x, y + h - r, r)
  ctx.lineTo(x, y + r)
  ctx.arcTo(x, y, x + r, y, r)
  ctx.closePath()
}

/**
 * Canvas绘制文字（兼容各平台）
 * @param {CanvasRenderingContext2D} ctx - Canvas上下文
 * @param {string} text - 文字内容
 * @param {number} x - x坐标
 * @param {number} y - y坐标
 * @param {Object} options - 配置项
 */
export function drawText(ctx, text, x, y, options = {}) {
  const {
    fontSize = 12,
    color = '#333333',
    align = 'left',
    baseline = 'middle',
    bold = false
  } = options

  ctx.setFontSize(fontSize)
  ctx.setFillStyle(color)
  ctx.setTextAlign(align)
  ctx.setTextBaseline(baseline)

  if (bold) {
    // #ifdef MP-WEIXIN
    // 微信小程序Canvas 2D支持font属性
    ctx.font = `bold ${fontSize}px sans-serif`
    // #endif
  }

  ctx.fillText(text, x, y)
}

/**
 * Canvas绘制完成（兼容各平台）
 * 微信小程序Canvas 2D不需要调用draw()，H5旧API需要
 * @param {CanvasRenderingContext2D} ctx - Canvas上下文
 * @param {boolean} isCanvas2D - 是否为Canvas 2D模式
 */
export function canvasDraw(ctx, isCanvas2D) {
  // #ifndef MP-WEIXIN
  // H5和APP旧API需要调用draw
  if (!isCanvas2D && ctx && typeof ctx.draw === 'function') {
    ctx.draw()
  }
  // #endif
}

/**
 * 适配不同平台的rpx值
 * 在H5下rpx可能不准确，此方法提供更精确的计算
 * @param {number} rpx - rpx值
 * @returns {number} px值
 */
export function rpxToPx(rpx) {
  const sysInfo = getSystemInfo()
  const screenWidth = sysInfo.screenWidth || 375
  return (rpx / 750) * screenWidth
}

/**
 * 获取平台特定的样式对象
 * @returns {Object} 平台样式差异
 */
export function getPlatformStyles() {
  const safeArea = getSafeAreaInfo()

  return {
    // 状态栏占位高度
    statusBarHeight: `${safeArea.statusBarHeight}px`,
    // 导航栏总高度
    navBarHeight: `${safeArea.totalNavHeight}px`,
    // 底部安全区域
    safeAreaBottom: `${safeArea.safeAreaBottom}px`,
    // TabBar底部安全区域
    tabBarBottom: `${safeArea.safeAreaBottom}px`,
    // 是否需要自定义导航栏
    needCustomNavBar: isWechatMiniProgram(),
  }
}

/**
 * 获取网络请求基础URL（各平台不同）
 * 微信小程序要求HTTPS
 * @returns {string} 基础URL
 */
export function getBaseUrl() {
  // #ifdef H5
  // H5可以使用相对路径或HTTP
  return '/api'
  // #endif

  // #ifdef MP-WEIXIN
  // 微信小程序必须使用HTTPS完整域名
  return 'https://your-domain.com/api'
  // #endif

  // #ifdef APP-PLUS
  // APP使用完整IP地址
  return 'http://10.0.2.2:8080/api'
  // #endif
}

export default {
  getPlatform,
  isWechatMiniProgram,
  isH5,
  isApp,
  getSystemInfo,
  getSafeAreaInfo,
  getCanvasContext,
  drawRoundRect,
  drawText,
  canvasDraw,
  rpxToPx,
  getPlatformStyles,
  getBaseUrl
}