<template>
  <view class="home-page">
    <!-- 顶部概览卡片 -->
    <view class="overview-card">
      <view class="month-selector">
        <text class="arrow" @click="changeMonth(-1)">‹</text>
        <text class="month-text">{{ currentMonthCN }}</text>
        <text class="arrow" @click="changeMonth(1)">›</text>
      </view>
      <view class="overview-amounts">
        <view class="amount-item">
          <text class="amount-label">支出</text>
          <text class="amount-value expense-color">{{ formatAmount(overview.monthExpense) }}</text>
        </view>
        <view class="amount-divider"></view>
        <view class="amount-item">
          <text class="amount-label">收入</text>
          <text class="amount-value income-color">{{ formatAmount(overview.monthIncome) }}</text>
        </view>
      </view>
      <!-- 预算进度 -->
      <view v-if="budgetInfo.amount > 0" class="budget-bar">
        <view class="budget-info">
          <text class="budget-label">月预算</text>
          <text class="budget-amount">¥{{ formatAmount(budgetInfo.amount) }}</text>
        </view>
        <view class="progress-bar">
          <view 
            class="progress-fill" 
            :style="{ width: budgetPercent + '%', background: budgetPercent > 80 ? '#FF6B6B' : '#4ECB73' }"
          ></view>
        </view>
        <text class="budget-percent">已用{{ budgetPercent }}%</text>
      </view>
    </view>

    <!-- 记录列表 -->
    <view class="record-list">
      <view v-if="recordList.length === 0" class="empty-state">
        <text class="empty-icon">📋</text>
        <text class="empty-text">暂无记录，快去记账吧</text>
      </view>
      <view v-for="(group, date) in groupedRecords" :key="date" class="date-group">
        <view class="date-header">
          <text class="date-text">{{ formatDateCN(date) }}</text>
          <view class="date-summary">
            <text v-if="group.expense > 0" class="summary-expense">支 {{ formatAmount(group.expense) }}</text>
            <text v-if="group.income > 0" class="summary-income">收 {{ formatAmount(group.income) }}</text>
          </view>
        </view>
        <view class="date-records">
          <RecordItem v-for="record in group.records" :key="record.id" :record="record" />
        </view>
      </view>
    </view>

    <!-- 加载更多 -->
    <view v-if="hasMore" class="load-more" @click="loadMore">
      <text>加载更多</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getRecordList, getOverview } from '@/api/record'
import { getBudget } from '@/api/budget'
import { formatAmount, formatDateCN, formatMonth, formatMonthCN, getCurrentMonth } from '@/utils/format'
import RecordItem from '@/components/RecordItem.vue'

const currentMonth = ref(getCurrentMonth())
const recordList = ref([])
const overview = ref({ monthExpense: 0, monthIncome: 0 })
const budgetInfo = ref({ amount: 0, used: 0 })
const page = ref(1)
const hasMore = ref(false)
const pageSize = 20

const currentMonthCN = computed(() => formatMonthCN(currentMonth.value))

const budgetPercent = computed(() => {
  if (budgetInfo.value.amount <= 0) return 0
  const percent = Math.round((budgetInfo.value.used / budgetInfo.value.amount) * 100)
  return percent > 100 ? 100 : percent
})

// 按日期分组
const groupedRecords = computed(() => {
  const groups = {}
  recordList.value.forEach(record => {
    const date = record.recordDate || record.createTime?.split(' ')[0]
    if (!groups[date]) {
      groups[date] = { records: [], expense: 0, income: 0 }
    }
    groups[date].records.push(record)
    if (record.type === 1) {
      groups[date].expense += Number(record.amount)
    } else {
      groups[date].income += Number(record.amount)
    }
  })
  return groups
})

const changeMonth = (delta) => {
  const [year, month] = currentMonth.value.split('-').map(Number)
  const d = new Date(year, month - 1 + delta, 1)
  currentMonth.value = formatMonth(d)
  page.value = 1
  loadData()
}

const loadData = async () => {
  await Promise.all([loadOverview(), loadRecords(), loadBudget()])
}

const loadOverview = async () => {
  try {
    const res = await getOverview({ month: currentMonth.value })
    overview.value = res.data || { monthExpense: 0, monthIncome: 0 }
  } catch (e) {
    console.error('获取概览失败', e)
  }
}

const loadRecords = async () => {
  try {
    const res = await getRecordList({
      page: page.value,
      pageSize: pageSize,
      month: currentMonth.value
    })
    const list = res.data?.records || res.data || []
    if (page.value === 1) {
      recordList.value = list
    } else {
      recordList.value = [...recordList.value, ...list]
    }
    hasMore.value = list.length >= pageSize
  } catch (e) {
    console.error('获取记录列表失败', e)
  }
}

const loadBudget = async () => {
  try {
    const res = await getBudget(currentMonth.value)
    budgetInfo.value = res.data || { amount: 0, used: 0 }
  } catch (e) {
    budgetInfo.value = { amount: 0, used: 0 }
  }
}

const loadMore = () => {
  page.value++
  loadRecords()
}

let isFirstShow = true

onMounted(() => {
  loadData()
})

onShow(() => {
  if (!isFirstShow) {
    loadData()
  }
  isFirstShow = false
})
</script>

<style lang="scss" scoped>
.home-page {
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

.overview-card {
  background: linear-gradient(135deg, #FF6B6B, #FF8E8E);
  padding: 40rpx 40rpx 50rpx;
  color: #FFFFFF;
}

.month-selector {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 30rpx;
}

.arrow {
  font-size: 44rpx;
  padding: 0 30rpx;
  color: rgba(255, 255, 255, 0.8);
}

.month-text {
  font-size: 34rpx;
  font-weight: bold;
  color: #FFFFFF;
}

.overview-amounts {
  display: flex;
  justify-content: center;
  align-items: center;
}

.amount-item {
  flex: 1;
  text-align: center;
}

.amount-label {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.8);
  display: block;
  margin-bottom: 10rpx;
}

.amount-value {
  font-size: 44rpx;
  font-weight: bold;
  font-family: 'DIN Alternate', 'Helvetica Neue', monospace;
}

.amount-divider {
  width: 2rpx;
  height: 60rpx;
  background: rgba(255, 255, 255, 0.3);
  margin: 0 40rpx;
}

.budget-bar {
  margin-top: 30rpx;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 16rpx;
  padding: 20rpx 24rpx;
}

.budget-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.budget-label {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
}

.budget-amount {
  font-size: 24rpx;
  color: #FFFFFF;
  font-family: 'DIN Alternate', monospace;
}

.progress-bar {
  height: 12rpx;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 6rpx;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 6rpx;
  transition: width 0.3s;
}

.budget-percent {
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.7);
  margin-top: 8rpx;
  display: block;
  text-align: right;
}

.record-list {
  padding: 20rpx 30rpx;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 0;
}

.empty-icon {
  font-size: 80rpx;
  margin-bottom: 20rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #999999;
}

.date-group {
  background: #FFFFFF;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
  margin-bottom: 20rpx;
  padding: 0 30rpx;
}

.date-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0 10rpx;
  border-bottom: 1rpx solid #F5F5F5;
}

.date-text {
  font-size: 28rpx;
  color: #333333;
  font-weight: bold;
}

.date-summary {
  display: flex;
  gap: 20rpx;
}

.summary-expense {
  font-size: 24rpx;
  color: #FF6B6B;
}

.summary-income {
  font-size: 24rpx;
  color: #4ECB73;
}

.date-records {
  padding: 0 0 10rpx;
}

.load-more {
  text-align: center;
  padding: 30rpx;
  color: #999999;
  font-size: 26rpx;
}
</style>