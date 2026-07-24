import request from '@/utils/request'

// 获取订单列表
export const getOrderList = (params: any) => {
  return request.get('/admin/order/page', { params })
}

// 获取订单详情
export const getOrderDetail = (id: number) => {
  return request.get(`/admin/order/${id}`)
}

// 订单发货
export const deliverOrder = (id: number, data: { company: string; trackingNo: string }) => {
  return request.put(`/admin/order/${id}/deliver`, data)
}

// 修改订单备注
export const updateOrderRemark = (id: number, remark: string) => {
  return request.put(`/admin/order/${id}/remark`, { remark })
}

// 关闭订单
export const closeOrder = (id: number, reason: string) => {
  return request.put(`/admin/order/${id}/close`, { reason })
}

// 导出订单
export const exportOrder = (params: any) => {
  return request.get('/admin/order/export', { params, responseType: 'blob' })
}

// 批量发货
export const batchDeliver = (data: { id: number; company: string; trackingNo: string }[]) => {
  return request.put('/admin/order/batch/deliver', data)
}
