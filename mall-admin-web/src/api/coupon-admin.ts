import request from '@/utils/request'

export const getCouponList = (params: any) => {
  return request.get('/admin/coupon/page', { params })
}

export const createCoupon = (data: any) => {
  return request.post('/admin/coupon', data)
}

export const updateCoupon = (id: number, data: any) => {
  return request.put(`/admin/coupon/${id}`, data)
}

export const deleteCoupon = (id: number) => {
  return request.delete(`/admin/coupon/${id}`)
}

export const grantCoupon = (id: number, userIds: number[]) => {
  return request.post(`/admin/coupon/${id}/grant`, { userIds })
}
