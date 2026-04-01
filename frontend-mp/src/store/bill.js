import { defineStore } from 'pinia'
import { getBillListByDate, getBillPage, addBill, updateBill, deleteBill } from '@/api/bill'
import { getOverview } from '@/api/statistics'
import { getMonthRange } from '@/utils/date'

export const useBillStore = defineStore('bill', {
  state: () => ({
    billList: {},           // 按日期分组的账单（首页使用）
    billPageList: [],       // 分页账单列表
    pageInfo: {
      pageNum: 1,
      pageSize: 10,
      total: 0,
      hasMore: true
    },
    overview: {
      todayIncome: 0,
      todayExpense: 0,
      monthIncome: 0,
      monthExpense: 0,
      yearIncome: 0,
      yearExpense: 0
    },
    currentMonth: new Date()
  }),
  
  actions: {
    // 按日期范围获取账单（首页月度展示）
    async fetchBillList(startDate, endDate) {
      try {
        const data = await getBillListByDate(startDate, endDate)
        this.billList = data || {}
        return data
      } catch (error) {
        console.error('获取账单列表失败', error)
        throw error
      }
    },
    
    // 分页获取账单（支持上拉加载更多）
    async fetchBillPage(params = {}, loadMore = false) {
      try {
        if (!loadMore) {
          // 首次加载，重置分页
          this.pageInfo.pageNum = 1
          this.billPageList = []
        }
        
        const query = {
          pageNum: this.pageInfo.pageNum,
          pageSize: this.pageInfo.pageSize,
          ...params
        }
        
        const data = await getBillPage(query)
        
        if (loadMore) {
          // 追加数据
          this.billPageList = [...this.billPageList, ...(data.records || [])]
        } else {
          this.billPageList = data.records || []
        }
        
        this.pageInfo.total = data.total || 0
        this.pageInfo.hasMore = this.billPageList.length < this.pageInfo.total
        
        return data
      } catch (error) {
        console.error('分页获取账单失败', error)
        throw error
      }
    },
    
    // 加载更多
    async loadMoreBills(params = {}) {
      if (!this.pageInfo.hasMore) return
      this.pageInfo.pageNum++
      return this.fetchBillPage(params, true)
    },
    
    async fetchCurrentMonthBills() {
      const { startDate, endDate } = getMonthRange(this.currentMonth)
      return this.fetchBillList(startDate, endDate)
    },
    
    async fetchOverview() {
      try {
        const data = await getOverview()
        this.overview = data
        return data
      } catch (error) {
        console.error('获取统计概览失败', error)
        throw error
      }
    },
    
    async addBill(data) {
      try {
        await addBill(data)
        uni.showToast({ title: '记账成功', icon: 'success' })
        await this.fetchCurrentMonthBills()
        await this.fetchOverview()
      } catch (error) {
        console.error('新增账单失败', error)
        throw error
      }
    },
    
    async updateBill(data) {
      try {
        await updateBill(data)
        uni.showToast({ title: '修改成功', icon: 'success' })
        await this.fetchCurrentMonthBills()
        await this.fetchOverview()
      } catch (error) {
        console.error('更新账单失败', error)
        throw error
      }
    },
    
    async deleteBill(id) {
      try {
        await deleteBill(id)
        uni.showToast({ title: '删除成功', icon: 'success' })
        await this.fetchCurrentMonthBills()
        await this.fetchOverview()
      } catch (error) {
        console.error('删除账单失败', error)
        throw error
      }
    },
    
    setCurrentMonth(date) {
      this.currentMonth = date
    }
  }
})
