import request from '@/utils/request'

export const getConfigList = (params: any) => {
  return request.get('/admin/config/page', { params })
}

export const createConfig = (data: any) => {
  return request.post('/admin/config', data)
}

export const updateConfig = (id: number, data: any) => {
  return request.put(`/admin/config/${id}`, data)
}

export const deleteConfig = (id: number) => {
  return request.delete(`/admin/config/${id}`)
}
