import request from '@/utils/request'

export const getSeckillList = (params: any) => {
  return request.get('/admin/seckill/page', { params })
}

export const createSeckill = (data: any) => {
  return request.post('/admin/seckill', data)
}

export const updateSeckill = (id: number, data: any) => {
  return request.put(`/admin/seckill/${id}`, data)
}

export const deleteSeckill = (id: number) => {
  return request.delete(`/admin/seckill/${id}`)
}
