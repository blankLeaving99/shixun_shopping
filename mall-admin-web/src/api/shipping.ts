import request from '@/utils/request'

export const getShippingList = (params: any) => {
  return request.get('/admin/shipping/page', { params })
}

export const createShipping = (data: any) => {
  return request.post('/admin/shipping', data)
}

export const updateShipping = (id: number, data: any) => {
  return request.put(`/admin/shipping/${id}`, data)
}

export const deleteShipping = (id: number) => {
  return request.delete(`/admin/shipping/${id}`)
}
