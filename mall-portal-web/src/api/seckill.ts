import request from '@/utils/request'

export function getSeckillList() {
  return request.get('/seckill/list')
}

export function seckillBuy(seckillProductId: number) {
  return request.post('/seckill/buy', null, { params: { seckillProductId } })
}
