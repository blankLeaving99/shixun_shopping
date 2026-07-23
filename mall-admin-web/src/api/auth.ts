import request from '@/utils/request'

// 登录
export const login = (data: { username: string; password: string }) => {
  return request.post('/admin/auth/login', data)
}

// 获取用户信息
export const getUserInfo = () => {
  return request.get('/admin/auth/info')
}
