import request from '@/utils/request'

// 获取管理员列表
export const getAdminList = (params: any) => {
  return request.get('/admin/sys/admin/page', { params })
}

// 新增管理员
export const addAdmin = (data: any) => {
  return request.post('/admin/sys/admin', data)
}

// 编辑管理员
export const updateAdmin = (id: number, data: any) => {
  return request.put(`/admin/sys/admin/${id}`, data)
}

// 删除管理员
export const deleteAdmin = (id: number) => {
  return request.delete(`/admin/sys/admin/${id}`)
}

// 获取角色列表
export const getRoleList = (params: any) => {
  return request.get('/admin/sys/role/page', { params })
}

// 新增角色
export const addRole = (data: any) => {
  return request.post('/admin/sys/role', data)
}

// 获取权限树
export const getPermissionTree = () => {
  return request.get('/admin/sys/permission/tree')
}

// 获取仪表盘数据
export const getDashboardOverview = () => {
  return request.get('/admin/dashboard/overview')
}

// 获取销售趋势
export const getSalesTrend = (params: { days: number }) => {
  return request.get('/admin/dashboard/sales-trend', { params })
}
