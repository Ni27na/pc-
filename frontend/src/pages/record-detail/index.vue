<template>
  <view class="detail-page">
    <view v-if="record" class="detail-content">
      <!-- 金额展示 -->
      <view class="amount-header" :style="{ background: record.type === 1 ? 'linear-gradient(135deg, #FF6B6B, #FF8E8E)' : 'linear-gradient(135deg, #4ECB73, #6EDBA0)' }">
        <text class="amount-type">{{ record.type === 1 ? '支出' : '收入' }}</text>
        <text class="amount-display">¥ {{ formatAmount(record.amount) }}</text>
      </view>

      <!-- 详情信息 -->
      <view class="info-card">
        <view class="info-row">
          <text class="info-label">分类</text>
          <text class="info-value">{{ record.categoryName || '未分类' }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">日期</text>
          <text class="info-value">{{ record.recordDate }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">备注</text>
          <text class="info-value">{{ record.remark || '无' }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">创建时间</text>
          <text class="info-value">{{ record.createTime }}</text>
        </view>
      </view>

      <!-- 操作按钮 -->
      <view class="action-area">
        <button class="action-btn edit-btn" @click="goEdit">编辑</button>
        <button class="action-btn delete-btn" @click="handleDelete">删除</button>
      </view>
    </view>

    <!-- 编辑弹窗 -->
    <view v-if="editVisible" class="modal-mask" @click="editVisible = false">
      <view class="modal-content" @click.stop>
        <text class="modal-title">编辑记录</text>
        <view class="edit-form">
          <view class="edit-row">
            <text class="edit-label">金额</text>
            <input v-model="editForm.amount" type="digit" class="edit-input" />
          </view>
          <view class="edit-row">
            <text class="edit-label">备注</text>
            <input v-model="editForm.remark" placeholder="添加备注" class="edit-input" />
          </view>
          <view class="edit-row">
            <text class="edit-label">日期</text>
            <picker mode="date" :value="editForm.recordDate" @change="e => editForm.recordDate = e.detail.value">
              <text class="edit-value">{{ editForm.recordDate }}</text>
            </picker>
          </view>
        </view>
        <view class="modal-btns">
          <button class="modal-btn cancel" @click="editVisible = false">取消</button>
          <button class="modal-btn confirm" @click="handleEdit">保存</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getRecordList, updateRecord, deleteRecord } from '@/api/record'
import { formatAmount } from '@/utils/format'

const record = ref(null)
const editVisible = ref(false)
const editForm = ref({ amount: '', remark: '', recordDate: '' })

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const id = currentPage.options?.id
  if (id) {
    loadRecord(Number(id))
  }
})

const loadRecord = async (id) => {
  try {
    // 通过列表接口获取记录（后端没有单条查询接口）
    const res = await getRecordList({ page: 1, pageSize: 1 })
    // 尝试从缓存中获取
    const records = res.data?.records || res.data || []
    // 由于没有单条查询，使用eventChannel或全局临时存储
    const cachedRecord = uni.getStorageSync('currentRecord')
    if (cachedRecord) {
      record.value = typeof cachedRecord === 'string' ? JSON.parse(cachedRecord) : cachedRecord
      uni.removeStorageSync('currentRecord')
    }
  } catch (e) {
    console.error('获取记录详情失败', e)
  }
}

const goEdit = () => {
  editForm.value = {
    amount: String(record.value.amount),
    remark: record.value.remark || '',
    recordDate: record.value.recordDate
  }
  editVisible.value = true
}

const handleEdit = async () => {
  if (!editForm.value.amount || Number(editForm.value.amount) <= 0) {
    uni.showToast({ title: '请输入有效金额', icon: 'none' })
    return
  }
  try {
    await updateRecord(record.value.id, {
      amount: Number(editForm.value.amount),
      remark: editForm.value.remark,
      recordDate: editForm.value.recordDate
    })
    record.value.amount = Number(editForm.value.amount)
    record.value.remark = editForm.value.remark
    record.value.recordDate = editForm.value.recordDate
    uni.showToast({ title: '修改成功', icon: 'success' })
    editVisible.value = false
  } catch (e) {
    console.error('修改失败', e)
  }
}

const handleDelete = () => {
  uni.showModal({
    title: '确认删除',
    content: '删除后不可恢复，确定要删除吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await deleteRecord(record.value.id)
          uni.showToast({ title: '删除成功', icon: 'success' })
          setTimeout(() => {
            uni.navigateBack()
          }, 500)
        } catch (e) {
          console.error('删除失败', e)
        }
      }
    }
  })
}
</script>

<style lang="scss" scoped>
.detail-page {
  min-height: 100vh;
  background: #F5F5F5;
  /* #ifdef MP-WEIXIN */
  padding-bottom: env(safe-area-inset-bottom);
  /* #endif */
  /* #ifdef APP-PLUS */
  padding-bottom: constant(safe-area-inset-bottom);
  /* #endif */
}

.amount-header {
  padding: 60rpx 40rpx;
  text-align: center;
  color: #FFFFFF;
  /* #ifdef MP-WEIXIN */
  padding-top: calc(60rpx + env(safe-area-inset-top));
  /* #endif */
}

.amount-type {
  font-size: 28rpx;
  display: block;
  margin-bottom: 16rpx;
  opacity: 0.8;
}

.amount-display {
  font-size: 64rpx;
  font-weight: bold;
  font-family: 'DIN Alternate', 'Helvetica Neue', monospace;
}

.info-card {
  margin: -30rpx 30rpx 30rpx;
  background: #FFFFFF;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
  padding: 10rpx 30rpx;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28rpx 0;
  border-bottom: 1rpx solid #F5F5F5;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 28rpx;
  color: #999999;
}

.info-value {
  font-size: 28rpx;
  color: #333333;
}

.action-area {
  display: flex;
  gap: 20rpx;
  padding: 0 30rpx;
  margin-top: 40rpx;
}

.action-btn {
  flex: 1;
  height: 88rpx;
  line-height: 88rpx;
  border-radius: 20rpx;
  font-size: 32rpx;
  font-weight: bold;
  border: none;
}

.edit-btn {
  background: #FFFFFF;
  color: #FF6B6B;
  border: 2rpx solid #FF6B6B !important;
}

.delete-btn {
  background: #FF6B6B;
  color: #FFFFFF;
}

/* 弹窗 */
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
  width: 640rpx;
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

.edit-form {
  margin-bottom: 40rpx;
}

.edit-row {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #F0F0F0;
}

.edit-label {
  font-size: 30rpx;
  color: #333333;
  width: 120rpx;
}

.edit-input {
  flex: 1;
  font-size: 30rpx;
  text-align: right;
}

.edit-value {
  font-size: 30rpx;
  color: #666666;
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