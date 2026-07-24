import request from '@/utils/request'

export const getProductList = (params: any) => {
  return request.get('/product/list', { params })
}

export const getProductDetail = (id: number) => {
  return request.get(`/product/${id}`)
}

export const getCategoryTree = () => {
  return request.get('/category/tree')
}

export const searchProduct = (params: any) => {
  return request.get('/product/search', { params })
}

export const searchSuggest = (keyword: string) => {
  return request.get('/product/suggest', { params: { keyword } })
}

export const getHotSearch = () => {
  return request.get('/product/hot')
}

export const getHomeData = () => {
  return request.get('/home/data')
}

export function getProductReviews(spuId: number, page = 1, pageSize = 10) {
  return request.get(`/product/${spuId}/reviews`, { params: { page, pageSize } })
}

export const getBrandList = () => {
  return request.get('/brand/list')
}

export const getProductRecommend = (productId: number) => {
  return request.get('/product/recommend', { params: { productId } })
}

export const submitReview = (data: { skuId: number; rating: number; content: string; images?: string; isAnonymous?: boolean }) => {
  return request.post('/review/add', data)
}

export const appendReview = (reviewId: number, content: string) => {
  return request.post(`/review/append/${reviewId}`, { content })
}

export const setPriceAlert = (productId: number) => {
  return request.post('/product/alert', { productId })
}

export const rebuyOrder = (orderNo: string) => {
  return request.post(`/order/${orderNo}/rebuy`)
}
