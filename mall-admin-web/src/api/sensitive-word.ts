import request from '@/utils/request'

export const getSensitiveWordList = (params: any) => {
  return request.get('/admin/sensitive-word/page', { params })
}

export const createSensitiveWord = (data: any) => {
  return request.post('/admin/sensitive-word', data)
}

export const updateSensitiveWord = (id: number, data: any) => {
  return request.put(`/admin/sensitive-word/${id}`, data)
}

export const deleteSensitiveWord = (id: number) => {
  return request.delete(`/admin/sensitive-word/${id}`)
}
