import request from '@/utils/request'

export const getOperationLog = (params: any) => {
  return request.get('/admin/log/operation', { params })
}

export const getLoginLog = (params: any) => {
  return request.get('/admin/log/login', { params })
}
