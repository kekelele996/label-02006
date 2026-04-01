import { defineStore } from 'pinia'
import { wxLogin, getUserInfo } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: uni.getStorageSync('token') || '',
    userInfo: uni.getStorageSync('userInfo') || null
  }),
  
  getters: {
    isLoggedIn: (state) => !!state.token
  },
  
  actions: {
    async login() {
      try {
        // 使用Promise包装uni.login
        const loginRes = await new Promise((resolve, reject) => {
          uni.login({
            provider: 'weixin',
            success: (res) => resolve(res),
            fail: (err) => reject(err)
          })
        })
        
        const res = await wxLogin({ code: loginRes.code })
        
        this.token = res.token
        this.userInfo = res.userInfo
        
        uni.setStorageSync('token', res.token)
        uni.setStorageSync('userInfo', res.userInfo)
        
        uni.showToast({ title: '登录成功', icon: 'success' })
        return res
      } catch (error) {
        console.error('登录失败', error)
        throw error
      }
    },
    
    async fetchUserInfo() {
      try {
        const userInfo = await getUserInfo()
        this.userInfo = userInfo
        uni.setStorageSync('userInfo', userInfo)
        return userInfo
      } catch (error) {
        console.error('获取用户信息失败', error)
        throw error
      }
    },
    
    logout() {
      this.token = ''
      this.userInfo = null
      uni.removeStorageSync('token')
      uni.removeStorageSync('userInfo')
      uni.showToast({ title: '已退出登录', icon: 'none' })
    }
  }
})
