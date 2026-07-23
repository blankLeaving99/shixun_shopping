import request from '@/utils/request'

export const getAddressList = () => {
  return request.get('/user/address/list')
}

export const addAddress = (data: any) => {
  return request.post('/user/address', data)
}

export const updateAddress = (id: number, data: any) => {
  return request.put(`/user/address/${id}`, data)
}

export const deleteAddress = (id: number) => {
  return request.delete(`/user/address/${id}`)
}

export const setDefaultAddress = (id: number) => {
  return request.put(`/user/address/${id}/default`)
}
