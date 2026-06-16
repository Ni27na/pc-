<template>
  <view class="category-picker">
    <view class="category-grid">
      <view 
        v-for="item in categories" 
        :key="item.id" 
        :class="['category-item', selectedId === item.id ? 'category-active' : '']"
        @click="selectCategory(item)"
      >
        <view class="category-icon-wrap" :style="{ background: selectedId === item.id ? activeBg : '#F5F5F5' }">
          <text class="category-icon-text">{{ item.icon || '📝' }}</text>
        </view>
        <text :class="['category-label', selectedId === item.id ? 'label-active' : '']">{{ item.name }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { getUserCategories, getDefaultCategories } from '@/api/category'

const props = defineProps({
  type: {
    type: Number,
    default: 1  // 1=支出, 2=收入
  },
  selectedId: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['update:selectedId', 'select'])

const categories = ref([])
const activeBg = computed(() => props.type === 1 ? '#FFF0F0' : '#F0FFF4')

const loadCategories = async () => {
  try {
    // 先尝试获取用户分类，如果未登录则获取默认分类
    const res = await getUserCategories(props.type)
    categories.value = res.data || []
    if (categories.value.length === 0) {
      const defaultRes = await getDefaultCategories()
      categories.value = (defaultRes.data || []).filter(c => c.type === props.type)
    }
  } catch (e) {
    // 未登录时获取默认分类
    try {
      const defaultRes = await getDefaultCategories()
      categories.value = (defaultRes.data || []).filter(c => c.type === props.type)
    } catch (err) {
      console.error('获取分类失败', err)
    }
  }
}

const selectCategory = (item) => {
  emit('update:selectedId', item.id)
  emit('select', item)
}

watch(() => props.type, () => {
  loadCategories()
}, { immediate: true })
</script>

<style lang="scss" scoped>
.category-grid {
  display: flex;
  flex-wrap: wrap;
  padding: 10rpx 0;
}

.category-item {
  width: 25%;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 24rpx;
}

.category-icon-wrap {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 10rpx;
  transition: all 0.2s;
}

.category-active .category-icon-wrap {
  box-shadow: 0 4rpx 12rpx rgba(255, 107, 107, 0.3);
}

.category-icon-text {
  font-size: 40rpx;
}

.category-label {
  font-size: 24rpx;
  color: #666666;
}

.label-active {
  color: #FF6B6B;
  font-weight: bold;
}
</style>