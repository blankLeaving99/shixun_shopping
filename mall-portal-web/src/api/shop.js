import request from '@/utils/request'

export const getShopList = (params) => {
  return request.get('/shop/list', { params })
}

export const getShopDetail = (id) => {
  return request.get(`/shop/${id}`)
}

export const getShopProducts = (id, params) => {
  return request.get(`/shop/${id}/products`, { params })
}

export const getShopCategories = (id) => {
  return request.get(`/shop/${id}/categories`)
}

export const followShop = (id) => {
  return request.post(`/shop/${id}/follow`)
}

export const unfollowShop = (id) => {
  return request.delete(`/shop/${id}/follow`)
}

export const getFollowedShops = (params) => {
  return request.get('/shop/followed', { params })
}

// 商家入驻申请
export const applyMerchant = (data) => {
  return request.post('/merchant/apply', data)
}

export const getApplyStatus = () => {
  return request.get('/merchant/apply/status')
}

// 商家中心
export const getMerchantInfo = () => {
  return request.get('/merchant/info')
}

export const updateMerchantInfo = (data) => {
  return request.put('/merchant/info', data)
}

export const getMerchantProducts = (params) => {
  return request.get('/merchant/products', { params })
}

export const addMerchantProduct = (data) => {
  return request.post('/merchant/products', data)
}

export const updateMerchantProduct = (id, data) => {
  return request.put(`/merchant/products/${id}`, data)
}

export const deleteMerchantProduct = (id) => {
  return request.delete(`/merchant/products/${id}`)
}

export const getMerchantOrders = (params) => {
  return request.get('/merchant/orders', { params })
}

export const shipOrder = (orderNo, data) => {
  return request.put(`/merchant/orders/${orderNo}/ship`, data)
}

export const getMerchantStats = () => {
  return request.get('/merchant/stats')
}
