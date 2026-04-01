<template>
  <view class="page">
    <view class="content-section">
      <view v-if="historyList.length === 0 && !loading" class="empty-state">
        <view class="empty-icon-wrapper">
          <text class="empty-emoji">📊</text>
        </view>
        <text class="empty-title">暂无历史记录</text>
        <text class="empty-desc">设置预算后可以在这里查看历史数据</text>
      </view>
      
      <view v-else class="history-list">
        <view 
          v-for="item in historyList" 
          :key="`${item.year}-${item.month}`" 
          class="history-item"
          @tap="goToDetail(item.year, item.month)"
        >
          <view class="history-header">
            <text class="history-month">{{ item.year }}年{{ item.month }}月</text>
            <view class="usage-badge" :class="getUsageClass(item.usageRate)">
              {{ formatPercent(item.usageRate) }}%
            </view>
          </view>
          
          <view class="history-stats">
            <view class="stat-item">
              <text class="stat-label">预算</text>
              <text class="stat-value budget">¥{{ formatMoney(item.totalBudget) }}</text>
            </view>
            <view class="stat-divider"></view>
            <view class="stat-item">
              <text class="stat-label">支出</text>
              <text class="stat-value expense">¥{{ formatMoney(item.totalExpense) }}</text>
            </view>
            <view class="stat-divider"></view>
            <view class="stat-item">
              <text class="stat-label">结余</text>
              <text class="stat-value" :class="(item.totalBudget - item.totalExpense) >= 0 ? 'income' : 'danger'">
                {{ (item.totalBudget - item.totalExpense) >= 0 ? '+' : '' }}¥{{ formatMoney(item.totalBudget - item.totalExpense) }}
              </text>
            </view>
          </view>
          
          <view class="progress-wrapper">
            <view class="progress-bar-wrapper">
              <view 
                class="progress-bar" 
                :class="getUsageClass(item.usageRate)"
                :style="{ width: Math.min(item.usageRate, 100) + '%' }"
              ></view>
            </view>
          </view>
        </view>
      </view>
      
      <view class="load-more" v-if="loading">
        <text class="loading-text">加载中...</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useBudgetStore } from '@/store/budget'
import { storeToRefs } from 'pinia'

const budgetStore = useBudgetStore()
const { history } = storeToRefs(budgetStore)

const historyList = ref([])
const loading = ref(false)

const formatMoney = (value) => (value || 0).toFixed(2)

const formatPercent = (value) => Math.min(Number(value) || 0, 100).toFixed(1)

const getUsageClass = (rate) => {
  const r = Number(rate) || 0
  if (r >= 100) return 'danger'
  if (r >= 90) return 'warning'
  if (r >= 70) return 'caution'
  return ''
}

const goToDetail = (year, month) => {
  uni.navigateTo({ 
    url: `/pages/budget-setting/budget-setting?year=${year}&month=${month}` 
  })
}

const loadData = async () => {
  loading.value = true
  try {
    await budgetStore.fetchHistory()
    historyList.value = history.value || []
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await loadData()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.page {
  min-height: 100vh;
  background-color: $bg-color;
}

.content-section {
  padding: $spacing-lg;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 0;
  
  .empty-icon-wrapper {
    width: 160rpx;
    height: 160rpx;
    background: $primary-light;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: $spacing-lg;
    
    .empty-emoji {
      font-size: 72rpx;
    }
  }
  
  .empty-title {
    font-size: $font-size-lg;
    color: $text-primary;
    font-weight: 500;
    margin-bottom: $spacing-xs;
  }
  
  .empty-desc {
    font-size: $font-size-sm;
    color: $text-tertiary;
  }
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: $spacing-lg;
}

.history-item {
  background: $card-bg;
  border-radius: $radius-lg;
  padding: $spacing-lg;
  box-shadow: $shadow-card;
  transition: transform 0.2s;
  
  &:active {
    transform: scale(0.98);
  }
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $spacing-md;
}

.history-month {
  font-size: $font-size-lg;
  font-weight: 600;
  color: $text-primary;
}

.usage-badge {
  padding: $spacing-xs $spacing-md;
  border-radius: $radius-full;
  font-size: $font-size-sm;
  font-weight: 600;
  background: $primary-light;
  color: $primary-color;
  
  &.caution {
    background: #FFF7ED;
    color: #D97706;
  }
  
  &.warning {
    background: #FEF3C7;
    color: #B45309;
  }
  
  &.danger {
    background: #FEE2E2;
    color: #DC2626;
  }
}

.history-stats {
  display: flex;
  align-items: center;
  margin-bottom: $spacing-md;
}

.stat-item {
  flex: 1;
  text-align: center;
  
  .stat-label {
    display: block;
    font-size: $font-size-xs;
    color: $text-tertiary;
    margin-bottom: $spacing-xs;
  }
  
  .stat-value {
    font-size: $font-size-base;
    font-weight: 600;
    color: $text-primary;
    
    &.budget {
      color: $primary-color;
    }
    
    &.expense {
      color: $text-primary;
    }
    
    &.income {
      color: $success-color;
    }
    
    &.danger {
      color: $danger-color;
    }
  }
}

.stat-divider {
  width: 1rpx;
  height: 40rpx;
  background: $divider-color;
}

.progress-wrapper {
  padding-top: $spacing-sm;
}

.progress-bar-wrapper {
  height: 8rpx;
  background: $bg-secondary;
  border-radius: $radius-full;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background: $primary-gradient;
  border-radius: $radius-full;
  transition: width 0.3s ease;
  
  &.caution {
    background: linear-gradient(90deg, #F59E0B, #D97706);
  }
  
  &.warning {
    background: linear-gradient(90deg, #F97316, #EA580C);
  }
  
  &.danger {
    background: linear-gradient(90deg, #EF4444, #DC2626);
  }
}

.load-more {
  text-align: center;
  padding: $spacing-lg 0;
  
  .loading-text {
    font-size: $font-size-sm;
    color: $text-tertiary;
  }
}
</style>
