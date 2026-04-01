import { get } from '@/utils/request'

export const getOverview = () => get('/api/statistics/overview')

export const getTrend = (period, startDate, endDate) => 
  get('/api/statistics/trend', { period, startDate, endDate })

export const getCategoryStat = (type, startDate, endDate) => 
  get('/api/statistics/category', { type, startDate, endDate })
