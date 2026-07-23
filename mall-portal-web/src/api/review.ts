import request from '@/utils/request'

export const getProductReviews = (spuId: number, params?: any) => {
  return request.get(`/review/product/${spuId}`, { params })
}

export const addReview = (data: {
  spuId: number
  skuId: number
  orderId: number
  orderNo: string
  rating: number
  content: string
  images?: string[]
  isAnonymous?: boolean
}) => {
  return request.post('/review/add', data)
}

export const getMyReviews = (params?: any) => {
  return request.get('/review/mine', { params })
}
