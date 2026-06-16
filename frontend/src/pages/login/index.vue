<template>
  <view class="login-page">
    <!-- 渐变背景 -->
    <view class="bg-gradient"></view>
    
    <!-- 状态栏占位（微信小程序自定义导航栏需要） -->
    <!-- #ifdef MP-WEIXIN -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>
    <!-- #endif -->
    
    <!-- Logo区域 -->
    <view class="logo-area">
      <view class="logo-icon">
        <text class="logo-text">💰</text>
      </view>
      <text class="app-name">生活记账本</text>
      <text class="app-desc">轻松记账，智慧生活</text>
    </view>

    <!-- 登录卡片 -->
    <view class="login-card">
      <!-- Tab切换 -->
      <view class="tab-bar">
        <view 
          :class="['tab-item', activeTab === 'login' ? 'tab-active' : '']" 
          @click="activeTab = 'login'"
        >
          <text>登录</text>
        </view>
        <view 
          :class="['tab-item', activeTab === 'register' ? 'tab-active' : '']" 
          @click="activeTab = 'register'"
        >
          <text>注册</text>
        </view>
      </view>

      <!-- 登录表单 -->
      <view v-if="activeTab === 'login'" class="form-area">
        <view class="input-group">
          <text class="input-icon">👤</text>
          <input 
            v-model="loginForm.username" 
            placeholder="请输入用户名" 
            class="input-field"
          />
        </view>
        <view class="input-group">
          <text class="input-icon">🔒</text>
          <input 
            v-model="loginForm.password" 
            placeholder="请输入密码" 
            password
            class="input-field"
          />
        </view>
        <button class="submit-btn" @click="handleLogin" :loading="loading">登 录</button>
      </view>

      <!-- 注册表单 -->
      <view v-else class="form-area">
        <view class="input-group">
          <text class="input-icon">👤</text>
          <input 
            v-model="registerForm.username" 
            placeholder="请输入用户名" 
            class="input-field"
          />
        </view>
        <view class="input-group">
          <text class="input-icon">🔒</text>
          <input 
            v-model="registerForm.password" 
            placeholder="请输入密码" 
            password
            class="input-field"
          />
        </view>
        <view class="input-group">
          <text class="input-icon">😊</text>
          <input 
            v-model="registerForm.nickname" 
            placeholder="请输入昵称（可选）" 
            class="input-field"
          />
        </view>
        <button class="submit-btn" @click="handleRegister" :loading="loading">注 册</button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { login as loginApi, register as registerApi } from '@/api/user'
import { useUserStore } from '@/store/user'
import { getSafeAreaInfo } from '@/utils/platform'

const safeArea = getSafeAreaInfo()
const statusBarHeight = ref(safeArea.statusBarHeight)

const userStore = useUserStore()
const activeTab = ref('login')
const loading = ref(false)

const loginForm = ref({
  username: '',
  password: ''
})

const registerForm = ref({
  username: '',
  password: '',
  nickname: ''
})

const handleLogin = async () => {
  if (!loginForm.value.username) {
    uni.showToast({ title: '请输入用户名', icon: 'none' })
    return
  }
  if (!loginForm.value.password) {
    uni.showToast({ title: '请输入密码', icon: 'none' })
    return
  }
  
  loading.value = true
  try {
    const res = await loginApi({
      username: loginForm.value.username,
      password: loginForm.value.password
    })
    userStore.setLoginData(res.data)
    uni.showToast({ title: '登录成功', icon: 'success' })
    setTimeout(() => {
      uni.switchTab({ url: '/pages/index/index' })
    }, 500)
  } catch (e) {
    console.error('登录失败', e)
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  if (!registerForm.value.username) {
    uni.showToast({ title: '请输入用户名', icon: 'none' })
    return
  }
  if (!registerForm.value.password) {
    uni.showToast({ title: '请输入密码', icon: 'none' })
    return
  }
  
  loading.value = true
  try {
    await registerApi({
      username: registerForm.value.username,
      password: registerForm.value.password,
      nickname: registerForm.value.nickname || registerForm.value.username
    })
    uni.showToast({ title: '注册成功，请登录', icon: 'success' })
    activeTab.value = 'login'
    loginForm.value.username = registerForm.value.username
    loginForm.value.password = ''
  } catch (e) {
    console.error('注册失败', e)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

.status-bar {
  position: relative;
  z-index: 2;
  width: 100%;
}

.bg-gradient {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 60vh;
  background: linear-gradient(135deg, #FF6B6B 0%, #FF8E8E 50%, #FFB4B4 100%);
  z-index: 0;
}

.logo-area {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 120rpx;
  margin-bottom: 60rpx;
}

.logo-icon {
  width: 140rpx;
  height: 140rpx;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
}

.logo-text {
  font-size: 70rpx;
}

.app-name {
  font-size: 44rpx;
  font-weight: bold;
  color: #FFFFFF;
  margin-bottom: 12rpx;
}

.app-desc {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.8);
}

.login-card {
  position: relative;
  z-index: 1;
  margin: 0 50rpx;
  background: #FFFFFF;
  border-radius: 32rpx;
  padding: 50rpx 40rpx;
  box-shadow: 0 8rpx 40rpx rgba(0, 0, 0, 0.1);
}

.tab-bar {
  display: flex;
  margin-bottom: 50rpx;
  border-bottom: 2rpx solid #EEEEEE;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding-bottom: 20rpx;
  font-size: 32rpx;
  color: #999999;
  position: relative;
}

.tab-active {
  color: #FF6B6B;
  font-weight: bold;
}

.tab-active::after {
  content: '';
  position: absolute;
  bottom: -2rpx;
  left: 50%;
  transform: translateX(-50%);
  width: 60rpx;
  height: 6rpx;
  background: #FF6B6B;
  border-radius: 3rpx;
}

.form-area {
  margin-top: 20rpx;
}

.input-group {
  display: flex;
  align-items: center;
  background: #F7F7F7;
  border-radius: 20rpx;
  padding: 0 30rpx;
  margin-bottom: 30rpx;
  height: 96rpx;
}

.input-icon {
  font-size: 36rpx;
  margin-right: 20rpx;
}

.input-field {
  flex: 1;
  font-size: 30rpx;
  color: #333333;
}

.submit-btn {
  margin-top: 20rpx;
  background: linear-gradient(135deg, #FF6B6B, #FF8E8E);
  color: #FFFFFF;
  font-size: 34rpx;
  font-weight: bold;
  border-radius: 20rpx;
  height: 96rpx;
  line-height: 96rpx;
  border: none;
}
</style>