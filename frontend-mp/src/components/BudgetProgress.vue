<template>
  <view class="budget-progress">
    <view class="budget-header" @click="handleClick">
      <view class="budget-title">
        <text class="title-text">本月预算</text>
        <text class="setting-icon">⚙️</text>
      </view>
      <view class="budget-amounts">
        <view class="amount-item">
          <text class="amount-label">总预算</text>
          <text class="amount-value">¥{{ totalBudget }}</text>
        </view>
        <view class="amount-item">
          <text class="amount-label">已支出</text>
          <text class="amount-value expense">¥{{ totalExpense }}</text>
        </view>
        <view class="amount-item">
          <text class="amount-label">剩余</text>
          <text class="amount-value remaining" :class="{ warning: isWarning, over: isOver }">
            ¥{{ remainingBudget }}
          </text>
        </view>
      </view>
    </view>

    <view class="progress-bar-container">
      <view class="progress-bar">
        <view
          class="progress-fill"
          :class="{ warning: isWarning, over: isOver }"
          :style="{ width: progressWidth + '%' }"
        ></view>
      </view>
      <view class="progress-text">
        <text :class="{ warning: isWarning, over: isOver }">{{ usageRate }}%</text>
        <text>使用率</text>
      </view>
    </view>

    <view v-if="showWarning && (isWarning || isOver)" class="budget-warning">
      <text class="warning-icon">{{ isOver ? '⚠️' : '💡' }}</text>
      <text class="warning-text">
        {{ isOver ? '预算已超支，请控制消费！' : '预算已使用80%，请注意控制支出！' }}
      </text>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  totalBudget: {
    type: [Number, String],
    default: 0
  },
  totalExpense: {
    type: [Number, String],
    default: 0
  },
  remainingBudget: {
    type: [Number, String],
    default: 0
  },
  usageRate: {
    type: [Number, String],
    default: 0
  },
  showWarning: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['click'])

const isWarning = computed(() => {
  const rate = Number(props.usageRate)
  return rate >= 80 && rate < 100
})

const isOver = computed(() => {
  return Number(props.usageRate) >= 100
})

const progressWidth = computed(() => {
  const rate = Number(props.usageRate)
  return Math.min(rate, 100)
})

const handleClick = () => {
  emit('click')
}
</script>

<style scoped lang="scss">
.budget-progress {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16rpx;
  padding: 32rpx;
  margin: 24rpx;
  color: #fff;

  .budget-header {
    .budget-title {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 24rpx;

      .title-text {
        font-size: 32rpx;
        font-weight: 600;
      }

      .setting-icon {
        font-size: 28rpx;
      }
    }

    .budget-amounts {
      display: flex;
      justify-content: space-between;

      .amount-item {
        display: flex;
        flex-direction: column;
        align-items: center;

        .amount-label {
          font-size: 24rpx;
          opacity: 0.8;
          margin-bottom: 8rpx;
        }

        .amount-value {
          font-size: 28rpx;
          font-weight: 600;

          &.expense {
            color: #ffecd2;
          }

          &.remaining {
            &.warning {
              color: #ffd93d;
            }

            &.over {
              color: #ff6b6b;
            }
          }
        }
      }
    }
  }

  .progress-bar-container {
    margin-top: 24rpx;

    .progress-bar {
      height: 12rpx;
      background: rgba(255, 255, 255, 0.3);
      border-radius: 6rpx;
      overflow: hidden;

      .progress-fill {
        height: 100%;
        background: #fff;
        border-radius: 6rpx;
        transition: width 0.3s ease;

        &.warning {
          background: #ffd93d;
        }

        &.over {
          background: #ff6b6b;
        }
      }
    }

    .progress-text {
      display: flex;
      justify-content: space-between;
      margin-top: 12rpx;
      font-size: 24rpx;
      opacity: 0.9;

      text:first-child {
        font-weight: 600;
        font-size: 26rpx;

        &.warning {
          color: #ffd93d;
        }

        &.over {
          color: #ff6b6b;
        }
      }
    }
  }

  .budget-warning {
    display: flex;
    align-items: center;
    margin-top: 24rpx;
    padding: 16rpx;
    background: rgba(255, 255, 255, 0.15);
    border-radius: 8rpx;

    .warning-icon {
      font-size: 28rpx;
      margin-right: 12rpx;
    }

    .warning-text {
      font-size: 24rpx;
      line-height: 1.5;
    }
  }
}
</style>
