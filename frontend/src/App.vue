<script>
export default {
  onLaunch() {
    console.log('App Launch')
    // 延迟检查登录状态，避免阻塞启动流程导致timeout
    setTimeout(() => {
      const token = uni.getStorageSync('token')
      if (!token) {
        uni.reLaunch({ url: '/pages/login/index' })
      }
    }, 100)

    // #ifdef MP-WEIXIN
    // 微信小程序：检查更新
    try {
      if (wx.canIUse('getUpdateManager')) {
        const updateManager = wx.getUpdateManager()
        updateManager.onCheckForUpdate((res) => {
          if (res.hasUpdate) {
            updateManager.onUpdateReady(() => {
              wx.showModal({
                title: '更新提示',
                content: '新版本已经准备好，是否重启应用？',
                success: (modalRes) => {
                  if (modalRes.confirm) {
                    updateManager.applyUpdate()
                  }
                }
              })
            })
            updateManager.onUpdateFailed(() => {
              wx.showModal({
                title: '更新提示',
                content: '新版本下载失败，请检查网络后重试',
                showCancel: false
              })
            })
          }
        })
      }
    } catch (e) {
      console.warn('检查更新失败', e)
    }
    // #endif
  },
  onShow() {
    console.log('App Show')
  },
  onHide() {
    console.log('App Hide')
  }
}
</script>

<style lang="scss">
/* 全局样式 */
page {
  background-color: #F5F5F5;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  font-size: 28rpx;
  color: #333333;
  /* #ifdef MP-WEIXIN */
  /* 微信小程序安全区域底部留白 */
  padding-bottom: env(safe-area-inset-bottom);
  /* #endif */
  /* #ifdef APP-PLUS */
  /* APP安全区域底部留白 */
  padding-bottom: constant(safe-area-inset-bottom);
  /* #endif */
}

/* 通用卡片样式 */
.card {
  background-color: #FFFFFF;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
  padding: 30rpx;
  margin: 20rpx 0;
  /* #ifdef MP-WEIXIN */
  /* 微信小程序下阴影效果较弱，增加边框 */
  border: 1rpx solid rgba(0, 0, 0, 0.04);
  /* #endif */
}

/* 通用flex布局 */
.flex-row {
  display: flex;
  flex-direction: row;
  align-items: center;
}

.flex-col {
  display: flex;
  flex-direction: column;
}

.flex-between {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.flex-center {
  display: flex;
  justify-content: center;
  align-items: center;
}

/* 金额字体 */
.amount-text {
  font-family: 'DIN Alternate', 'Helvetica Neue', monospace;
}

/* 支出色 */
.expense-color {
  color: #FF6B6B;
}

/* 收入色 */
.income-color {
  color: #4ECB73;
}

/* 安全区域底部占位 */
.safe-area-bottom {
  /* #ifdef MP-WEIXIN */
  padding-bottom: env(safe-area-inset-bottom);
  /* #endif */
  /* #ifdef APP-PLUS */
  padding-bottom: constant(safe-area-inset-bottom);
  /* #endif */
  /* #ifdef H5 */
  padding-bottom: 0;
  /* #endif */
}

/* 状态栏占位 */
.status-bar-placeholder {
  width: 100%;
  /* #ifdef MP-WEIXIN */
  height: var(--status-bar-height, 20px);
  /* #endif */
  /* #ifndef MP-WEIXIN */
  height: 0;
  /* #endif */
}

/* #ifdef H5 */
/* H5平台特定样式 */
page {
  max-width: 750rpx;
  margin: 0 auto;
}
/* #endif */

/* #ifdef APP-PLUS */
/* APP平台特定样式 - 输入框聚焦时避免键盘遮挡 */
.uni-input-input {
  caret-color: #FF6B6B;
}
/* #endif */

/* #ifdef MP-WEIXIN */
/* 微信小程序特定样式 - 按钮去除默认边框 */
button::after {
  border: none;
}
/* #endif */
</style>