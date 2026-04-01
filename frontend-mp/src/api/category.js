import { get, post, put, del } from '@/utils/request'

export const addCategory = (data) => post('/api/category', data)

export const updateCategory = (data) => put('/api/category', data)

export const deleteCategory = (id) => del(`/api/category/${id}`)

export const getCategoryList = (type) => get('/api/category/list', { type })
