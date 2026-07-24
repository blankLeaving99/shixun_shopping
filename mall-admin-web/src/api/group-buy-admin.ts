import request from '@/utils/request'

export const getGroupBuyList = (params: any) => {
  return request.get('/admin/group-buy/page', { params })
}

export const createGroupBuy = (data: any) => {
  return request.post('/admin/group-buy', data)
}

export const updateGroupBuy = (id: number, data: any) => {
  return request.put(`/admin/group-buy/${id}`, data)
}

export const deleteGroupBuy = (id: number) => {
  return request.delete(`/admin/group-buy/${id}`)
}
