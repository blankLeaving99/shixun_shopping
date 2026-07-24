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

// 更新角色
export const updateRole = (id: number, data: any) => {
  return request.put(`/admin/sys/role/${id}`, data)
}

// 删除角色
export const deleteRole = (id: number) => {
  return request.delete(`/admin/sys/role/${id}`)
}

// 获取角色已分配的权限ID
export const getRolePermissions = (roleId: number) => {
  return request.get(`/admin/sys/role/${roleId}/permissions`)
}

// 分配角色权限
export const assignRolePermissions = (roleId: number, permissionIds: number[]) => {
  return request.put(`/admin/sys/role/${roleId}/permissions`, permissionIds)
}

// 获取权限树
export const getPermissionTree = () => {
  return request.get('/admin/sys/permission/tree')
}

// 新增权限（菜单）
export const addPermission = (data: any) => {
  return request.post('/admin/sys/permission', data)
}

// 更新权限（菜单）
export const updatePermission = (id: number, data: any) => {
  return request.put(`/admin/sys/permission/${id}`, data)
}

// 删除权限（菜单）
export const deletePermission = (id: number) => {
  return request.delete(`/admin/sys/permission/${id}`)
}

// 获取仪表盘数据
export const getDashboardOverview = () => {
  return request.get('/admin/dashboard/overview')
}

// 获取销售趋势
export const getSalesTrend = (params: { days: number }) => {
  return request.get('/admin/dashboard/sales-trend', { params })
}

// 获取管理员已分配的角色ID列表
export const getAdminRoles = (adminId: number) => {
  return request.get(`/admin/sys/admin/${adminId}/roles`)
}

// 分配管理员角色
export const assignAdminRoles = (adminId: number, roleIds: number[]) => {
  return request.put(`/admin/sys/admin/${adminId}/roles`, roleIds)
}

// 获取所有角色列表（用于分配）
export const getAllRoles = () => {
  return request.get('/admin/sys/admin/roles')
}

// 获取菜单树（动态路由）
export const getMenuTree = () => {
  return request.get('/admin/sys/menu/tree')
}

// 导出管理员列表
export const exportAdmin = (params: any) => {
  return request.get('/admin/sys/admin/export', { params, responseType: 'blob' })
}

// ========== 运费管理 ==========

// 获取运费模板列表
export const getShippingTemplates = () => {
  return request.get('/admin/shipping/template/list')
}

// 获取运费模板详情
export const getShippingTemplate = (id: number) => {
  return request.get(`/admin/shipping/template/${id}`)
}

// 保存运费模板
export const saveShippingTemplate = (data: any) => {
  return request.post('/admin/shipping/template/save', data)
}

// 删除运费模板
export const deleteShippingTemplate = (id: number) => {
  return request.delete(`/admin/shipping/template/${id}`)
}

// 获取模板地区配置
export const getShippingRegions = (templateId: number) => {
  return request.get(`/admin/shipping/template/${templateId}/regions`)
}

// 保存模板地区配置
export const saveShippingRegions = (templateId: number, regions: any[]) => {
  return request.post(`/admin/shipping/template/${templateId}/regions/save`, regions)
}
