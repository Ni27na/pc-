<template>
  <view class="stats-page">
    <view class="month-bar">
      <text class="arrow" @click="changeMonth(-1)">‹</text>
      <text class="month-text">{{ currentMonthCN }}</text>
      <text class="arrow" @click="changeMonth(1)">›</text>
    </view>
    <view class="type-tabs">
      <view :class="['type-tab', queryType === 1 ? 'tab-expense' : '']" @click="queryType = 1; loadData()"><text>支出</text></view>
      <view :class="['type-tab', queryType === 2 ? 'tab-income' : '']" @click="queryType = 2; loadData()"><text>收入</text></view>
    </view>
    <view class="total-card">
      <text class="total-label">{{ queryType === 1 ? '总支出' : '总收入' }}</text>
      <text :class="['total-amount', queryType === 1 ? 'expense-color' : 'income-color']">¥ {{ formatAmount(totalAmount) }}</text>
    </view>
    <view class="chart-card">
      <text class="chart-title">分类占比</text>
      <view v-if="categoryStats.length > 0" class="pie-area">
        <!-- #ifdef MP-WEIXIN -->
        <canvas id="pieChart" type="2d" class="pie-canvas" :style="{width: '300px', height: '300px'}"></canvas>
        <!-- #endif -->
        <!-- #ifndef MP-WEIXIN -->
        <canvas canvas-id="pieChart" class="pie-canvas" :style="{width: '300px', height: '300px'}"></canvas>
        <!-- #endif -->
      </view>
      <view v-else class="empty-chart"><text>暂无数据</text></view>
      <view class="category-list">
        <view v-for="(item, index) in categoryStats" :key="index" class="category-row">
          <view class="cat-left">
            <view class="cat-dot" :style="{background: colors[index % colors.length]}"></view>
            <text class="cat-name">{{ item.categoryName || '未分类' }}</text>
          </view>
          <view class="cat-right">
            <text class="cat-amount">¥{{ formatAmount(item.totalAmount) }}</text>
            <text class="cat-percent">{{ item.percent }}%</text>
          </view>
        </view>
      </view>
    </view>
    <view class="chart-card">
      <text class="chart-title">每日趋势</text>
      <view v-if="dailyStats.length > 0" class="bar-area">
        <!-- #ifdef MP-WEIXIN -->
        <canvas id="barChart" type="2d" class="bar-canvas" :style="{width: '350px', height: '200px'}"></canvas>
        <!-- #endif -->
        <!-- #ifndef MP-WEIXIN -->
        <canvas canvas-id="barChart" class="bar-canvas" :style="{width: '350px', height: '200px'}"></canvas>
        <!-- #endif -->
      </view>
      <view v-else class="empty-chart"><text>暂无数据</text></view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, nextTick, getCurrentInstance } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { statsByCategory, statsByDay } from '@/api/record'
import { formatAmount, formatMonth, formatMonthCN, getCurrentMonth } from '@/utils/format'
import { isWechatMiniProgram, getSystemInfo } from '@/utils/platform'

const instance = getCurrentInstance()
const currentMonth = ref(getCurrentMonth())
const queryType = ref(1)
const categoryStats = ref([])
const dailyStats = ref([])
const colors = ['#FF6B6B','#FFB347','#4ECB73','#45B7D1','#96CEB4','#FFEAA7','#DDA0DD','#98D8C8','#F7DC6F','#BB8FCE']

// 是否为微信小程序Canvas 2D模式
const isCanvas2D = isWechatMiniProgram()

const currentMonthCN = computed(() => formatMonthCN(currentMonth.value))
const totalAmount = computed(() => categoryStats.value.reduce((s, i) => s + Number(i.totalAmount || 0), 0))

const changeMonth = (delta) => {
  const [y, m] = currentMonth.value.split('-').map(Number)
  currentMonth.value = formatMonth(new Date(y, m - 1 + delta, 1))
  loadData()
}

const loadData = async () => {
  await Promise.all([loadCategoryStats(), loadDailyStats()])
}

const loadCategoryStats = async () => {
  try {
    const res = await statsByCategory({ month: currentMonth.value, type: queryType.value })
    const list = res.data || []
    const total = list.reduce((s, i) => s + Number(i.totalAmount || 0), 0)
    categoryStats.value = list.map(i => ({ ...i, percent: total > 0 ? Math.round((Number(i.totalAmount) / total) * 100) : 0 }))
    nextTick(() => { setTimeout(() => drawPie(), 100) })
  } catch { categoryStats.value = [] }
}

const loadDailyStats = async () => {
  try {
    const res = await statsByDay({ month: currentMonth.value, type: queryType.value })
    dailyStats.value = res.data || []
    nextTick(() => { setTimeout(() => drawBar(), 100) })
  } catch { dailyStats.value = [] }
}

/**
 * 获取Canvas上下文 - 兼容微信小程序Canvas 2D
 */
const getCanvasCtx = (canvasId) => {
  return new Promise((resolve) => {
    // #ifdef MP-WEIXIN
    const query = uni.createSelectorQuery().in(instance.proxy)
    query.select(`#${canvasId}`)
      .fields({ node: true, size: true })
      .exec((res) => {
        if (res && res[0]) {
          const canvas = res[0].node
          const ctx = canvas.getContext('2d')
          const dpr = getSystemInfo().pixelRatio || 2
          canvas.width = res[0].width * dpr
          canvas.height = res[0].height * dpr
          ctx.scale(dpr, dpr)
          resolve({ ctx, canvas, isCanvas2D: true })
        } else {
          resolve({ ctx: null, canvas: null, isCanvas2D: true })
        }
      })
    // #endif

    // #ifndef MP-WEIXIN
    const ctx = uni.createCanvasContext(canvasId, instance.proxy)
    resolve({ ctx, canvas: null, isCanvas2D: false })
    // #endif
  })
}

/**
 * 绘制饼图 - 兼容微信小程序Canvas 2D
 */
const drawPie = async () => {
  if (!categoryStats.value.length) return

  const { ctx, isCanvas2D: is2D } = await getCanvasCtx('pieChart')
  if (!ctx) return

  const cx = 150, cy = 150, r = 110
  let start = -Math.PI / 2

  categoryStats.value.forEach((item, i) => {
    const angle = (Number(item.totalAmount) / totalAmount.value) * 2 * Math.PI
    ctx.beginPath()
    ctx.moveTo(cx, cy)
    ctx.arc(cx, cy, r, start, start + angle)
    ctx.closePath()

    if (is2D) {
      ctx.fillStyle = colors[i % colors.length]
    } else {
      ctx.setFillStyle(colors[i % colors.length])
    }
    ctx.fill()
    start += angle
  })

  // 中心白圆（环形效果）
  ctx.beginPath()
  ctx.arc(cx, cy, 55, 0, 2 * Math.PI)

  if (is2D) {
    ctx.fillStyle = '#FFFFFF'
  } else {
    ctx.setFillStyle('#FFFFFF')
  }
  ctx.fill()

  // 中心文字
  if (is2D) {
    ctx.font = '14px sans-serif'
    ctx.fillStyle = '#333333'
    ctx.textAlign = 'center'
    ctx.textBaseline = 'middle'
    ctx.fillText('合计', cx, cy - 8)
    ctx.font = '12px sans-serif'
    ctx.fillText('¥' + formatAmount(totalAmount.value), cx, cy + 10)
  } else {
    ctx.setFontSize(14)
    ctx.setFillStyle('#333333')
    ctx.setTextAlign('center')
    ctx.fillText('合计', cx, cy - 6)
    ctx.setFontSize(12)
    ctx.fillText('¥' + formatAmount(totalAmount.value), cx, cy + 14)
    ctx.draw()
  }
}

/**
 * 绘制柱状图 - 兼容微信小程序Canvas 2D
 */
const drawBar = async () => {
  if (!dailyStats.value.length) return

  const { ctx, isCanvas2D: is2D } = await getCanvasCtx('barChart')
  if (!ctx) return

  const w = 350, h = 200, pad = 30
  const barW = Math.max(6, (w - pad * 2) / dailyStats.value.length - 2)
  const maxVal = Math.max(...dailyStats.value.map(i => Number(i.totalAmount || 0)), 1)
  const chartH = h - pad * 2

  // 绘制网格线
  if (is2D) {
    ctx.strokeStyle = '#EEEEEE'
    ctx.lineWidth = 1
  } else {
    ctx.setStrokeStyle('#EEEEEE')
    ctx.setLineWidth(1)
  }

  for (let i = 0; i <= 4; i++) {
    const y = pad + (chartH / 4) * i
    ctx.beginPath()
    ctx.moveTo(pad, y)
    ctx.lineTo(w - pad, y)
    ctx.stroke()
  }

  // 绘制柱子
  const barColor = queryType.value === 1 ? '#FF6B6B' : '#4ECB73'
  dailyStats.value.forEach((item, i) => {
    const x = pad + i * ((w - pad * 2) / dailyStats.value.length) + 1
    const barH = (Number(item.totalAmount || 0) / maxVal) * chartH

    if (is2D) {
      ctx.fillStyle = barColor
    } else {
      ctx.setFillStyle(barColor)
    }
    ctx.fillRect(x, pad + chartH - barH, barW, barH)
  })

  // 绘制X轴标签
  if (is2D) {
    ctx.font = '10px sans-serif'
    ctx.fillStyle = '#999999'
    ctx.textAlign = 'center'
    ctx.textBaseline = 'top'
  } else {
    ctx.setFontSize(10)
    ctx.setFillStyle('#999999')
    ctx.setTextAlign('center')
  }

  if (dailyStats.value.length <= 10) {
    dailyStats.value.forEach((item, i) => {
      const x = pad + i * ((w - pad * 2) / dailyStats.value.length) + barW / 2
      const day = (item.recordDate || item.date || '').split('-').pop()
      ctx.fillText(day, x, h - 8)
    })
  }

  // H5旧API需要调用draw()
  if (!is2D) {
    ctx.draw()
  }
}

onShow(() => { loadData() })
</script>

<style lang="scss" scoped>
.stats-page {
  min-height: 100vh;
  background: #F5F5F5;
  padding-bottom: 120rpx;
  /* #ifdef MP-WEIXIN */
  padding-bottom: calc(120rpx + env(safe-area-inset-bottom));
  /* #endif */
}

.month-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 30rpx;
  background: #FFFFFF;
}

.arrow {
  font-size: 44rpx;
  padding: 0 30rpx;
  color: #999;
}

.month-text {
  font-size: 34rpx;
  font-weight: bold;
  color: #333;
}

.type-tabs {
  display: flex;
  background: #FFFFFF;
  border-radius: 20rpx;
  overflow: hidden;
  margin: 20rpx 30rpx;
}

.type-tab {
  flex: 1;
  text-align: center;
  padding: 22rpx 0;
  font-size: 30rpx;
  color: #999;
  transition: all 0.3s;
}

.tab-expense {
  background: #FF6B6B;
  color: #FFF;
}

.tab-income {
  background: #4ECB73;
  color: #FFF;
}

.total-card {
  text-align: center;
  padding: 30rpx;
  background: #FFFFFF;
  margin: 0 30rpx;
  border-radius: 20rpx;
  margin-bottom: 20rpx;
}

.total-label {
  font-size: 26rpx;
  color: #999;
  display: block;
  margin-bottom: 10rpx;
}

.total-amount {
  font-size: 48rpx;
  font-weight: bold;
  font-family: 'DIN Alternate', monospace;
}

.expense-color {
  color: #FF6B6B;
}

.income-color {
  color: #4ECB73;
}

.chart-card {
  background: #FFFFFF;
  margin: 20rpx 30rpx;
  border-radius: 20rpx;
  padding: 30rpx;
}

.chart-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
  display: block;
}

.pie-area {
  display: flex;
  justify-content: center;
}

.pie-canvas {
  width: 300px;
  height: 300px;
}

.bar-area {
  display: flex;
  justify-content: center;
}

.bar-canvas {
  width: 350px;
  height: 200px;
}

.empty-chart {
  text-align: center;
  padding: 60rpx 0;
  color: #999;
  font-size: 28rpx;
}

.category-list {
  margin-top: 20rpx;
}

.category-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #F5F5F5;
}

.category-row:last-child {
  border-bottom: none;
}

.cat-left {
  display: flex;
  align-items: center;
}

.cat-dot {
  width: 24rpx;
  height: 24rpx;
  border-radius: 50%;
  margin-right: 16rpx;
}

.cat-name {
  font-size: 28rpx;
  color: #333;
}

.cat-right {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.cat-amount {
  font-size: 28rpx;
  color: #333;
  font-family: 'DIN Alternate', monospace;
}

.cat-percent {
  font-size: 24rpx;
  color: #999;
}
</style>
