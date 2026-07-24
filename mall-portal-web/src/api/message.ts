import request from '@/utils/request'

export const getMessageList = (params?: any) => {
  return request.get('/user/message/list', { params })
}

export const readMessage = (id: number) => {
  return request.put(`/user/message/${id}/read`)
}

export const deleteMessage = (id: number) => {
  return request.delete(`/user/message/${id}`)
}
