<template>
  <view class="budget-progress">
    <view class="progress-header">
      <text class="progress-label">{{ label }}</text>
      <text class="progress-percent" :class="getStatusClass()">{{ usageRate }}%</text>
    </view>
    <view class="progress-bar-container">
      <view 
        class="progress-bar" 
        :class="getStatusClass()"
        :style="{ width: getProgressWidth() }"
      ></view>
    </view>
    <view class="progress-footer">
      <text class="progress-spent">已支出: ¥{{ formatMoney(spentAmount) }}</text>
      <text class="progress-remaining">剩余: ¥{{ formatMoney(remainingAmount) }}</text>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label: {
    type: String,
    default: '预算进度'
  },
  totalAmount: {
    type: [Number, String],
    default: 0
  },
  spentAmount: {
    type: [Number, String],
    default: 0
  },
  remainingAmount: {
    type: [Number, String],
    default: 0
  },
  usageRate: {
    type: [Number, String],
    default: 0
  },
  warnStatus: {
    type: Number,
    default: 0
  }
})

const formatMoney = (value) => (Number(value) || 0).toFixed(2)

const getStatusClass = () => {
  const status = Number(props.warnStatus)
  if (status === 2) return 'danger'
  if (status === 1) return 'warning'
  return 'normal'
}

const getProgressWidth = () => {
  const rate = Number(props.usageRate)
  if (rate > 100) return '100%'
  return `${rate}%`
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.budget-progress {
  padding: $spacing-md 0;
  
  .progress-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: $spacing-sm;
    
    .progress-label {
      font-size: $font-size-sm;
      color: $text-secondary;
    }
    
    .progress-percent {
      font-size: $font-size-base;
      font-weight: 600;
      
      &.normal { color: $primary-color; }
      &.warning { color: $warning-color; }
      &.danger { color: $danger-color; }
    }
  }
  
  .progress-bar-container {
    height: 12rpx;
    background: $bg-secondary;
    border-radius: $radius-full;
    overflow: hidden;
    margin-bottom: $spacing-sm;
    
    .progress-bar {
      height: 100%;
      border-radius: $radius-full;
      transition: width 0.3s ease;
      
      &.normal { background: $primary-gradient; }
      &.warning { background: linear-gradient(90deg, #F59E0B, #FBBF24); }
      &.danger { background: linear-gradient(90deg, #EF4444, #F87171); }
    }
  }
  
  .progress-footer {
    display: flex;
    justify-content: space-between;
    
    .progress-spent,
    .progress-remaining {
      font-size: $font-size-xs;
      color: $text-tertiary;
    }
  }
}
</style>
