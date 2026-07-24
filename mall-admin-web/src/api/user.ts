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
