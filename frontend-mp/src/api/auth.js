import { post, get } from '@/utils/request'

export const wxLogin = (data) => post('/api/auth/wx-login', data)

export const getUserInfo = () => get('/api/auth/user-info')
