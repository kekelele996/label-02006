import { defineStore } from 'pinia'
import {
  getBudgetList,
  getBudgetStatistics,
  getBudgetMonthList,
  addBudget,
  updateBudget,
  deleteBudget
} from '@/api/budget'
import { formatMonth } from '@/utils/date'

export const useBudgetStore = defineStore('budget', {
  state: () => ({
    budgetList: [],
    statistics: null,
    monthList: [],
    currentMonth: formatMonth(new Date())
  }),

  actions: {
    async fetchBudgetList(budgetMonth) {
      try {
        const data = await getBudgetList({ budgetMonth })
        this.budgetList = data || []
        return data
      } catch (error) {
        console.error('获取预算列表失败', error)
        throw error
      }
    },

    async fetchBudgetStatistics(budgetMonth) {
      try {
        const data = await getBudgetStatistics(budgetMonth)
        this.statistics = data
        return data
      } catch (error) {
        console.error('获取预算统计失败', error)
        throw error
      }
    },

    async fetchMonthList() {
      try {
        const data = await getBudgetMonthList()
        this.monthList = data || []
        return data
      } catch (error) {
        console.error('获取月份列表失败', error)
        throw error
      }
    },

    async addBudget(data) {
      try {
        await addBudget(data)
        uni.showToast({ title: '设置成功', icon: 'success' })
        await this.fetchBudgetList(data.budgetMonth)
        await this.fetchBudgetStatistics(data.budgetMonth)
        await this.fetchMonthList()
      } catch (error) {
        console.error('新增预算失败', error)
        throw error
      }
    },

    async updateBudget(data) {
      try {
        await updateBudget(data)
        uni.showToast({ title: '修改成功', icon: 'success' })
        await this.fetchBudgetList(data.budgetMonth)
        await this.fetchBudgetStatistics(data.budgetMonth)
      } catch (error) {
        console.error('更新预算失败', error)
        throw error
      }
    },

    async deleteBudget(id, budgetMonth) {
      try {
        await deleteBudget(id)
        uni.showToast({ title: '删除成功', icon: 'success' })
        await this.fetchBudgetList(budgetMonth)
        await this.fetchBudgetStatistics(budgetMonth)
        await this.fetchMonthList()
      } catch (error) {
        console.error('删除预算失败', error)
        throw error
      }
    },

    setCurrentMonth(month) {
      this.currentMonth = month
    }
  }
})
