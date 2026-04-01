<template>
  <view class="page">
    <view class="content">
      <view class="section">
        <view class="section-title">选择月份</view>
        <picker 
          mode="date" 
          fields="month"
          :value="pickerValue"
          start="2020-01"
          :end="endMonth"
          @change="onMonthChange"
        >
          <view class="month-picker">
            <text class="month-text">{{ selectedYear }}年{{ selectedMonth }}月</text>
            <text class="picker-arrow">▼</text>
          </view>
        </picker>
      </view>

      <view class="section">
        <view class="section-title">月度总预算</view>
        <view class="input-group">
          <text class="input-label">预算金额</text>
          <input 
            v-model.number="totalBudgetForm.amount" 
            type="digit" 
            class="budget-input"
            placeholder="请输入月度总预算"
          />
        </view>
        <view class="input-group">
          <text class="input-label">预警阈值</text>
          <slider 
            v-model="totalBudgetForm.warnThreshold" 
            :min="50" 
            :max="100" 
            :step="5"
            show-value
            activeColor="#4F8EF7"
            class="threshold-slider"
          />
          <text class="threshold-hint">当预算使用率达到{{ totalBudgetForm.warnThreshold }}%时提醒</text>
        </view>
        <view class="btn-group">
          <button 
            class="btn btn-primary" 
            :loading="saving"
            @tap="saveTotalBudget"
          >
            {{ hasTotalBudget ? '更新' : '设置' }}总预算
          </button>
          <button 
            v-if="hasTotalBudget" 
            class="btn btn-danger" 
            :loading="deleting"
            @tap="deleteTotalBudget"
          >
            删除
          </button>
        </view>
      </view>

      <view class="section">
        <view class="section-header">
          <view class="section-title">分类预算</view>
          <button class="add-btn" @tap="showCategoryModal">+ 添加分类预算</button>
        </view>
        
        <view v-if="categoryBudgets.length === 0" class="empty-state">
          <text class="empty-text">暂无分类预算</text>
        </view>
        
        <view v-for="budget in categoryBudgets" :key="budget.id" class="budget-item">
          <view class="budget-item-header">
            <view class="category-info">
              <text class="category-emoji">{{ getCategoryEmoji(budget.categoryIcon) }}</text>
              <text class="category-name">{{ budget.categoryName }}</text>
            </view>
            <text class="delete-text" @tap="deleteCategoryBudget(budget)">删除</text>
          </view>
          <BudgetProgress
            :label="''"
            :total-amount="budget.amount"
            :spent-amount="budget.spentAmount"
            :remaining-amount="budget.remainingAmount"
            :usage-rate="budget.usageRate"
            :warn-status="budget.warnStatus"
          />
        </view>
      </view>
    </view>

    <uni-popup ref="categoryPopup" type="bottom">
      <view class="modal-content">
        <view class="modal-header">
          <text class="modal-title">添加分类预算</text>
          <text class="modal-close" @tap="closeCategoryModal">✕</text>
        </view>
        <view class="modal-body">
          <view class="input-group">
            <text class="input-label">选择分类</text>
            <picker :range="expenseCategories" range-key="name" @change="onCategoryChange">
              <view class="category-selector">
                <text v-if="selectedCategory" class="selected-category">
                  {{ getCategoryEmoji(selectedCategory.icon) }} {{ selectedCategory.name }}
                </text>
                <text v-else class="placeholder">请选择分类</text>
                <text class="picker-arrow">▼</text>
              </view>
            </picker>
          </view>
          <view class="input-group">
            <text class="input-label">预算金额</text>
            <input 
              v-model.number="categoryBudgetForm.amount" 
              type="digit" 
              class="budget-input"
              placeholder="请输入预算金额"
            />
          </view>
          <view class="input-group">
            <text class="input-label">预警阈值</text>
            <slider 
              v-model="categoryBudgetForm.warnThreshold" 
              :min="50" 
              :max="100" 
              :step="5"
              show-value
              activeColor="#4F8EF7"
            />
          </view>
        </view>
        <view class="modal-footer">
          <button class="btn btn-secondary" @tap="closeCategoryModal">取消</button>
          <button class="btn btn-primary" :loading="saving" @tap="saveCategoryBudget">确认</button>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { storeToRefs } from 'pinia'
import { useBudgetStore } from '@/store/budget'
import { useCategoryStore } from '@/store/category'

const budgetStore = useBudgetStore()
const categoryStore = useCategoryStore()
const { overview } = storeToRefs(budgetStore)

const selectedYear = ref(new Date().getFullYear())
const selectedMonth = ref(new Date().getMonth() + 1)
const saving = ref(false)
const deleting = ref(false)

const pickerValue = computed(() => {
  return `${selectedYear.value}-${String(selectedMonth.value).padStart(2, '0')}`
})

const endMonth = computed(() => {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
})

const expenseCategories = computed(() => {
  return categoryStore.categories.filter(c => c.type === 0)
})

const categoryBudgets = computed(() => overview.value.categoryBudgets || [])

const hasTotalBudget = computed(() => overview.value.totalBudget > 0)

const totalBudgetId = ref(null)

const totalBudgetForm = ref({
  amount: null,
  warnThreshold: 80
})

const categoryPopup = ref(null)
const selectedCategory = ref(null)
const categoryBudgetForm = ref({
  amount: null,
  warnThreshold: 80
})

const getCategoryEmoji = (icon) => {
  const emojiMap = {
    'icon-food': '🍜', 'icon-traffic': '🚗', 'icon-shopping': '🛍️',
    'icon-entertainment': '🎮', 'icon-house': '🏠', 'icon-medical': '💊',
    'icon-education': '📚', 'icon-phone': '📱', 'icon-other': '📝'
  }
  return emojiMap[icon] || '📌'
}

const onMonthChange = (e) => {
  const [year, month] = e.detail.value.split('-')
  selectedYear.value = parseInt(year)
  selectedMonth.value = parseInt(month)
  loadBudgetData()
}

const loadBudgetData = async () => {
  await budgetStore.fetchOverview(selectedYear.value, selectedMonth.value)
  
  const totalBudget = overview.value.totalBudget
  if (totalBudget && totalBudget > 0) {
    totalBudgetId.value = overview.value.totalBudgetId
    totalBudgetForm.value.amount = totalBudget
    totalBudgetForm.value.warnThreshold = 80
  } else {
    totalBudgetId.value = null
    totalBudgetForm.value.amount = null
  }
}

const saveTotalBudget = async () => {
  if (!totalBudgetForm.value.amount || totalBudgetForm.value.amount <= 0) {
    uni.showToast({ title: '请输入有效的预算金额', icon: 'none' })
    return
  }
  
  saving.value = true
  try {
    const data = {
      budgetYear: selectedYear.value,
      budgetMonth: selectedMonth.value,
      amount: totalBudgetForm.value.amount,
      warnThreshold: totalBudgetForm.value.warnThreshold
    }
    
    if (hasTotalBudget.value && totalBudgetId.value) {
      await budgetStore.updateBudget({ id: totalBudgetId.value, ...data })
    } else {
      await budgetStore.addBudget(data)
    }
  } finally {
    saving.value = false
  }
}

const deleteTotalBudget = async () => {
  if (!totalBudgetId.value) {
    uni.showToast({ title: '预算ID不存在', icon: 'none' })
    return
  }
  
  uni.showModal({
    title: '确认删除',
    content: '确定要删除总预算设置吗？',
    success: async (res) => {
      if (res.confirm) {
        deleting.value = true
        try {
          await budgetStore.deleteBudget(totalBudgetId.value, selectedYear.value, selectedMonth.value)
        } finally {
          deleting.value = false
        }
      }
    }
  })
}

const showCategoryModal = () => {
  selectedCategory.value = null
  categoryBudgetForm.value = { amount: null, warnThreshold: 80 }
  categoryPopup.value.open()
}

const closeCategoryModal = () => {
  categoryPopup.value.close()
}

const onCategoryChange = (e) => {
  selectedCategory.value = expenseCategories.value[e.detail.value]
}

const saveCategoryBudget = async () => {
  if (!selectedCategory.value) {
    uni.showToast({ title: '请选择分类', icon: 'none' })
    return
  }
  if (!categoryBudgetForm.value.amount || categoryBudgetForm.value.amount <= 0) {
    uni.showToast({ title: '请输入有效的预算金额', icon: 'none' })
    return
  }
  
  saving.value = true
  try {
    const data = {
      categoryId: selectedCategory.value.id,
      budgetYear: selectedYear.value,
      budgetMonth: selectedMonth.value,
      amount: categoryBudgetForm.value.amount,
      warnThreshold: categoryBudgetForm.value.warnThreshold
    }
    await budgetStore.addBudget(data)
    closeCategoryModal()
  } finally {
    saving.value = false
  }
}

const deleteCategoryBudget = (budget) => {
  uni.showModal({
    title: '确认删除',
    content: `确定要删除${budget.categoryName}的预算吗？`,
    success: async (res) => {
      if (res.confirm) {
        deleting.value = true
        try {
          await budgetStore.deleteBudget(budget.id, selectedYear.value, selectedMonth.value)
        } finally {
          deleting.value = false
        }
      }
    }
  })
}

onMounted(async () => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options
  
  if (options.year && options.month) {
    selectedYear.value = parseInt(options.year)
    selectedMonth.value = parseInt(options.month)
  }
  
  await categoryStore.fetchCategories()
  await loadBudgetData()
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

.section {
  background: $card-bg;
  border-radius: $radius-lg;
  padding: $spacing-lg;
  margin-bottom: $spacing-lg;
}

.section-title {
  font-size: $font-size-lg;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: $spacing-lg;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $spacing-lg;
  
  .section-title {
    margin-bottom: 0;
  }
  
  .add-btn {
    padding: 8rpx 24rpx;
    background: $primary-light;
    color: $primary-color;
    font-size: $font-size-sm;
    border-radius: $radius-full;
  }
}

.month-picker {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: $spacing-md;
  background: $bg-secondary;
  border-radius: $radius-md;
  
  .month-text {
    font-size: $font-size-base;
    color: $text-primary;
  }
  
  .picker-arrow {
    color: $text-tertiary;
    font-size: $font-size-sm;
  }
}

.input-group {
  margin-bottom: $spacing-lg;
  
  .input-label {
    display: block;
    font-size: $font-size-sm;
    color: $text-secondary;
    margin-bottom: $spacing-sm;
  }
  
  .budget-input {
    width: 100%;
    padding: $spacing-md;
    background: $bg-secondary;
    border-radius: $radius-md;
    font-size: $font-size-base;
  }
  
  .threshold-slider {
    margin: $spacing-md 0;
  }
  
  .threshold-hint {
    font-size: $font-size-xs;
    color: $text-tertiary;
  }
}

.category-selector {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: $spacing-md;
  background: $bg-secondary;
  border-radius: $radius-md;
  
  .selected-category,
  .placeholder {
    font-size: $font-size-base;
  }
  
  .placeholder {
    color: $text-placeholder;
  }
  
  .picker-arrow {
    color: $text-tertiary;
  }
}

.btn-group {
  display: flex;
  gap: $spacing-md;
  margin-top: $spacing-lg;
}

.btn {
  flex: 1;
  padding: $spacing-md;
  border-radius: $radius-md;
  font-size: $font-size-base;
  border: none;
  
  &.btn-primary {
    background: $primary-gradient;
    color: #FFFFFF;
  }
  
  &.btn-secondary {
    background: $bg-secondary;
    color: $text-primary;
  }
  
  &.btn-danger {
    background: $danger-color;
    color: #FFFFFF;
  }
}

.empty-state {
  text-align: center;
  padding: $spacing-xl 0;
  
  .empty-text {
    font-size: $font-size-sm;
    color: $text-tertiary;
  }
}

.budget-item {
  padding: $spacing-md 0;
  border-bottom: 1rpx solid $divider-color;
  
  &:last-child {
    border-bottom: none;
  }
  
  .budget-item-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: $spacing-sm;
    
    .category-info {
      display: flex;
      align-items: center;
      gap: $spacing-sm;
      
      .category-emoji {
        font-size: 40rpx;
      }
      
      .category-name {
        font-size: $font-size-base;
        color: $text-primary;
        font-weight: 500;
      }
    }
    
    .delete-text {
      font-size: $font-size-sm;
      color: $danger-color;
    }
  }
}

.modal-content {
  background: $card-bg;
  border-radius: $radius-xl $radius-xl 0 0;
  padding: $spacing-lg;
  max-height: 80vh;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $spacing-lg;
  
  .modal-title {
    font-size: $font-size-lg;
    font-weight: 600;
    color: $text-primary;
  }
  
  .modal-close {
    font-size: $font-size-lg;
    color: $text-tertiary;
  }
}

.modal-body {
  margin-bottom: $spacing-lg;
}

.modal-footer {
  display: flex;
  gap: $spacing-md;
}
</style>
