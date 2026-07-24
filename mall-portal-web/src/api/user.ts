import request from '@/utils/request'

export const signin = () => {
  return request.post('/user/signin')
}

export const getUserPoints = () => {
  return request.get('/user/points')
}

export const getPointsLog = (params?: any) => {
  return request.get('/user/points/log', { params })
}

export const updateUserInfo = (data: any) => {
  return request.put('/user/info', data)
}
