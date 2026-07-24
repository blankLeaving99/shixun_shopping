import request from '@/utils/request'

export const getAfterSaleList = (params: any) => {
  return request.get('/admin/aftersale/page', { params })
}

export const processAfterSale = (id: number, data: { status: number; reason?: string }) => {
  return request.put(`/admin/aftersale/${id}/process`, data)
}

export const refundAfterSale = (id: number, data: { amount: number; note?: string }) => {
  return request.put(`/admin/aftersale/${id}/refund`, data)
}
