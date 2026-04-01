<template>
  <view class="page">
    <!-- 类型切换 -->
    <view class="type-section">
      <view class="type-tabs">
        <view 
          class="tab-item" 
          :class="{ active: billType === 0 }"
          @tap="switchType(0)"
        >
          <text class="tab-text">支出</text>
        </view>
        <view 
          class="tab-item" 
          :class="{ active: billType === 1 }"
          @tap="switchType(1)"
        >
          <text class="tab-text">收入</text>
        </view>
        <view class="tab-indicator" :class="{ right: billType === 1 }"></view>
      </view>
    </view>

    <!-- 金额输入 -->
    <view class="amount-section">
      <view class="amount-row">
        <text class="currency">¥</text>
        <input 
          class="amount-input"
          type="digit"
          v-model="amount"
          placeholder="0.00"
          placeholder-class="amount-placeholder"
          :focus="true"
        />
      </view>
      <view class="amount-hint" v-if="amount">
        <text>{{ billType === 0 ? '支出' : '收入' }} {{ amount }} 元</text>
      </view>
    </view>

    <!-- 分类选择 -->
    <view class="category-section">
      <view class="section-header">
        <text class="section-title">选择分类</text>
      </view>
      <scroll-view scroll-x class="category-scroll" :show-scrollbar="false">
        <view class="category-list">
          <view 
            v-for="cat in currentCategories" 
            :key="cat.id"
            class="category-item"
            :class="{ active: selectedCategory === cat.id }"
            @tap="selectedCategory = cat.id"
          >
            <view class="category-icon" :class="'icon-bg-' + getIconBg(cat.icon)">
              <text class="icon-emoji">{{ getCategoryEmoji(cat.icon) }}</text>
            </view>
            <text class="category-name">{{ cat.name }}</text>
            <view class="check-mark" v-if="selectedCategory === cat.id">✓</view>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 日期和备注 -->
    <view class="form-section">
      <picker 
        mode="date" 
        :value="billDate" 
        @change="onDateChange"
        :end="today"
      >
        <view class="form-item">
          <view class="form-icon">📅</view>
          <text class="form-label">日期</text>
          <text class="form-value">{{ formatDisplayDate(billDate) }}</text>
          <text class="form-arrow">›</text>
        </view>
      </picker>
      
      <view class="form-item">
        <view class="form-icon">📝</view>
        <text class="form-label">备注</text>
        <input 
          class="form-input"
          v-model="remark"
          placeholder="添加备注（可选）"
          placeholder-class="form-placeholder"
        />
      </view>
    </view>

    <!-- 保存按钮 -->
    <view class="save-section">
      <view 
        class="save-btn" 
        :class="{ disabled: !canSave, saving: saving }" 
        @tap="saveBill"
      >
        <text class="save-text">{{ isEdit ? '保存修改' : '记一笔' }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useBillStore } from '@/store/bill'
import { useCategoryStore } from '@/store/category'
import { storeToRefs } from 'pinia'
import { getToday } from '@/utils/date'

const billStore = useBillStore()
const categoryStore = useCategoryStore()
const { expenseCategories, incomeCategories } = storeToRefs(categoryStore)

const billType = ref(0)
const amount = ref('')
const selectedCategory = ref(null)
const billDate = ref(getToday())
const remark = ref('')
const isEdit = ref(false)
const editId = ref(null)
const saving = ref(false)
const today = getToday()

const currentCategories = computed(() => {
  return billType.value === 0 ? expenseCategories.value : incomeCategories.value
})

const canSave = computed(() => {
  return amount.value && Number(amount.value) > 0 && selectedCategory.value && !saving.value
})

const switchType = (type) => {
  if (billType.value !== type) {
    billType.value = type
  }
}

watch(billType, (newType) => {
  if (!isEdit.value) {
    const categories = newType === 0 ? expenseCategories.value : incomeCategories.value
    selectedCategory.value = categories.length > 0 ? categories[0].id : null
  }
})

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

const formatDisplayDate = (dateStr) => {
  const d = new Date(dateStr)
  const todayDate = new Date()
  const yesterday = new Date(todayDate)
  yesterday.setDate(yesterday.getDate() - 1)
  
  if (d.toDateString() === todayDate.toDateString()) return '今天'
  if (d.toDateString() === yesterday.toDateString()) return '昨天'
  return `${d.getMonth() + 1}月${d.getDate()}日`
}

const onDateChange = (e) => {
  billDate.value = e.detail.value
}

const saveBill = async () => {
  if (!canSave.value) {
    if (!amount.value || Number(amount.value) <= 0) {
      uni.showToast({ title: '请输入金额', icon: 'none' })
    } else if (!selectedCategory.value) {
      uni.showToast({ title: '请选择分类', icon: 'none' })
    }
    return
  }

  saving.value = true
  const data = {
    categoryId: selectedCategory.value,
    type: billType.value,
    amount: Number(amount.value),
    remark: remark.value,
    billDate: billDate.value
  }

  try {
    if (isEdit.value) {
      data.id = editId.value
      await billStore.updateBill(data)
    } else {
      await billStore.addBill(data)
    }
    uni.navigateBack()
  } catch (error) {
    console.error('保存失败', error)
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await categoryStore.fetchCategories()
  
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options || {}
  
  if (options.id && options.data) {
    isEdit.value = true
    editId.value = Number(options.id)
    const billData = JSON.parse(decodeURIComponent(options.data))
    billType.value = billData.type
    amount.value = String(billData.amount)
    selectedCategory.value = billData.categoryId
    billDate.value = billData.billDate
    remark.value = billData.remark || ''
  } else if (currentCategories.value.length > 0) {
    selectedCategory.value = currentCategories.value[0].id
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.page {
  min-height: 100vh;
  background-color: $bg-color;
}

.type-section {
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

.amount-section {
  background: $card-bg;
  padding: $spacing-lg;
  margin-top: 2rpx;
  min-height: 160rpx;
  
  .amount-row {
    display: flex;
    align-items: center;
    
    .currency {
      font-size: 48rpx;
      color: $text-primary;
      font-weight: 600;
      margin-right: $spacing-sm;
      line-height: 1;
    }
    
    .amount-input {
      flex: 1;
      font-size: 56rpx;
      font-weight: 700;
      color: $text-primary;
      letter-spacing: -1rpx;
      height: 59rpx;
      line-height: 57rpx;
    }
    
    .amount-placeholder {
      color: $text-placeholder;
      font-weight: 400;
    }
  }
  
  .amount-hint {
    margin-top: $spacing-sm;
    height: 40rpx;
    
    text {
      font-size: $font-size-sm;
      color: $text-tertiary;
    }
  }
}

.category-section {
  background: $card-bg;
  padding: $spacing-lg 0;
  margin-top: $spacing-sm;
  
  .section-header {
    padding: 0 $spacing-lg;
    margin-bottom: $spacing-md;
    
    .section-title {
      font-size: $font-size-sm;
      color: $text-tertiary;
      font-weight: 500;
    }
  }
  
  .category-scroll {
    white-space: nowrap;
  }
  
  .category-list {
    display: inline-flex;
    padding: 0 $spacing-lg;
    gap: $spacing-md;
  }
  
  .category-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: $spacing-md;
    border-radius: $radius-lg;
    position: relative;
    transition: all 0.2s;
    
    .category-icon {
      width: 96rpx;
      height: 96rpx;
      border-radius: $radius-md;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: $spacing-sm;
      transition: transform 0.2s;
      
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
    
    .category-name {
      font-size: $font-size-sm;
      color: $text-secondary;
      white-space: nowrap;
    }
    
    .check-mark {
      position: absolute;
      top: $spacing-xs;
      right: $spacing-xs;
      width: 36rpx;
      height: 36rpx;
      background: $primary-color;
      color: #FFFFFF;
      border-radius: 50%;
      font-size: 20rpx;
      display: flex;
      align-items: center;
      justify-content: center;
    }
    
    &.active {
      background: $primary-light;
      
      .category-icon {
        transform: scale(1.05);
      }
      
      .category-name {
        color: $primary-color;
        font-weight: 500;
      }
    }
  }
}

.form-section {
  background: $card-bg;
  margin-top: $spacing-sm;
  
  .form-item {
    display: flex;
    align-items: center;
    padding: $spacing-lg;
    
    &:not(:last-child) {
      border-bottom: 1rpx solid $divider-color;
    }
    
    .form-icon {
      font-size: 36rpx;
      margin-right: $spacing-md;
    }
    
    .form-label {
      font-size: $font-size-base;
      color: $text-primary;
      width: 100rpx;
    }
    
    .form-value {
      flex: 1;
      text-align: right;
      font-size: $font-size-base;
      color: $text-secondary;
    }
    
    .form-arrow {
      margin-left: $spacing-sm;
      font-size: 32rpx;
      color: $text-placeholder;
    }
    
    .form-input {
      flex: 1;
      text-align: right;
      font-size: $font-size-base;
      color: $text-primary;
    }
    
    .form-placeholder {
      color: $text-placeholder;
    }
  }
}

.save-section {
  padding: $spacing-xl $spacing-lg;
  padding-bottom: 80rpx;
  
  .save-btn {
    height: 100rpx;
    background: $primary-gradient;
    border-radius: $radius-lg;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: $shadow-float;
    transition: all 0.2s;
    
    .save-text {
      color: #FFFFFF;
      font-size: $font-size-lg;
      font-weight: 600;
    }
    
    &:active {
      transform: scale(0.98);
      opacity: 0.9;
    }
    
    &.disabled {
      background: $divider-color;
      box-shadow: none;
      
      .save-text {
        color: $text-placeholder;
      }
    }
    
    &.saving {
      opacity: 0.7;
    }
  }
}
</style>
