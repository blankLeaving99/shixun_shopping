import request from '@/utils/request'

export const getCaptcha = () => {
  return request.get('/auth/captcha')
}

export const login = (data: { username: string; password: string; captchaId: string; captchaCode: string }) => {
  return request.post('/auth/login', data)
}

export const register = (data: { phone: string; password: string }) => {
  return request.post('/auth/register', data)
}

export const getUserInfo = () => {
  return request.get('/auth/info')
}
