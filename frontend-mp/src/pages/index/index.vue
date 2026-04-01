<template>
  <view class="page">
    <!-- 顶部统计卡片 -->
    <view class="header-section">
      <view class="header-bg"></view>
      <view class="header-content">
        <picker 
          mode="date" 
          fields="month"
          :value="pickerValue"
          start="2020-01"
          :end="endMonth"
          @change="onMonthChange"
        >
          <view class="month-selector">
            <text class="month-text">{{ currentMonthText }}</text>
            <view class="month-arrow">
              <text class="arrow-icon">▼</text>
            </view>
          </view>
        </picker>
        
        <view class="stats-card">
          <view class="stat-main">
            <view class="stat-item expense-item">
              <text class="stat-label">本月支出</text>
              <view class="stat-value-row">
                <text class="currency">¥</text>
                <text class="stat-value">{{ formatInteger(monthStats.expense) }}</text>
                <text class="stat-decimal">.{{ formatDecimal(monthStats.expense) }}</text>
              </view>
            </view>
          </view>
          <view class="stat-sub">
            <view class="stat-sub-item">
              <text class="stat-sub-label">收入</text>
              <text class="stat-sub-value income">+{{ formatMoney(monthStats.income) }}</text>
            </view>
            <view class="stat-divider"></view>
            <view class="stat-sub-item">
              <text class="stat-sub-label">结余</text>
              <text class="stat-sub-value" :class="monthStats.income - monthStats.expense >= 0 ? 'income' : 'expense'">
                {{ monthStats.income - monthStats.expense >= 0 ? '+' : '' }}{{ formatMoney(monthStats.income - monthStats.expense) }}
              </text>
            </view>
          </view>
        </view>

        <!-- 预算卡片 -->
        <view class="budget-card" v-if="budgetOverview.totalBudget > 0" @tap="goBudgetSetting">
          <view class="budget-header">
            <view class="budget-title-row">
              <text class="budget-title">本月预算</text>
              <view class="budget-enter">
                <text class="enter-text">查看详情</text>
                <text class="enter-arrow">›</text>
              </view>
            </view>
            
            <!-- 预算提醒 -->
            <view v-if="budgetOverview.overallWarnStatus > 0" class="budget-warning" :class="budgetOverview.overallWarnStatus === 2 ? 'danger' : 'warning'">
              <text class="warning-icon">{{ budgetOverview.overallWarnStatus === 2 ? '⚠️' : '⚡' }}</text>
              <text class="warning-text">
                {{ budgetOverview.overallWarnStatus === 2 ? '已超预算！请控制支出' : '预算即将用完，请留意' }}
              </text>
            </view>
          </view>
          
          <BudgetProgress
            :label="'总预算'"
            :total-amount="budgetOverview.totalBudget"
            :spent-amount="budgetOverview.totalSpent"
            :remaining-amount="budgetOverview.totalRemaining"
            :usage-rate="budgetOverview.overallUsageRate"
            :warn-status="budgetOverview.overallWarnStatus"
          />
          
          <!-- 分类预算预警 -->
          <view v-if="budgetOverview.categoryBudgets && budgetOverview.categoryBudgets.length > 0" class="category-warnings">
            <view 
              v-for="b in budgetOverview.categoryBudgets.filter(item => item.warnStatus > 0)" 
              :key="b.id"
              class="category-warning-item"
              :class="b.warnStatus === 2 ? 'danger' : 'warning'"
            >
              <text class="category-name">{{ b.categoryName }}</text>
              <text class="category-rate">{{ b.usageRate }}%</text>
            </view>
          </view>
        </view>

        <!-- 未设置预算提示 -->
        <view v-else class="no-budget-card" @tap="goBudgetSetting">
          <text class="no-budget-icon">💰</text>
          <text class="no-budget-text">还没设置预算？点击设置每月预算</text>
          <text class="no-budget-arrow">›</text>
        </view>
      </view>
    </view>

    <!-- 账单列表 -->
    <view class="bill-section">
      <view v-if="Object.keys(billList).length === 0 && !loading" class="empty-state">
        <view class="empty-icon-wrapper">
          <text class="empty-emoji">📝</text>
        </view>
        <text class="empty-title">暂无账单</text>
        <text class="empty-desc">点击下方按钮开始记账吧</text>
      </view>
      
      <view v-for="(bills, date) in billList" :key="date" class="date-group">
        <view class="date-header">
          <view class="date-info">
            <text class="date-day">{{ formatDay(date) }}</text>
            <text class="date-full">{{ formatDateFull(date) }}</text>
          </view>
          <view class="date-summary">
            <text class="summary-item expense">-{{ getDayExpense(bills) }}</text>
            <text class="summary-item income">+{{ getDayIncome(bills) }}</text>
          </view>
        </view>
        
        <view class="bill-card">
          <view 
            v-for="bill in bills" 
            :key="bill.id" 
            class="bill-item"
            @tap="editBill(bill)"
            @longpress="confirmDelete(bill)"
          >
            <view class="bill-icon" :class="'icon-bg-' + getIconBg(bill.categoryIcon)">
              <text class="icon-emoji">{{ getCategoryEmoji(bill.categoryIcon) }}</text>
            </view>
            <view class="bill-info">
              <text class="bill-category">{{ bill.categoryName }}</text>
              <text v-if="bill.remark" class="bill-remark">{{ bill.remark }}</text>
            </view>
            <text class="bill-amount" :class="bill.type === 1 ? 'income' : 'expense'">
              {{ bill.type === 1 ? '+' : '-' }}{{ formatMoney(bill.amount) }}
            </text>
          </view>
        </view>
      </view>
      
      <!-- 分页信息 -->
      <view class="page-info" v-if="pageInfo.total > 0">
        <text class="page-text">共 {{ pageInfo.total }} 条记录</text>
      </view>
      
      <!-- 加载状态 -->
      <view class="load-more" v-if="loading">
        <text class="loading-text">加载中...</text>
      </view>
      <view class="load-more" v-else-if="!pageInfo.hasMore && pageInfo.total > 0">
        <text class="no-more-text">— 没有更多了 —</text>
      </view>
    </view>

    <!-- 记账按钮 -->
    <view class="fab-btn" @tap="goAddBill">
      <view class="fab-inner">
        <text class="fab-icon">+</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow, onReachBottom, onPullDownRefresh } from '@dcloudio/uni-app'
import { useBillStore } from '@/store/bill'
import { useUserStore } from '@/store/user'
import { useBudgetStore } from '@/store/budget'
import { storeToRefs } from 'pinia'
import { formatDate, getMonthRange } from '@/utils/date'
import BudgetProgress from '@/components/BudgetProgress.vue'

const billStore = useBillStore()
const userStore = useUserStore()
const budgetStore = useBudgetStore()
const { billList, pageInfo } = storeToRefs(billStore)
const { overview: budgetOverview } = storeToRefs(budgetStore)

const selectedYear = ref(new Date().getFullYear())
const selectedMonth = ref(new Date().getMonth() + 1)
const loading = ref(false)
const pickerValue = computed(() => {
  return `${selectedYear.value}-${String(selectedMonth.value).padStart(2, '0')}`
})
const endMonth = computed(() => {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
})

const monthStats = computed(() => {
  let income = 0
  let expense = 0
  Object.values(billList.value).forEach(bills => {
    bills.forEach(bill => {
      if (bill.type === 1) {
        income += Number(bill.amount)
      } else {
        expense += Number(bill.amount)
      }
    })
  })
  return { income, expense }
})

const currentMonthText = computed(() => {
  return `${selectedYear.value}年${selectedMonth.value}月`
})

const formatMoney = (value) => (value || 0).toFixed(2)
const formatInteger = (value) => Math.floor(value || 0).toString()
const formatDecimal = (value) => ((value || 0).toFixed(2)).split('.')[1]

const formatDay = (dateStr) => {
  const d = new Date(dateStr)
  const today = new Date()
  const yesterday = new Date(today)
  yesterday.setDate(yesterday.getDate() - 1)
  
  if (d.toDateString() === today.toDateString()) return '今天'
  if (d.toDateString() === yesterday.toDateString()) return '昨天'
  return `${d.getDate()}日`
}

const formatDateFull = (dateStr) => {
  const d = new Date(dateStr)
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return `${d.getMonth() + 1}月${d.getDate()}日 ${weekdays[d.getDay()]}`
}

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

const getDayIncome = (bills) => formatMoney(bills.filter(b => b.type === 1).reduce((sum, b) => sum + Number(b.amount), 0))
const getDayExpense = (bills) => formatMoney(bills.filter(b => b.type === 0).reduce((sum, b) => sum + Number(b.amount), 0))

const onMonthChange = (e) => {
  const [year, month] = e.detail.value.split('-')
  selectedYear.value = parseInt(year)
  selectedMonth.value = parseInt(month)
  loadMonthData()
}

const loadMonthData = async () => {
  loading.value = true
  try {
    const date = new Date(selectedYear.value, selectedMonth.value - 1, 1)
    const { startDate, endDate } = getMonthRange(date)
    billStore.setCurrentMonth(date)
    // 使用分页接口获取数据
    await billStore.fetchBillPage({ startDate, endDate })
    // 同时获取按日期分组的数据用于展示
    await billStore.fetchBillList(startDate, endDate)
    // 加载预算数据
    await budgetStore.fetchOverview(selectedYear.value, selectedMonth.value)
  } finally {
    loading.value = false
  }
}

// 上拉加载更多
onReachBottom(async () => {
  if (loading.value || !pageInfo.value.hasMore) return
  loading.value = true
  try {
    const date = new Date(selectedYear.value, selectedMonth.value - 1, 1)
    const { startDate, endDate } = getMonthRange(date)
    await billStore.loadMoreBills({ startDate, endDate })
  } finally {
    loading.value = false
  }
})

// 下拉刷新
onPullDownRefresh(async () => {
  await loadMonthData()
  uni.stopPullDownRefresh()
})

const goAddBill = () => uni.navigateTo({ url: '/pages/add-bill/add-bill' })

const goBudgetSetting = () => uni.navigateTo({ url: '/pages/budget-setting/budget-setting' })

const editBill = (bill) => {
  uni.navigateTo({ url: `/pages/add-bill/add-bill?id=${bill.id}&data=${encodeURIComponent(JSON.stringify(bill))}` })
}

const confirmDelete = (bill) => {
  uni.showModal({
    title: '删除账单',
    content: '确定要删除这条记录吗？',
    confirmColor: '#F43F5E',
    success: async (res) => {
      if (res.confirm) await billStore.deleteBill(bill.id)
    }
  })
}

onMounted(async () => {
  if (!userStore.isLoggedIn) await userStore.login()
  await loadMonthData()
})

// 页面显示时刷新数据
onShow(() => {
  loadMonthData()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.page {
  min-height: 100vh;
  background-color: $bg-color;
  padding-bottom: 180rpx;
}

.header-section {
  position: relative;
  padding-bottom: $spacing-lg;
}

.header-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 360rpx;
  background: $primary-gradient;
  border-radius: 0 0 48rpx 48rpx;
}

.header-content {
  position: relative;
  padding: $spacing-xl $spacing-lg;
  padding-top: 48rpx;
}

.month-selector {
  display: inline-flex;
  align-items: center;
  padding: $spacing-sm $spacing-md;
  background: rgba(255, 255, 255, 0.2);
  border-radius: $radius-full;
  margin-bottom: $spacing-lg;
  
  .month-text {
    color: #FFFFFF;
    font-size: $font-size-base;
    font-weight: 500;
  }
  
  .month-arrow {
    margin-left: $spacing-xs;
    .arrow-icon {
      color: rgba(255, 255, 255, 0.8);
      font-size: $font-size-xs;
    }
  }
}

.stats-card {
  background: $card-bg;
  border-radius: $radius-xl;
  padding: $spacing-xl;
  box-shadow: $shadow-lg;
}

.stat-main {
  margin-bottom: $spacing-lg;
  padding-bottom: $spacing-lg;
  border-bottom: 1rpx solid $divider-color;
  
  .expense-item {
    .stat-label {
      font-size: $font-size-sm;
      color: $text-tertiary;
      margin-bottom: $spacing-sm;
    }
    
    .stat-value-row {
      display: flex;
      align-items: baseline;
      
      .currency {
        font-size: $font-size-xl;
        color: $text-primary;
        font-weight: 600;
        margin-right: 4rpx;
      }
      
      .stat-value {
        font-size: $font-size-huge;
        color: $text-primary;
        font-weight: 700;
        letter-spacing: -2rpx;
      }
      
      .stat-decimal {
        font-size: $font-size-xl;
        color: $text-secondary;
        font-weight: 500;
      }
    }
  }
}

.stat-sub {
  display: flex;
  align-items: center;
  
  .stat-sub-item {
    flex: 1;
    
    .stat-sub-label {
      display: block;
      font-size: $font-size-sm;
      color: $text-tertiary;
      margin-bottom: $spacing-xs;
    }
    
    .stat-sub-value {
      font-size: $font-size-lg;
      font-weight: 600;
      
      &.income { color: $success-color; }
      &.expense { color: $danger-color; }
    }
  }
  
  .stat-divider {
    width: 1rpx;
    height: 60rpx;
    background: $divider-color;
    margin: 0 $spacing-lg;
  }
}

.bill-section {
  padding: 0 $spacing-lg;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 100rpx 0;
  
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

.date-group {
  margin-bottom: $spacing-lg;
}

.date-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: $spacing-sm 0;
  
  .date-info {
    display: flex;
    align-items: baseline;
    
    .date-day {
      font-size: $font-size-lg;
      font-weight: 600;
      color: $text-primary;
      margin-right: $spacing-sm;
    }
    
    .date-full {
      font-size: $font-size-sm;
      color: $text-tertiary;
    }
  }
  
  .date-summary {
    display: flex;
    gap: $spacing-md;
    
    .summary-item {
      font-size: $font-size-sm;
      font-weight: 500;
      
      &.income { color: $success-color; }
      &.expense { color: $text-secondary; }
    }
  }
}

.bill-card {
  background: $card-bg;
  border-radius: $radius-lg;
  box-shadow: $shadow-card;
  overflow: hidden;
}

.bill-item {
  display: flex;
  align-items: center;
  padding: $spacing-lg;
  transition: background 0.2s;
  
  &:not(:last-child) {
    border-bottom: 1rpx solid $divider-color;
  }
  
  &:active {
    background: $bg-secondary;
  }
  
  .bill-icon {
    width: 88rpx;
    height: 88rpx;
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
      font-size: 44rpx;
    }
  }
  
  .bill-info {
    flex: 1;
    min-width: 0;
    
    .bill-category {
      display: block;
      font-size: $font-size-base;
      color: $text-primary;
      font-weight: 500;
    }
    
    .bill-remark {
      display: block;
      font-size: $font-size-sm;
      color: $text-tertiary;
      margin-top: 4rpx;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }
  
  .bill-amount {
    font-size: $font-size-lg;
    font-weight: 600;
    
    &.income { color: $success-color; }
    &.expense { color: $text-primary; }
  }
}

.budget-card {
  margin-top: $spacing-lg;
  padding: $spacing-lg;
  background: linear-gradient(135deg, #F8FAFF 0%, #FFFFFF 100%);
  border-radius: $radius-xl;
  border: 1rpx solid #E6EEFF;
  
  &:active {
    opacity: 0.9;
  }
  
  .budget-header {
    margin-bottom: $spacing-md;
    
    .budget-title-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: $spacing-md;
      
      .budget-title {
        font-size: $font-size-lg;
        font-weight: 600;
        color: $text-primary;
      }
      
      .budget-enter {
        display: flex;
        align-items: center;
        
        .enter-text {
          font-size: $font-size-sm;
          color: $primary-color;
          margin-right: 4rpx;
        }
        
        .enter-arrow {
          font-size: $font-size-base;
          color: $primary-color;
        }
      }
    }
    
    .budget-warning {
      display: flex;
      align-items: center;
      padding: $spacing-sm $spacing-md;
      border-radius: $radius-md;
      
      &.warning {
        background: #FFFBEB;
      }
      
      &.danger {
        background: #FEF2F2;
      }
      
      .warning-icon {
        font-size: 28rpx;
        margin-right: $spacing-xs;
      }
      
      .warning-text {
        font-size: $font-size-sm;
        color: $text-secondary;
      }
    }
  }
  
  .category-warnings {
    margin-top: $spacing-md;
    padding-top: $spacing-md;
    border-top: 1rpx solid $divider-color;
    
    .category-warning-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: $spacing-xs 0;
      
      &.warning .category-name,
      &.warning .category-rate {
        color: #F59E0B;
      }
      
      &.danger .category-name,
      &.danger .category-rate {
        color: $danger-color;
      }
      
      .category-name {
        font-size: $font-size-sm;
      }
      
      .category-rate {
        font-size: $font-size-sm;
        font-weight: 600;
      }
    }
  }
}

.no-budget-card {
  margin-top: $spacing-lg;
  padding: $spacing-lg;
  display: flex;
  align-items: center;
  background: $card-bg;
  border-radius: $radius-xl;
  
  &:active {
    opacity: 0.9;
  }
  
  .no-budget-icon {
    font-size: 40rpx;
    margin-right: $spacing-md;
  }
  
  .no-budget-text {
    flex: 1;
    font-size: $font-size-sm;
    color: $text-secondary;
  }
  
  .no-budget-arrow {
    font-size: $font-size-base;
    color: $text-tertiary;
  }
}

.fab-btn {
  position: fixed;
  right: 40rpx;
  bottom: 200rpx;
  z-index: 100;
  
  .fab-inner {
    width: 112rpx;
    height: 112rpx;
    background: $primary-gradient;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: $shadow-float;
    transition: transform 0.2s;
    
    &:active {
      transform: scale(0.92);
    }
    
    .fab-icon {
      color: #FFFFFF;
      font-size: 56rpx;
      font-weight: 300;
    }
  }
}

.page-info {
  text-align: center;
  padding: $spacing-md 0;
  
  .page-text {
    font-size: $font-size-sm;
    color: $text-tertiary;
  }
}

.load-more {
  text-align: center;
  padding: $spacing-lg 0;
  
  .loading-text {
    font-size: $font-size-sm;
    color: $text-tertiary;
  }
  
  .no-more-text {
    font-size: $font-size-sm;
    color: $text-placeholder;
  }
}
</style>
