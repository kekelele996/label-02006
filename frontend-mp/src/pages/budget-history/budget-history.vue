<template>
  <view class="page">
    <view class="content">
      <view v-if="historyList.length === 0" class="empty-state">
        <view class="empty-icon-wrapper">
          <text class="empty-emoji">📊</text>
        </view>
        <text class="empty-title">暂无预算记录</text>
        <text class="empty-desc">前往设置页面开始设置预算吧</text>
        <button class="go-setting-btn" @tap="goToSetting">去设置</button>
      </view>
      
      <view v-else>
        <view v-for="item in historyList" :key="`${item.budgetYear}-${item.budgetMonth}`" class="history-card" @tap="goToDetail(item)">
          <view class="card-header">
            <text class="month-title">{{ item.budgetYear }}年{{ item.budgetMonth }}月</text>
            <view class="status-badge" :class="getStatusClass(item.usageRate)">
              {{ getStatusText(item.usageRate) }}
            </view>
          </view>
          
          <view class="card-content">
            <view class="stat-item">
              <text class="stat-label">预算</text>
              <text class="stat-value">¥{{ formatMoney(item.amount) }}</text>
            </view>
            <view class="stat-item">
              <text class="stat-label">已支出</text>
              <text class="stat-value spent">¥{{ formatMoney(item.spentAmount) }}</text>
            </view>
            <view class="stat-item">
              <text class="stat-label">使用率</text>
              <text class="stat-value" :class="getRateClass(item.usageRate)">{{ item.usageRate }}%</text>
            </view>
          </view>
          
          <view class="progress-bar-container">
            <view 
              class="progress-bar" 
              :class="getRateClass(item.usageRate)"
              :style="{ width: getProgressWidth(item.usageRate) }"
            ></view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { storeToRefs } from 'pinia'
import { useBudgetStore } from '@/store/budget'

const budgetStore = useBudgetStore()
const { history } = storeToRefs(budgetStore)

const historyList = ref([])

const formatMoney = (value) => (Number(value) || 0).toFixed(2)

const getStatusClass = (rate) => {
  const r = Number(rate)
  if (r >= 100) return 'danger'
  if (r >= 80) return 'warning'
  return 'normal'
}

const getStatusText = (rate) => {
  const r = Number(rate)
  if (r >= 100) return '已超支'
  if (r >= 80) return '接近超支'
  return '正常'
}

const getRateClass = (rate) => {
  const r = Number(rate)
  if (r >= 100) return 'danger'
  if (r >= 80) return 'warning'
  return 'normal'
}

const getProgressWidth = (rate) => {
  const r = Number(rate)
  if (r > 100) return '100%'
  return `${r}%`
}

const goToSetting = () => {
  uni.navigateTo({ url: '/pages/budget-setting/budget-setting' })
}

const goToDetail = (item) => {
  uni.navigateTo({
    url: `/pages/budget-setting/budget-setting?year=${item.budgetYear}&month=${item.budgetMonth}`
  })
}

onMounted(async () => {
  const data = await budgetStore.fetchHistory()
  historyList.value = data || []
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.page {
  min-height: 100vh;
  background-color: $bg-color;
  padding-bottom: 40rpx;
}

.content {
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
    margin-bottom: $spacing-xl;
  }
  
  .go-setting-btn {
    padding: 24rpx 64rpx;
    background: $primary-gradient;
    color: #FFFFFF;
    border-radius: $radius-full;
    font-size: $font-size-base;
    border: none;
  }
}

.history-card {
  background: $card-bg;
  border-radius: $radius-lg;
  padding: $spacing-lg;
  margin-bottom: $spacing-lg;
  box-shadow: $shadow-card;
  
  &:active {
    opacity: 0.9;
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: $spacing-lg;
    
    .month-title {
      font-size: $font-size-lg;
      font-weight: 600;
      color: $text-primary;
    }
    
    .status-badge {
      padding: 8rpx 24rpx;
      border-radius: $radius-full;
      font-size: $font-size-xs;
      font-weight: 500;
      
      &.normal {
        background: #ECFDF5;
        color: #10B981;
      }
      
      &.warning {
        background: #FFFBEB;
        color: #F59E0B;
      }
      
      &.danger {
        background: #FEF2F2;
        color: #EF4444;
      }
    }
  }
  
  .card-content {
    display: flex;
    justify-content: space-between;
    margin-bottom: $spacing-lg;
    
    .stat-item {
      text-align: center;
      
      .stat-label {
        display: block;
        font-size: $font-size-sm;
        color: $text-tertiary;
        margin-bottom: $spacing-xs;
      }
      
      .stat-value {
        font-size: $font-size-lg;
        font-weight: 600;
        color: $text-primary;
        
        &.spent {
          color: $danger-color;
        }
        
        &.normal { color: $primary-color; }
        &.warning { color: $warning-color; }
        &.danger { color: $danger-color; }
      }
    }
  }
  
  .progress-bar-container {
    height: 8rpx;
    background: $bg-secondary;
    border-radius: $radius-full;
    overflow: hidden;
    
    .progress-bar {
      height: 100%;
      border-radius: $radius-full;
      
      &.normal { background: $primary-gradient; }
      &.warning { background: linear-gradient(90deg, #F59E0B, #FBBF24); }
      &.danger { background: linear-gradient(90deg, #EF4444, #F87171); }
    }
  }
}
</style>
