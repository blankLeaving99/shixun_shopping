import request from '@/utils/request'

export function getAfterSaleList() {
  return request.get('/aftersale/list')
}

export function applyAfterSale(data: any) {
  return request.post('/aftersale/apply', data)
}

export function getAfterSaleDetail(id: number) {
  return request.get(`/aftersale/${id}`)
}

export function cancelAfterSale(id: number) {
  return request.put(`/aftersale/${id}/cancel`)
}

export function shipAfterSale(id: number, trackingCompany: string, trackingNo: string) {
  return request.put(`/aftersale/${id}/ship`, null, { params: { trackingCompany, trackingNo } })
}
