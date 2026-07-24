import request from '@/utils/request'

export function getUserPoints() {
  return request.get('/user/points')
}

export function getPointsLog() {
  return request.get('/user/points/log')
}
