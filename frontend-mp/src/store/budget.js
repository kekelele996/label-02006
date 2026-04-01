import { defineStore } from 'pinia'
import { 
  saveBudget as saveBudgetApi, 
  deleteBudget as deleteBudgetApi, 
  getBudgetList, 
  getBudgetStatistics, 
  getBudgetHistory 
} from '@/api/budget'

export const useBudgetStore = defineStore('budget', {
  state: () => ({
    budgetList: [],
    statistics: null,
    history: [],
    currentYear: new Date().getFullYear(),
    currentMonth: new Date().getMonth() + 1
  }),
  
  actions: {
    async fetchBudgetList(year, month) {
      try {
        const data = await getBudgetList({ year, month })
        this.budgetList = data || []
        return data
      } catch (error) {
        console.error('获取预算列表失败', error)
        throw error
      }
    },
    
    async fetchStatistics(year, month) {
      try {
        const data = await getBudgetStatistics(year, month)
        this.statistics = data
        return data
      } catch (error) {
        console.error('获取预算统计失败', error)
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
    
    async saveBudget(data) {
      try {
        await saveBudgetApi(data)
        uni.showToast({ title: '保存成功', icon: 'success' })
        await this.fetchBudgetList(this.currentYear, this.currentMonth)
        await this.fetchStatistics(this.currentYear, this.currentMonth)
      } catch (error) {
        console.error('保存预算失败', error)
        throw error
      }
    },
    
    async deleteBudget(id) {
      try {
        await deleteBudgetApi(id)
        uni.showToast({ title: '删除成功', icon: 'success' })
        await this.fetchBudgetList(this.currentYear, this.currentMonth)
        await this.fetchStatistics(this.currentYear, this.currentMonth)
      } catch (error) {
        console.error('删除预算失败', error)
        throw error
      }
    },
    
    setCurrentMonth(year, month) {
      this.currentYear = year
      this.currentMonth = month
    }
  }
})
