import request from './request'

export const getFeedbackList = (params) => request.get('/admin/feedback/list', { params })
export const replyFeedback = (id, data) => request.put(`/admin/feedback/${id}`, data)
