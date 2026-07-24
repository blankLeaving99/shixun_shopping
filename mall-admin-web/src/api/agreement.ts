import request from '@/utils/request'

export const getAgreementList = (params: any) => {
  return request.get('/admin/agreement/page', { params })
}

export const createAgreement = (data: any) => {
  return request.post('/admin/agreement', data)
}

export const updateAgreement = (id: number, data: any) => {
  return request.put(`/admin/agreement/${id}`, data)
}

export const deleteAgreement = (id: number) => {
  return request.delete(`/admin/agreement/${id}`)
}
