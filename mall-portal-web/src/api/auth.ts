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

export const resetPassword = (data: { phone: string; code: string; newPassword: string }) => {
  return request.post('/auth/password/reset', data)
}

export const sendSms = (data: { phone: string; type: string }) => {
  return request.post('/auth/sms/send', data)
}

export const getAgreement = (type?: number) => {
  return request.get('/portal/config/agreement', { params: { type } })
}

export const cancelAccount = (data: { reason?: string }) => {
  return request.post('/auth/cancel', data)
}

export const realname = (data: { realName: string; idCard: string; idCardFront?: string; idCardBack?: string }) => {
  return request.post('/auth/realname', data)
}
