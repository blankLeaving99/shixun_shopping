import request from '@/utils/request'

export const submitOrder = (data: any) => {
  return request.post('/order/submit', data)
}

export const getOrderList = (params: any) => {
  return request.get('/order/list', { params })
}

export const getOrderDetail = (orderNo: string) => {
  return request.get(`/order/${orderNo}`)
}

export const cancelOrder = (orderNo: string) => {
  return request.put(`/order/${orderNo}/cancel`)
}

export const confirmReceive = (orderNo: string) => {
  return request.put(`/order/${orderNo}/receive`)
}
