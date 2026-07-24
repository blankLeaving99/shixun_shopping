import request from '@/utils/request'

export const getBannerList = (params: any) => {
  return request.get('/admin/banner/page', { params })
}

export const createBanner = (data: any) => {
  return request.post('/admin/banner', data)
}

export const updateBanner = (id: number, data: any) => {
  return request.put(`/admin/banner/${id}`, data)
}

export const deleteBanner = (id: number) => {
  return request.delete(`/admin/banner/${id}`)
}
