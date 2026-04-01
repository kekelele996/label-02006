import { get, post, put, del } from '@/utils/request'

export const addBudget = (data) => post('/api/budget', data)

export const updateBudget = (data) => put('/api/budget', data)

export const deleteBudget = (id) => del(`/api/budget/${id}`)

export const getBudgetOverview = (year, month) => 
  get('/api/budget/overview', { year, month })

export const getBudgetHistory = () => get('/api/budget/history')
