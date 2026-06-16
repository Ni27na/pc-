<template>
  <view class="record-item" @click="goDetail">
    <view class="record-left">
      <view class="category-icon" :style="{ background: record.type === 1 ? '#FFF0F0' : '#F0FFF4' }">
        <text class="icon-text">{{ record.categoryIcon || (record.type === 1 ? '💸' : '💰') }}</text>
      </view>
      <view class="record-info">
        <text class="category-name">{{ record.categoryName || '未分类' }}</text>
        <text v-if="record.remark" class="remark">{{ record.remark }}</text>
      </view>
    </view>
    <view class="record-right">
      <text :class="['amount', record.type === 1 ? 'expense' : 'income']">
        {{ record.type === 1 ? '-' : '+' }}{{ formatAmount(record.amount) }}
      </text>
    </view>
  </view>
</template>

<script setup>
import { formatAmount } from '@/utils/format'

const props = defineProps({
  record: {
    type: Object,
    required: true
  }
})

const goDetail = () => {
  uni.setStorageSync('currentRecord', JSON.stringify(props.record))
  uni.navigateTo({
    url: `/pages/record-detail/index?id=${props.record.id}`
  })
}
</script>

<style lang="scss" scoped>
.record-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #F5F5F5;
}

.record-item:last-child {
  border-bottom: none;
}

.record-left {
  display: flex;
  align-items: center;
  flex: 1;
}

.category-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
}

.icon-text {
  font-size: 36rpx;
}

.record-info {
  display: flex;
  flex-direction: column;
}

.category-name {
  font-size: 30rpx;
  color: #333333;
  font-weight: 500;
}

.remark {
  font-size: 24rpx;
  color: #999999;
  margin-top: 6rpx;
  max-width: 300rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.record-right {
  margin-left: 20rpx;
}

.amount {
  font-size: 32rpx;
  font-weight: bold;
  font-family: 'DIN Alternate', 'Helvetica Neue', monospace;
}

.expense {
  color: #FF6B6B;
}

.income {
  color: #4ECB73;
}
</style>