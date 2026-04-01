<template>
  <view class="page">
    <!-- 类型切换 -->
    <view class="header-section">
      <view class="type-tabs">
        <view 
          class="tab-item" 
          :class="{ active: categoryType === 0 }"
          @tap="categoryType = 0"
        >
          <text class="tab-text">支出分类</text>
        </view>
        <view 
          class="tab-item" 
          :class="{ active: categoryType === 1 }"
          @tap="categoryType = 1"
        >
          <text class="tab-text">收入分类</text>
        </view>
        <view class="tab-indicator" :class="{ right: categoryType === 1 }"></view>
      </view>
    </view>

    <!-- 分类列表 -->
    <view class="category-section">
      <view class="category-grid">
        <view 
          v-for="cat in currentCategories" 
          :key="cat.id" 
          class="category-item"
          @longpress="handleLongPress(cat)"
        >
          <view class="category-icon" :class="'icon-bg-' + getIconBg(cat.icon)">
            <text class="icon-emoji">{{ getCategoryEmoji(cat.icon) }}</text>
          </view>
          <text class="category-name">{{ cat.name }}</text>
          <view v-if="cat.isDefault === 1" class="default-badge">
            <text>默认</text>
          </view>
        </view>
        
        <!-- 添加分类 -->
        <view class="category-item add-item" @tap="showAddModal">
          <view class="category-icon add-icon">
            <text class="add-text">+</text>
          </view>
          <text class="category-name">添加</text>
        </view>
      </view>
    </view>

    <!-- 提示 -->
    <view class="tip-section">
      <text class="tip-text">💡 长按分类可编辑或删除</text>
    </view>

    <!-- 添加/编辑弹窗 -->
    <view v-if="showModal" class="modal-mask" @tap="closeModal">
      <view class="modal-content" @tap.stop>
        <view class="modal-header">
          <text class="modal-title">{{ isEdit ? '编辑分类' : '新建分类' }}</text>
          <view class="modal-close" @tap="closeModal">
            <text>×</text>
          </view>
        </view>
        
        <view class="modal-body">
          <view class="form-item">
            <text class="form-label">分类名称</text>
            <input 
              class="form-input"
              v-model="formData.name"
              placeholder="请输入分类名称"
              maxlength="8"
            />
          </view>
          
          <view class="form-item">
            <text class="form-label">选择图标</text>
            <view class="icon-grid">
              <view 
                v-for="icon in iconList" 
                :key="icon"
                class="icon-item"
                :class="{ active: formData.icon === icon }"
                @tap="formData.icon = icon"
              >
                <view>
                  <text class="icon-emoji">{{ getCategoryEmoji(icon) }}</text>
                </view>
              </view>
            </view>
          </view>
        </view>
        
        <view class="modal-footer">
          <view class="btn-cancel" @tap="closeModal">取消</view>
          <view class="btn-confirm" @tap="saveCategory">保存</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useCategoryStore } from '@/store/category'
import { storeToRefs } from 'pinia'

const categoryStore = useCategoryStore()
const { expenseCategories, incomeCategories } = storeToRefs(categoryStore)

const categoryType = ref(0)
const showModal = ref(false)
const isEdit = ref(false)
const formData = ref({
  id: null,
  name: '',
  icon: 'icon-default',
  type: 0
})

const iconList = [
  'icon-food', 'icon-traffic', 'icon-shopping', 'icon-entertainment',
  'icon-house', 'icon-medical', 'icon-education', 'icon-phone',
  'icon-salary', 'icon-bonus', 'icon-finance', 'icon-parttime',
  'icon-redpacket', 'icon-other', 'icon-default'
]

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

const currentCategories = computed(() => {
  return categoryType.value === 0 ? expenseCategories.value : incomeCategories.value
})

const showAddModal = () => {
  isEdit.value = false
  formData.value = {
    id: null,
    name: '',
    icon: 'icon-default',
    type: categoryType.value
  }
  showModal.value = true
}

const handleLongPress = (cat) => {
  if (cat.isDefault === 1) {
    uni.showToast({ title: '系统分类不可修改', icon: 'none' })
    return
  }
  
  uni.showActionSheet({
    itemList: ['编辑', '删除'],
    itemColor: '#111827',
    success: (res) => {
      if (res.tapIndex === 0) {
        isEdit.value = true
        formData.value = { ...cat }
        showModal.value = true
      } else if (res.tapIndex === 1) {
        confirmDelete(cat)
      }
    }
  })
}

const confirmDelete = (cat) => {
  uni.showModal({
    title: '删除分类',
    content: `确定要删除"${cat.name}"吗？`,
    confirmColor: '#F43F5E',
    success: async (res) => {
      if (res.confirm) {
        await categoryStore.deleteCategory(cat.id)
      }
    }
  })
}

const closeModal = () => {
  showModal.value = false
}

const saveCategory = async () => {
  if (!formData.value.name.trim()) {
    uni.showToast({ title: '请输入分类名称', icon: 'none' })
    return
  }
  
  try {
    if (isEdit.value) {
      await categoryStore.updateCategory(formData.value)
    } else {
      await categoryStore.addCategory(formData.value)
    }
    closeModal()
  } catch (error) {
    console.error('保存分类失败', error)
  }
}

onMounted(() => {
  categoryStore.fetchCategories()
})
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

.category-section {
  padding: $spacing-lg;
}

.category-grid {
  display: flex;
  flex-wrap: wrap;
  background: $card-bg;
  border-radius: $radius-xl;
  padding: $spacing-md;
  box-shadow: $shadow-card;
}

.category-item {
  width: 25%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: $spacing-lg $spacing-sm;
  position: relative;
  
  .category-icon {
    width: 100rpx;
    height: 100rpx;
    border-radius: $radius-lg;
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
      font-size: 48rpx;
    }
  }
  
  .category-name {
    font-size: $font-size-sm;
    color: $text-primary;
    font-weight: 500;
  }
  
  .default-badge {
    position: absolute;
    top: $spacing-sm;
    right: $spacing-sm;
    
    text {
      font-size: $font-size-xs;
      color: $text-tertiary;
      background: $bg-secondary;
      padding: 4rpx 12rpx;
      border-radius: $radius-sm;
    }
  }
  
  &.add-item {
    .add-icon {
      background: $bg-secondary;
      border: 2rpx dashed $border-color;
      
      .add-text {
        font-size: 48rpx;
        color: $text-placeholder;
        font-weight: 300;
      }
    }
    
    .category-name {
      color: $text-tertiary;
    }
  }
  
  &:active .category-icon {
    transform: scale(0.95);
  }
}

.tip-section {
  padding: $spacing-lg;
  text-align: center;
  
  .tip-text {
    font-size: $font-size-sm;
    color: $text-tertiary;
  }
}

.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: flex-end;
  z-index: 999;
}

.modal-content {
  width: 100%;
  background: $card-bg;
  border-radius: $radius-xl $radius-xl 0 0;
  overflow: hidden;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    transform: translateY(100%);
  }
  to {
    transform: translateY(0);
  }
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: $spacing-lg;
  border-bottom: 1rpx solid $divider-color;
  
  .modal-title {
    font-size: $font-size-lg;
    font-weight: 600;
    color: $text-primary;
  }
  
  .modal-close {
    width: 60rpx;
    height: 60rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    
    text {
      font-size: 48rpx;
      color: $text-tertiary;
      line-height: 1;
    }
  }
}

.modal-body {
  padding: $spacing-lg;
  
  .form-item {
    margin-bottom: $spacing-lg;
    
    .form-label {
      display: block;
      font-size: $font-size-sm;
      color: $text-tertiary;
      margin-bottom: $spacing-sm;
    }
    
    .form-input {
      width: 100%;
      height: 88rpx;
      padding: 0 $spacing-lg;
      background: $bg-secondary;
      border-radius: $radius-md;
      font-size: $font-size-base;
      color: $text-primary;
    }
    
    .icon-grid {
      display: flex;
      flex-wrap: wrap;
      
      .icon-item {
        width: 20%;
        height: 100rpx;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-bottom: $spacing-sm;
        
        view {
          width: 88rpx;
          height: 88rpx;
          display: flex;
          align-items: center;
          justify-content: center;
          background: $bg-secondary;
          border-radius: $radius-md;
          border: 2rpx solid transparent;
          transition: all 0.2s;
        }
        
        .icon-emoji {
          font-size: 40rpx;
        }
        
        &.active view {
          border-color: $primary-color;
          background: $primary-light;
        }
      }
    }
  }
}

.modal-footer {
  display: flex;
  padding: $spacing-lg;
  padding-bottom: 60rpx;
  gap: $spacing-md;
  
  .btn-cancel, .btn-confirm {
    flex: 1;
    height: 88rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: $radius-lg;
    font-size: $font-size-base;
    font-weight: 500;
  }
  
  .btn-cancel {
    background: $bg-secondary;
    color: $text-secondary;
  }
  
  .btn-confirm {
    background: $primary-gradient;
    color: #FFFFFF;
  }
}
</style>
