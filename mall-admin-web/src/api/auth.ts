import request from '@/utils/request'

// 登录
export const login = (data: { username: string; password: string; captcha?: string }) => {
  return request.post('/admin/auth/login', data)
}

// 获取用户信息
export const getUserInfo = () => {
  return request.get('/admin/auth/info')
}

// 获取验证码
export const getCaptcha = () => {
  return request.get('/admin/auth/captcha')
}

// 退出登录
export const logout = () => {
  return request.post('/admin/auth/logout')
}

// 修改密码
export const changePassword = (data: { oldPassword: string; newPassword: string }) => {
  return request.put('/admin/auth/password', data)
}
