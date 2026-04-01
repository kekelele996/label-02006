import { get, post, put, del } from '@/utils/request'

export const addBudget = (data) => post('/api/budget', data)

export const updateBudget = (data) => put('/api/budget', data)

export const deleteBudget = (id) => del(`/api/budget/${id}`)

export const getBudgetList = (params) => get('/api/budget/list', params)

export const getBudgetStatistics = (budgetMonth) => 
  get('/api/budget/statistics', { budgetMonth })

export const getBudgetMonthList = () => get('/api/budget/month-list')
