import { defineStore } from 'pinia'
import { getCategoryList, addCategory, updateCategory, deleteCategory } from '@/api/category'

export const useCategoryStore = defineStore('category', {
  state: () => ({
    expenseCategories: [],
    incomeCategories: []
  }),
  
  getters: {
    allCategories: (state) => [...state.expenseCategories, ...state.incomeCategories]
  },
  
  actions: {
    async fetchCategories() {
      try {
        const [expense, income] = await Promise.all([
          getCategoryList(0),
          getCategoryList(1)
        ])
        this.expenseCategories = expense || []
        this.incomeCategories = income || []
      } catch (error) {
        console.error('获取分类列表失败', error)
        throw error
      }
    },
    
    async addCategory(data) {
      try {
        await addCategory(data)
        uni.showToast({ title: '添加成功', icon: 'success' })
        await this.fetchCategories()
      } catch (error) {
        console.error('添加分类失败', error)
        throw error
      }
    },
    
    async updateCategory(data) {
      try {
        await updateCategory(data)
        uni.showToast({ title: '修改成功', icon: 'success' })
        await this.fetchCategories()
      } catch (error) {
        console.error('修改分类失败', error)
        throw error
      }
    },
    
    async deleteCategory(id) {
      try {
        await deleteCategory(id)
        uni.showToast({ title: '删除成功', icon: 'success' })
        await this.fetchCategories()
      } catch (error) {
        console.error('删除分类失败', error)
        throw error
      }
    },
    
    getCategoryById(id) {
      return this.allCategories.find(c => c.id === id)
    }
  }
})
