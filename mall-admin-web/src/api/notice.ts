import request from '@/utils/request'

export const getNoticeList = (params: any) => {
  return request.get('/admin/notice/page', { params })
}

export const createNotice = (data: any) => {
  return request.post('/admin/notice', data)
}

export const updateNotice = (id: number, data: any) => {
  return request.put(`/admin/notice/${id}`, data)
}

export const deleteNotice = (id: number) => {
  return request.delete(`/admin/notice/${id}`)
}
