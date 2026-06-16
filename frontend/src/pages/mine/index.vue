<template>
  <view class="mine-page">
    <!-- 用户信息头部 -->
    <view class="user-header">
      <view class="user-info">
        <view class="avatar-wrap">
          <text class="avatar-text">{{ avatarText }}</text>
        </view>
        <view class="user-detail">
          <text class="nickname">{{ userStore.nickname }}</text>
          <text class="username">@{{ userStore.userInfo.username || '' }}</text>
        </view>
      </view>
    </view>

    <!-- 功能列表 -->
    <view class="func-card">
      <view class="func-item" @click="showEditNickname">
        <view class="func-left">
          <text class="func-icon">✏️</text>
          <text class="func-name">修改昵称</text>
        </view>
        <text class="func-arrow">›</text>
      </view>
      <view class="func-item" @click="showAbout">
        <view class="func-left">
          <text class="func-icon">ℹ️</text>
          <text class="func-name">关于我们</text>
        </view>
        <text class="func-arrow">›</text>
      </view>
      <view class="func-item logout-item" @click="handleLogout">
        <view class="func-left">
          <text class="func-icon">🚪</text>
          <text class="func-name logout-text">退出登录</text>
        </view>
      </view>
    </view>

    <!-- 修改昵称弹窗 -->
    <view v-if="editVisible" class="modal-mask" @click="editVisible = false">
      <view class="modal-content" @click.stop>
        <text class="modal-title">修改昵称</text>
        <input v-model="newNickname" placeholder="请输入新昵称" class="modal-input" />
        <view class="modal-btns">
          <button class="modal-btn cancel" @click="editVisible = false">取消</button>
          <button class="modal-btn confirm" @click="handleEditNickname">确定</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useUserStore } from '@/store/user'
import { updateUserInfo } from '@/api/user'

const userStore = useUserStore()
const editVisible = ref(false)
const newNickname = ref('')

const avatarText = computed(() => {
  const name = userStore.nickname
  return name ? name.charAt(0).toUpperCase() : 'U'
})

const showEditNickname = () => {
  newNickname.value = userStore.userInfo.nickname || ''
  editVisible.value = true
}

const handleEditNickname = async () => {
  if (!newNickname.value.trim()) {
    uni.showToast({ title: '昵称不能为空', icon: 'none' })
    return
  }
  try {
    await updateUserInfo({ nickname: newNickname.value.trim() })
    userStore.setUserInfo({ nickname: newNickname.value.trim() })
    uni.showToast({ title: '修改成功', icon: 'success' })
    editVisible.value = false
  } catch (e) {
    console.error('修改昵称失败', e)
  }
}

const showAbout = () => {
  uni.showModal({
    title: '关于我们',
    content: '生活记账本 v1.0.0\n一款简洁高效的跨平台记账应用',
    showCancel: false
  })
}

const handleLogout = () => {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
      }
    }
  })
}
</script>

<style lang="scss" scoped>
.mine-page {
  min-height: 100vh;
  background: #F5F5F5;
  /* #ifdef MP-WEIXIN */
  padding-bottom: calc(120rpx + env(safe-area-inset-bottom));
  /* #endif */
  /* #ifdef APP-PLUS */
  padding-bottom: calc(120rpx + constant(safe-area-inset-bottom));
  /* #endif */
  /* #ifdef H5 */
  padding-bottom: 120rpx;
  /* #endif */
}

.user-header {
  background: linear-gradient(135deg, #FF6B6B, #FF8E8E);
  padding: 60rpx 40rpx 80rpx;
  /* #ifdef MP-WEIXIN */
  padding-top: calc(60rpx + env(safe-area-inset-top));
  /* #endif */
}

.user-info {
  display: flex;
  align-items: center;
}

.avatar-wrap {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 30rpx;
}

.avatar-text {
  font-size: 50rpx;
  color: #FFFFFF;
  font-weight: bold;
}

.user-detail {
  display: flex;
  flex-direction: column;
}

.nickname {
  font-size: 36rpx;
  font-weight: bold;
  color: #FFFFFF;
  margin-bottom: 8rpx;
}

.username {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.8);
}

.func-card {
  margin: -40rpx 30rpx 0;
  background: #FFFFFF;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
  overflow: hidden;
}

.func-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 36rpx 30rpx;
  border-bottom: 1rpx solid #F0F0F0;
}

.func-item:last-child {
  border-bottom: none;
}

.func-left {
  display: flex;
  align-items: center;
}

.func-icon {
  font-size: 36rpx;
  margin-right: 20rpx;
}

.func-name {
  font-size: 30rpx;
  color: #333333;
}

.func-arrow {
  font-size: 36rpx;
  color: #CCCCCC;
}

.logout-item {
  margin-top: 10rpx;
}

.logout-text {
  color: #FF6B6B;
}

/* 弹窗样式 */
.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.modal-content {
  width: 600rpx;
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 50rpx 40rpx;
}

.modal-title {
  font-size: 34rpx;
  font-weight: bold;
  color: #333333;
  text-align: center;
  margin-bottom: 40rpx;
}

.modal-input {
  background: #F7F7F7;
  border-radius: 16rpx;
  padding: 24rpx;
  font-size: 30rpx;
  margin-bottom: 40rpx;
}

.modal-btns {
  display: flex;
  gap: 20rpx;
}

.modal-btn {
  flex: 1;
  height: 80rpx;
  line-height: 80rpx;
  border-radius: 16rpx;
  font-size: 30rpx;
  border: none;
}

.modal-btn.cancel {
  background: #F0F0F0;
  color: #666666;
}

.modal-btn.confirm {
  background: #FF6B6B;
  color: #FFFFFF;
}
</style>