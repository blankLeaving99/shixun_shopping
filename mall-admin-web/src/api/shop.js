import request from '@/utils/request'

// 获取店铺列表
export const getShopList = (params) => {
  return request.get('/admin/shop/page', { params })
}

// 获取店铺详情
export const getShopDetail = (id) => {
  return request.get(`/admin/shop/${id}`)
}

// 新增店铺
export const addShop = (data) => {
  return request.post('/admin/shop', data)
}

// 编辑店铺
export const updateShop = (id, data) => {
  return request.put(`/admin/shop/${id}`, data)
}

// 删除店铺
export const deleteShop = (id) => {
  return request.delete(`/admin/shop/${id}`)
}

// 更新店铺状态（开启/关闭）
export const updateShopStatus = (id, status) => {
  return request.put(`/admin/shop/${id}/status`, {}, { params: { status } })
}

// 审核店铺
export const auditShop = (id, data) => {
  return request.put(`/admin/shop/${id}/audit`, data)
}

// 获取店铺申请列表
export const getApplyList = (params) => {
  return request.get('/admin/shop/apply/page', { params })
}

// 获取店铺申请详情
export const getApplyDetail = (id) => {
  return request.get(`/admin/shop/apply/${id}`)
}

// 审核店铺申请
export const auditApply = (id, data) => {
  return request.put(`/admin/shop/apply/${id}/audit`, data)
}
