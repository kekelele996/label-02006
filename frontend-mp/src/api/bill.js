import { get, post, put, del } from '@/utils/request'

export const addBill = (data) => post('/api/bill', data)

export const updateBill = (data) => put('/api/bill', data)

export const deleteBill = (id) => del(`/api/bill/${id}`)

// 分页查询账单
export const getBillPage = (params) => get('/api/bill/page', params)

// 按日期范围查询账单（用于首页月度展示）
export const getBillListByDate = (startDate, endDate) => 
  get('/api/bill/list-by-date', { startDate, endDate })
