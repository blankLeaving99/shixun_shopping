import request from '@/utils/request'

export function getAvailableCoupons() {
  return request.get('/coupon/available')
}

export function receiveCoupon(id: number) {
  return request.post(`/coupon/receive/${id}`)
}

export function getMyCoupons(status?: number) {
  return request.get('/coupon/mine', { params: { status } })
}
