import request from './request'

export const getUserList = (params) => request.get('/admin/user/list', { params })
