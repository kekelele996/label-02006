<template>
  <view class="budget-progress">
    <view class="progress-header">
      <text class="progress-label">{{ label }}</text>
      <text class="progress-percent">{{ formatPercent(usageRate) }}%</text>
    </view>
    <view class="progress-bar-wrapper">
      <view 
        class="progress-bar" 
        :class="getProgressClass(usageRate)"
        :style="{ width: Math.min(usageRate, 100) + '%' }"
      ></view>
    </view>
    <view class="progress-info">
      <text class="info-item">已用 ¥{{ formatMoney(expense) }}</text>
      <text class="info-item">预算 ¥{{ formatMoney(budget) }}</text>
      <text class="info-item" :class="remaining < 0 ? 'danger' : ''">
        {{ remaining >= 0 ? '剩余' : '超支' }} ¥{{ formatMoney(Math.abs(remaining)) }}
      </text>
    </view>
    <view v-if="warningLevel > 0" class="warning-banner" :class="getWarningClass(warningLevel)">
      <text class="warning-icon">{{ getWarningIcon(warningLevel) }}</text>
      <text class="warning-text">{{ getWarningText(warningLevel) }}</text>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label: {
    type: String,
    default: '本月预算'
  },
  budget: {
    type: [Number, String],
    default: 0
  },
  expense: {
    type: [Number, String],
    default: 0
  },
  usageRate: {
    type: [Number, String],
    default: 0
  },
  warningLevel: {
    type: Number,
    default: 0
  }
})

const remaining = computed(() => Number(props.budget) - Number(props.expense))

const formatMoney = (value) => (value || 0).toFixed(2)

const formatPercent = (value) => Math.min(Number(value) || 0, 100).toFixed(1)

const getProgressClass = (rate) => {
  const r = Number(rate) || 0
  if (r >= 100) return 'danger'
  if (r >= 90) return 'warning'
  if (r >= 70) return 'caution'
  return ''
}

const getWarningClass = (level) => {
  switch (level) {
    case 3: return 'danger'
    case 2: return 'warning'
    case 1: return 'caution'
    default: return ''
  }
}

const getWarningIcon = (level) => {
  switch (level) {
    case 3: return '🚨'
    case 2: return '⚠️'
    case 1: return '💡'
    default: return ''
  }
}

const getWarningText = (level) => {
  switch (level) {
    case 3: return '已超支！请注意控制消费'
    case 2: return '即将超支，请合理安排支出'
    case 1: return '预算使用进度已达70%'
    default: return ''
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.budget-progress {
  background: $card-bg;
  border-radius: $radius-lg;
  padding: $spacing-lg;
  box-shadow: $shadow-card;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $spacing-md;
}

.progress-label {
  font-size: $font-size-base;
  font-weight: 500;
  color: $text-primary;
}

.progress-percent {
  font-size: $font-size-lg;
  font-weight: 600;
  color: $primary-color;
}

.progress-bar-wrapper {
  height: 12rpx;
  background: $bg-secondary;
  border-radius: $radius-full;
  overflow: hidden;
  margin-bottom: $spacing-md;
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

.progress-info {
  display: flex;
  justify-content: space-between;
  gap: $spacing-sm;
}

.info-item {
  font-size: $font-size-sm;
  color: $text-tertiary;
  flex: 1;
  text-align: center;
  
  &.danger {
    color: $danger-color;
    font-weight: 500;
  }
  
  &:first-child {
    text-align: left;
  }
  
  &:last-child {
    text-align: right;
  }
}

.warning-banner {
  display: flex;
  align-items: center;
  gap: $spacing-sm;
  margin-top: $spacing-md;
  padding: $spacing-sm $spacing-md;
  border-radius: $radius-md;
  
  &.caution {
    background: #FFF7ED;
  }
  
  &.warning {
    background: #FEF3C7;
  }
  
  &.danger {
    background: #FEE2E2;
  }
}

.warning-icon {
  font-size: $font-size-lg;
}

.warning-text {
  font-size: $font-size-sm;
  color: $text-secondary;
  flex: 1;
}
</style>
