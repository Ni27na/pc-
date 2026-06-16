<template>
  <view class="record-page">
    <!-- 类型切换 -->
    <view class="type-tabs">
      <view 
        :class="['type-tab', form.type === 1 ? 'tab-expense' : '']" 
        @click="form.type = 1; categoryId = null"
      >
        <text>支出</text>
      </view>
      <view 
        :class="['type-tab', form.type === 2 ? 'tab-income' : '']" 
        @click="form.type = 2; categoryId = null"
      >
        <text>收入</text>
      </view>
    </view>

    <!-- 金额输入 -->
    <view class="amount-area">
      <text class="currency">¥</text>
      <input 
        v-model="form.amount" 
        type="digit" 
        placeholder="0.00" 
        class="amount-input"
        focus
      />
    </view>

    <!-- 分类选择 -->
    <view class="category-area">
      <CategoryPicker 
        :type="form.type" 
        :selectedId="categoryId" 
        @select="onCategorySelect" 
      />
    </view>

    <!-- 日期和备注 -->
    <view class="form-area">
      <view class="form-row">
        <text class="form-label">日期</text>
        <picker mode="date" :value="form.recordDate" @change="onDateChange">
          <text class="form-value">{{ form.recordDate }}</text>
        </picker>
      </view>
      <view class="form-row">
        <text class="form-label">备注</text>
        <input 
          v-model="form.remark" 
          placeholder="添加备注" 
          class="remark-input"
        />
      </view>
    </view>

    <!-- 保存按钮 -->
    <button class="save-btn" @click="handleSave" :loading="saving">保 存</button>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { addRecord } from '@/api/record'
import { getToday } from '@/utils/format'
import CategoryPicker from '@/components/CategoryPicker.vue'

const categoryId = ref(null)
const saving = ref(false)

const form = ref({
  type: 1,
  amount: '',
  categoryId: null,
  recordDate: getToday(),
  remark: ''
})

const onCategorySelect = (item) => {
  categoryId.value = item.id
  form.value.categoryId = item.id
}

const onDateChange = (e) => {
  form.value.recordDate = e.detail.value
}

const handleSave = async () => {
  if (!form.value.amount || Number(form.value.amount) <= 0) {
    uni.showToast({ title: '请输入金额', icon: 'none' })
    return
  }
  if (!form.value.categoryId) {
    uni.showToast({ title: '请选择分类', icon: 'none' })
    return
  }
  
  saving.value = true
  try {
    await addRecord({
      type: form.value.type,
      amount: Number(form.value.amount),
      categoryId: form.value.categoryId,
      recordDate: form.value.recordDate,
      remark: form.value.remark
    })
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => {
      uni.switchTab({ url: '/pages/index/index' })
    }, 500)
  } catch (e) {
    console.error('保存失败', e)
  } finally {
    saving.value = false
  }
}
</script>

<style lang="scss" scoped>
.record-page {
  min-height: 100vh;
  background: #F5F5F5;
  padding: 20rpx 30rpx;
  /* #ifdef MP-WEIXIN */
  padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
  /* #endif */
  /* #ifdef APP-PLUS */
  padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
  /* #endif */
}

.type-tabs {
  display: flex;
  background: #FFFFFF;
  border-radius: 20rpx;
  overflow: hidden;
  margin-bottom: 30rpx;
}

.type-tab {
  flex: 1;
  text-align: center;
  padding: 24rpx 0;
  font-size: 32rpx;
  color: #999999;
  font-weight: 500;
  transition: all 0.2s;
}

.tab-expense {
  background: #FF6B6B;
  color: #FFFFFF;
}

.tab-income {
  background: #4ECB73;
  color: #FFFFFF;
}

.amount-area {
  display: flex;
  align-items: center;
  background: #FFFFFF;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
}

.currency {
  font-size: 56rpx;
  font-weight: bold;
  color: #333333;
  margin-right: 20rpx;
}

.amount-input {
  flex: 1;
  font-size: 64rpx;
  font-weight: bold;
  font-family: 'DIN Alternate', 'Helvetica Neue', monospace;
  color: #333333;
}

.category-area {
  background: #FFFFFF;
  border-radius: 20rpx;
  padding: 20rpx 20rpx 0;
  margin-bottom: 30rpx;
}

.form-area {
  background: #FFFFFF;
  border-radius: 20rpx;
  padding: 0 30rpx;
  margin-bottom: 40rpx;
}

.form-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 30rpx 0;
  border-bottom: 1rpx solid #F5F5F5;
}

.form-row:last-child {
  border-bottom: none;
}

.form-label {
  font-size: 30rpx;
  color: #333333;
  font-weight: 500;
}

.form-value {
  font-size: 30rpx;
  color: #666666;
}

.remark-input {
  flex: 1;
  text-align: right;
  font-size: 30rpx;
  color: #333333;
  margin-left: 30rpx;
}

.save-btn {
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