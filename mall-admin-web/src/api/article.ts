import request from '@/utils/request'

export const getArticleList = (params: any) => {
  return request.get('/admin/article/page', { params })
}

export const createArticle = (data: any) => {
  return request.post('/admin/article', data)
}

export const updateArticle = (id: number, data: any) => {
  return request.put(`/admin/article/${id}`, data)
}

export const deleteArticle = (id: number) => {
  return request.delete(`/admin/article/${id}`)
}
