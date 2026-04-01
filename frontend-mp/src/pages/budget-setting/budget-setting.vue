<template>
  <view class="page">
    <view class="header-section">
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
    </view>

    <view class="content-section">
      <view class="section-title">总预算</view>
      <view class="budget-card">
        <view class="budget-input-row">
          <text class="currency">¥</text>
          <input 
            v-model="totalBudgetAmount" 
            type="digit" 
            placeholder="设置总预算"
            class="budget-input"
          />
        </view>
        <view class="button-row">
          <button v-if="statistics && statistics.totalBudget > 0" class="delete-btn" @tap="confirmDeleteTotalBudget">
            删除
          </button>
          <button class="save-btn" @tap="saveTotalBudget">
            保存总预算
          </button>
        </view>
      </view>

      <view class="section-title">分类预算</view>
      <view class="category-list">
        <view v-for="item in categoryBudgets" :key="item.categoryId" class="category-item">
          <view class="category-info">
            <view class="category-icon" :class="'icon-bg-' + getIconBg(item.categoryIcon)">
              <text class="icon-emoji">{{ getCategoryEmoji(item.categoryIcon) }}</text>
            </view>
            <text class="category-name">{{ item.categoryName }}</text>
          </view>
          <view class="budget-actions">
            <view v-if="item.budget > 0" class="current-budget">
              ¥{{ formatMoney(item.budget) }}
            </view>
            <input 
              v-model="item.inputAmount" 
              type="digit" 
              placeholder="设置预算"
              class="small-input"
            />
            <button v-if="item.budget > 0" class="small-delete-btn" @tap="confirmDeleteCategoryBudget(item)">
              删除
            </button>
            <button class="small-save-btn" @tap="saveCategoryBudget(item)">
              保存
            </button>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useBudgetStore } from '@/store/budget'
import { useCategoryStore } from '@/store/category'
import { storeToRefs } from 'pinia'

const budgetStore = useBudgetStore()
const categoryStore = useCategoryStore()
const { statistics, budgetList } = storeToRefs(budgetStore)

const selectedYear = ref(new Date().getFullYear())
const selectedMonth = ref(new Date().getMonth() + 1)
const totalBudgetAmount = ref('')
const categoryBudgets = ref([])

const pickerValue = computed(() => {
  return `${selectedYear.value}-${String(selectedMonth.value).padStart(2, '0')}`
})

const endMonth = computed(() => {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
})

const currentMonthText = computed(() => {
  return `${selectedYear.value}年${selectedMonth.value}月`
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

const onMonthChange = (e) => {
  const [year, month] = e.detail.value.split('-')
  selectedYear.value = parseInt(year)
  selectedMonth.value = parseInt(month)
  loadData()
}

const loadData = async () => {
  await budgetStore.fetchBudgetList(selectedYear.value, selectedMonth.value)
  await budgetStore.fetchStatistics(selectedYear.value, selectedMonth.value)
  await categoryStore.fetchCategories()
  
  if (statistics.value) {
    totalBudgetAmount.value = statistics.value.totalBudget > 0 ? statistics.value.totalBudget.toString() : ''
    
    categoryBudgets.value = (statistics.value.categoryBudgets || []).map(cb => ({
      categoryId: cb.categoryId,
      categoryName: cb.categoryName,
      categoryIcon: cb.categoryIcon,
      budget: cb.budget,
      inputAmount: cb.budget > 0 ? cb.budget.toString() : ''
    }))
  }
}

const saveTotalBudget = async () => {
  if (!totalBudgetAmount.value || parseFloat(totalBudgetAmount.value) <= 0) {
    uni.showToast({ title: '请输入有效的预算金额', icon: 'none' })
    return
  }
  
  await budgetStore.saveBudget({
    year: selectedYear.value,
    month: selectedMonth.value,
    categoryId: null,
    amount: parseFloat(totalBudgetAmount.value)
  })
}

const saveCategoryBudget = async (item) => {
  if (!item.inputAmount || parseFloat(item.inputAmount) <= 0) {
    uni.showToast({ title: '请输入有效的预算金额', icon: 'none' })
    return
  }
  
  await budgetStore.saveBudget({
    year: selectedYear.value,
    month: selectedMonth.value,
    categoryId: item.categoryId,
    amount: parseFloat(item.inputAmount)
  })
}

const confirmDeleteTotalBudget = () => {
  uni.showModal({
    title: '删除总预算',
    content: '确定要删除本月总预算吗？',
    confirmColor: '#F43F5E',
    success: async (res) => {
      if (res.confirm) {
        const totalBudgetItem = budgetList.value.find(b => b.categoryId === null)
        if (totalBudgetItem && totalBudgetItem.id) {
          await budgetStore.deleteBudget(totalBudgetItem.id)
        }
      }
    }
  })
}

const confirmDeleteCategoryBudget = (item) => {
  uni.showModal({
    title: '删除分类预算',
    content: `确定要删除${item.categoryName}的预算吗？`,
    confirmColor: '#F43F5E',
    success: async (res) => {
      if (res.confirm) {
        const categoryBudgetItem = budgetList.value.find(b => b.categoryId === item.categoryId)
        if (categoryBudgetItem && categoryBudgetItem.id) {
          await budgetStore.deleteBudget(categoryBudgetItem.id)
        }
      }
    }
  })
}

onLoad((options) => {
  if (options.year && options.month) {
    selectedYear.value = parseInt(options.year)
    selectedMonth.value = parseInt(options.month)
  }
  budgetStore.setCurrentMonth(selectedYear.value, selectedMonth.value)
})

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

.header-section {
  background: $primary-gradient;
  padding: $spacing-xl $spacing-lg;
  padding-bottom: $spacing-lg;
}

.month-selector {
  display: inline-flex;
  align-items: center;
  padding: $spacing-sm $spacing-md;
  background: rgba(255, 255, 255, 0.2);
  border-radius: $radius-full;
  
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

.content-section {
  padding: $spacing-lg;
}

.section-title {
  font-size: $font-size-lg;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: $spacing-md;
}

.budget-card {
  background: $card-bg;
  border-radius: $radius-lg;
  padding: $spacing-lg;
  box-shadow: $shadow-card;
  margin-bottom: $spacing-xl;
}

.budget-input-row {
  display: flex;
  align-items: center;
  margin-bottom: $spacing-lg;
  padding: $spacing-md;
  background: $bg-secondary;
  border-radius: $radius-md;
}

.currency {
  font-size: $font-size-xl;
  font-weight: 600;
  color: $text-primary;
  margin-right: $spacing-sm;
}

.budget-input {
  flex: 1;
  font-size: $font-size-xl;
  font-weight: 600;
  color: $text-primary;
}

.small-input {
  width: 160rpx;
  padding: $spacing-sm $spacing-md;
  background: $bg-secondary;
  border-radius: $radius-md;
  font-size: $font-size-base;
  color: $text-primary;
}

.button-row {
  display: flex;
  gap: $spacing-md;
}

.delete-btn {
  flex: 1;
  background: $danger-light;
  color: $danger-color;
  border: none;
  border-radius: $radius-md;
  padding: $spacing-md;
  font-size: $font-size-base;
  font-weight: 500;
  
  &:active {
    opacity: 0.8;
  }
}

.save-btn {
  flex: 1;
  background: $primary-gradient;
  color: #FFFFFF;
  border: none;
  border-radius: $radius-md;
  padding: $spacing-md;
  font-size: $font-size-base;
  font-weight: 500;
  
  &:active {
    opacity: 0.8;
  }
}

.small-delete-btn {
  background: $danger-light;
  color: $danger-color;
  border: none;
  border-radius: $radius-sm;
  padding: $spacing-sm $spacing-md;
  font-size: $font-size-sm;
  font-weight: 500;
  margin-left: $spacing-sm;
  
  &:active {
    opacity: 0.8;
  }
}

.small-save-btn {
  background: $primary-color;
  color: #FFFFFF;
  border: none;
  border-radius: $radius-sm;
  padding: $spacing-sm $spacing-md;
  font-size: $font-size-sm;
  font-weight: 500;
  margin-left: $spacing-sm;
  
  &:active {
    opacity: 0.8;
  }
}

.category-list {
  background: $card-bg;
  border-radius: $radius-lg;
  overflow: hidden;
  box-shadow: $shadow-card;
}

.category-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: $spacing-lg;
  
  &:not(:last-child) {
    border-bottom: 1rpx solid $divider-color;
  }
}

.category-info {
  display: flex;
  align-items: center;
  flex: 1;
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
}

.icon-emoji {
  font-size: 40rpx;
}

.category-name {
  font-size: $font-size-base;
  color: $text-primary;
  font-weight: 500;
}

.budget-actions {
  display: flex;
  align-items: center;
}

.current-budget {
  font-size: $font-size-sm;
  color: $text-secondary;
  margin-right: $spacing-sm;
}
</style>
