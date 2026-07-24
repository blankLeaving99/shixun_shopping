import request from '@/utils/request'

// 获取商品列表
export const getProductList = (params: any) => {
  return request.get('/admin/product/page', { params })
}

// 获取商品详情
export const getProductDetail = (id: number) => {
  return request.get(`/admin/product/${id}`)
}

// 新增商品
export const addProduct = (data: any) => {
  return request.post('/admin/product', data)
}

// 编辑商品
export const updateProduct = (id: number, data: any) => {
  return request.put(`/admin/product/${id}`, data)
}

// 删除商品
export const deleteProduct = (id: number) => {
  return request.delete(`/admin/product/${id}`)
}

// 上下架商品
export const updateProductStatus = (id: number, status: number) => {
  return request.put(`/admin/product/${id}/status`, { status })
}

// 获取分类树
export const getCategoryTree = () => {
  return request.get('/admin/category/tree')
}

// 新增分类
export const addCategory = (data: any) => {
  return request.post('/admin/category', data)
}

// 编辑分类
export const updateCategory = (id: number, data: any) => {
  return request.put(`/admin/category/${id}`, data)
}

// 删除分类
export const deleteCategory = (id: number) => {
  return request.delete(`/admin/category/${id}`)
}

// 获取品牌列表
export const getBrandList = (params: any) => {
  return request.get('/admin/brand/page', { params })
}

// 导出商品
export const exportProduct = (params: any) => {
  return request.get('/admin/product/export', { params, responseType: 'blob' })
}
