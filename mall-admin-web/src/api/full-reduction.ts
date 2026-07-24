import request from '@/utils/request'

export const getFullReductionList = (params: any) => {
  return request.get('/admin/full-reduction/page', { params })
}

export const createFullReduction = (data: any) => {
  return request.post('/admin/full-reduction', data)
}

export const updateFullReduction = (id: number, data: any) => {
  return request.put(`/admin/full-reduction/${id}`, data)
}

export const deleteFullReduction = (id: number) => {
  return request.delete(`/admin/full-reduction/${id}`)
}
