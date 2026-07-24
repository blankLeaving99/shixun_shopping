import request from '@/utils/request'

// 获取用户列表
export const getUserList = (params: any) => {
  return request.get('/admin/user/page', { params })
}

// 获取用户详情
export const getUserDetail = (id: number) => {
  return request.get(`/admin/user/${id}`)
}

// 新增用户
export const createUser = (data: any) => {
  return request.post('/admin/user', data)
}

// 编辑用户
export const updateUser = (id: number, data: any) => {
  return request.put(`/admin/user/${id}`, data)
}

// 重置密码
export const resetUserPassword = (id: number, password: string) => {
  return request.put(`/admin/user/${id}/password`, {}, { params: { password } })
}

// 启用/禁用用户
export const updateUserStatus = (id: number, status: number) => {
  return request.put(`/admin/user/${id}/status`, {}, { params: { status } })
}

// 获取用户订单列表
export const getUserOrders = (userId: number, params?: any) => {
  return request.get(`/admin/user/${userId}/orders`, { params })
}

// 获取用户地址列表
export const getUserAddresses = (userId: number) => {
  return request.get(`/admin/user/${userId}/addresses`)
}

// 获取用户优惠券列表
export const getUserCoupons = (userId: number) => {
  return request.get(`/admin/user/${userId}/coupons`)
}
