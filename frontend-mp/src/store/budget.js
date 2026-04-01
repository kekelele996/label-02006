import { defineStore } from 'pinia'
import { getBudgetOverview, getBudgetHistory, addBudget, updateBudget, deleteBudget } from '@/api/budget'

export const useBudgetStore = defineStore('budget', {
  state: () => ({
    overview: {
      totalBudget: 0,
      totalSpent: 0,
      totalRemaining: 0,
      overallUsageRate: 0,
      overallWarnStatus: 0,
      categoryBudgets: []
    },
    history: []
  }),
  
  actions: {
    async fetchOverview(year, month) {
      try {
        const data = await getBudgetOverview(year, month)
        this.overview = data
        return data
      } catch (error) {
        console.error('获取预算概览失败', error)
        throw error
      }
    },
    
    async fetchHistory() {
      try {
        const data = await getBudgetHistory()
        this.history = data || []
        return data
      } catch (error) {
        console.error('获取预算历史失败', error)
        throw error
      }
    },
    
    async addBudget(data) {
      try {
        await addBudget(data)
        uni.showToast({ title: '设置成功', icon: 'success' })
        await this.fetchOverview(data.budgetYear, data.budgetMonth)
        await this.fetchHistory()
      } catch (error) {
        console.error('新增预算失败', error)
        throw error
      }
    },
    
    async updateBudget(data) {
      try {
        await updateBudget(data)
        uni.showToast({ title: '更新成功', icon: 'success' })
        await this.fetchOverview(data.budgetYear, data.budgetMonth)
        await this.fetchHistory()
      } catch (error) {
        console.error('更新预算失败', error)
        throw error
      }
    },
    
    async deleteBudget(id, year, month) {
      try {
        await deleteBudget(id)
        uni.showToast({ title: '删除成功', icon: 'success' })
        await this.fetchOverview(year, month)
        await this.fetchHistory()
      } catch (error) {
        console.error('删除预算失败', error)
        throw error
      }
    }
  }
})
