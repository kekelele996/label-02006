import { get, post, del } from '@/utils/request'

export const saveBudget = (data) => post('/api/budget', data)

export const deleteBudget = (id) => del(`/api/budget/${id}`)

export const getBudgetList = (params) => get('/api/budget/list', params)

export const getBudgetStatistics = (year, month) => 
  get('/api/budget/statistics', { year, month })

export const getBudgetHistory = () => get('/api/budget/history')
