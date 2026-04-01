<template>
  <view class="page">
    <!-- 顶部背景 -->
    <view class="header-bg">
      <view class="bg-circle circle-1"></view>
      <view class="bg-circle circle-2"></view>
    </view>
    
    <!-- 用户信息卡片 -->
    <view class="user-section">
      <view class="user-card" @tap="handleUserTap">
        <view class="avatar-wrapper">
          <image 
            class="avatar" 
            :src="userInfo?.avatarUrl || '/static/icons/default-avatar.png'" 
            mode="aspectFill"
          ></image>
          <view class="avatar-badge" v-if="isLoggedIn">
            <text>✓</text>
          </view>
        </view>
        <view class="user-info">
          <text class="nickname">{{ userInfo?.nickname || '点击登录' }}</text>
          <view class="user-meta" v-if="isLoggedIn">
            <text class="meta-item">🎯 记录生活每一笔</text>
          </view>
          <view class="user-meta" v-else>
            <text class="meta-item">登录后同步您的数据</text>
          </view>
        </view>
        <view class="user-arrow">
          <text>›</text>
        </view>
      </view>
    </view>

    <!-- 统计概览 -->
    <view class="stats-section" v-if="isLoggedIn">
      <view class="section-title">
        <text class="title-text">📊 本月账单</text>
        <text class="title-sub">{{ currentMonth }}</text>
      </view>
      <view class="stats-card">
        <view class="stats-item">
          <view class="stats-icon income-icon">
            <text>💰</text>
          </view>
          <view class="stats-content">
            <text class="stats-label">收入</text>
            <text class="stats-value income">{{ formatMoney(overview.monthIncome) }}</text>
          </view>
        </view>
        <view class="stats-divider"></view>
        <view class="stats-item">
          <view class="stats-icon expense-icon">
            <text>💸</text>
          </view>
          <view class="stats-content">
            <text class="stats-label">支出</text>
            <text class="stats-value expense">{{ formatMoney(overview.monthExpense) }}</text>
          </view>
        </view>
        <view class="stats-divider"></view>
        <view class="stats-item">
          <view class="stats-icon balance-icon">
            <text>📈</text>
          </view>
          <view class="stats-content">
            <text class="stats-label">结余</text>
            <text class="stats-value" :class="balance >= 0 ? 'income' : 'expense'">
              {{ balance >= 0 ? '+' : '' }}{{ formatMoney(balance) }}
            </text>
          </view>
        </view>
      </view>
    </view>

    <!-- 功能菜单 -->
    <view class="menu-section">
      <view class="section-title">
        <text class="title-text">⚙️ 功能设置</text>
      </view>
      <view class="menu-card">
        <view class="menu-item" @tap="goToCategory">
          <view class="menu-icon" style="background: linear-gradient(135deg, #FFA726 0%, #FF7043 100%);">
            <text>📁</text>
          </view>
          <view class="menu-content">
            <text class="menu-title">分类管理</text>
            <text class="menu-desc">自定义您的收支分类</text>
          </view>
          <text class="menu-arrow">›</text>
        </view>
        
        <view class="menu-item" @tap="goToBudgetSetting">
          <view class="menu-icon" style="background: linear-gradient(135deg, #66BB6A 0%, #43A047 100%);">
            <text>💰</text>
          </view>
          <view class="menu-content">
            <text class="menu-title">预算设置</text>
            <text class="menu-desc">设置月度预算，控制支出</text>
          </view>
          <text class="menu-arrow">›</text>
        </view>
        
        <view class="menu-item" @tap="goToBudgetHistory">
          <view class="menu-icon" style="background: linear-gradient(135deg, #26C6DA 0%, #00ACC1 100%);">
            <text>📊</text>
          </view>
          <view class="menu-content">
            <text class="menu-title">预算历史</text>
            <text class="menu-desc">查看历史预算执行情况</text>
          </view>
          <text class="menu-arrow">›</text>
        </view>
        
        <view class="menu-item" @tap="showAbout">
          <view class="menu-icon" style="background: linear-gradient(135deg, #42A5F5 0%, #5C6BC0 100%);">
            <text>ℹ️</text>
          </view>
          <view class="menu-content">
            <text class="menu-title">关于我们</text>
            <text class="menu-desc">版本信息与使用说明</text>
          </view>
          <text class="menu-arrow">›</text>
        </view>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="logout-section" v-if="isLoggedIn">
      <view class="logout-btn" @tap="handleLogout">
        <text class="logout-icon">🚪</text>
        <text class="logout-text">退出登录</text>
      </view>
    </view>

    <!-- 版本信息 -->
    <view class="footer">
      <text class="version">记账小程序 v1.0.0</text>
      <text class="copyright">Made with ❤️ for you</text>
    </view>
  </view>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import { useBillStore } from '@/store/bill'
import { storeToRefs } from 'pinia'

const userStore = useUserStore()
const billStore = useBillStore()
const { userInfo, isLoggedIn } = storeToRefs(userStore)
const { overview } = storeToRefs(billStore)

const balance = computed(() => (overview.value.monthIncome || 0) - (overview.value.monthExpense || 0))

const currentMonth = computed(() => {
  const now = new Date()
  return `${now.getFullYear()}年${now.getMonth() + 1}月`
})

const formatMoney = (value) => (value || 0).toFixed(2)

const handleUserTap = async () => {
  if (!isLoggedIn.value) {
    await userStore.login()
    await billStore.fetchOverview()
  }
}

const goToCategory = () => {
  uni.switchTab({ url: '/pages/category/category' })
}

const goToBudgetSetting = () => {
  uni.navigateTo({ url: '/pages/budget-setting/budget-setting' })
}

const goToBudgetHistory = () => {
  uni.navigateTo({ url: '/pages/budget-history/budget-history' })
}

const showAbout = () => {
  uni.showModal({
    title: '关于我们',
    content: '记账小程序 v1.0.0\n\n一款简洁实用的个人记账工具\n帮助您轻松管理日常收支',
    showCancel: false,
    confirmText: '知道了',
    confirmColor: '#5B7FFF'
  })
}

const handleLogout = () => {
  uni.showModal({
    title: '退出登录',
    content: '确定要退出当前账号吗？',
    confirmColor: '#F43F5E',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
        uni.showToast({ title: '已退出登录', icon: 'none' })
      }
    }
  })
}

onMounted(() => {
  if (isLoggedIn.value) {
    billStore.fetchOverview()
  }
})

onShow(() => {
  if (isLoggedIn.value) {
    billStore.fetchOverview()
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.page {
  min-height: 100vh;
  background-color: $bg-color;
  position: relative;
  overflow: hidden;
}

// 顶部背景装饰
.header-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 400rpx;
  background: $primary-gradient;
  border-radius: 0 0 60rpx 60rpx;
  overflow: hidden;
  
  .bg-circle {
    position: absolute;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.1);
  }
  
  .circle-1 {
    width: 300rpx;
    height: 300rpx;
    top: -100rpx;
    right: -50rpx;
  }
  
  .circle-2 {
    width: 200rpx;
    height: 200rpx;
    top: 100rpx;
    left: -80rpx;
  }
}

// 用户信息区域
.user-section {
  position: relative;
  padding: 80rpx $spacing-lg 0;
  margin-bottom: $spacing-xl;
}

.user-card {
  display: flex;
  align-items: center;
  background: $card-bg;
  padding: $spacing-xl;
  border-radius: $radius-xl;
  box-shadow: $shadow-lg;
  
  .avatar-wrapper {
    position: relative;
    margin-right: $spacing-lg;
    
    .avatar {
      width: 120rpx;
      height: 120rpx;
      border-radius: 50%;
      border: 4rpx solid $primary-light;
    }
    
    .avatar-badge {
      position: absolute;
      bottom: 0;
      right: 0;
      width: 36rpx;
      height: 36rpx;
      background: $success-color;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      border: 3rpx solid $card-bg;
      
      text {
        color: #FFFFFF;
        font-size: 20rpx;
      }
    }
  }
  
  .user-info {
    flex: 1;
    
    .nickname {
      display: block;
      font-size: $font-size-xl;
      color: $text-primary;
      font-weight: 600;
      margin-bottom: $spacing-xs;
    }
    
    .user-meta {
      .meta-item {
        font-size: $font-size-sm;
        color: $text-tertiary;
      }
    }
  }
  
  .user-arrow {
    text {
      font-size: 48rpx;
      color: $text-placeholder;
    }
  }
}

// 统计区域
.stats-section {
  padding: 0 $spacing-lg;
  margin-bottom: $spacing-xl;
}

.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $spacing-md;
  padding: 0 $spacing-sm;
  
  .title-text {
    font-size: $font-size-base;
    color: $text-primary;
    font-weight: 600;
  }
  
  .title-sub {
    font-size: $font-size-sm;
    color: $text-tertiary;
  }
}

.stats-card {
  background: $card-bg;
  border-radius: $radius-xl;
  padding: $spacing-lg;
  box-shadow: $shadow-card;
  display: flex;
  align-items: center;
  
  .stats-item {
    flex: 1;
    display: flex;
    align-items: center;
    
    .stats-icon {
      width: 72rpx;
      height: 72rpx;
      border-radius: $radius-md;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: $spacing-md;
      
      text {
        font-size: 32rpx;
      }
      
      &.income-icon { background: $success-light; }
      &.expense-icon { background: $danger-light; }
      &.balance-icon { background: $primary-light; }
    }
    
    .stats-content {
      .stats-label {
        display: block;
        font-size: $font-size-xs;
        color: $text-tertiary;
        margin-bottom: 4rpx;
      }
      
      .stats-value {
        display: block;
        font-size: $font-size-lg;
        font-weight: 700;
        
        &.income { color: $success-color; }
        &.expense { color: $danger-color; }
      }
    }
  }
  
  .stats-divider {
    width: 1rpx;
    height: 60rpx;
    background: $divider-color;
    margin: 0 $spacing-sm;
  }
}

// 菜单区域
.menu-section {
  padding: 0 $spacing-lg;
  margin-bottom: $spacing-lg;
}

.menu-card {
  background: $card-bg;
  border-radius: $radius-xl;
  overflow: hidden;
  box-shadow: $shadow-card;
}

.menu-item {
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
  
  .menu-icon {
    width: 80rpx;
    height: 80rpx;
    border-radius: $radius-lg;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: $spacing-md;
    
    text {
      font-size: 36rpx;
    }
  }
  
  .menu-content {
    flex: 1;
    
    .menu-title {
      display: block;
      font-size: $font-size-base;
      color: $text-primary;
      font-weight: 500;
      margin-bottom: 4rpx;
    }
    
    .menu-desc {
      display: block;
      font-size: $font-size-sm;
      color: $text-tertiary;
    }
  }
  
  .menu-arrow {
    font-size: 36rpx;
    color: $text-placeholder;
  }
}

// 退出登录
.logout-section {
  padding: 0 $spacing-lg;
  margin-bottom: $spacing-lg;
}

.logout-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 96rpx;
  background: $card-bg;
  border-radius: $radius-lg;
  box-shadow: $shadow-card;
  
  .logout-icon {
    font-size: 32rpx;
    margin-right: $spacing-sm;
  }
  
  .logout-text {
    font-size: $font-size-base;
    color: $danger-color;
    font-weight: 500;
  }
  
  &:active {
    background: $danger-light;
  }
}

// 底部版本信息
.footer {
  padding: $spacing-xl;
  padding-bottom: 120rpx;
  text-align: center;
  
  .version {
    display: block;
    font-size: $font-size-sm;
    color: $text-placeholder;
    margin-bottom: $spacing-xs;
  }
  
  .copyright {
    display: block;
    font-size: $font-size-xs;
    color: $text-placeholder;
  }
}
</style>
