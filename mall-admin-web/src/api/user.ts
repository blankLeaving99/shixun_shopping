import request from '@/utils/request'

// 获取用户列表
export const getUserList = (params: any) => {
  return request.get('/admin/user/page', { params })
}

// 获取用户详情
export const getUserDetail = (id: number) => {
  return request.get(`/admin/user/${id}`)
}

// 启用/禁用用户
export const updateUserStatus = (id: number, status: number) => {
  return request.put(`/admin/user/${id}/status`, { status })
}
