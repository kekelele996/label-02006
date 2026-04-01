<template>
  <view class="budget-setting-page">
    <view class="page-header">
      <text class="page-title">预算设置</text>
    </view>

    <view class="month-selector">
      <view class="month-btn" @click="prevMonth">
        <text>◀</text>
      </view>
      <text class="month-text">{{ currentMonth }}</text>
      <view class="month-btn" @click="nextMonth">
        <text>▶</text>
      </view>
    </view>

    <view class="budget-card">
      <view class="card-header">
        <text class="card-title">总预算</text>
      </view>
      <view class="card-content">
        <view v-if="totalBudget" class="budget-info">
          <text class="budget-amount">¥{{ totalBudget.amount }}</text>
          <view class="budget-actions">
            <text class="action-btn edit" @click="editBudget(totalBudget)">编辑</text>
            <text class="action-btn delete" @click="deleteBudget(totalBudget.id)">删除</text>
          </view>
        </view>
        <view v-else class="empty-budget" @click="addTotalBudget">
          <text class="add-icon">+</text>
          <text class="add-text">设置总预算</text>
        </view>
      </view>
    </view>

    <view class="budget-card">
      <view class="card-header">
        <text class="card-title">分类预算</text>
        <text class="add-btn" @click="addCategoryBudget">+ 添加</text>
      </view>
      <view class="card-content">
        <view v-if="categoryBudgets.length > 0">
          <view v-for="item in categoryBudgets" :key="item.id" class="category-budget-item">
            <view class="category-info">
              <text class="category-icon">{{ getCategoryIcon(item.categoryIcon) }}</text>
              <text class="category-name">{{ item.categoryName }}</text>
            </view>
            <view class="budget-detail">
              <text class="budget-amount">¥{{ item.amount }}</text>
              <view class="budget-actions">
                <text class="action-btn edit" @click="editBudget(item)">编辑</text>
                <text class="action-btn delete" @click="deleteBudget(item.id)">删除</text>
              </view>
            </view>
          </view>
        </view>
        <view v-else class="empty-state">
          <text class="empty-text">暂无分类预算</text>
        </view>
      </view>
    </view>

    <uni-popup ref="popupRef" type="bottom">
      <view class="popup-content">
        <view class="popup-header">
          <text class="popup-title">{{ editingBudget ? '编辑预算' : '新增预算' }}</text>
          <text class="close-btn" @click="closePopup">✕</text>
        </view>

        <view v-if="!isEditingTotal" class="form-item">
          <text class="form-label">选择分类</text>
          <picker mode="selector" :range="expenseCategories" range-key="name" @change="onCategoryChange">
            <view class="picker">
              <text>{{ selectedCategory ? selectedCategory.name : '请选择分类' }}</text>
              <text>▼</text>
            </view>
          </picker>
        </view>

        <view class="form-item">
          <text class="form-label">预算金额</text>
          <input
            v-model="formData.amount"
            type="digit"
            placeholder="请输入预算金额"
            class="amount-input"
          />
        </view>

        <view class="popup-footer">
          <button class="cancel-btn" @click="closePopup">取消</button>
          <button class="confirm-btn" @click="saveBudget">确定</button>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useBudgetStore } from '@/store/budget'
import { useCategoryStore } from '@/store/category'
import { formatMonth, addMonths } from '@/utils/date'

const budgetStore = useBudgetStore()
const categoryStore = useCategoryStore()

const currentMonth = ref(formatMonth(new Date()))
const popupRef = ref(null)
const editingBudget = ref(null)
const isEditingTotal = ref(false)
const selectedCategory = ref(null)
const formData = ref({
  amount: ''
})

const expenseCategories = computed(() => {
  return categoryStore.expenseCategories
})

const budgets = computed(() => budgetStore.budgetList)

const totalBudget = computed(() => {
  return budgets.value.find(b => !b.categoryId) || null
})

const categoryBudgets = computed(() => {
  return budgets.value.filter(b => b.categoryId)
})

onMounted(async () => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options
  if (options.month) {
    currentMonth.value = options.month
  }
  
  await categoryStore.fetchCategories()
  await loadBudgets()
})

async function loadBudgets() {
  await budgetStore.fetchBudgetList(currentMonth.value)
}

function prevMonth() {
  const date = new Date(currentMonth.value + '-01')
  date.setMonth(date.getMonth() - 1)
  currentMonth.value = formatMonth(date)
  loadBudgets()
}

function nextMonth() {
  const date = new Date(currentMonth.value + '-01')
  date.setMonth(date.getMonth() + 1)
  currentMonth.value = formatMonth(date)
  loadBudgets()
}

function addTotalBudget() {
  editingBudget.value = null
  isEditingTotal.value = true
  selectedCategory.value = null
  formData.value = { amount: '' }
  popupRef.value.open()
}

function addCategoryBudget() {
  editingBudget.value = null
  isEditingTotal.value = false
  selectedCategory.value = null
  formData.value = { amount: '' }
  popupRef.value.open()
}

function editBudget(budget) {
  editingBudget.value = budget
  isEditingTotal.value = !budget.categoryId
  selectedCategory.value = budget.categoryId
    ? { id: budget.categoryId, name: budget.categoryName }
    : null
  formData.value = { amount: budget.amount.toString() }
  popupRef.value.open()
}

function onCategoryChange(e) {
  selectedCategory.value = expenseCategories.value[e.detail.value]
}

async function saveBudget() {
  if (!formData.value.amount || Number(formData.value.amount) <= 0) {
    uni.showToast({ title: '请输入有效金额', icon: 'none' })
    return
  }

  const data = {
    budgetMonth: currentMonth.value,
    amount: Number(formData.value.amount),
    categoryId: isEditingTotal.value ? null : selectedCategory.value?.id
  }

  if (editingBudget.value) {
    data.id = editingBudget.value.id
    await budgetStore.updateBudget(data)
  } else {
    await budgetStore.addBudget(data)
  }

  closePopup()
}

async function deleteBudget(id) {
  uni.showModal({
    title: '确认删除',
    content: '确定要删除该预算吗？',
    success: async (res) => {
      if (res.confirm) {
        await budgetStore.deleteBudget(id, currentMonth.value)
      }
    }
  })
}

function closePopup() {
  popupRef.value.close()
}

function getCategoryIcon(icon) {
  const iconMap = {
    'icon-food': '🍜',
    'icon-traffic': '🚗',
    'icon-shopping': '🛍️',
    'icon-entertainment': '🎮',
    'icon-house': '🏠',
    'icon-medical': '💊',
    'icon-education': '📚',
    'icon-phone': '📱',
    'icon-other': '📦',
    'icon-salary': '💰',
    'icon-bonus': '🎁',
    'icon-finance': '📈',
    'icon-parttime': '💼',
    'icon-redpacket': '🧧'
  }
  return iconMap[icon] || '📋'
}
</script>

<style scoped lang="scss">
.budget-setting-page {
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

  .month-selector {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 24rpx;
    background: #fff;
    margin-top: 2rpx;

    .month-btn {
      width: 60rpx;
      height: 60rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 50%;
      background: #f5f5f5;

      text {
        font-size: 24rpx;
        color: #666;
      }
    }

    .month-text {
      margin: 0 48rpx;
      font-size: 32rpx;
      font-weight: 600;
      color: #333;
    }
  }

  .budget-card {
    margin: 24rpx;
    background: #fff;
    border-radius: 16rpx;
    overflow: hidden;

    .card-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 32rpx;
      border-bottom: 1rpx solid #f0f0f0;

      .card-title {
        font-size: 30rpx;
        font-weight: 600;
        color: #333;
      }

      .add-btn {
        font-size: 28rpx;
        color: #667eea;
      }
    }

    .card-content {
      padding: 32rpx;

      .budget-info {
        display: flex;
        align-items: center;
        justify-content: space-between;

        .budget-amount {
          font-size: 48rpx;
          font-weight: 600;
          color: #333;
        }

        .budget-actions {
          display: flex;
          gap: 24rpx;

          .action-btn {
            font-size: 26rpx;
            padding: 8rpx 24rpx;
            border-radius: 8rpx;

            &.edit {
              background: #e8f0fe;
              color: #667eea;
            }

            &.delete {
              background: #ffebee;
              color: #f44336;
            }
          }
        }
      }

      .empty-budget {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        padding: 48rpx;
        border: 2rpx dashed #ddd;
        border-radius: 12rpx;

        .add-icon {
          font-size: 48rpx;
          color: #667eea;
          margin-bottom: 12rpx;
        }

        .add-text {
          font-size: 28rpx;
          color: #667eea;
        }
      }

      .category-budget-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 24rpx 0;
        border-bottom: 1rpx solid #f0f0f0;

        &:last-child {
          border-bottom: none;
        }

        .category-info {
          display: flex;
          align-items: center;

          .category-icon {
            font-size: 40rpx;
            margin-right: 16rpx;
          }

          .category-name {
            font-size: 28rpx;
            color: #333;
          }
        }

        .budget-detail {
          display: flex;
          align-items: center;
          gap: 24rpx;

          .budget-amount {
            font-size: 32rpx;
            font-weight: 600;
            color: #333;
          }

          .budget-actions {
            display: flex;
            gap: 16rpx;

            .action-btn {
              font-size: 24rpx;
              padding: 6rpx 16rpx;
              border-radius: 6rpx;

              &.edit {
                background: #e8f0fe;
                color: #667eea;
              }

              &.delete {
                background: #ffebee;
                color: #f44336;
              }
            }
          }
        }
      }

      .empty-state {
        padding: 48rpx;
        text-align: center;

        .empty-text {
          font-size: 28rpx;
          color: #999;
        }
      }
    }
  }

  .popup-content {
    background: #fff;
    border-radius: 24rpx 24rpx 0 0;
    padding: 32rpx;

    .popup-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 32rpx;

      .popup-title {
        font-size: 32rpx;
        font-weight: 600;
        color: #333;
      }

      .close-btn {
        font-size: 36rpx;
        color: #999;
      }
    }

    .form-item {
      margin-bottom: 32rpx;

      .form-label {
        display: block;
        font-size: 28rpx;
        color: #666;
        margin-bottom: 16rpx;
      }

      .picker {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 24rpx;
        background: #f5f5f5;
        border-radius: 12rpx;
        font-size: 28rpx;
        color: #333;
      }

      .amount-input {
        width: 100%;
        padding: 24rpx;
        background: #f5f5f5;
        border-radius: 12rpx;
        font-size: 28rpx;
      }
    }

    .popup-footer {
      display: flex;
      gap: 24rpx;
      margin-top: 48rpx;

      button {
        flex: 1;
        height: 88rpx;
        line-height: 88rpx;
        border-radius: 44rpx;
        font-size: 28rpx;
        border: none;
      }

      .cancel-btn {
        background: #f5f5f5;
        color: #666;
      }

      .confirm-btn {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: #fff;
      }
    }
  }
}
</style>
