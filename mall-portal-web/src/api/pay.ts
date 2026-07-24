import request from '@/utils/request'

export const createPayment = (data: { orderNo: string; payType: number }) => {
  return request.post('/pay/create', data)
}

export const getPayStatus = (orderNo: string) => {
  return request.get(`/pay/status/${orderNo}`)
}

export const mockPay = (data: { orderNo: string }) => {
  return request.post('/pay/mock', data)
}
