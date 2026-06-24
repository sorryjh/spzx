import request from './index'

export const login = (data: { username: string; password: string }) =>
  request.post('/user/userInfo/login', data)

export const register = (data: { username: string; password: string; phone: string; code: string; nickName?: string }) =>
  request.post('/user/userInfo/register', data)

export const sendSmsCode = (phone: string) =>
  request.get(`/user/sms/sendCode/${phone}`)

export const getCurrentUser = () =>
  request.get('/user/userInfo/auth/getCurrentUserInfo')
