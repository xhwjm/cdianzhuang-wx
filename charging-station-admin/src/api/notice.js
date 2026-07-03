import request from './request'

export const getNoticeList = (params) => request.get('/admin/notice/list', { params })
export const addNotice = (data) => request.post('/admin/notice', data)
export const deleteNotice = (id) => request.delete(`/admin/notice/${id}`)
