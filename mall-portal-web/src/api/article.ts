import request from '@/utils/request'

export function getArticleList(params?: { categoryId?: number; page?: number; pageSize?: number }) {
  return request.get('/article/list', { params })
}

export function getArticleDetail(id: number) {
  return request.get(`/article/${id}`)
}
