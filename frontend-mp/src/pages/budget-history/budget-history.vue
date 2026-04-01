<template>
  <view class="budget-history-page">
    <view class="page-header">
      <text class="page-title">预算历史</text>
    </view>

    <view v-if="monthList.length > 0" class="history-list">
      <view
        v-for="month in monthList"
        :key="month"
        class="month-item"
        @click="selectMonth(month)"
      >
        <view class="month-header">
          <text class="month-title">{{ formatMonthDisplay(month) }}</text>
          <text class="arrow">▶</text>
        </view>

        <view v-if="statisticsMap[month]" class="month-summary">
          <view class="summary-item">
            <text class="summary-label">总预算</text>
            <text class="summary-value">¥{{ statisticsMap[month].totalBudget }}</text>
          </view>
          <view class="summary-item">
            <text class="summary-label">已支出</text>
            <text class="summary-value expense">¥{{ statisticsMap[month].totalExpense }}</text>
          </view>
          <view class="summary-item">
            <text class="summary-label">使用率</text>
            <text
              class="summary-value"
              :class="{
                warning: statisticsMap[month].warningLevel === 'WARNING',
                over: statisticsMap[month].warningLevel === 'OVER'
              }"
            >
              {{ statisticsMap[month].usageRate }}%
            </text>
          </view>
        </view>

        <view class="mini-progress">
          <view
            class="mini-progress-fill"
            :class="{
              warning: statisticsMap[month]?.warningLevel === 'WARNING',
              over: statisticsMap[month]?.warningLevel === 'OVER'
            }"
            :style="{ width: Math.min(statisticsMap[month]?.usageRate || 0, 100) + '%' }"
          ></view>
        </view>
      </view>
    </view>

    <view v-else class="empty-state">
      <image src="@/static/empty.png" class="empty-image" mode="aspectFit"></image>
      <text class="empty-text">暂无预算历史</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useBudgetStore } from '@/store/budget'

const budgetStore = useBudgetStore()

const monthList = ref([])
const statisticsMap = ref({})

onMounted(async () => {
  await loadMonthList()
})

async function loadMonthList() {
  const months = await budgetStore.fetchMonthList()
  monthList.value = months || []

  for (const month of monthList.value) {
    await loadStatistics(month)
  }
}

async function loadStatistics(month) {
  try {
    const data = await budgetStore.fetchBudgetStatistics(month)
    statisticsMap.value[month] = data
  } catch (error) {
    console.error(`加载 ${month} 预算统计失败`, error)
  }
}

function formatMonthDisplay(month) {
  const [year, mon] = month.split('-')
  return `${year}年${Number(mon)}月`
}

function selectMonth(month) {
  uni.navigateTo({
    url: `/pages/budget-setting/budget-setting?month=${month}`
  })
}
</script>

<style scoped lang="scss">
.budget-history-page {
  min-height: 100vh;
  background: #f5f5f5;

  .page-header {
    padding: 40rpx 24rpx 24rpx;
    background: #fff;

    .page-title {
      font-size: 36rpx;
      font-weight: 600;
      color: #333;
    }
  }

  .history-list {
    padding: 24rpx;

    .month-item {
      background: #fff;
      border-radius: 16rpx;
      padding: 32rpx;
      margin-bottom: 24rpx;

      .month-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 24rpx;

        .month-title {
          font-size: 30rpx;
          font-weight: 600;
          color: #333;
        }

        .arrow {
          font-size: 24rpx;
          color: #ccc;
        }
      }

      .month-summary {
        display: flex;
        justify-content: space-between;
        margin-bottom: 24rpx;

        .summary-item {
          display: flex;
          flex-direction: column;
          align-items: center;

          .summary-label {
            font-size: 24rpx;
            color: #999;
            margin-bottom: 8rpx;
          }

          .summary-value {
            font-size: 28rpx;
            font-weight: 600;
            color: #333;

            &.expense {
              color: #f44336;
            }

            &.warning {
              color: #ff9800;
            }

            &.over {
              color: #f44336;
            }
          }
        }
      }

      .mini-progress {
        height: 8rpx;
        background: #f0f0f0;
        border-radius: 4rpx;
        overflow: hidden;

        .mini-progress-fill {
          height: 100%;
          background: #667eea;
          border-radius: 4rpx;
          transition: width 0.3s ease;

          &.warning {
            background: #ff9800;
          }

          &.over {
            background: #f44336;
          }
        }
      }
    }
  }

  .empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding-top: 160rpx;

    .empty-image {
      width: 240rpx;
      height: 240rpx;
      margin-bottom: 32rpx;
    }

    .empty-text {
      font-size: 28rpx;
      color: #999;
    }
  }
}
</style>
