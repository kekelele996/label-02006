<template>
  <view class="page">
    <!-- 类型切换 -->
    <view class="header-section">
      <view class="type-tabs">
        <view 
          class="tab-item" 
          :class="{ active: statType === 0 }"
          @tap="statType = 0"
        >
          <text class="tab-text">支出</text>
        </view>
        <view 
          class="tab-item" 
          :class="{ active: statType === 1 }"
          @tap="statType = 1"
        >
          <text class="tab-text">收入</text>
        </view>
        <view class="tab-indicator" :class="{ right: statType === 1 }"></view>
      </view>
    </view>

    <!-- 时间选择 -->
    <view class="period-section">
      <view class="period-tabs">
        <view 
          v-for="p in periods" 
          :key="p.value"
          class="period-item"
          :class="{ active: period === p.value }"
          @tap="period = p.value"
        >
          <text>{{ p.label }}</text>
        </view>
      </view>
      
      <!-- 日期选择器 -->
      <view class="date-selector">
        <picker 
          v-if="period === 'month'"
          mode="date" 
          fields="month"
          :value="selectedMonth"
          start="2020-01"
          :end="currentMonth"
          @change="onMonthChange"
        >
          <view class="date-picker">
            <text class="date-text">{{ displayMonth }}</text>
            <text class="date-arrow">▼</text>
          </view>
        </picker>
        
        <picker 
          v-else-if="period === 'year'"
          mode="selector"
          :range="yearList"
          :value="yearIndex"
          @change="onYearChange"
        >
          <view class="date-picker">
            <text class="date-text">{{ selectedYear }}年</text>
            <text class="date-arrow">▼</text>
          </view>
        </picker>
        
        <view v-else class="date-picker">
          <text class="date-text">{{ displayWeek }}</text>
        </view>
      </view>
    </view>

    <!-- 预算统计 (仅月度支出时显示) -->
    <BudgetProgress
      v-if="period === 'month' && statType === 0 && budgetStatistics"
      :totalBudget="budgetStatistics.totalBudget"
      :totalExpense="budgetStatistics.totalExpense"
      :remainingBudget="budgetStatistics.remainingBudget"
      :usageRate="budgetStatistics.usageRate"
      @click="goBudgetSetting"
    />

    <!-- 总额统计 -->
    <view class="total-section">
      <view class="total-card">
        <view class="total-icon" :class="statType === 0 ? 'expense' : 'income'">
          <text class="icon-emoji">{{ statType === 0 ? '💸' : '💰' }}</text>
        </view>
        <view class="total-info">
          <text class="total-label">{{ periodLabel }}{{ statType === 0 ? '支出' : '收入' }}</text>
          <view class="total-value-row">
            <text class="currency">¥</text>
            <text class="total-value">{{ formatMoney(totalAmount) }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 分类占比 -->
    <view class="category-section">
      <view class="section-header">
        <text class="section-title">分类明细</text>
        <text class="section-count">共 {{ categoryStats.length }} 个分类</text>
      </view>
      
      <view v-if="categoryStats.length === 0" class="empty-state">
        <view class="empty-icon">
          <text class="empty-emoji">📊</text>
        </view>
        <text class="empty-text">暂无{{ statType === 0 ? '支出' : '收入' }}记录</text>
      </view>
      
      <view v-else class="category-list">
        <view v-for="(stat, index) in categoryStats" :key="stat.categoryId" class="category-item">
          <view class="category-rank">{{ index + 1 }}</view>
          <view class="category-icon" :class="'icon-bg-' + getIconBg(stat.categoryIcon)">
            <text class="icon-emoji">{{ getCategoryEmoji(stat.categoryIcon) }}</text>
          </view>
          <view class="category-info">
            <view class="category-header">
              <text class="category-name">{{ stat.categoryName }}</text>
              <text class="category-amount">¥{{ formatMoney(stat.amount) }}</text>
            </view>
            <view class="progress-wrapper">
              <view class="progress-bar">
                <view 
                  class="progress-fill" 
                  :class="statType === 0 ? 'expense' : 'income'"
                  :style="{ width: stat.percentage + '%' }"
                ></view>
              </view>
              <text class="progress-text">{{ stat.percentage }}%</text>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { storeToRefs } from 'pinia'
import { getCategoryStat } from '@/api/statistics'
import { formatDate } from '@/utils/date'
import { useBudgetStore } from '@/store/budget'
import BudgetProgress from '@/components/BudgetProgress.vue'

const statType = ref(0)
const period = ref('month')
const categoryStats = ref([])

const budgetStore = useBudgetStore()
const { statistics } = storeToRefs(budgetStore)

const budgetStatistics = computed(() => statistics.value)

// 当前日期
const now = new Date()
const currentYear = now.getFullYear()
const currentMonth = `${currentYear}-${String(now.getMonth() + 1).padStart(2, '0')}`

// 选中的年月
const selectedYear = ref(currentYear)
const selectedMonth = ref(currentMonth)

// 年份列表（从2020年到当前年份）
const yearList = computed(() => {
  const years = []
  for (let y = currentYear; y >= 2020; y--) {
    years.push(`${y}年`)
  }
  return years
})

const yearIndex = computed(() => {
  return currentYear - selectedYear.value
})

const periods = [
  { label: '周', value: 'week' },
  { label: '月', value: 'month' },
  { label: '年', value: 'year' }
]

const periodLabel = computed(() => {
  if (period.value === 'week') return '本周'
  if (period.value === 'month') return displayMonth.value
  return `${selectedYear.value}年`
})

const displayMonth = computed(() => {
  const [year, month] = selectedMonth.value.split('-')
  return `${year}年${parseInt(month)}月`
})

const displayWeek = computed(() => {
  const { startDate, endDate } = getWeekRange()
  const start = new Date(startDate)
  const end = new Date(endDate)
  return `${start.getMonth() + 1}/${start.getDate()} - ${end.getMonth() + 1}/${end.getDate()}`
})

const totalAmount = computed(() => {
  return categoryStats.value.reduce((sum, s) => sum + Number(s.amount), 0)
})

const formatMoney = (value) => (value || 0).toFixed(2)

const getCategoryEmoji = (icon) => {
  const emojiMap = {
    'icon-food': '🍜', 'icon-traffic': '🚗', 'icon-shopping': '🛍️',
    'icon-entertainment': '🎮', 'icon-house': '🏠', 'icon-medical': '💊',
    'icon-education': '📚', 'icon-phone': '📱', 'icon-salary': '💰',
    'icon-bonus': '🎁', 'icon-finance': '📈', 'icon-parttime': '💼',
    'icon-redpacket': '🧧', 'icon-other': '📝', 'icon-default': '📌'
  }
  return emojiMap[icon] || '📌'
}

const getIconBg = (icon) => {
  const bgMap = {
    'icon-food': 'orange', 'icon-traffic': 'blue', 'icon-shopping': 'pink',
    'icon-entertainment': 'purple', 'icon-house': 'green', 'icon-medical': 'red',
    'icon-salary': 'yellow', 'icon-bonus': 'pink', 'icon-finance': 'green'
  }
  return bgMap[icon] || 'gray'
}

const getWeekRange = () => {
  const d = new Date()
  const day = d.getDay() || 7
  const startDate = new Date(d)
  startDate.setDate(d.getDate() - day + 1)
  const endDate = new Date(d)
  endDate.setDate(d.getDate() + (7 - day))
  return {
    startDate: formatDate(startDate),
    endDate: formatDate(endDate)
  }
}

const getMonthRange = (yearMonth) => {
  const [year, month] = yearMonth.split('-').map(Number)
  const startDate = new Date(year, month - 1, 1)
  const endDate = new Date(year, month, 0)
  return {
    startDate: formatDate(startDate),
    endDate: formatDate(endDate)
  }
}

const getYearRange = (year) => {
  return {
    startDate: `${year}-01-01`,
    endDate: `${year}-12-31`
  }
}

const getDateRange = () => {
  switch (period.value) {
    case 'week': return getWeekRange()
    case 'year': return getYearRange(selectedYear.value)
    default: return getMonthRange(selectedMonth.value)
  }
}

const onMonthChange = (e) => {
  selectedMonth.value = e.detail.value
  loadData()
}

const onYearChange = (e) => {
  selectedYear.value = currentYear - e.detail.value
  loadData()
}

const loadData = async () => {
  try {
    const { startDate, endDate } = getDateRange()
    const data = await getCategoryStat(statType.value, startDate, endDate)
    categoryStats.value = data || []
    
    // 加载预算统计（仅月度支出）
    if (period.value === 'month' && statType.value === 0) {
      await budgetStore.fetchBudgetStatistics(selectedMonth.value)
    }
  } catch (error) {
    console.error('获取统计数据失败', error)
  }
}

const goBudgetSetting = () => {
  uni.navigateTo({ url: '/pages/budget-setting/budget-setting' })
}

watch([statType, period], () => loadData())

// 页面显示时刷新数据（从其他页面切换回来时）
onMounted(() => loadData())
onShow(() => loadData())
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.page {
  min-height: 100vh;
  background-color: $bg-color;
}

.header-section {
  background: $card-bg;
  padding: $spacing-lg;
}

.type-tabs {
  display: flex;
  position: relative;
  background: $bg-secondary;
  border-radius: $radius-full;
  padding: 6rpx;
  
  .tab-item {
    flex: 1;
    height: 72rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    position: relative;
    z-index: 1;
    
    .tab-text {
      font-size: $font-size-base;
      color: $text-secondary;
      font-weight: 500;
      transition: color 0.3s;
    }
    
    &.active .tab-text {
      color: $primary-color;
    }
  }
  
  .tab-indicator {
    position: absolute;
    top: 6rpx;
    left: 6rpx;
    width: calc(50% - 6rpx);
    height: 72rpx;
    background: $card-bg;
    border-radius: $radius-full;
    box-shadow: $shadow-sm;
    transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    
    &.right {
      transform: translateX(100%);
    }
  }
}

.period-section {
  background: $card-bg;
  padding: 0 $spacing-lg $spacing-lg;
}

.period-tabs {
  display: flex;
  justify-content: center;
  gap: $spacing-md;
  margin-bottom: $spacing-md;
  
  .period-item {
    padding: $spacing-sm $spacing-xl;
    border-radius: $radius-full;
    font-size: $font-size-sm;
    color: $text-secondary;
    background: $bg-secondary;
    transition: all 0.2s;
    
    &.active {
      background: $primary-light;
      color: $primary-color;
      font-weight: 500;
    }
  }
}

.date-selector {
  display: flex;
  justify-content: center;
  
  .date-picker {
    display: flex;
    align-items: center;
    padding: $spacing-sm $spacing-lg;
    background: $bg-secondary;
    border-radius: $radius-full;
    
    .date-text {
      font-size: $font-size-base;
      color: $text-primary;
      font-weight: 500;
    }
    
    .date-arrow {
      margin-left: $spacing-sm;
      font-size: $font-size-xs;
      color: $text-tertiary;
    }
  }
}

.total-section {
  padding: $spacing-lg;
}

.total-card {
  display: flex;
  align-items: center;
  background: $card-bg;
  padding: $spacing-xl;
  border-radius: $radius-xl;
  box-shadow: $shadow-card;
  
  .total-icon {
    width: 100rpx;
    height: 100rpx;
    border-radius: $radius-lg;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: $spacing-lg;
    
    &.expense { background: $danger-light; }
    &.income { background: $success-light; }
    
    .icon-emoji {
      font-size: 48rpx;
    }
  }
  
  .total-info {
    flex: 1;
    
    .total-label {
      display: block;
      font-size: $font-size-sm;
      color: $text-tertiary;
      margin-bottom: $spacing-xs;
    }
    
    .total-value-row {
      display: flex;
      align-items: baseline;
      
      .currency {
        font-size: $font-size-xl;
        color: $text-primary;
        font-weight: 600;
        margin-right: 4rpx;
      }
      
      .total-value {
        font-size: $font-size-xxl;
        color: $text-primary;
        font-weight: 700;
      }
    }
  }
}

.category-section {
  padding: 0 $spacing-lg $spacing-lg;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $spacing-md;
  
  .section-title {
    font-size: $font-size-base;
    color: $text-primary;
    font-weight: 600;
  }
  
  .section-count {
    font-size: $font-size-sm;
    color: $text-tertiary;
  }
}

.empty-state {
  background: $card-bg;
  border-radius: $radius-xl;
  padding: 80rpx 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  
  .empty-icon {
    width: 120rpx;
    height: 120rpx;
    background: $bg-secondary;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: $spacing-md;
    
    .empty-emoji {
      font-size: 56rpx;
    }
  }
  
  .empty-text {
    font-size: $font-size-base;
    color: $text-tertiary;
  }
}

.category-list {
  background: $card-bg;
  border-radius: $radius-xl;
  overflow: hidden;
  box-shadow: $shadow-card;
}

.category-item {
  display: flex;
  align-items: center;
  padding: $spacing-lg;
  
  &:not(:last-child) {
    border-bottom: 1rpx solid $divider-color;
  }
  
  .category-rank {
    width: 48rpx;
    height: 48rpx;
    background: $bg-secondary;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: $font-size-sm;
    color: $text-tertiary;
    font-weight: 600;
    margin-right: $spacing-md;
  }
  
  .category-icon {
    width: 80rpx;
    height: 80rpx;
    border-radius: $radius-md;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: $spacing-md;
    
    &.icon-bg-orange { background: #FFF7ED; }
    &.icon-bg-blue { background: #EFF6FF; }
    &.icon-bg-pink { background: #FDF2F8; }
    &.icon-bg-purple { background: #F5F3FF; }
    &.icon-bg-green { background: #ECFDF5; }
    &.icon-bg-red { background: #FEF2F2; }
    &.icon-bg-yellow { background: #FFFBEB; }
    &.icon-bg-gray { background: $bg-secondary; }
    
    .icon-emoji {
      font-size: 40rpx;
    }
  }
  
  .category-info {
    flex: 1;
    
    .category-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: $spacing-sm;
      
      .category-name {
        font-size: $font-size-base;
        color: $text-primary;
        font-weight: 500;
      }
      
      .category-amount {
        font-size: $font-size-base;
        color: $text-primary;
        font-weight: 600;
      }
    }
    
    .progress-wrapper {
      display: flex;
      align-items: center;
      
      .progress-bar {
        flex: 1;
        height: 12rpx;
        background: $bg-secondary;
        border-radius: $radius-full;
        overflow: hidden;
        margin-right: $spacing-md;
        
        .progress-fill {
          height: 100%;
          border-radius: $radius-full;
          transition: width 0.3s;
          
          &.expense { background: $danger-color; }
          &.income { background: $success-color; }
        }
      }
      
      .progress-text {
        font-size: $font-size-sm;
        color: $text-tertiary;
        width: 80rpx;
        text-align: right;
      }
    }
  }
}
</style>
