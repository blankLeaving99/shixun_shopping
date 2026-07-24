import request from '@/utils/request'

export const getReviewList = (params: any) => {
  return request.get('/admin/review/page', { params })
}

export const replyReview = (id: number, content: string) => {
  return request.post(`/admin/review/${id}/reply`, { content })
}

export const deleteReview = (id: number) => {
  return request.delete(`/admin/review/${id}`)
}
