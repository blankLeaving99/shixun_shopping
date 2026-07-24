import request from '@/utils/request'

export const getCartList = () => {
  return request.get('/cart/list')
}

export const addCart = (data: { skuId: number; count: number }) => {
  return request.post('/cart/add', data)
}

export const updateCart = (data: { skuId: number; count?: number; selected?: boolean }) => {
  return request.put('/cart/update', data)
}

export const removeCart = (skuIds: number[]) => {
  return request.delete('/cart/remove', { data: skuIds })
}

export const clearCart = () => {
  return request.delete('/cart/clear')
}

export const getCartCount = () => {
  return request.get('/cart/count')
}

export const mergeCart = (items: { skuId: number; count: number }[]) => {
  return request.post('/cart/merge', { items })
}
